package com.example.feature.history

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.derivedStateOf
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.audio.AudioFileManager
import com.example.core.audio.PlaybackUiState
import com.example.core.database.AudioHistoryEntity
import com.example.core.design.CodeSunRobotMascot
import com.example.core.design.GlassPanel
import com.example.core.design.RobotMood
import com.example.core.design.StatusPill
import com.example.core.i18n.LocalStrings
import com.example.feature.home.studioTextFieldColors
import com.example.ui.theme.CodeSunTheme
import com.example.ui.theme.JetBrainsMonoFontFamily
import java.io.File

private enum class DateFilter { ALL, TODAY, WEEK }

@Composable
fun HistoryScreen(
    items: List<AudioHistoryEntity>,
    playbackState: PlaybackUiState,
    bottomContentPadding: Dp,
    onPlayItem: (AudioHistoryEntity) -> Unit,
    onRenameItem: (AudioHistoryEntity, String) -> Unit,
    onDeleteItem: (AudioHistoryEntity) -> Unit,
    onShareItem: (AudioHistoryEntity) -> Unit,
    onExportItemToUri: (filePath: String, destinationUri: android.net.Uri) -> Unit
) {
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    var searchQuery by remember { mutableStateOf("") }
    var dateFilter by remember { mutableStateOf(DateFilter.ALL) }
    var langFilter by remember { mutableStateOf("ALL") }

    var renameTarget by remember { mutableStateOf<AudioHistoryEntity?>(null) }
    var renameDraft by remember { mutableStateOf("") }
    var deleteTarget by remember { mutableStateOf<AudioHistoryEntity?>(null) }
    var pendingExportPath by remember { mutableStateOf<String?>(null) }

    val exportLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("audio/wav")
    ) { uri ->
        val src = pendingExportPath
        if (uri != null && src != null) {
            onExportItemToUri(src, uri)
        }
        pendingExportPath = null
    }

    val availableLanguages by remember(items) {
        derivedStateOf {
            listOf("ALL") + items.map { it.languageDisplayName }.distinct().sorted()
        }
    }

    val filteredItems by remember(items, searchQuery, dateFilter, langFilter) {
        derivedStateOf {
            val now = System.currentTimeMillis()
            val oneDayMs = 24L * 60L * 60L * 1000L
            items.filter { item ->
                val matchesSearch = searchQuery.isBlank() ||
                    item.title.contains(searchQuery, true) ||
                    item.scriptText.contains(searchQuery, true) ||
                    item.languageDisplayName.contains(searchQuery, true)
                val matchesDate = when (dateFilter) {
                    DateFilter.ALL -> true
                    DateFilter.TODAY -> (now - item.createdAtMs) <= oneDayMs
                    DateFilter.WEEK -> (now - item.createdAtMs) <= oneDayMs * 7L
                }
                val matchesLang = langFilter == "ALL" || item.languageDisplayName == langFilter
                matchesSearch && matchesDate && matchesLang
            }
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Column {
                Text(strings.historyTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.historySubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }

        // Search input
        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchHistoryHint, color = colors.textTertiary) },
                leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null, tint = colors.textSecondary) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.close, tint = colors.textSecondary)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(16.dp),
                colors = studioTextFieldColors(),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("history_search_input")
            )
        }

        // Date & Language filter pills
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                FilterChipPill(strings.filterAllTime, dateFilter == DateFilter.ALL) { dateFilter = DateFilter.ALL }
                FilterChipPill(strings.filterToday, dateFilter == DateFilter.TODAY) { dateFilter = DateFilter.TODAY }
                FilterChipPill(strings.filterWeek, dateFilter == DateFilter.WEEK) { dateFilter = DateFilter.WEEK }
                Spacer(modifier = Modifier.width(6.dp))
                availableLanguages.forEach { lang ->
                    FilterChipPill(if (lang == "ALL") strings.all else lang, langFilter == lang) { langFilter = lang }
                }
            }
        }

        if (filteredItems.isEmpty()) {
            item {
                GlassPanel(shape = RoundedCornerShape(24.dp), modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(vertical = 28.dp, horizontal = 12.dp),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        CodeSunRobotMascot(mood = RobotMood.IDLE, size = 76.dp)
                        Text(
                            text = strings.emptyHistoryTitle,
                            style = MaterialTheme.typography.titleLarge,
                            color = colors.textPrimary,
                            textAlign = TextAlign.Center
                        )
                        Text(
                            text = strings.emptyHistoryBody,
                            style = MaterialTheme.typography.bodyMedium,
                            color = colors.textSecondary,
                            textAlign = TextAlign.Center
                        )
                    }
                }
            }
        } else {
            items(filteredItems, key = { it.id }) { item ->
                val fileExists = remember(item.filePath) { File(item.filePath).exists() }
                val isPlaying = playbackState.activeTrackId == "history_${item.id}" && playbackState.isPlaying

                GlassPanel(
                    shape = RoundedCornerShape(20.dp),
                    highlighted = isPlaying,
                    padding = PaddingValues(14.dp),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                            Box(
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .size(44.dp)
                                    .clip(CircleShape)
                                    .background(
                                        when {
                                            !fileExists -> MaterialTheme.colorScheme.error.copy(alpha = 0.14f)
                                            isPlaying -> colors.accent
                                            else -> colors.accentSoft
                                        }
                                    )
                                    .clickable(enabled = fileExists) { onPlayItem(item) },
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = when {
                                        !fileExists -> Icons.Rounded.ErrorOutline
                                        isPlaying -> Icons.Rounded.Pause
                                        else -> Icons.Rounded.PlayArrow
                                    },
                                    contentDescription = if (isPlaying) strings.pause else strings.play,
                                    tint = when {
                                        !fileExists -> MaterialTheme.colorScheme.error
                                        isPlaying -> colors.onAccent
                                        else -> colors.accent
                                    },
                                    modifier = Modifier.size(22.dp)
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
                                Text(
                                    text = "${item.languageDisplayName} · ${item.format} · ${AudioFileManager.formatDuration(item.durationMs)}",
                                    style = MaterialTheme.typography.bodySmall.copy(fontFamily = JetBrainsMonoFontFamily),
                                    color = colors.textSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            StatusPill(
                                label = if (item.sourceType == AudioHistoryEntity.SOURCE_CLONE_SAMPLE) strings.clonedTag else strings.ttsTag,
                                active = item.sourceType != AudioHistoryEntity.SOURCE_CLONE_SAMPLE,
                                color = if (item.sourceType == AudioHistoryEntity.SOURCE_CLONE_SAMPLE) colors.info else colors.accent
                            )
                        }

                        if (!fileExists) {
                            Text(
                                text = strings.missingFileWarning,
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.error
                            )
                        } else if (item.scriptText.isNotBlank()) {
                            Text(
                                text = item.scriptText,
                                style = MaterialTheme.typography.bodySmall,
                                color = colors.textSecondary,
                                maxLines = 2,
                                overflow = TextOverflow.Ellipsis
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "${AudioFileManager.formatDate(item.createdAtMs)} · ${AudioFileManager.formatBytes(item.fileSizeBytes)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                            Row {
                                IconButton(
                                    onClick = {
                                        renameTarget = item
                                        renameDraft = item.title
                                    }
                                ) {
                                    Icon(Icons.Rounded.Edit, contentDescription = strings.rename, tint = colors.textSecondary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    enabled = fileExists,
                                    onClick = { onShareItem(item) }
                                ) {
                                    Icon(Icons.Rounded.Share, contentDescription = strings.share, tint = if (fileExists) colors.textSecondary else colors.textTertiary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(
                                    enabled = fileExists,
                                    onClick = {
                                        pendingExportPath = item.filePath
                                        val safeName = item.title.replace(Regex("[^a-zA-Z0-9_-]"), "_").take(36).ifBlank { "codesun_audio" }
                                        exportLauncher.launch("$safeName.wav")
                                    }
                                ) {
                                    Icon(Icons.Rounded.Download, contentDescription = strings.export, tint = if (fileExists) colors.accent else colors.textTertiary, modifier = Modifier.size(18.dp))
                                }
                                IconButton(onClick = { deleteTarget = item }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    renameTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { renameTarget = null },
            containerColor = colors.backgroundSecondary,
            title = { Text(strings.renameProjectTitle, color = colors.textPrimary) },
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
                    onRenameItem(target, renameDraft)
                    renameTarget = null
                }) { Text(strings.save, color = colors.accent) }
            },
            dismissButton = {
                TextButton(onClick = { renameTarget = null }) { Text(strings.cancel, color = colors.textSecondary) }
            }
        )
    }

    deleteTarget?.let { target ->
        AlertDialog(
            onDismissRequest = { deleteTarget = null },
            containerColor = colors.backgroundSecondary,
            title = { Text(strings.deleteConfirmTitle, color = colors.textPrimary) },
            text = { Text(strings.deleteConfirmBody, color = colors.textSecondary) },
            confirmButton = {
                TextButton(onClick = {
                    onDeleteItem(target)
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
private fun FilterChipPill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val colors = CodeSunTheme.colors
    Surface(
        shape = RoundedCornerShape(50),
        color = if (selected) colors.accentSoft else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border),
        modifier = Modifier
            .minimumInteractiveComponentSize()
            .clip(RoundedCornerShape(50))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = if (selected) colors.accent else colors.textSecondary,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp)
        )
    }
}
