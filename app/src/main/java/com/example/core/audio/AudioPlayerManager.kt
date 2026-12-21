package com.example.core.audio

import android.media.MediaPlayer
import android.media.PlaybackParams
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File
import java.io.RandomAccessFile
import kotlin.math.abs

data class PlaybackUiState(
    val activeTrackId: String? = null,
    val title: String = "",
    val subtitle: String = "",
    val filePath: String = "",
    val isPlaying: Boolean = false,
    val currentPositionMs: Long = 0L,
    val durationMs: Long = 0L,
    val playbackSpeed: Float = 1.0f,
    val waveformPeaks: List<Float> = emptyList(),
    val error: String? = null
) {
    val progress: Float
        get() = if (durationMs > 0L) (currentPositionMs.toFloat() / durationMs).coerceIn(0f, 1f) else 0f
}

/**
 * Lifecycle-safe MediaPlayer controller shared across all screens so audio playback
 * continues uninterrupted when navigating between tabs.
 */
class AudioPlayerManager(private val scope: CoroutineScope) {

    private var mediaPlayer: MediaPlayer? = null
    private var tickerJob: Job? = null

    private val _state = MutableStateFlow(PlaybackUiState())
    val state: StateFlow<PlaybackUiState> = _state.asStateFlow()

    fun togglePlayTrack(trackId: String, title: String, subtitle: String, filePath: String) {
        val current = _state.value
        if (current.activeTrackId == trackId && mediaPlayer != null) {
            if (current.isPlaying) pause() else resume()
            return
        }

        val file = File(filePath)
        if (!file.exists() || file.length() == 0L) {
            _state.value = PlaybackUiState(
                activeTrackId = trackId,
                title = title,
                subtitle = subtitle,
                filePath = filePath,
                error = "Audio file not found on device."
            )
            return
        }

        stop()

        try {
            val mp = MediaPlayer().apply {
                setDataSource(file.absolutePath)
                prepare()
                playbackParams = PlaybackParams().setSpeed(_state.value.playbackSpeed.coerceIn(0.5f, 2.0f))
                setOnCompletionListener {
                    stopTicker()
                    _state.value = _state.value.copy(
                        isPlaying = false,
                        currentPositionMs = _state.value.durationMs
                    )
                }
                start()
            }
            mediaPlayer = mp
            _state.value = PlaybackUiState(
                activeTrackId = trackId,
                title = title,
                subtitle = subtitle,
                filePath = filePath,
                isPlaying = true,
                currentPositionMs = 0L,
                durationMs = mp.duration.toLong().coerceAtLeast(1L),
                playbackSpeed = _state.value.playbackSpeed,
                waveformPeaks = emptyList(),
                error = null
            )
            startTicker()

            scope.launch(Dispatchers.IO) {
                val peaks = extractWavPeaks(file, 40)
                withContext(Dispatchers.Main) {
                    if (_state.value.activeTrackId == trackId) {
                        _state.value = _state.value.copy(waveformPeaks = peaks)
                    }
                }
            }
        } catch (e: Exception) {
            _state.value = PlaybackUiState(
                activeTrackId = trackId,
                title = title,
                subtitle = subtitle,
                filePath = filePath,
                error = e.message ?: "Unable to play this audio file."
            )
        }
    }

    fun pause() {
        runCatching { mediaPlayer?.pause() }
        stopTicker()
        _state.value = _state.value.copy(isPlaying = false)
    }

    fun resume() {
        val mp = mediaPlayer ?: return
        runCatching {
            if (mp.currentPosition >= mp.duration - 100) mp.seekTo(0)
            mp.start()
            _state.value = _state.value.copy(isPlaying = true)
            startTicker()
        }
    }

    fun seekToFraction(fraction: Float) {
        val mp = mediaPlayer ?: return
        val target = (_state.value.durationMs * fraction.coerceIn(0f, 1f)).toInt()
        runCatching {
            mp.seekTo(target)
            _state.value = _state.value.copy(currentPositionMs = target.toLong())
        }
    }

    fun cycleSpeed(): Float {
        val speeds = listOf(0.75f, 1.0f, 1.25f, 1.5f, 2.0f)
        val currentIdx = speeds.indexOfFirst { abs(it - _state.value.playbackSpeed) < 0.05f }
        val nextSpeed = speeds[(currentIdx + 1) % speeds.size]
        setSpeed(nextSpeed)
        return nextSpeed
    }

    fun setSpeed(speed: Float) {
        val clamped = speed.coerceIn(0.5f, 2.0f)
        _state.value = _state.value.copy(playbackSpeed = clamped)
        runCatching {
            mediaPlayer?.let { mp ->
                val wasPlaying = mp.isPlaying
                mp.playbackParams = PlaybackParams().setSpeed(clamped)
                if (!wasPlaying) mp.pause()
            }
        }
    }

    fun stop() {
        stopTicker()
        runCatching { mediaPlayer?.stop() }
        runCatching { mediaPlayer?.release() }
        mediaPlayer = null
        _state.value = PlaybackUiState(playbackSpeed = _state.value.playbackSpeed)
    }

    private fun startTicker() {
        stopTicker()
        tickerJob = scope.launch {
            while (isActive) {
                val mp = mediaPlayer
                if (mp != null && runCatching { mp.isPlaying }.getOrDefault(false)) {
                    _state.value = _state.value.copy(
                        currentPositionMs = runCatching { mp.currentPosition.toLong() }.getOrDefault(0L)
                    )
                }
                delay(65L)
            }
        }
    }

    private fun stopTicker() {
        tickerJob?.cancel()
        tickerJob = null
    }

    private fun extractWavPeaks(file: File, barCount: Int): List<Float> {
        return try {
            if (!file.name.endsWith(".wav", true) || file.length() <= 44L) return emptyList()
            val dataLen = file.length() - 44L
            val totalSamples = dataLen / 2L
            if (totalSamples < barCount) return emptyList()

            val step = (totalSamples / barCount).coerceAtLeast(1L)
            val peaks = MutableList(barCount) { 0f }
            val chunk = ByteArray(1024)

            RandomAccessFile(file, "r").use { raf ->
                for (i in 0 until barCount) {
                    val sampleOffset = i * step
                    raf.seek(44L + sampleOffset * 2L)
                    val read = raf.read(chunk)
                    var maxAmp = 0
                    var p = 0
                    while (p + 1 < read) {
                        val low = chunk[p].toInt() and 0xFF
                        val high = chunk[p + 1].toInt()
                        val sample = (high shl 8) or low
                        val a = abs(sample)
                        if (a > maxAmp) maxAmp = a
                        p += 2
                    }
                    peaks[i] = maxAmp / 32768f
                }
            }
            val peakMax = peaks.maxOrNull()?.coerceAtLeast(0.05f) ?: 1f
            peaks.map { (it / peakMax).coerceIn(0.14f, 0.98f) }
        } catch (_: Exception) {
            emptyList()
        }
    }
}
