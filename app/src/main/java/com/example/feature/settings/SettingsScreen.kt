package com.example.feature.settings

import android.content.Intent
import android.net.Uri
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.OpenInNew
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material.icons.rounded.Storage
import androidx.compose.material.icons.rounded.TextFields
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.audio.AudioFileManager
import com.example.core.design.GlassPanel
import com.example.core.design.HairlineDivider
import com.example.core.design.SectionHeader
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.LocalStrings
import com.example.core.preferences.StudioPreferencesState
import com.example.ui.theme.AppFontScale
import com.example.ui.theme.AppThemeMode
import com.example.ui.theme.CodeSunTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.util.Locale

@Composable
fun SettingsScreen(
    prefs: StudioPreferencesState,
    storageUsedBytes: Long,
    bottomContentPadding: Dp,
    onThemeModeChange: (AppThemeMode) -> Unit,
    onLanguageChange: (AppLanguage) -> Unit,
    onFontScaleChange: (AppFontScale) -> Unit,
    onFormatChange: (String) -> Unit,
    onQualityChange: (String) -> Unit,
    onDefaultSpeedChange: (Float) -> Unit,
    onDefaultPitchChange: (Float) -> Unit,
    onClearHistory: () -> Unit,
    onDeleteProfiles: () -> Unit,
    onResetApp: () -> Unit
) {
    val context = LocalContext.current
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    var showPrivacyDialog by remember { mutableStateOf(false) }
    var showClearHistoryDialog by remember { mutableStateOf(false) }
    var showDeleteProfilesDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Column {
                Text(strings.settingsTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.settingsSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }

        // Appearance & Language
        item {
            SectionHeader(title = strings.sectionAppearance)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    SettingBlockTitle(Icons.Rounded.Palette, strings.themeModeLabel)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption(strings.themeDark, prefs.themeMode == AppThemeMode.DARK, Modifier.weight(1f), "theme_dark") {
                            onThemeModeChange(AppThemeMode.DARK)
                        }
                        SegmentedOption(strings.themeLight, prefs.themeMode == AppThemeMode.LIGHT, Modifier.weight(1f), "theme_light") {
                            onThemeModeChange(AppThemeMode.LIGHT)
                        }
                        SegmentedOption(strings.themeSystem, prefs.themeMode == AppThemeMode.SYSTEM, Modifier.weight(1f), "theme_system") {
                            onThemeModeChange(AppThemeMode.SYSTEM)
                        }
                    }

                    HairlineDivider()

                    SettingBlockTitle(Icons.Rounded.Language, strings.appLanguageLabel)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption("English", prefs.appLanguage == AppLanguage.ENGLISH, Modifier.weight(1f), "lang_en") {
                            onLanguageChange(AppLanguage.ENGLISH)
                        }
                        SegmentedOption("বাংলা (Bangla)", prefs.appLanguage == AppLanguage.BANGLA, Modifier.weight(1f), "lang_bn") {
                            onLanguageChange(AppLanguage.BANGLA)
                        }
                    }

                    HairlineDivider()

                    SettingBlockTitle(Icons.Rounded.TextFields, strings.fontSizeLabel)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption(strings.fontSmall, prefs.fontScale == AppFontScale.SMALL, Modifier.weight(1f)) {
                            onFontScaleChange(AppFontScale.SMALL)
                        }
                        SegmentedOption(strings.fontDefault, prefs.fontScale == AppFontScale.DEFAULT, Modifier.weight(1f)) {
                            onFontScaleChange(AppFontScale.DEFAULT)
                        }
                        SegmentedOption(strings.fontLarge, prefs.fontScale == AppFontScale.LARGE, Modifier.weight(1f)) {
                            onFontScaleChange(AppFontScale.LARGE)
                        }
                        SegmentedOption("XL", prefs.fontScale == AppFontScale.EXTRA_LARGE, Modifier.weight(0.75f)) {
                            onFontScaleChange(AppFontScale.EXTRA_LARGE)
                        }
                    }
                }
            }
        }

        // Audio Defaults
        item {
            SectionHeader(title = strings.sectionAudioDefaults)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    SettingBlockTitle(Icons.Rounded.Tune, strings.audioFormatLabel)
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption("WAV (Lossless)", prefs.defaultAudioFormat == "WAV", Modifier.weight(1f)) {
                            onFormatChange("WAV")
                        }
                        SegmentedOption("PCM 16kHz", prefs.defaultAudioFormat == "PCM", Modifier.weight(1f)) {
                            onFormatChange("PCM")
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                        SegmentedOption("Standard", prefs.defaultAudioQuality == "Standard", Modifier.weight(1f)) {
                            onQualityChange("Standard")
                        }
                        SegmentedOption("High (PCM)", prefs.defaultAudioQuality == "High (PCM)", Modifier.weight(1f)) {
                            onQualityChange("High (PCM)")
                        }
                    }

                    HairlineDivider()

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.defaultSpeedLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text(
                            String.format(Locale.US, "%.2fx", prefs.defaultSpeechRate),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.accent
                        )
                    }
                    Slider(
                        value = prefs.defaultSpeechRate,
                        onValueChange = onDefaultSpeedChange,
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent, inactiveTrackColor = colors.border)
                    )

                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.defaultPitchLabel, style = MaterialTheme.typography.labelMedium, color = colors.textSecondary)
                        Text(
                            String.format(Locale.US, "%.2fx", prefs.defaultPitch),
                            style = MaterialTheme.typography.labelMedium.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.accent
                        )
                    }
                    Slider(
                        value = prefs.defaultPitch,
                        onValueChange = onDefaultPitchChange,
                        valueRange = 0.5f..2.0f,
                        colors = SliderDefaults.colors(thumbColor = colors.accent, activeTrackColor = colors.accent, inactiveTrackColor = colors.border)
                    )
                }
            }
        }

        // Storage & Data Controls
        item {
            SectionHeader(title = strings.sectionStorage)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 8.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Storage, contentDescription = null, tint = colors.accent, modifier = Modifier.size(20.dp))
                            Spacer(modifier = Modifier.width(12.dp))
                            Text(strings.storageUsedLabel, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                        }
                        Text(
                            AudioFileManager.formatBytes(storageUsedBytes),
                            style = MaterialTheme.typography.labelLarge.copy(fontFamily = JetBrainsMonoFontFamily),
                            color = colors.accent
                        )
                    }
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = strings.clearHistoryLabel,
                        subtitle = strings.clearHistoryDesc,
                        onClick = { showClearHistoryDialog = true }
                    )
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.DeleteSweep,
                        title = strings.deleteProfilesLabel,
                        subtitle = strings.deleteProfilesDesc,
                        onClick = { showDeleteProfilesDialog = true }
                    )
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.RestartAlt,
                        title = strings.resetAppLabel,
                        subtitle = strings.resetAppDesc,
                        isDestructive = true,
                        onClick = { showResetDialog = true }
                    )
                }
            }
        }

        // Privacy & Security
        item {
            SectionHeader(title = strings.sectionPrivacy)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text(strings.privacyMicInfo, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(strings.privacyStorageInfo, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text(strings.privacyDataInfo, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    HairlineDivider()
                    ActionRow(
                        icon = Icons.Rounded.Lock,
                        title = strings.privacyPolicyTitle,
                        subtitle = "Offline-first · Zero account · Local deletion",
                        onClick = { showPrivacyDialog = true }
                    )
                }
            }
        }

        // About CodeSun
        item {
            SectionHeader(title = strings.sectionAbout)
            Spacer(modifier = Modifier.height(8.dp))
            GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Image(
                            painter = painterResource(id = R.drawable.codesun_voice_logo),
                            contentDescription = "CodeSun Voice Studio",
                            modifier = Modifier
                                .size(48.dp)
                                .clip(RoundedCornerShape(12.dp))
                        )
                        Spacer(modifier = Modifier.width(12.dp))
                        Column {
                            Text(strings.appTitle, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = colors.textPrimary)
                            Text(strings.brandTagline, style = MaterialTheme.typography.bodySmall, color = colors.accent)
                        }
                    }
                    HairlineDivider()
                    AboutRow(strings.versionLabel, "1.0.0")
                    AboutRow(strings.developerLabel, "CodeSun")
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                runCatching {
                                    context.startActivity(Intent(Intent.ACTION_VIEW, Uri.parse("https://codesunorg.vercel.app")))
                                }
                            }
                            .padding(vertical = 6.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(strings.websiteLabel, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("codesunorg.vercel.app", style = MaterialTheme.typography.labelMedium, color = colors.accent)
                            Spacer(modifier = Modifier.width(4.dp))
                            Icon(Icons.Rounded.OpenInNew, contentDescription = null, tint = colors.accent, modifier = Modifier.size(16.dp))
                        }
                    }
                }
            }
        }
    }

    if (showPrivacyDialog) {
        AlertDialog(
            onDismissRequest = { showPrivacyDialog = false },
            containerColor = colors.backgroundSecondary,
            title = { Text(strings.privacyPolicyTitle, color = colors.textPrimary) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("CodeSun Voice Studio is built on strict privacy-first principles:", style = MaterialTheme.typography.titleSmall, color = colors.accent)
                    Text("• No account, email, or phone registration required.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text("• Text-to-Speech runs through Android's local TextToSpeech engine. Offline packs work with zero network traffic.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text("• Microphone permission is requested strictly when you tap Record in Voice Clone Lab.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text("• No broad storage permissions are requested. Audio import and export use the Android System File Picker.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text("• Voice recordings and generated tracks stay strictly inside app-managed local storage and are never uploaded automatically.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                    Text("• You can permanently delete all history, voice profiles, reports, and preferences anytime from Settings.", style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                }
            },
            confirmButton = {
                TextButton(onClick = { showPrivacyDialog = false }) { Text(strings.close, color = colors.accent) }
            }
        )
    }

    if (showClearHistoryDialog) {
        ConfirmDialog(
            title = strings.clearHistoryLabel,
            body = strings.clearHistoryDesc,
            confirmLabel = strings.delete,
            onConfirm = {
                onClearHistory()
                showClearHistoryDialog = false
            },
            onDismiss = { showClearHistoryDialog = false }
        )
    }

    if (showDeleteProfilesDialog) {
        ConfirmDialog(
            title = strings.deleteProfilesLabel,
            body = strings.deleteProfilesDesc,
            confirmLabel = strings.delete,
            onConfirm = {
                onDeleteProfiles()
                showDeleteProfilesDialog = false
            },
            onDismiss = { showDeleteProfilesDialog = false }
        )
    }

    if (showResetDialog) {
        ConfirmDialog(
            title = strings.resetConfirmTitle,
            body = strings.resetConfirmBody,
            confirmLabel = strings.confirm,
            onConfirm = {
                onResetApp()
                showResetDialog = false
            },
            onDismiss = { showResetDialog = false }
        )
    }
}

@Composable
private fun SettingBlockTitle(icon: ImageVector, title: String) {
    val colors = CodeSunTheme.colors
    Row(verticalAlignment = Alignment.CenterVertically) {
        Icon(icon, contentDescription = null, tint = colors.accent, modifier = Modifier.size(18.dp))
        Spacer(modifier = Modifier.width(8.dp))
        Text(title, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
    }
}

@Composable
private fun SegmentedOption(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String? = null,
    onClick: () -> Unit
) {
    val colors = CodeSunTheme.colors
    Surface(
        modifier = modifier
            .then(if (testTag != null) Modifier.testTag(testTag) else Modifier)
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(12.dp),
        color = if (selected) colors.accentSoft else colors.backgroundSecondary,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 11.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall.copy(
                    fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                ),
                color = if (selected) colors.accent else colors.textSecondary,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun ActionRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    isDestructive: Boolean = false,
    onClick: () -> Unit
) {
    val colors = CodeSunTheme.colors
    val tint = if (isDestructive) MaterialTheme.colorScheme.error else colors.textPrimary
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, contentDescription = null, tint = if (isDestructive) tint else colors.accent, modifier = Modifier.size(20.dp))
        Spacer(modifier = Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall, color = tint)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
        }
        Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = colors.textTertiary, modifier = Modifier.size(20.dp))
    }
}

@Composable
private fun AboutRow(label: String, value: String) {
    val colors = CodeSunTheme.colors
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
        Text(value, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
    }
}

@Composable
private fun ConfirmDialog(
    title: String,
    body: String,
    confirmLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    val colors = CodeSunTheme.colors
    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = colors.backgroundSecondary,
        title = { Text(title, color = colors.textPrimary) },
        text = { Text(body, color = colors.textSecondary) },
        confirmButton = {
            TextButton(onClick = onConfirm) { Text(confirmLabel, color = MaterialTheme.colorScheme.error) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(LocalStrings.current.cancel, color = colors.textSecondary) }
        }
    )
}
