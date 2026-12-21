package com.example.core.database

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "audio_history")
data class AudioHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val scriptText: String,
    val languageTag: String,
    val languageDisplayName: String,
    val voiceName: String,
    val filePath: String,
    val format: String = "WAV",
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val speechRate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val sourceType: String = SOURCE_TTS,
    val providerId: String = "android_native",
    val createdAtMs: Long = System.currentTimeMillis()
) {
    companion object {
        const val SOURCE_TTS = "TTS"
        const val SOURCE_CLONE_SAMPLE = "CLONE_SAMPLE"
    }
}

@Entity(tableName = "voice_profiles")
data class VoiceProfileEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val languageTag: String,
    val filePath: String,
    val durationMs: Long = 0L,
    val fileSizeBytes: Long = 0L,
    val consentConfirmed: Boolean = true,
    val consentTimestampMs: Long = System.currentTimeMillis(),
    val providerId: String = "local_reference",
    val isSelected: Boolean = false,
    val createdAtMs: Long = System.currentTimeMillis()
)

@Entity(tableName = "user_reports")
data class UserReportEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val summary: String,
    val details: String,
    val deviceInfo: String,
    val createdAtMs: Long = System.currentTimeMillis()
)
