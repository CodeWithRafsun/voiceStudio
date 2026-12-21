package com.example.core.audio

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import androidx.core.content.FileProvider
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

class AudioFileManager(private val context: Context) {

    val generatedDir: File
        get() = File(context.filesDir, "audio_generated").apply { mkdirs() }

    val profilesDir: File
        get() = File(context.filesDir, "voice_profiles").apply { mkdirs() }

    fun createGeneratedWavFile(prefix: String = "codesun_tts"): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(generatedDir, "${prefix}_${stamp}_${System.currentTimeMillis() % 1000}.wav")
    }

    fun createProfileWavFile(): File {
        val stamp = SimpleDateFormat("yyyyMMdd_HHmmss", Locale.US).format(Date())
        return File(profilesDir, "voice_profile_${stamp}_${System.currentTimeMillis() % 1000}.wav")
    }

    suspend fun copyImportedAudio(uri: Uri): Result<Pair<File, Long>> = withContext(Dispatchers.IO) {
        runCatching {
            val dest = File(profilesDir, "imported_${System.currentTimeMillis()}.audio")
            context.contentResolver.openInputStream(uri)?.use { input ->
                FileOutputStream(dest).use { output ->
                    input.copyTo(output)
                }
            } ?: throw IllegalStateException("Cannot read selected audio file.")

            if (!dest.exists() || dest.length() == 0L) {
                throw IllegalStateException("Imported file is empty.")
            }

            val retriever = MediaMetadataRetriever()
            val durationMs = try {
                retriever.setDataSource(dest.absolutePath)
                retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
            } catch (_: Exception) {
                0L
            } finally {
                runCatching { retriever.release() }
            }
            dest to durationMs
        }
    }

    suspend fun exportToUri(sourceFilePath: String, destinationUri: Uri): Result<Unit> =
        withContext(Dispatchers.IO) {
            runCatching {
                val src = File(sourceFilePath)
                if (!src.exists()) throw IllegalStateException("Source audio file is missing.")
                context.contentResolver.openOutputStream(destinationUri)?.use { out ->
                    src.inputStream().use { input -> input.copyTo(out) }
                } ?: throw IllegalStateException("Could not open export destination.")
                Unit
            }
        }

    fun shareAudioFile(filePath: String, title: String) {
        val file = File(filePath)
        if (!file.exists()) return
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
        val mime = when {
            file.name.endsWith(".wav", true) -> "audio/wav"
            file.name.endsWith(".mp3", true) -> "audio/mpeg"
            else -> "audio/*"
        }
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mime
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, title).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    fun calculateAppAudioStorageBytes(): Long {
        fun dirSize(dir: File): Long =
            dir.listFiles()?.sumOf { if (it.isDirectory) dirSize(it) else it.length() } ?: 0L
        return dirSize(generatedDir) + dirSize(profilesDir)
    }

    companion object {
        fun formatDuration(ms: Long): String {
            val totalSeconds = (ms / 1000L).coerceAtLeast(0L)
            val mins = totalSeconds / 60L
            val secs = totalSeconds % 60L
            return String.format(Locale.US, "%d:%02d", mins, secs)
        }

        fun formatBytes(bytes: Long): String {
            return when {
                bytes < 1024L -> "$bytes B"
                bytes < 1024L * 1024L -> String.format(Locale.US, "%.1f KB", bytes / 1024f)
                else -> String.format(Locale.US, "%.2f MB", bytes / (1024f * 1024f))
            }
        }

        fun formatDate(timestampMs: Long): String {
            return SimpleDateFormat("MMM d, HH:mm", Locale.getDefault()).format(Date(timestampMs))
        }
    }
}
