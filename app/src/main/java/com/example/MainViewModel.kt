package com.example

import android.app.Application
import android.net.Uri
import android.os.Build
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audio.AndroidNativeTtsEngine
import com.example.core.audio.AudioFileManager
import com.example.core.audio.AudioPlayerManager
import com.example.core.audio.AudioWavRecorder
import com.example.core.audio.CloningEngineStatus
import com.example.core.audio.DeviceCapabilities
import com.example.core.audio.EngineInitState
import com.example.core.audio.EngineVoice
import com.example.core.audio.LanguageCapability
import com.example.core.audio.LocalNeuralVoiceCloningProvider
import com.example.core.audio.PlaybackUiState
import com.example.core.audio.RecordingState
import com.example.core.audio.ScriptLanguageDetector
import com.example.core.audio.SynthesisRequest
import com.example.core.audio.SynthesisResult
import com.example.core.database.AudioHistoryEntity
import com.example.core.database.StudioRepository
import com.example.core.database.UserReportEntity
import com.example.core.database.VoiceProfileEntity
import com.example.core.design.RobotMood
import com.example.core.i18n.AppLanguage
import com.example.core.preferences.StudioPreferences
import com.example.core.preferences.StudioPreferencesState
import com.example.ui.theme.AppFontScale
import com.example.ui.theme.AppThemeMode
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext
import java.io.File

data class StudioUiState(
    val scriptText: String = "",
    val projectTitle: String = "",
    val selectedLanguageTag: String = "en-US",
    val detectedLanguageTag: String = "en-US",
    val selectedVoiceId: String? = null,
    val speechRate: Float = 1.0f,
    val pitch: Float = 1.0f,
    val isGenerating: Boolean = false,
    val isPreviewing: Boolean = false,
    val robotMood: RobotMood = RobotMood.IDLE,
    val statusMessage: String? = null,
    val storageUsedBytes: Long = 0L,
    val deviceCapabilities: DeviceCapabilities? = null,
    val cloningEngineStatus: CloningEngineStatus? = null,
    val consentChecked: Boolean = false
)

class MainViewModel(application: Application) : AndroidViewModel(application) {

    private val app = application as CodeSunVoiceApp
    private val repository: StudioRepository = app.repository
    private val preferences: StudioPreferences = app.preferences

    val ttsEngine = AndroidNativeTtsEngine(application)
    val fileManager = AudioFileManager(application)
    val recorder = AudioWavRecorder(viewModelScope)
    val playerManager = AudioPlayerManager(viewModelScope)
    private val cloningProvider = LocalNeuralVoiceCloningProvider(application)

    val prefsState: StateFlow<StudioPreferencesState> = preferences.preferencesFlow
        .stateIn(viewModelScope, SharingStarted.Eagerly, StudioPreferencesState())

    val audioHistory: StateFlow<List<AudioHistoryEntity>> = repository.audioHistory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val voiceProfiles: StateFlow<List<VoiceProfileEntity>> = repository.voiceProfiles
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val reports: StateFlow<List<UserReportEntity>> = repository.reports
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val ttsInitState: StateFlow<EngineInitState> = ttsEngine.initState
    val installedVoices: StateFlow<List<EngineVoice>> = ttsEngine.voices
    val languageCapabilities: StateFlow<List<LanguageCapability>> = ttsEngine.languages
    val playbackState: StateFlow<PlaybackUiState> = playerManager.state
    val recordingState: StateFlow<RecordingState> = recorder.state

    private val _uiState = MutableStateFlow(StudioUiState())
    val uiState: StateFlow<StudioUiState> = _uiState.asStateFlow()

    private val _toastEvent = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastEvent: SharedFlow<String> = _toastEvent.asSharedFlow()

    private var defaultsLoaded = false

    init {
        refreshStorageAndDevice()
        viewModelScope.launch {
            preferences.preferencesFlow.collect { prefs ->
                if (!defaultsLoaded) {
                    defaultsLoaded = true
                    _uiState.value = _uiState.value.copy(
                        speechRate = prefs.defaultSpeechRate,
                        pitch = prefs.defaultPitch,
                        selectedVoiceId = prefs.defaultVoiceId.ifBlank { null }
                    )
                }
            }
        }
    }

    fun refreshStorageAndDevice() {
        viewModelScope.launch(Dispatchers.IO) {
            val used = fileManager.calculateAppAudioStorageBytes()
            val caps = cloningProvider.inspectDeviceCapabilities()
            val status = cloningProvider.checkAvailability(caps)
            withContext(Dispatchers.Main) {
                _uiState.value = _uiState.value.copy(
                    storageUsedBytes = used,
                    deviceCapabilities = caps,
                    cloningEngineStatus = status
                )
            }
        }
    }

    // --- Onboarding ---
    fun completeOnboarding(
        primaryUse: String,
        preferredLanguage: String,
        preferredVoiceType: String,
        interestedFeatures: String,
        experienceLevel: String
    ) {
        viewModelScope.launch {
            preferences.saveOnboarding(
                primaryUse = primaryUse,
                preferredLanguage = preferredLanguage,
                preferredVoiceType = preferredVoiceType,
                interestedFeatures = interestedFeatures,
                experienceLevel = experienceLevel
            )
            if (preferredLanguage.contains("Bangla", true) || preferredLanguage.contains("বাংলা")) {
                if (!preferredLanguage.contains("English", true)) {
                    _uiState.value = _uiState.value.copy(selectedLanguageTag = "bn-BD")
                }
            }
        }
    }

    // --- Home Studio Actions ---
    fun updateScriptText(newText: String) {
        val detected = ScriptLanguageDetector.detectLanguageTag(newText)
        _uiState.value = _uiState.value.copy(
            scriptText = newText,
            detectedLanguageTag = detected
        )
    }

    fun updateProjectTitle(title: String) {
        _uiState.value = _uiState.value.copy(projectTitle = title)
    }

    fun selectLanguage(languageTag: String) {
        // Clear voice if it belongs to a different language
        val currentVoice = installedVoices.value.firstOrNull { it.id == _uiState.value.selectedVoiceId }
        val voicePrefix = currentVoice?.languageTag?.substringBefore("-")?.lowercase()
        val newPrefix = languageTag.substringBefore("-").lowercase()
        val nextVoiceId = if (voicePrefix == newPrefix) _uiState.value.selectedVoiceId else {
            installedVoices.value.firstOrNull {
                it.languageTag.substringBefore("-").equals(newPrefix, ignoreCase = true)
            }?.id
        }
        _uiState.value = _uiState.value.copy(
            selectedLanguageTag = languageTag,
            selectedVoiceId = nextVoiceId
        )
    }

    fun selectVoice(voice: EngineVoice) {
        _uiState.value = _uiState.value.copy(
            selectedVoiceId = voice.id,
            selectedLanguageTag = voice.languageTag
        )
    }

    fun updateSpeechRate(rate: Float) {
        _uiState.value = _uiState.value.copy(speechRate = rate.coerceIn(0.5f, 2.0f))
    }

    fun updatePitch(pitch: Float) {
        _uiState.value = _uiState.value.copy(pitch = pitch.coerceIn(0.5f, 2.0f))
    }

    fun nudgeRobot() {
        viewModelScope.launch {
            if (_uiState.value.isGenerating) return@launch
            _uiState.value = _uiState.value.copy(robotMood = RobotMood.HAPPY)
            delay(1400)
            if (!_uiState.value.isGenerating) {
                _uiState.value = _uiState.value.copy(robotMood = RobotMood.IDLE)
            }
        }
    }

    fun previewCurrentScript() {
        val state = _uiState.value
        if (state.scriptText.isBlank()) {
            emitToast("Enter text first to preview.")
            return
        }
        if (state.isPreviewing) {
            ttsEngine.stopPreview()
            _uiState.value = state.copy(isPreviewing = false, robotMood = RobotMood.IDLE)
            return
        }
        playerManager.pause()
        val langTag = if (state.detectedLanguageTag != "en-US" && state.selectedLanguageTag == "en-US") {
            state.detectedLanguageTag
        } else state.selectedLanguageTag

        val ok = ttsEngine.previewSpeak(
            text = state.scriptText,
            languageTag = langTag,
            voiceId = state.selectedVoiceId,
            speechRate = state.speechRate,
            pitch = state.pitch
        )
        if (ok) {
            _uiState.value = state.copy(isPreviewing = true, robotMood = RobotMood.SPEAKING)
            viewModelScope.launch {
                val estMs = (state.scriptText.length * 70L).coerceIn(1800L, 12000L)
                delay(estMs)
                if (_uiState.value.isPreviewing) {
                    _uiState.value = _uiState.value.copy(isPreviewing = false, robotMood = RobotMood.IDLE)
                }
            }
        } else {
            _uiState.value = state.copy(robotMood = RobotMood.ERROR)
            emitToast("Preview unavailable. Check installed TTS voice packs.")
            viewModelScope.launch {
                delay(2000)
                if (!_uiState.value.isGenerating) _uiState.value = _uiState.value.copy(robotMood = RobotMood.IDLE)
            }
        }
    }

    fun generateVoice() {
        val state = _uiState.value
        val text = state.scriptText.trim()
        if (text.isEmpty()) {
            emitToast("Please enter text before generating.")
            _uiState.value = state.copy(robotMood = RobotMood.ERROR)
            viewModelScope.launch {
                delay(1600)
                if (!_uiState.value.isGenerating) _uiState.value = _uiState.value.copy(robotMood = RobotMood.IDLE)
            }
            return
        }

        if (state.isGenerating) return
        ttsEngine.stopPreview()
        playerManager.pause()

        val effectiveLangTag = state.selectedLanguageTag
        val outFile = fileManager.createGeneratedWavFile("codesun_voice")

        _uiState.value = state.copy(
            isGenerating = true,
            isPreviewing = false,
            robotMood = RobotMood.THINKING,
            statusMessage = null
        )

        viewModelScope.launch {
            val result = ttsEngine.synthesize(
                SynthesisRequest(
                    text = text,
                    languageTag = effectiveLangTag,
                    voiceId = state.selectedVoiceId,
                    speechRate = state.speechRate,
                    pitch = state.pitch,
                    outputFile = outFile
                )
            )
            when (result) {
                is SynthesisResult.Success -> {
                    val autoTitle = state.projectTitle.trim().ifBlank {
                        text.take(32).replace("\n", " ") + if (text.length > 32) "…" else ""
                    }
                    val langDisplay = ScriptLanguageDetector.readableLabelForTag(result.languageTag)
                    val entry = AudioHistoryEntity(
                        title = autoTitle,
                        scriptText = text,
                        languageTag = result.languageTag,
                        languageDisplayName = langDisplay,
                        voiceName = result.voiceUsed,
                        filePath = result.file.absolutePath,
                        format = "WAV",
                        durationMs = result.durationMs,
                        fileSizeBytes = result.fileSizeBytes,
                        speechRate = state.speechRate,
                        pitch = state.pitch,
                        sourceType = AudioHistoryEntity.SOURCE_TTS
                    )
                    val id = repository.addHistory(entry)
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        robotMood = RobotMood.HAPPY,
                        projectTitle = "",
                        statusMessage = "Saved: $autoTitle"
                    )
                    refreshStorageAndDevice()
                    // Automatically load & play generated track in mini player
                    playerManager.togglePlayTrack(
                        trackId = "history_$id",
                        title = autoTitle,
                        subtitle = "$langDisplay · ${result.voiceUsed}",
                        filePath = result.file.absolutePath
                    )
                    delay(2400)
                    if (!_uiState.value.isGenerating) {
                        _uiState.value = _uiState.value.copy(robotMood = RobotMood.IDLE)
                    }
                }
                is SynthesisResult.Failure -> {
                    _uiState.value = _uiState.value.copy(
                        isGenerating = false,
                        robotMood = RobotMood.ERROR,
                        statusMessage = result.reason
                    )
                    emitToast(result.reason)
                    delay(2800)
                    if (!_uiState.value.isGenerating) {
                        _uiState.value = _uiState.value.copy(robotMood = RobotMood.IDLE)
                    }
                }
            }
        }
    }

    // --- Voice Clone Lab ---
    fun setConsentChecked(checked: Boolean) {
        _uiState.value = _uiState.value.copy(consentChecked = checked)
    }

    fun startVoiceRecording() {
        if (!_uiState.value.consentChecked) {
            emitToast("Please confirm voice ownership consent first.")
            return
        }
        playerManager.pause()
        val file = fileManager.createProfileWavFile()
        recorder.startRecording(file)
    }

    fun stopVoiceRecording() {
        recorder.stopRecording()
    }

    fun saveRecordedVoiceProfile(name: String, languageTag: String) {
        val rec = recorder.state.value
        val file = rec.lastSavedFile ?: return
        if (!_uiState.value.consentChecked) {
            emitToast("Consent confirmation is required.")
            return
        }
        viewModelScope.launch {
            val cleanName = name.trim().ifBlank { "Voice Profile ${voiceProfiles.value.size + 1}" }
            val profile = VoiceProfileEntity(
                name = cleanName,
                languageTag = languageTag,
                filePath = file.absolutePath,
                durationMs = rec.lastDurationMs,
                fileSizeBytes = file.length(),
                consentConfirmed = true,
                isSelected = voiceProfiles.value.isEmpty()
            )
            repository.addVoiceProfile(profile)
            // Also register in audio history as a sample
            repository.addHistory(
                AudioHistoryEntity(
                    title = cleanName,
                    scriptText = "Recorded local voice reference sample",
                    languageTag = languageTag,
                    languageDisplayName = ScriptLanguageDetector.readableLabelForTag(languageTag),
                    voiceName = "Microphone PCM",
                    filePath = file.absolutePath,
                    format = "WAV",
                    durationMs = rec.lastDurationMs,
                    fileSizeBytes = file.length(),
                    sourceType = AudioHistoryEntity.SOURCE_CLONE_SAMPLE,
                    providerId = "local_reference"
                )
            )
            recorder.clearLastRecording()
            refreshStorageAndDevice()
            emitToast("Saved voice profile: $cleanName")
        }
    }

    fun importVoiceSample(uri: Uri) {
        if (!_uiState.value.consentChecked) {
            emitToast("Please confirm voice ownership consent first.")
            return
        }
        viewModelScope.launch {
            val res = fileManager.copyImportedAudio(uri)
            res.fold(
                onSuccess = { (file, durationMs) ->
                    val name = "Imported Voice ${voiceProfiles.value.size + 1}"
                    val profile = VoiceProfileEntity(
                        name = name,
                        languageTag = _uiState.value.selectedLanguageTag,
                        filePath = file.absolutePath,
                        durationMs = durationMs,
                        fileSizeBytes = file.length(),
                        consentConfirmed = true,
                        isSelected = voiceProfiles.value.isEmpty()
                    )
                    repository.addVoiceProfile(profile)
                    refreshStorageAndDevice()
                    emitToast("Imported locally as $name")
                },
                onFailure = { err ->
                    emitToast(err.message ?: "Failed to import audio.")
                }
            )
        }
    }

    fun renameVoiceProfile(profile: VoiceProfileEntity, newName: String) {
        if (newName.isBlank()) return
        viewModelScope.launch { repository.renameVoiceProfile(profile.id, newName) }
    }

    fun selectVoiceProfile(profile: VoiceProfileEntity) {
        viewModelScope.launch { repository.selectVoiceProfile(profile.id) }
    }

    fun deleteVoiceProfile(profile: VoiceProfileEntity) {
        viewModelScope.launch {
            if (playbackState.value.activeTrackId == "profile_${profile.id}") playerManager.stop()
            repository.deleteVoiceProfile(profile)
            refreshStorageAndDevice()
        }
    }

    // --- History Actions ---
    fun togglePlayHistory(item: AudioHistoryEntity) {
        if (!File(item.filePath).exists()) {
            emitToast("Audio file is missing on disk.")
            return
        }
        playerManager.togglePlayTrack(
            trackId = "history_${item.id}",
            title = item.title,
            subtitle = "${item.languageDisplayName} · ${item.voiceName}",
            filePath = item.filePath
        )
    }

    fun togglePlayProfile(profile: VoiceProfileEntity) {
        if (!File(profile.filePath).exists()) {
            emitToast("Voice profile file is missing.")
            return
        }
        playerManager.togglePlayTrack(
            trackId = "profile_${profile.id}",
            title = profile.name,
            subtitle = "Voice Reference · ${AudioFileManager.formatDuration(profile.durationMs)}",
            filePath = profile.filePath
        )
    }

    fun renameHistory(item: AudioHistoryEntity, newTitle: String) {
        if (newTitle.isBlank()) return
        viewModelScope.launch { repository.renameHistory(item.id, newTitle) }
    }

    fun deleteHistory(item: AudioHistoryEntity) {
        viewModelScope.launch {
            if (playbackState.value.activeTrackId == "history_${item.id}") playerManager.stop()
            repository.deleteHistoryItem(item)
            refreshStorageAndDevice()
        }
    }

    fun exportAudio(filePath: String, destinationUri: Uri) {
        viewModelScope.launch {
            val res = fileManager.exportToUri(filePath, destinationUri)
            emitToast(if (res.isSuccess) "Audio exported successfully." else "Could not export audio.")
        }
    }

    fun shareAudio(filePath: String, title: String) {
        runCatching { fileManager.shareAudioFile(filePath, title) }
            .onFailure { emitToast("Unable to share this audio file.") }
    }

    // --- Settings Actions ---
    fun setThemeMode(mode: AppThemeMode) {
        viewModelScope.launch { preferences.setThemeMode(mode) }
    }

    fun setAppLanguage(language: AppLanguage) {
        viewModelScope.launch { preferences.setAppLanguage(language) }
    }

    fun setFontScale(scale: AppFontScale) {
        viewModelScope.launch { preferences.setFontScale(scale) }
    }

    fun setDefaultAudioFormat(format: String) {
        viewModelScope.launch { preferences.setDefaultAudioFormat(format) }
    }

    fun setDefaultAudioQuality(quality: String) {
        viewModelScope.launch { preferences.setDefaultAudioQuality(quality) }
    }

    fun setDefaultSpeechRate(rate: Float) {
        _uiState.value = _uiState.value.copy(speechRate = rate)
        viewModelScope.launch { preferences.setDefaultSpeechRate(rate) }
    }

    fun setDefaultPitch(pitch: Float) {
        _uiState.value = _uiState.value.copy(pitch = pitch)
        viewModelScope.launch { preferences.setDefaultPitch(pitch) }
    }

    fun clearAllHistory() {
        viewModelScope.launch {
            playerManager.stop()
            repository.clearAllHistory(audioHistory.value)
            refreshStorageAndDevice()
            emitToast("Audio history cleared.")
        }
    }

    fun deleteAllVoiceProfiles() {
        viewModelScope.launch {
            playerManager.stop()
            repository.clearAllVoiceProfiles(voiceProfiles.value)
            refreshStorageAndDevice()
            emitToast("All local voice profiles removed.")
        }
    }

    fun resetAllApplicationData() {
        viewModelScope.launch {
            playerManager.stop()
            repository.clearAllHistory(audioHistory.value)
            repository.clearAllVoiceProfiles(voiceProfiles.value)
            repository.clearAllReports()
            preferences.resetAll()
            _uiState.value = StudioUiState()
            refreshStorageAndDevice()
        }
    }

    // --- Reports ---
    fun saveReport(category: String, summary: String, details: String) {
        if (summary.isBlank() && details.isBlank()) {
            emitToast("Please write a short summary or details.")
            return
        }
        viewModelScope.launch {
            val device = "${Build.MANUFACTURER} ${Build.MODEL} · Android ${Build.VERSION.RELEASE} (API ${Build.VERSION.SDK_INT})"
            repository.addReport(
                UserReportEntity(
                    category = category,
                    summary = summary.trim().ifBlank { category },
                    details = details.trim(),
                    deviceInfo = device
                )
            )
            emitToast("Report saved privately on this device.")
        }
    }

    fun deleteReport(id: Long) {
        viewModelScope.launch { repository.deleteReport(id) }
    }

    fun openInstallVoicePacks() {
        ttsEngine.openInstallVoiceDataIntent()
    }

    private fun emitToast(msg: String) {
        _toastEvent.tryEmit(msg)
    }

    override fun onCleared() {
        super.onCleared()
        recorder.stopRecording()
        playerManager.stop()
        ttsEngine.shutdown()
    }
}
