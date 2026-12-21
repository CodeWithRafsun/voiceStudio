package com.example.feature.home

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.GraphicEq
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.KeyboardArrowDown
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.RecordVoiceOver
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.StudioUiState
import com.example.core.audio.AudioFileManager
import com.example.core.audio.EngineInitState
import com.example.core.audio.EngineVoice
import com.example.core.audio.LanguageCapability
import com.example.core.audio.PlaybackUiState
import com.example.core.audio.ScriptLanguageDetector
import com.example.core.database.AudioHistoryEntity
import com.example.core.design.CodeSunRobotMascot
import com.example.core.design.GlassPanel
import com.example.core.design.HairlineDivider
import com.example.core.design.RobotMood
import com.example.core.design.SectionHeader
import com.example.core.design.StatusPill
import com.example.core.design.StudioDestination
import com.example.core.design.StudioPrimaryButton
import com.example.core.design.StudioSecondaryButton
import com.example.core.i18n.LocalStrings
import com.example.ui.theme.CodeSunTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Calendar
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    uiState: StudioUiState,
    ttsInitState: EngineInitState,
    voices: List<EngineVoice>,
    languages: List<LanguageCapability>,
    recentHistory: List<AudioHistoryEntity>,
    playbackState: PlaybackUiState,
    bottomContentPadding: androidx.compose.ui.unit.Dp,
    onScriptChange: (String) -> Unit,
    onTitleChange: (String) -> Unit,
    onSelectLanguage: (String) -> Unit,
    onSelectVoice: (EngineVoice) -> Unit,
    onSpeedChange: (Float) -> Unit,
    onPitchChange: (Float) -> Unit,
    onPreview: () -> Unit,
    onGenerate: () -> Unit,
    onNudgeRobot: () -> Unit,
    onPlayHistoryItem: (AudioHistoryEntity) -> Unit,
    onNavigate: (StudioDestination) -> Unit,
    onOpenInstallVoicePacks: () -> Unit
) {
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    var showVoiceSheet by remember { mutableStateOf(false) }
    var showLanguageSheet by remember { mutableStateOf(false) }

    val greeting = remember(strings) {
        when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
            in 4..11 -> strings.greetingMorning
            in 12..17 -> strings.greetingAfternoon
            else -> strings.greetingEvening
        }
    }

    val selectedVoiceObj = remember(voices, uiState.selectedVoiceId) {
        voices.firstOrNull { it.id == uiState.selectedVoiceId }
    }
    val selectedLangCap = remember(languages, uiState.selectedLanguageTag) {
        languages.firstOrNull {
            it.languageTag.substringBefore("-").equals(
                uiState.selectedLanguageTag.substringBefore("-"),
                ignoreCase = true
            )
        }
    }
    val statusMood = if (playbackState.isPlaying && !uiState.isGenerating) RobotMood.SPEAKING else uiState.robotMood

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = bottomContentPadding
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        // --- Top Brand Header & Bouncing Robot Mascot ---
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.codesun_voice_logo),
                            contentDescription = "CodeSun Voice Studio",
                            modifier = Modifier
                                .size(30.dp)
                                .clip(RoundedCornerShape(8.dp))
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = colors.textPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = greeting,
                        style = MaterialTheme.typography.headlineMedium,
                        color = colors.textPrimary
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    val enginePillText = when (ttsInitState) {
                        EngineInitState.READY -> strings.engineReady
                        EngineInitState.INITIALIZING -> strings.engineInitializing
                        EngineInitState.UNAVAILABLE -> strings.engineUnavailable
                    }
                    StatusPill(
                        label = enginePillText,
                        active = ttsInitState == EngineInitState.READY,
                        color = when (ttsInitState) {
                            EngineInitState.READY -> colors.accent
                            EngineInitState.INITIALIZING -> colors.info
                            EngineInitState.UNAVAILABLE -> MaterialTheme.colorScheme.error
                        }
                    )
                }

                CodeSunRobotMascot(
                    mood = statusMood,
                    size = 76.dp,
                    onClick = onNudgeRobot
                )
            }
        }

        // --- Primary Text-to-Speech Studio Composer ---
        item {
            GlassPanel(
                highlighted = true,
                shape = RoundedCornerShape(24.dp),
                padding = PaddingValues(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = strings.ttsStudioTitle,
                                style = MaterialTheme.typography.titleLarge,
                                color = colors.textPrimary
                            )
                            Text(
                                text = strings.ttsStudioSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary
                            )
                        }
                    }

                    // Optional quick sample chips
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        modifier = Modifier.horizontalScroll(rememberScrollState())
                    ) {
                        SampleChip(label = strings.sampleEnglish) {
                            onSelectLanguage("en-US")
                            onScriptChange("Welcome to CodeSun Voice Studio. Your private, offline-capable AI voice workspace.")
                        }
                        SampleChip(label = strings.sampleBangla) {
                            onSelectLanguage("bn-BD")
                            onScriptChange("কোডসান ভয়েস স্টুডিওতে আপনাকে স্বাগতম। প্রতিটি লাইনে উৎকর্ষতা।")
                        }
                    }

                    // Optional project title
                    OutlinedTextField(
                        value = uiState.projectTitle,
                        onValueChange = onTitleChange,
                        placeholder = {
                            Text(strings.projectTitleHint, style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_title_input")
                    )

                    // Main Script Input Area
                    OutlinedTextField(
                        value = uiState.scriptText,
                        onValueChange = onScriptChange,
                        placeholder = {
                            Text(strings.scriptHint, style = MaterialTheme.typography.bodyMedium, color = colors.textTertiary)
                        },
                        minLines = 4,
                        maxLines = 8,
                        shape = RoundedCornerShape(16.dp),
                        colors = studioTextFieldColors(),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("home_script_input")
                    )

                    // Character count & auto-detected script badge
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "${strings.detectedLabel}: ${ScriptLanguageDetector.readableLabelForTag(uiState.detectedLanguageTag)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = colors.accent
                        )
                        Text(
                            text = "${uiState.scriptText.length} ${strings.characters}",
                            style = MaterialTheme.typography.labelSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.textSecondary
                        )
                    }

                    // Warning banner if selected language isn't installed on device
                    AnimatedVisibility(visible = ttsInitState == EngineInitState.READY && selectedLangCap?.isInstalled == false) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = colors.warning.copy(alpha = 0.10f),
                            border = BorderStroke(1.dp, colors.warning.copy(alpha = 0.35f)),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(10.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Text(
                                    text = strings.engineUnavailableLang,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.warning,
                                    modifier = Modifier.weight(1f)
                                )
                                TextButton(onClick = onOpenInstallVoicePacks) {
                                    Text(strings.installTtsData, style = MaterialTheme.typography.labelSmall, color = colors.warning)
                                }
                            }
                        }
                    }

                    // Language & Voice selectors
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        SelectorPill(
                            label = strings.languageLabel,
                            value = selectedLangCap?.nativeName
                                ?: ScriptLanguageDetector.readableLabelForTag(uiState.selectedLanguageTag),
                            icon = Icons.Rounded.Language,
                            onClick = { showLanguageSheet = true },
                            testTag = "home_language_selector",
                            modifier = Modifier.weight(1f)
                        )
                        SelectorPill(
                            label = strings.voiceLabel,
                            value = selectedVoiceObj?.displayName ?: "System Default",
                            icon = Icons.Rounded.RecordVoiceOver,
                            onClick = { showVoiceSheet = true },
                            testTag = "home_voice_selector",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Speed & Pitch Studio Sliders
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.speedLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                            Text(
                                text = String.format(Locale.US, "%.2fx", uiState.speechRate),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = colors.accent
                            )
                        }
                        Slider(
                            value = uiState.speechRate,
                            onValueChange = onSpeedChange,
                            valueRange = 0.5f..2.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.border
                            )
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(strings.pitchLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                            Text(
                                text = String.format(Locale.US, "%.2fx", uiState.pitch),
                                style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                                color = colors.accent
                            )
                        }
                        Slider(
                            value = uiState.pitch,
                            onValueChange = onPitchChange,
                            valueRange = 0.5f..2.0f,
                            colors = SliderDefaults.colors(
                                thumbColor = colors.accent,
                                activeTrackColor = colors.accent,
                                inactiveTrackColor = colors.border
                            )
                        )
                    }

                    // Generation Progress Strip
                    AnimatedVisibility(visible = uiState.isGenerating, enter = fadeIn(), exit = fadeOut()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            LinearProgressIndicator(
                                color = colors.accent,
                                trackColor = colors.border,
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(4.dp)
                                    .clip(RoundedCornerShape(50))
                            )
                            Text(
                                text = strings.generatingVoice,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.accent
                            )
                        }
                    }

                    // Action Buttons: Preview + Generate Voice
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        StudioSecondaryButton(
                            text = if (uiState.isPreviewing) strings.stop else strings.preview,
                            icon = if (uiState.isPreviewing) Icons.Rounded.Stop else Icons.Rounded.VolumeUp,
                            onClick = onPreview,
                            enabled = !uiState.isGenerating && ttsInitState == EngineInitState.READY,
                            testTag = "home_preview_button",
                            modifier = Modifier.weight(0.42f)
                        )
                        StudioPrimaryButton(
                            text = if (uiState.isGenerating) strings.generatingVoice.substringBefore(".") else strings.generateVoice,
                            icon = Icons.Rounded.AutoAwesome,
                            onClick = onGenerate,
                            enabled = !uiState.isGenerating && ttsInitState == EngineInitState.READY,
                            testTag = "home_generate_button",
                            modifier = Modifier.weight(0.58f)
                        )
                    }
                }
            }
        }

        // --- Quick Actions ---
        item {
            SectionHeader(title = strings.quickActionsTitle)
            Spacer(modifier = Modifier.height(10.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    label = strings.actionGenerate,
                    icon = Icons.Rounded.AutoAwesome,
                    onClick = onGenerate,
                    accent = true,
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = strings.actionClone,
                    icon = Icons.Rounded.GraphicEq,
                    onClick = { onNavigate(StudioDestination.VOICE_CLONE) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = strings.actionRecent,
                    icon = Icons.Rounded.History,
                    onClick = { onNavigate(StudioDestination.HISTORY) },
                    modifier = Modifier.weight(1f)
                )
                QuickActionTile(
                    label = strings.actionVoices,
                    icon = Icons.Rounded.RecordVoiceOver,
                    onClick = { showVoiceSheet = true },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // --- Device-Verified Languages ---
        item {
            SectionHeader(
                title = strings.supportedLanguagesTitle,
                subtitle = strings.supportedLanguagesSubtitle,
                trailing = {
                    TextButton(onClick = onOpenInstallVoicePacks) {
                        Icon(Icons.Outlined.Download, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.offlineTag, style = MaterialTheme.typography.labelSmall, color = colors.accent)
                    }
                }
            )
            Spacer(modifier = Modifier.height(10.dp))
            LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                items(languages, key = { it.languageTag }) { cap ->
                    val isSelected = uiState.selectedLanguageTag.startsWith(cap.languageTag.substringBefore("-"), true)
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isSelected) colors.accentSoft else colors.surface,
                        border = BorderStroke(
                            1.dp,
                            when {
                                isSelected -> colors.accent
                                cap.isInstalled -> colors.borderAccent.copy(alpha = 0.35f)
                                else -> colors.border
                            }
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(16.dp))
                            .clickable { onSelectLanguage(cap.languageTag) }
                    ) {
                        Column(
                            modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = cap.nativeName,
                                style = MaterialTheme.typography.titleSmall,
                                color = if (isSelected) colors.accent else colors.textPrimary
                            )
                            Text(
                                text = when {
                                    cap.isInstalled && cap.isOfflineAvailable -> "${strings.offlineTag} · ${cap.voiceCount}"
                                    cap.isInstalled -> "${strings.networkTag} · ${cap.voiceCount}"
                                    else -> strings.installTtsData.substringBefore(" ")
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = if (cap.isInstalled) colors.accent else colors.textTertiary
                            )
                        }
                    }
                }
            }
        }

        // --- Recent Projects ---
        item {
            SectionHeader(
                title = strings.recentProjectsTitle,
                trailing = if (recentHistory.isNotEmpty()) {
                    {
                        TextButton(onClick = { onNavigate(StudioDestination.HISTORY) }) {
                            Text(strings.viewAll, style = MaterialTheme.typography.labelMedium, color = colors.accent)
                        }
                    }
                } else null
            )
        }

        if (recentHistory.isEmpty()) {
            item {
                GlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        CodeSunRobotMascot(mood = RobotMood.IDLE, size = 48.dp)
                        Text(
                            text = strings.noRecentProjects,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        } else {
            items(recentHistory.take(4), key = { it.id }) { item ->
                val isPlayingThis = playbackState.activeTrackId == "history_${item.id}" && playbackState.isPlaying
                RecentProjectRow(
                    item = item,
                    isPlaying = isPlayingThis,
                    onPlayClick = { onPlayHistoryItem(item) }
                )
            }
        }
    }

    // --- Voice Explorer Bottom Sheet ---
    if (showVoiceSheet) {
        ModalBottomSheet(
            onDismissRequest = { showVoiceSheet = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = colors.backgroundSecondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = strings.voiceExplorerTitle,
                        style = MaterialTheme.typography.titleLarge,
                        color = colors.textPrimary
                    )
                    TextButton(onClick = {
                        showVoiceSheet = false
                        onOpenInstallVoicePacks()
                    }) {
                        Text(strings.installTtsData, color = colors.accent)
                    }
                }
                Spacer(modifier = Modifier.height(8.dp))
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(380.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (voices.isEmpty()) {
                        item {
                            Text(
                                text = strings.engineUnavailableLang,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(vertical = 24.dp)
                            )
                        }
                    } else {
                        items(voices, key = { it.id }) { voice ->
                            val selected = voice.id == uiState.selectedVoiceId
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clip(RoundedCornerShape(14.dp))
                                    .background(if (selected) colors.accentSoft else colors.surface)
                                    .border(1.dp, if (selected) colors.accent else colors.border, RoundedCornerShape(14.dp))
                                    .clickable {
                                        onSelectVoice(voice)
                                        showVoiceSheet = false
                                    }
                                    .padding(horizontal = 14.dp, vertical = 12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = voice.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = if (selected) colors.accent else colors.textPrimary
                                    )
                                    Text(
                                        text = "${voice.genderHint} · ${if (voice.isOfflineAvailable) strings.offlineTag else strings.networkTag}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = colors.textSecondary
                                    )
                                }
                                StatusPill(
                                    label = if (voice.isOfflineAvailable) strings.offlineTag else strings.networkTag,
                                    active = voice.isOfflineAvailable
                                )
                            }
                        }
                    }
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }

    // --- Language Selector Bottom Sheet ---
    if (showLanguageSheet) {
        ModalBottomSheet(
            onDismissRequest = { showLanguageSheet = false },
            containerColor = colors.backgroundSecondary
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 20.dp, vertical = 8.dp)
            ) {
                Text(
                    text = strings.supportedLanguagesTitle,
                    style = MaterialTheme.typography.titleLarge,
                    color = colors.textPrimary
                )
                Spacer(modifier = Modifier.height(10.dp))
                languages.forEach { cap ->
                    val selected = uiState.selectedLanguageTag.startsWith(cap.languageTag.substringBefore("-"), true)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                onSelectLanguage(cap.languageTag)
                                showLanguageSheet = false
                            }
                            .padding(horizontal = 12.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(cap.nativeName, style = MaterialTheme.typography.titleSmall, color = if (selected) colors.accent else colors.textPrimary)
                            Text(cap.displayName, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                        }
                        StatusPill(
                            label = if (cap.isInstalled) "${if (cap.isOfflineAvailable) strings.offlineTag else strings.networkTag} (${cap.voiceCount})" else "Missing",
                            active = cap.isInstalled,
                            color = if (cap.isInstalled) colors.accent else colors.warning
                        )
                    }
                    HairlineDivider()
                }
                Spacer(modifier = Modifier.height(20.dp))
            }
        }
    }
}

@Composable
private fun SampleChip(label: String, onClick: () -> Unit) {
    val colors = CodeSunTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = colors.glassSurface,
        border = BorderStroke(1.dp, colors.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = colors.textSecondary,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SelectorPill(
    label: String,
    value: String,
    icon: ImageVector,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val colors = CodeSunTheme.colors
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = colors.backgroundSecondary,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
            Spacer(modifier = Modifier.width(8.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
                Text(
                    text = value,
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
            Icon(Icons.Rounded.KeyboardArrowDown, contentDescription = null, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
        }
    }
}

@Composable
private fun QuickActionTile(
    label: String,
    icon: ImageVector,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    accent: Boolean = false
) {
    val colors = CodeSunTheme.colors
    Surface(
        modifier = modifier
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(18.dp),
        color = if (accent) colors.accentSoft else colors.surface,
        border = BorderStroke(1.dp, if (accent) colors.borderAccent else colors.border)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 6.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (accent) colors.accent else colors.textPrimary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = if (accent) colors.accent else colors.textSecondary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun RecentProjectRow(
    item: AudioHistoryEntity,
    isPlaying: Boolean,
    onPlayClick: () -> Unit
) {
    val colors = CodeSunTheme.colors
    GlassPanel(
        shape = RoundedCornerShape(18.dp),
        highlighted = isPlaying,
        padding = PaddingValues(horizontal = 14.dp, vertical = 12.dp),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onPlayClick)
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth()
        ) {
            Box(
                modifier = Modifier
                    .minimumInteractiveComponentSize()
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(if (isPlaying) colors.accent else colors.accentSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                    contentDescription = if (isPlaying) "Pause" else "Play",
                    tint = if (isPlaying) colors.onAccent else colors.accent,
                    modifier = Modifier.size(20.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = item.title,
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.textPrimary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = "${item.languageDisplayName} · ${AudioFileManager.formatDuration(item.durationMs)} · ${AudioFileManager.formatDate(item.createdAtMs)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.textSecondary,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun studioTextFieldColors() = OutlinedTextFieldDefaults.colors(
    focusedBorderColor = CodeSunTheme.colors.accent,
    unfocusedBorderColor = CodeSunTheme.colors.border,
    focusedContainerColor = CodeSunTheme.colors.backgroundSecondary,
    unfocusedContainerColor = CodeSunTheme.colors.backgroundSecondary,
    cursorColor = CodeSunTheme.colors.accent,
    focusedTextColor = CodeSunTheme.colors.textPrimary,
    unfocusedTextColor = CodeSunTheme.colors.textPrimary
)
