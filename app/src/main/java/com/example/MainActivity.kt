package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.core.design.LiquidGlassBottomBar
import com.example.core.design.StudioBackdrop
import com.example.core.design.StudioDestination
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BanglaStrings
import com.example.core.i18n.EnglishStrings
import com.example.core.i18n.LocalStrings
import com.example.feature.help.HelpReportScreen
import com.example.feature.history.HistoryScreen
import com.example.feature.home.HomeScreen
import com.example.feature.onboarding.OnboardingScreen
import com.example.feature.settings.SettingsScreen
import com.example.feature.voiceclone.VoiceCloneScreen
import com.example.ui.player.MiniAudioPlayer
import com.example.ui.theme.CodeSunVoiceStudioTheme

class MainActivity : ComponentActivity() {

    private val viewModel: MainViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
            val isBangla = prefs.appLanguage == AppLanguage.BANGLA
            val activeStrings = if (isBangla) BanglaStrings else EnglishStrings

            CompositionLocalProvider(LocalStrings provides activeStrings) {
                CodeSunVoiceStudioTheme(
                    themeMode = prefs.themeMode,
                    isBangla = isBangla,
                    fontScale = prefs.fontScale
                ) {
                    if (!prefs.onboardingCompleted) {
                        OnboardingScreen(
                            onComplete = { use, lang, voiceType, features, exp ->
                                viewModel.completeOnboarding(use, lang, voiceType, features, exp)
                            }
                        )
                    } else {
                        CodeSunStudioMainShell(viewModel = viewModel)
                    }
                }
            }
        }
    }
}

@Composable
private fun CodeSunStudioMainShell(viewModel: MainViewModel) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val prefs by viewModel.prefsState.collectAsStateWithLifecycle()
    val ttsInitState by viewModel.ttsInitState.collectAsStateWithLifecycle()
    val voices by viewModel.installedVoices.collectAsStateWithLifecycle()
    val languages by viewModel.languageCapabilities.collectAsStateWithLifecycle()
    val history by viewModel.audioHistory.collectAsStateWithLifecycle()
    val profiles by viewModel.voiceProfiles.collectAsStateWithLifecycle()
    val reports by viewModel.reports.collectAsStateWithLifecycle()
    val playbackState by viewModel.playbackState.collectAsStateWithLifecycle()
    val recordingState by viewModel.recordingState.collectAsStateWithLifecycle()

    var currentDestination by remember { mutableStateOf(StudioDestination.HOME) }
    val snackbarHostState = remember { SnackbarHostState() }

    BackHandler(enabled = currentDestination != StudioDestination.HOME) {
        currentDestination = StudioDestination.HOME
    }

    LaunchedEffect(Unit) {
        viewModel.toastEvent.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    // Reserve extra bottom scroll space whenever mini player is visible so content is never occluded
    val bottomPadding = if (playbackState.activeTrackId != null) 216.dp else 118.dp

    StudioBackdrop {
        Scaffold(
            containerColor = Color.Transparent,
            snackbarHost = {
                SnackbarHost(
                    hostState = snackbarHostState,
                    modifier = Modifier.padding(bottom = if (playbackState.activeTrackId != null) 180.dp else 88.dp)
                )
            }
        ) { _ ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .windowInsetsPadding(WindowInsets.statusBars)
                    .imePadding()
            ) {
                // Primary 5-Screen Switcher with smooth editorial crossfade
                AnimatedContent(
                    targetState = currentDestination,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    label = "studio_tab",
                    modifier = Modifier.fillMaxSize()
                ) { destination ->
                    when (destination) {
                        StudioDestination.HOME -> HomeScreen(
                            uiState = uiState,
                            ttsInitState = ttsInitState,
                            voices = voices,
                            languages = languages,
                            recentHistory = history,
                            playbackState = playbackState,
                            bottomContentPadding = bottomPadding,
                            onScriptChange = viewModel::updateScriptText,
                            onTitleChange = viewModel::updateProjectTitle,
                            onSelectLanguage = viewModel::selectLanguage,
                            onSelectVoice = viewModel::selectVoice,
                            onSpeedChange = viewModel::updateSpeechRate,
                            onPitchChange = viewModel::updatePitch,
                            onPreview = viewModel::previewCurrentScript,
                            onGenerate = viewModel::generateVoice,
                            onNudgeRobot = viewModel::nudgeRobot,
                            onPlayHistoryItem = viewModel::togglePlayHistory,
                            onNavigate = { currentDestination = it },
                            onOpenInstallVoicePacks = viewModel::openInstallVoicePacks
                        )

                        StudioDestination.VOICE_CLONE -> VoiceCloneScreen(
                            uiState = uiState,
                            recordingState = recordingState,
                            profiles = profiles,
                            playbackState = playbackState,
                            bottomContentPadding = bottomPadding,
                            onConsentChange = viewModel::setConsentChecked,
                            onStartRecording = viewModel::startVoiceRecording,
                            onStopRecording = viewModel::stopVoiceRecording,
                            onSaveProfile = viewModel::saveRecordedVoiceProfile,
                            onImportAudioUri = viewModel::importVoiceSample,
                            onPlayProfile = viewModel::togglePlayProfile,
                            onSelectProfile = viewModel::selectVoiceProfile,
                            onRenameProfile = viewModel::renameVoiceProfile,
                            onDeleteProfile = viewModel::deleteVoiceProfile
                        )

                        StudioDestination.HISTORY -> HistoryScreen(
                            items = history,
                            playbackState = playbackState,
                            bottomContentPadding = bottomPadding,
                            onPlayItem = viewModel::togglePlayHistory,
                            onRenameItem = viewModel::renameHistory,
                            onDeleteItem = viewModel::deleteHistory,
                            onShareItem = { item -> viewModel.shareAudio(item.filePath, item.title) },
                            onExportItemToUri = viewModel::exportAudio
                        )

                        StudioDestination.SETTINGS -> SettingsScreen(
                            prefs = prefs,
                            storageUsedBytes = uiState.storageUsedBytes,
                            bottomContentPadding = bottomPadding,
                            onThemeModeChange = viewModel::setThemeMode,
                            onLanguageChange = viewModel::setAppLanguage,
                            onFontScaleChange = viewModel::setFontScale,
                            onFormatChange = viewModel::setDefaultAudioFormat,
                            onQualityChange = viewModel::setDefaultAudioQuality,
                            onDefaultSpeedChange = viewModel::setDefaultSpeechRate,
                            onDefaultPitchChange = viewModel::setDefaultPitch,
                            onClearHistory = viewModel::clearAllHistory,
                            onDeleteProfiles = viewModel::deleteAllVoiceProfiles,
                            onResetApp = {
                                viewModel.resetAllApplicationData()
                                currentDestination = StudioDestination.HOME
                            }
                        )

                        StudioDestination.HELP -> HelpReportScreen(
                            reports = reports,
                            bottomContentPadding = bottomPadding,
                            onSaveReport = viewModel::saveReport,
                            onDeleteReport = viewModel::deleteReport
                        )
                    }
                }

                // Bottom Floating Chrome: Mini Audio Player + Liquid Glass Navigation Bar
                Column(
                    modifier = Modifier.align(Alignment.BottomCenter)
                ) {
                    MiniAudioPlayer(
                        state = playbackState,
                        onTogglePlayPause = {
                            if (playbackState.isPlaying) viewModel.playerManager.pause()
                            else viewModel.playerManager.resume()
                        },
                        onSeekFraction = viewModel.playerManager::seekToFraction,
                        onCycleSpeed = { viewModel.playerManager.cycleSpeed() },
                        onDismiss = viewModel.playerManager::stop
                    )
                    LiquidGlassBottomBar(
                        currentDestination = currentDestination,
                        onSelect = { currentDestination = it }
                    )
                }
            }
        }
    }
}
