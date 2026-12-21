package com.example.core.audio

import java.io.File

enum class TtsProviderType(
    val id: String,
    val displayName: String,
    val subtitle: String,
    val requiresNetwork: Boolean,
    val requiresApiKey: Boolean
) {
    ANDROID_NATIVE(
        id = "android_native",
        displayName = "Android Native TTS",
        subtitle = "Free, zero-account, works offline with installed voice packs",
        requiresNetwork = false,
        requiresApiKey = false
    ),
    CLOUD_FREE_TIER(
        id = "cloud_free_tier",
        displayName = "Cloud Free-Tier Interface",
        subtitle = "Bring-your-own provider key; disabled until explicitly configured",
        requiresNetwork = true,
        requiresApiKey = true
    ),
    LOCAL_NEURAL(
        id = "local_neural",
        displayName = "On-Device Neural Engine",
        subtitle = "Future optional downloadable neural TTS model runtime",
        requiresNetwork = false,
        requiresApiKey = false
    )
}

data class EngineVoice(
    val id: String,
    val displayName: String,
    val languageTag: String,
    val languageDisplayName: String,
    val quality: Int,
    val isOfflineAvailable: Boolean,
    val genderHint: String,
    val provider: TtsProviderType = TtsProviderType.ANDROID_NATIVE
)

data class LanguageCapability(
    val languageTag: String,
    val displayName: String,
    val nativeName: String,
    val isInstalled: Boolean,
    val isOfflineAvailable: Boolean,
    val voiceCount: Int
)

data class SynthesisRequest(
    val text: String,
    val languageTag: String,
    val voiceId: String?,
    val speechRate: Float,
    val pitch: Float,
    val outputFile: File
)

sealed class SynthesisResult {
    data class Success(
        val file: File,
        val durationMs: Long,
        val fileSizeBytes: Long,
        val voiceUsed: String,
        val languageTag: String
    ) : SynthesisResult()

    data class Failure(val reason: String) : SynthesisResult()
}

data class DeviceCapabilities(
    val totalRamMb: Long,
    val availableRamMb: Long,
    val freeStorageMb: Long,
    val supportsLocalNeuralCloning: Boolean
)

data class CloningEngineStatus(
    val providerName: String,
    val isModelInstalled: Boolean,
    val requiresManualDownload: Boolean,
    val estimatedModelSizeMb: Long,
    val minimumRamMb: Long,
    val statusDetail: String
)

interface VoiceCloningProvider {
    val providerId: String
    val providerName: String
    suspend fun checkAvailability(device: DeviceCapabilities): CloningEngineStatus
}

interface TtsProvider {
    val type: TtsProviderType
    fun isConfigured(): Boolean
    suspend fun synthesize(request: SynthesisRequest): SynthesisResult
}

object ScriptLanguageDetector {
    fun detectLanguageTag(text: String): String {
        if (text.isBlank()) return "en-US"
        for (ch in text) {
            val code = ch.code
            when {
                code in 0x0980..0x09FF -> return "bn-BD" // Bengali / Bangla
                code in 0x0900..0x097F -> return "hi-IN" // Devanagari / Hindi
                code in 0x0600..0x06FF -> return "ar-SA" // Arabic
                code in 0x3040..0x30FF -> return "ja-JP" // Japanese Hiragana/Katakana
                code in 0xAC00..0xD7AF -> return "ko-KR" // Korean Hangul
                code in 0x4E00..0x9FFF -> return "zh-CN" // CJK / Chinese
            }
        }
        return "en-US"
    }

    fun readableLabelForTag(tag: String): String = when {
        tag.startsWith("bn", true) -> "বাংলা (Bangla)"
        tag.startsWith("en", true) -> "English"
        tag.startsWith("hi", true) -> "हिन्दी (Hindi)"
        tag.startsWith("ar", true) -> "العربية (Arabic)"
        tag.startsWith("es", true) -> "Español"
        tag.startsWith("fr", true) -> "Français"
        tag.startsWith("zh", true) -> "中文 (Chinese)"
        tag.startsWith("ja", true) -> "日本語 (Japanese)"
        tag.startsWith("ko", true) -> "한국어 (Korean)"
        tag.startsWith("de", true) -> "Deutsch"
        else -> tag
    }
}
