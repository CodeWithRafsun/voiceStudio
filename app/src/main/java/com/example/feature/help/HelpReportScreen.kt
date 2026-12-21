package com.example.feature.help

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.example.core.audio.AudioFileManager
import com.example.core.database.UserReportEntity
import com.example.core.design.GlassPanel
import com.example.core.design.SectionHeader
import com.example.core.design.StatusPill
import com.example.core.design.StudioPrimaryButton
import com.example.core.i18n.LocalStrings
import com.example.feature.home.studioTextFieldColors
import com.example.ui.theme.CodeSunTheme

private data class GuideItem(val title: String, val body: String)

@Composable
fun HelpReportScreen(
    reports: List<UserReportEntity>,
    bottomContentPadding: Dp,
    onSaveReport: (category: String, summary: String, details: String) -> Unit,
    onDeleteReport: (Long) -> Unit
) {
    val colors = CodeSunTheme.colors
    val strings = LocalStrings.current

    var selectedTab by remember { mutableIntStateOf(0) } // 0 = Guides, 1 = Report
    var expandedIndex by remember { mutableIntStateOf(0) }

    val categories = remember(strings) {
        listOf(strings.reportBug, strings.reportFeature, strings.reportAudioFailure, strings.reportFeedback)
    }
    var selectedCategory by remember(strings) { mutableStateOf(categories.first()) }
    var summary by remember { mutableStateOf("") }
    var details by remember { mutableStateOf("") }

    val guides = remember(strings) {
        if (strings.isBangla) {
            listOf(
                GuideItem("শুরু করার নির্দেশিকা", "কোনো অ্যাকাউন্ট ছাড়াই সরাসরি হোম স্ক্রিন থেকে লেখা টাইপ করে ভয়েস তৈরি করুন। সব অডিও আপনার ডিভাইসে লোকালি সংরক্ষিত হয়।"),
                GuideItem("ভয়েস তৈরি করার নিয়ম", "টেক্সট বক্সে ইংরেজি বা বাংলা লেখা দিন, ভাষা ও ভয়েস বেছে নিন, গতি ও পিচ ঠিক করুন, এরপর 'ভয়েস তৈরি করুন'-এ ট্যাপ করুন।"),
                GuideItem("ভয়েস ক্লোনিং ল্যাব", "প্রথমে মালিকানা সম্মতি নিশ্চিত করুন, তারপর মাইক্রোফোন দিয়ে রেকর্ড করুন বা ফাইল ইমপোর্ট করুন। নিউরাল ক্লোনিং রানটাইম ইনস্টল না থাকলে সেটি পরিষ্কারভাবে দেখানো হয়।"),
                GuideItem("অফলাইন মোড ও সমর্থিত ভাষা", "হোম স্ক্রিনে 'ভয়েস প্যাক ইনস্টল করুন'-এ ট্যাপ করে আপনার ডিভাইসের অ্যান্ড্রয়েড TTS প্যাক ডাউনলোড করলে ইন্টারনেট ছাড়াই ভয়েস তৈরি করা যাবে।"),
                GuideItem("অডিও এক্সপোর্ট ও শেয়ার", "ইতিহাস ট্যাবে প্রতিটি ট্র্যাকের পাশে এক্সপোর্ট (WAV) এবং শেয়ার বাটন রয়েছে, যা কোনো অতিরিক্ত স্টোরেজ অনুমতি ছাড়াই কাজ করে।"),
                GuideItem("সমস্যা সমাধান ও FAQ", "যদি কোনো ভাষা কাজ না করে, ডিভাইসের সেটিংস > Text-to-Speech থেকে ওই ভাষার ভয়েস প্যাক ইনস্টল করুন। ফাইল মুছে গেলে ইতিহাস থেকেও পরিষ্কার করতে পারবেন।")
            )
        } else {
            listOf(
                GuideItem("Getting Started", "Start right away without creating an account. CodeSun Voice Studio runs privately on your device using Android's Text-to-Speech engine."),
                GuideItem("How to Generate Voice", "Type or paste your script on Home, choose a language and installed voice, tune Speed and Pitch sliders, tap Preview to listen instantly, or Generate Voice to save a WAV file."),
                GuideItem("How to Use Voice Clone Lab", "Confirm the mandatory voice ownership consent box first. Then record a 10–30 second reference PCM WAV sample or import an audio file via the System File Picker."),
                GuideItem("Supported Languages & Offline Mode", "Languages displayed on Home are queried directly from your installed TTS engine. Tap 'Install Voice Packs' to download offline Bangla, English, Hindi, Arabic, and other voice packs."),
                GuideItem("Audio Export Guide", "In History, tap the download icon to export a lossless WAV file anywhere using Android's System File Picker, or tap Share to send audio securely to other apps."),
                GuideItem("Troubleshooting & FAQ", "If synthesis fails for a specific language, verify its voice data is installed under Android TTS settings. Audio files stay inside app storage until you export or delete them.")
            )
        }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 12.dp, bottom = bottomContentPadding),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Column {
                Text(strings.helpTitle, style = MaterialTheme.typography.headlineLarge, color = colors.textPrimary)
                Spacer(modifier = Modifier.height(4.dp))
                Text(strings.helpSubtitle, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
            }
        }

        // Two-tab segmented toggle
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                HelpTabPill(strings.guidesTab, selectedTab == 0, Modifier.weight(1f), "help_tab_guides") { selectedTab = 0 }
                HelpTabPill(strings.reportTab, selectedTab == 1, Modifier.weight(1f), "help_tab_report") { selectedTab = 1 }
            }
        }

        if (selectedTab == 0) {
            items(guides.indices.toList()) { idx ->
                val item = guides[idx]
                val expanded = expandedIndex == idx
                GlassPanel(
                    shape = RoundedCornerShape(18.dp),
                    highlighted = expanded,
                    padding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { expandedIndex = if (expanded) -1 else idx }
                ) {
                    Column {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = item.title,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                                color = if (expanded) colors.accent else colors.textPrimary,
                                modifier = Modifier.weight(1f)
                            )
                            Icon(
                                imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                                contentDescription = null,
                                tint = colors.textSecondary
                            )
                        }
                        AnimatedVisibility(visible = expanded) {
                            Text(
                                text = item.body,
                                style = MaterialTheme.typography.bodyMedium,
                                color = colors.textSecondary,
                                modifier = Modifier.padding(top = 10.dp)
                            )
                        }
                    }
                }
            }
        } else {
            // Report submission form
            item {
                GlassPanel(shape = RoundedCornerShape(22.dp), modifier = Modifier.fillMaxWidth()) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Text(strings.reportCategoryLabel, style = MaterialTheme.typography.labelLarge, color = colors.textPrimary)
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            categories.forEach { cat ->
                                val selected = selectedCategory == cat
                                Surface(
                                    shape = RoundedCornerShape(50),
                                    color = if (selected) colors.accentSoft else colors.backgroundSecondary,
                                    border = BorderStroke(1.dp, if (selected) colors.accent else colors.border),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(50))
                                        .clickable { selectedCategory = cat }
                                ) {
                                    Text(
                                        text = cat,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = if (selected) colors.accent else colors.textSecondary,
                                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                                    )
                                }
                            }
                        }

                        OutlinedTextField(
                            value = summary,
                            onValueChange = { summary = it },
                            placeholder = { Text(strings.reportSummaryHint, color = colors.textTertiary) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_summary_input")
                        )

                        OutlinedTextField(
                            value = details,
                            onValueChange = { details = it },
                            placeholder = { Text(strings.reportDetailsHint, color = colors.textTertiary) },
                            minLines = 3,
                            maxLines = 6,
                            shape = RoundedCornerShape(14.dp),
                            colors = studioTextFieldColors(),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("report_details_input")
                        )

                        Text(strings.localStorageNotice, style = MaterialTheme.typography.bodySmall, color = colors.textTertiary)

                        StudioPrimaryButton(
                            text = strings.submitReport,
                            icon = Icons.Rounded.Save,
                            onClick = {
                                onSaveReport(selectedCategory, summary, details)
                                summary = ""
                                details = ""
                            },
                            testTag = "report_submit_button",
                            modifier = Modifier.fillMaxWidth()
                        )
                    }
                }
            }

            item {
                SectionHeader(title = strings.savedReportsTitle)
            }

            if (reports.isEmpty()) {
                item {
                    GlassPanel(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Text(strings.noReportsYet, style = MaterialTheme.typography.bodyMedium, color = colors.textSecondary)
                    }
                }
            } else {
                items(reports, key = { it.id }) { report ->
                    GlassPanel(shape = RoundedCornerShape(18.dp), modifier = Modifier.fillMaxWidth()) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                StatusPill(label = report.category, active = true, color = colors.info)
                                IconButton(onClick = { onDeleteReport(report.id) }) {
                                    Icon(Icons.Rounded.Delete, contentDescription = strings.delete, tint = MaterialTheme.colorScheme.error, modifier = Modifier.size(18.dp))
                                }
                            }
                            Text(report.summary, style = MaterialTheme.typography.titleSmall, color = colors.textPrimary)
                            if (report.details.isNotBlank()) {
                                Text(report.details, style = MaterialTheme.typography.bodySmall, color = colors.textSecondary)
                            }
                            Text(
                                "${AudioFileManager.formatDate(report.createdAtMs)} · ${report.deviceInfo}",
                                style = MaterialTheme.typography.labelSmall,
                                color = colors.textTertiary
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HelpTabPill(
    label: String,
    selected: Boolean,
    modifier: Modifier = Modifier,
    testTag: String,
    onClick: () -> Unit
) {
    val colors = CodeSunTheme.colors
    Surface(
        modifier = modifier
            .testTag(testTag)
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(16.dp),
        color = if (selected) colors.accentSoft else colors.surface,
        border = BorderStroke(1.dp, if (selected) colors.accent else colors.border)
    ) {
        Row(
            modifier = Modifier.padding(vertical = 12.dp, horizontal = 12.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                color = if (selected) colors.accent else colors.textSecondary
            )
        }
    }
}
