package com.example.core.audio

import android.annotation.SuppressLint
import android.media.AudioFormat
import android.media.AudioRecord
import android.media.MediaRecorder
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.io.RandomAccessFile
import kotlin.math.sqrt

data class RecordingState(
    val isRecording: Boolean = false,
    val elapsedMs: Long = 0L,
    val liveLevels: List<Float> = emptyList(),
    val lastSavedFile: File? = null,
    val lastDurationMs: Long = 0L,
    val errorMessage: String? = null
)

/**
 * Records genuine 16kHz Mono 16-bit PCM WAV voice reference samples strictly locally
 * while emitting real RMS amplitude levels for live waveform rendering.
 */
class AudioWavRecorder(private val scope: CoroutineScope) {

    private val sampleRate = 16_000
    private val channelConfig = AudioFormat.CHANNEL_IN_MONO
    private val audioFormat = AudioFormat.ENCODING_PCM_16BIT

    private var recordJob: Job? = null
    private var audioRecord: AudioRecord? = null

    private val _state = MutableStateFlow(RecordingState())
    val state: StateFlow<RecordingState> = _state.asStateFlow()

    @SuppressLint("MissingPermission")
    fun startRecording(outputFile: File) {
        if (_state.value.isRecording) return

        val minBuf = AudioRecord.getMinBufferSize(sampleRate, channelConfig, audioFormat)
        if (minBuf <= 0) {
            _state.value = _state.value.copy(errorMessage = "Microphone audio format unavailable on this device.")
            return
        }

        val bufferSize = maxOf(minBuf * 2, 4096)
        val recorder = try {
            AudioRecord(
                MediaRecorder.AudioSource.MIC,
                sampleRate,
                channelConfig,
                audioFormat,
                bufferSize
            )
        } catch (e: Exception) {
            _state.value = _state.value.copy(errorMessage = e.message ?: "Unable to open microphone.")
            return
        }

        if (recorder.state != AudioRecord.STATE_INITIALIZED) {
            recorder.release()
            _state.value = _state.value.copy(errorMessage = "Microphone could not initialize.")
            return
        }

        audioRecord = recorder
        outputFile.parentFile?.mkdirs()
        if (outputFile.exists()) outputFile.delete()

        _state.value = RecordingState(isRecording = true, elapsedMs = 0L, liveLevels = emptyList())

        recordJob = scope.launch(Dispatchers.IO) {
            val startTime = System.currentTimeMillis()
            var totalBytesWritten = 0L
            val pcmBuffer = ShortArray(1024)
            val byteBuffer = ByteArray(pcmBuffer.size * 2)
            val levels = mutableListOf<Float>()

            try {
                FileOutputStream(outputFile).use { fos ->
                    // Reserve 44-byte WAV header
                    fos.write(ByteArray(44))
                    recorder.startRecording()

                    while (isActive && _state.value.isRecording) {
                        val read = recorder.read(pcmBuffer, 0, pcmBuffer.size)
                        if (read > 0) {
                            var sumSquares = 0.0
                            for (i in 0 until read) {
                                val s = pcmBuffer[i].toInt()
                                sumSquares += s.toDouble() * s.toDouble()
                                byteBuffer[i * 2] = (s and 0xFF).toByte()
                                byteBuffer[i * 2 + 1] = ((s shr 8) and 0xFF).toByte()
                            }
                            fos.write(byteBuffer, 0, read * 2)
                            totalBytesWritten += read * 2

                            val rms = sqrt(sumSquares / read) / 14_000.0
                            val normalized = rms.toFloat().coerceIn(0.06f, 1.0f)
                            levels.add(normalized)
                            if (levels.size > 48) levels.removeAt(0)

                            _state.value = _state.value.copy(
                                elapsedMs = System.currentTimeMillis() - startTime,
                                liveLevels = levels.toList()
                            )
                        }
                    }
                }
                writeWavHeader(outputFile, totalBytesWritten, sampleRate, 1, 16)
                val finalDuration = (totalBytesWritten * 1000L) / (sampleRate * 2L)
                withContext(Dispatchers.Main) {
                    _state.value = RecordingState(
                        isRecording = false,
                        elapsedMs = finalDuration,
                        liveLevels = levels.toList(),
                        lastSavedFile = if (totalBytesWritten > 0) outputFile else null,
                        lastDurationMs = finalDuration
                    )
                }
            } catch (e: Exception) {
                withContext(Dispatchers.Main) {
                    _state.value = RecordingState(
                        isRecording = false,
                        errorMessage = e.message ?: "Recording failed."
                    )
                }
            } finally {
                runCatching {
                    if (recorder.recordingState == AudioRecord.RECORDSTATE_RECORDING) recorder.stop()
                }
                runCatching { recorder.release() }
                audioRecord = null
            }
        }
    }

    fun stopRecording() {
        _state.value = _state.value.copy(isRecording = false)
    }

    fun clearLastRecording() {
        _state.value = RecordingState()
    }

    private fun writeWavHeader(
        file: File,
        totalAudioLen: Long,
        sampleRate: Int,
        channels: Int,
        bitsPerSample: Int
    ) {
        val totalDataLen = totalAudioLen + 36
        val byteRate = sampleRate * channels * bitsPerSample / 8
        val header = ByteArray(44)
        header[0] = 'R'.code.toByte(); header[1] = 'I'.code.toByte()
        header[2] = 'F'.code.toByte(); header[3] = 'F'.code.toByte()
        header[4] = (totalDataLen and 0xff).toByte()
        header[5] = ((totalDataLen shr 8) and 0xff).toByte()
        header[6] = ((totalDataLen shr 16) and 0xff).toByte()
        header[7] = ((totalDataLen shr 24) and 0xff).toByte()
        header[8] = 'W'.code.toByte(); header[9] = 'A'.code.toByte()
        header[10] = 'V'.code.toByte(); header[11] = 'E'.code.toByte()
        header[12] = 'f'.code.toByte(); header[13] = 'm'.code.toByte()
        header[14] = 't'.code.toByte(); header[15] = ' '.code.toByte()
        header[16] = 16; header[17] = 0; header[18] = 0; header[19] = 0
        header[20] = 1; header[21] = 0 // PCM
        header[22] = channels.toByte(); header[23] = 0
        header[24] = (sampleRate and 0xff).toByte()
        header[25] = ((sampleRate shr 8) and 0xff).toByte()
        header[26] = ((sampleRate shr 16) and 0xff).toByte()
        header[27] = ((sampleRate shr 24) and 0xff).toByte()
        header[28] = (byteRate and 0xff).toByte()
        header[29] = ((byteRate shr 8) and 0xff).toByte()
        header[30] = ((byteRate shr 16) and 0xff).toByte()
        header[31] = ((byteRate shr 24) and 0xff).toByte()
        header[32] = (channels * bitsPerSample / 8).toByte(); header[33] = 0
        header[34] = bitsPerSample.toByte(); header[35] = 0
        header[36] = 'd'.code.toByte(); header[37] = 'a'.code.toByte()
        header[38] = 't'.code.toByte(); header[39] = 'a'.code.toByte()
        header[40] = (totalAudioLen and 0xff).toByte()
        header[41] = ((totalAudioLen shr 8) and 0xff).toByte()
        header[42] = ((totalAudioLen shr 16) and 0xff).toByte()
        header[43] = ((totalAudioLen shr 24) and 0xff).toByte()

        RandomAccessFile(file, "rw").use { raf ->
            raf.seek(0)
            raf.write(header)
        }
    }
}
