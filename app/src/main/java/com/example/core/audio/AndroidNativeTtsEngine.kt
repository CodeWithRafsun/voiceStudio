package com.example.core.audio

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.os.Bundle
import android.speech.tts.TextToSpeech
import android.speech.tts.UtteranceProgressListener
import android.speech.tts.Voice
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.withContext
import kotlinx.coroutines.withTimeoutOrNull
import java.io.File
import java.util.Locale
import java.util.UUID

enum class EngineInitState {
    INITIALIZING,
    READY,
    UNAVAILABLE
}

/**
 * Provider 1: Real Android Native TextToSpeech engine.
 * Detects installed languages and voices directly from the device, supports offline packs,
 * live speech preview, and direct local WAV synthesis via synthesizeToFile().
 */
class AndroidNativeTtsEngine(private val context: Context) : TtsProvider {

    override val type: TtsProviderType = TtsProviderType.ANDROID_NATIVE

    private var tts: TextToSpeech? = null

    private val _initState = MutableStateFlow(EngineInitState.INITIALIZING)
    val initState: StateFlow<EngineInitState> = _initState.asStateFlow()

    private val _voices = MutableStateFlow<List<EngineVoice>>(emptyList())
    val voices: StateFlow<List<EngineVoice>> = _voices.asStateFlow()

    private val _languages = MutableStateFlow<List<LanguageCapability>>(emptyList())
    val languages: StateFlow<List<LanguageCapability>> = _languages.asStateFlow()

    private val _enginePackage = MutableStateFlow("Android System TTS")
    val enginePackage: StateFlow<String> = _enginePackage.asStateFlow()

    private val pendingSyntheses = mutableMapOf<String, CompletableDeferred<Result<Unit>>>()

    private val featuredLocales = listOf(
        Triple("en-US", "English", "English"),
        Triple("bn-BD", "Bangla", "বাংলা"),
        Triple("hi-IN", "Hindi", "हिन्दी"),
        Triple("ar-SA", "Arabic", "العربية"),
        Triple("es-ES", "Spanish", "Español"),
        Triple("fr-FR", "French", "Français"),
        Triple("zh-CN", "Chinese", "中文"),
        Triple("ja-JP", "Japanese", "日本語"),
        Triple("ko-KR", "Korean", "한국어"),
        Triple("de-DE", "German", "Deutsch")
    )

    init {
        initialize()
    }

    fun initialize() {
        _initState.value = EngineInitState.INITIALIZING
        runCatching {
            tts?.shutdown()
        }
        tts = TextToSpeech(context.applicationContext) { status ->
            if (status == TextToSpeech.SUCCESS) {
                configureListener()
                _enginePackage.value = tts?.defaultEngine ?: "Android System TTS"
                refreshCapabilities()
                _initState.value = EngineInitState.READY
            } else {
                _initState.value = EngineInitState.UNAVAILABLE
            }
        }
    }

    override fun isConfigured(): Boolean = _initState.value == EngineInitState.READY && tts != null

    private fun configureListener() {
        tts?.setOnUtteranceProgressListener(object : UtteranceProgressListener() {
            override fun onStart(utteranceId: String?) {}

            override fun onDone(utteranceId: String?) {
                utteranceId?.let { id ->
                    pendingSyntheses.remove(id)?.complete(Result.success(Unit))
                }
            }

            @Deprecated("Deprecated in Java")
            override fun onError(utteranceId: String?) {
                utteranceId?.let { id ->
                    pendingSyntheses.remove(id)?.complete(
                        Result.failure(IllegalStateException("TTS synthesis failed"))
                    )
                }
            }

            override fun onError(utteranceId: String?, errorCode: Int) {
                utteranceId?.let { id ->
                    pendingSyntheses.remove(id)?.complete(
                        Result.failure(IllegalStateException("TTS engine error code: $errorCode"))
                    )
                }
            }
        })
    }

    fun refreshCapabilities() {
        val engine = tts ?: return
        val deviceVoices = runCatching { engine.voices ?: emptySet() }.getOrDefault(emptySet())

        val mappedVoices = deviceVoices
            .sortedWith(compareBy<Voice>({ it.locale.displayLanguage }, { !it.isNetworkConnectionRequired.not() }, { it.name }))
            .map { voice ->
                val tag = voice.locale.toLanguageTag()
                EngineVoice(
                    id = voice.name,
                    displayName = buildFriendlyVoiceName(voice),
                    languageTag = tag,
                    languageDisplayName = voice.locale.getDisplayLanguage(Locale.ENGLISH)
                        .ifBlank { ScriptLanguageDetector.readableLabelForTag(tag) },
                    quality = voice.quality,
                    isOfflineAvailable = !voice.isNetworkConnectionRequired,
                    genderHint = inferVoiceStyleLabel(voice),
                    provider = TtsProviderType.ANDROID_NATIVE
                )
            }

        _voices.value = mappedVoices

        // Check featured languages + any other installed languages on the device
        val caps = featuredLocales.map { (tag, enName, nativeName) ->
            val locale = Locale.forLanguageTag(tag)
            val availability = runCatching { engine.isLanguageAvailable(locale) }.getOrDefault(TextToSpeech.LANG_MISSING_DATA)
            val langPrefix = locale.language.lowercase()
            val matchingVoices = mappedVoices.filter {
                Locale.forLanguageTag(it.languageTag).language.lowercase() == langPrefix
            }
            val isInstalled = availability >= TextToSpeech.LANG_AVAILABLE || matchingVoices.isNotEmpty()
            val isOffline = matchingVoices.any { it.isOfflineAvailable } ||
                (availability >= TextToSpeech.LANG_AVAILABLE && matchingVoices.isEmpty())
            LanguageCapability(
                languageTag = tag,
                displayName = enName,
                nativeName = nativeName,
                isInstalled = isInstalled,
                isOfflineAvailable = isOffline,
                voiceCount = matchingVoices.size
            )
        }
        _languages.value = caps
    }

    private fun buildFriendlyVoiceName(voice: Voice): String {
        val lang = voice.locale.getDisplayLanguage(Locale.ENGLISH)
        val region = voice.locale.country
        val suffix = voice.name
            .substringAfterLast("-")
            .substringBefore("_")
            .uppercase(Locale.ENGLISH)
            .take(5)
        val regionPart = if (region.isNotBlank()) " ($region)" else ""
        return "$lang$regionPart · $suffix"
    }

    private fun inferVoiceStyleLabel(voice: Voice): String {
        val n = voice.name.lowercase(Locale.ENGLISH)
        return when {
            n.contains("female") || n.contains("#f") -> "Female"
            n.contains("male") || n.contains("#m") -> "Male"
            voice.quality >= Voice.QUALITY_HIGH -> "Studio"
            else -> "Natural"
        }
    }

    fun previewSpeak(
        text: String,
        languageTag: String,
        voiceId: String?,
        speechRate: Float,
        pitch: Float
    ): Boolean {
        val engine = tts ?: return false
        if (_initState.value != EngineInitState.READY || text.isBlank()) return false

        applyVoiceAndParams(engine, languageTag, voiceId, speechRate, pitch)
        val result = engine.speak(text.trim(), TextToSpeech.QUEUE_FLUSH, null, "preview_${UUID.randomUUID()}")
        return result == TextToSpeech.SUCCESS
    }

    fun stopPreview() {
        runCatching { tts?.stop() }
    }

    override suspend fun synthesize(request: SynthesisRequest): SynthesisResult {
        val engine = tts ?: return SynthesisResult.Failure("TextToSpeech engine is not initialized.")
        if (_initState.value != EngineInitState.READY) {
            return SynthesisResult.Failure("TextToSpeech engine is unavailable on this device.")
        }
        if (request.text.isBlank()) {
            return SynthesisResult.Failure("Input text is empty.")
        }

        val voiceAppliedName = withContext(Dispatchers.Main) {
            applyVoiceAndParams(engine, request.languageTag, request.voiceId, request.speechRate, request.pitch)
        }

        val utteranceId = "cs_${UUID.randomUUID()}"
        val deferred = CompletableDeferred<Result<Unit>>()
        pendingSyntheses[utteranceId] = deferred

        val params = Bundle().apply {
            putString(TextToSpeech.Engine.KEY_PARAM_UTTERANCE_ID, utteranceId)
        }

        val parentDir = request.outputFile.parentFile
        if (parentDir != null && !parentDir.exists()) parentDir.mkdirs()
        if (request.outputFile.exists()) request.outputFile.delete()

        val status = withContext(Dispatchers.Main) {
            engine.synthesizeToFile(request.text.trim(), params, request.outputFile, utteranceId)
        }

        if (status != TextToSpeech.SUCCESS) {
            pendingSyntheses.remove(utteranceId)
            return SynthesisResult.Failure("Engine refused synthesis request (status $status). Try installing the language voice pack.")
        }

        // Timeout scales reasonably with script length (min 15s, max 90s)
        val timeoutMs = (15_000L + request.text.length * 45L).coerceAtMost(90_000L)
        val outcome = withTimeoutOrNull(timeoutMs) { deferred.await() }
        pendingSyntheses.remove(utteranceId)

        if (outcome == null) {
            return SynthesisResult.Failure("Synthesis timed out. Try shorter text or check the selected language pack.")
        }

        return outcome.fold(
            onSuccess = {
                withContext(Dispatchers.IO) {
                    if (!request.outputFile.exists() || request.outputFile.length() == 0L) {
                        SynthesisResult.Failure("Generated audio file was empty. Verify the selected language voice pack is installed.")
                    } else {
                        val durationMs = extractAudioDurationMs(request.outputFile)
                        SynthesisResult.Success(
                            file = request.outputFile,
                            durationMs = durationMs,
                            fileSizeBytes = request.outputFile.length(),
                            voiceUsed = voiceAppliedName,
                            languageTag = request.languageTag
                        )
                    }
                }
            },
            onFailure = { err ->
                SynthesisResult.Failure(err.message ?: "Synthesis failed on Android TTS engine.")
            }
        )
    }

    private fun applyVoiceAndParams(
        engine: TextToSpeech,
        languageTag: String,
        voiceId: String?,
        speechRate: Float,
        pitch: Float
    ): String {
        engine.setSpeechRate(speechRate.coerceIn(0.5f, 2.0f))
        engine.setPitch(pitch.coerceIn(0.5f, 2.0f))

        val availableVoices = runCatching { engine.voices ?: emptySet() }.getOrDefault(emptySet())
        val selectedVoice = if (!voiceId.isNullOrBlank()) {
            availableVoices.firstOrNull { it.name == voiceId }
        } else null

        if (selectedVoice != null) {
            engine.voice = selectedVoice
            return buildFriendlyVoiceName(selectedVoice)
        }

        val locale = Locale.forLanguageTag(languageTag)
        val res = engine.setLanguage(locale)
        if (res == TextToSpeech.LANG_MISSING_DATA || res == TextToSpeech.LANG_NOT_SUPPORTED) {
            engine.setLanguage(Locale.ENGLISH)
        }
        return engine.voice?.let { buildFriendlyVoiceName(it) } ?: "System Default"
    }

    private fun extractAudioDurationMs(file: File): Long {
        val retriever = MediaMetadataRetriever()
        return try {
            retriever.setDataSource(file.absolutePath)
            retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)?.toLongOrNull() ?: 0L
        } catch (_: Exception) {
            0L
        } finally {
            runCatching { retriever.release() }
        }
    }

    fun openInstallVoiceDataIntent() {
        runCatching {
            val intent = Intent(TextToSpeech.Engine.ACTION_INSTALL_TTS_DATA).apply {
                addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
            }
            context.startActivity(intent)
        }
    }

    fun shutdown() {
        pendingSyntheses.values.forEach { it.cancel() }
        pendingSyntheses.clear()
        runCatching { tts?.stop() }
        runCatching { tts?.shutdown() }
        tts = null
    }
}
