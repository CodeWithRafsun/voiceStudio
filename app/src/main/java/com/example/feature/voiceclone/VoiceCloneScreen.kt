package com.example.feature.voiceclone

import android.Manifest
import android.content.pm.PackageManager
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Memory
import androidx.compose.material.icons.rounded.Mic
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.Stop
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.core.content.ContextCompat
import com.example.StudioUiState
import com.example.core.audio.AudioFileManager
import com.example.core.audio.PlaybackUiState
import com.example.core.audio.RecordingState
import com.example.core.audio.TtsProviderType
import com.example.core.database.VoiceProfileEntity
import com.example.core.design.CodeSunRobotMascot
import com.example.core.design.GlassPanel
import com.example.core.design.HairlineDivider
import com.example.core.design.LiveRecordingWaveform
import com.example.core.design.RobotMood
import com.example.core.design.SectionHeader
import com.example.core.design.StatusPill
import com.example.core.design.StudioPrimaryButton
import com.example.core.design.StudioSecondaryButton
import com.example.core.i18n.LocalStrings
import com.example.feature.home.studioTextFieldColors
import com.example.ui.theme.CodeSunTheme
import com.example.ui.theme.JetBrainsMonoFontFamily

@Composable
fun VoiceCloneScreen(
    uiState: StudioUiState,
    recordingState: RecordingState,
    profiles: List<VoiceProfileEntity>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onConsentChange: (Boolean) -> Unit,
    onStartRecording: () -> Unit,
    onStopRecording: () -> Unit,
    onSaveProfile: (name: String, languageTag: String) -> Unit,
    onImportAudioUri: (android.net.Uri) -> Unit,
    onPlayProfile: (VoiceProfileEntity) -> Unit,
    onSelectProfile: (VoiceProfileEntity) -> Unit,
    onRenameProfile: (VoiceProfileEntity, String) -> Unit,
    onDeleteProfile: (VoiceProfileEntity) -> Unit
) {
    val context = LocalContext.current
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    var profileName by remember { mutableStateOf("") }
    var permissionDeniedNote by remember { mutableStateOf(false) }
    var renameTarget by remember { mutableStateOf<VoiceProfileEntity?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<VoiceProfileEntity?>(null) }

    val micPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) {
            permissionDeniedNote = false
            onStartRecording()
        } else {
            permissionDeniedNote = true
        }
    }

    // Zero-permission Storage Access Framework audio picker
    val importAudioLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) onImportAudioUri(uri)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(strings.cloneTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(strings.cloneSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                }
                CodeSunRobotMascot(
                    mood = if (recordingState.isRecording) RobotMood.RECORDING else RobotMood.IDLE,
                    size = 64.dp
                )
            }
        }

        // Honest Neural Cloning Runtime & Hardware Compatibility Card
        item {
            val caps = uiState.deviceCapabilities
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Memory, contentDescription = null, tint = colors.warning, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(8.dp))
                            Text(strings.engineStatusTitle, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        }
                        StatusPill(label = "Setup", active = false, color = colors.warning)
                    }
                    Text(
                        text = strings.engineStatusHeadline,
                        style = MaterialTheme.typography.titleMedium,
                        color = colors.textPrimary
                    )
                    Text(
                        text = strings.engineStatusBody,
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.textSecondary
                    )
                    if (caps != null) {
                        HairlineDivider()
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            HardwareMetric(
                                label = strings.ramLabel,
                                value = "${String.format(java.util.Locale.US, "%.1f", caps.totalRamMb / 1024f)} GB",
                                modifier = Modifier.weight(1f)
                            )
                            HardwareMetric(
                                label = strings.storageFreeLabel,
                                value = "${caps.freeStorageMb} MB",
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Mandatory Consent Gate
        item {
            GlassPanel(
                highlighted = uiState.consentChecked,
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Shield, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.consentTitle, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                    }
                    Text(strings.consentDescription, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { onConsentChange(!uiState.consentChecked) }
                            .padding(vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = uiState.consentChecked,
                            onCheckedChange = onConsentChange,
                            colors = CheckboxDefaults.colors(
                                checkedColor = colors.accent,
                                checkmarkColor = colors.onAccent,
                                uncheckedColor = colors.textSecondary
                            ),
                            modifier = Modifier.testTag("clone_consent_checkbox")
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = strings.consentCheckbox,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = colors.textPrimary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        // Reference Voice Recording & Live Waveform Lab
        item {
            GlassPanel(shape = RoundedCornerShape(24.dp), highlighted = recordingState.isRecording, modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.recordVoiceTitle, style = MaterialTheme.typography.titleMedium, color = colors.textPrimary)
                        Text(
                            text = AudioFileManager.formatDuration(recordingState.elapsedMs),
                            style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = if (recordingState.isRecording) MaterialTheme.colorScheme.error else colors.accent
                        )
                    }

                    // Live Waveform Display Box
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(86.dp)
                            .clip(RoundedCornerShape(16.dp))
                            .background(colors.backgroundSecondary)
                            .border(1.dp, if (recordingState.isRecording) MaterialTheme.colorScheme.error.copy(alpha = 0.4f) else colors.border, RoundedCornerShape(16.dp))
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        LiveRecordingWaveform(
                            levels = recordingState.liveLevels,
                            isRecording = recordingState.isRecording,
                            barColor = if (recordingState.isRecording) MaterialTheme.colorScheme.error else colors.accent,
                            modifier = Modifier.fillMaxSize()
                        )
                    }

                    if (!uiState.consentChecked) {
                        Text(strings.consentRequiredHint, style = MaterialTheme.typography.bodySmall, color = colors.warning)
                    }
                    if (permissionDeniedNote) {
                        Text(strings.micPermissionDenied, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }
                    recordingState.errorMessage?.let { err ->
                        Text(err, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.error)
                    }

                    // Record / Stop & Import buttons
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        if (recordingState.isRecording) {
                            StudioPrimaryButton(
                                text = strings.stopRecording,
                                icon = Icons.Rounded.Stop,
                                onClick = onStopRecording,
                                testTag = "clone_stop_record",
                                modifier = Modifier.weight(1f)
                            )
                        } else {
                            StudioPrimaryButton(
                                text = strings.startRecording,
                                icon = Icons.Rounded.Mic,
                                enabled = uiState.consentChecked,
                                onClick = {
                                    val granted = ContextCompat.checkSelfPermission(
                                        context,
                                        Manifest.permission.RECORD_AUDIO
                                    ) == PackageManager.PERMISSION_GRANTED
                                    if (granted) {
                                        permissionDeniedNote = false
                                        onStartRecording()
                                    } else {
                                        micPermissionLauncher.launch(Manifest.permission.RECORD_AUDIO)
                                    }
                                },
                                testTag = "clone_start_record",
                                modifier = Modifier.weight(1f)
                            )
                        }
                        StudioSecondaryButton(
                            text = strings.importAudio,
                            icon = Icons.Rounded.UploadFile,
                            enabled = uiState.consentChecked && !recordingState.isRecording,
                            onClick = { importAudioLauncher.launch(arrayOf("audio/*")) },
                            testTag = "clone_import_audio",
                            modifier = Modifier.weight(1f)
                        )
                    }

                    // Save Recorded Sample Form
                    AnimatedVisibility(visible = recordingState.lastSavedFile != null && !recordingState.isRecording) {
                        Column(verticalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(top = 4.dp)) {
                            HairlineDivider()
                            OutlinedTextField(
                                value = profileName,
                                onValueChange = { profileName = it },
                                placeholder = { Text(strings.profileNameHint, color = colors.textTertiary) },
                                singleLine = true,
                                shape = RoundedCornerShape(14.dp),
                                colors = studioTextFieldColors(),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .testTag("clone_profile_name_input")
                            )
                            StudioSecondaryButton(
                                text = "${strings.saveVoiceProfile} (${AudioFileManager.formatDuration(recordingState.lastDurationMs)})",
                                icon = Icons.Rounded.Save,
                                accentTint = true,
                                onClick = {
                                    onSaveProfile(profileName, uiState.selectedLanguageTag)
                                    profileName = ""
                                },
                                testTag = "clone_save_profile",
                                modifier = Modifier.fillMaxWidth()
                            )
                        }
                    }
                }
            }
        }

        // Saved Voice Profiles
        item {
            SectionHeader(title = strings.savedProfilesTitle, subtitle = strings.activeProfileNote)
        }

        if (profiles.isEmpty()) {
            item {
                GlassPanel(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        CodeSunRobotMascot(mood = RobotMood.IDLE, size = 48.dp)
                        Text(strings.noProfilesYet, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary, modifier = Modifier.weight(1f))
                    }
                }
            }
        } else {
            items(profiles, key = { it.id }) { profile ->
                val isPlaying = playbackState.activeTrackId == "profile_${profile.id}" && playbackState.isPlaying
                GlassPanel(
                    shape = RoundedCornerShape(18.dp),
                    highlighted = profile.isSelected,
                    padding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(40.dp)
                                    .clip(CircleShape)
                                    .background(if (isPlaying) colors.accent else colors.accentSoft)
                                    .clickable { onPlayProfile(profile) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                                    contentDescription = if (isPlaying) strings.pause else strings.play,
                                    tint = if (isPlaying) colors.onAccent else colors.accent,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                            Spacer(modifier = Modifier.width(12.dp))
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = profile.name,
                                    style = MaterialTheme.typography.titleSmall,
                                    color = colors.textPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = "${AudioFileManager.formatDuration(profile.durationMs)} · ${AudioFileManager.formatBytes(profile.fileSizeBytes)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = colors.textSecondary
                                )
                            }
                            if (profile.isSelected) {
                                Icon(Icons.Rounded.CheckCircle, contentDescription = strings.selectedProfileBadge, tint = colors.accent, modifier = Modifier.size(20.dp))
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            TextButton(onClick = { onSelectProfile(profile) }) {
                                Text(
                                    text = if (profile.isSelected) strings.selectedProfileBadge else strings.useProfile,
                                    color = if (profile.isSelected) colors.accent else colors.textSecondary,
                                    style = MaterialTheme.typography.labelMedium
                                )
                            }
                            Row {
                                IconButton(onClick = {
                                    renameTarget = profile
                                    renameDraft = profile.name
                                }) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.rename, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = profile }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }

        // Provider Architecture Overview
        item {
            SectionHeader(title = strings.providerArchitectureTitle)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(20.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    TtsProviderType.entries.forEachIndexed { idx, provider ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.Top
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(provider.displayName, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                                Text(provider.subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            StatusPill(
                                label = if (provider == TtsProviderType.ANDROID_NATIVE) "Active" else "Interface",
                                active = provider == TtsProviderType.ANDROID_NATIVE,
                                color = if (provider == TtsProviderType.ANDROID_NATIVE) colors.accent else colors.info
                            )
                        }
                        if (idx < TtsProviderType.entries.lastIndex) HairlineDivider()
                    }
                }
            }
        }
    }

    // Rename Profile Dialog
    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = colors.backgroundSecondary,
            title = { Text(strings.rename, color = colors.textPrimary) },
            text = {
                OutlinedTextField(
                    value = renameDraft,
                    onValueChange = { renameDraft = it },
                    singleLine = true,
                    colors = studioTextFieldColors()
                )
            },
            confirmButton = {
                TextButton(onClick = {
                    onRenameProfile(target, renameDraft)
                    renameTarget = null
                }) { Text(strings.save, color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(strings.cancel, color = colors.textSecondary) }
            }
        )
    }

    // Delete Profile Dialog
    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = colors.backgroundSecondary,
            title = { Text(strings.deleteConfirmTitle, color = colors.textPrimary) },
            text = { Text(target.name, color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteProfile(target)
                    deleteTarget = null
                }) { Text(strings.delete, color = MaterialTheme.colorScheme.error) }
            },
            dismissButton = {
                TextButton(onClick = { deleteTarget = null }) { Text(strings.cancel, color = colors.textSecondary) }
            }
        )
    }
}

@Composable
private fun HardwareMetric(label: String, value: String, modifier: Modifier = Modifier) {
    val colors = CodeSunTheme.colors
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = colors.backgroundSecondary,
        border = BorderStroke(1.dp, colors.border)
    ) {
        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
            Text(label, style = MaterialTheme.typography.labelSmall, color = colors.textTertiary)
            Text(value, style = MaterialTheme.typography.titleSmall.copy(fontFamily = JetBrainsMonoFontFamily), color = colors.textPrimary)
        }
    }
}
