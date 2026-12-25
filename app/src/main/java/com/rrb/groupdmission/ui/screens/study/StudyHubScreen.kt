package com.rrb.groupdmission.ui.screens.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Calculate
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.MenuBook
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Psychology
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.StudyUiState

@Composable
fun StudyHubScreen(
    state: StudyUiState,
    onToggleTimer: () -> Unit,
    onStopAndSaveTimer: () -> Unit,
    onOpenSyllabus: () -> Unit,
    onOpenPlanner: () -> Unit,
    onOpenMathTracker: () -> Unit,
    onOpenReasoningTracker: () -> Unit,
    onOpenFormulaBank: () -> Unit
) {
    val strings = LocalAppStrings.current
    val totalChapters = state.chapters.size
    val completedChapters = state.chapters.count { it.completionPercent >= 90 }
    val pendingGoals = state.goals.count { !it.isCompleted }

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = strings.navStudy,
                style = MaterialTheme.typography.headlineMedium
            )
            Text(
                text = strings.tr(
                    "$completedChapters / $totalChapters chapters mastered • $pendingGoals pending targets",
                    "$completedChapters / $totalChapters টি অধ্যায় সম্পন্ন • $pendingGoals টি টার্গেট বাকি"
                ),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        // Quick Study Timer Bar
        item {
            val mins = state.timerElapsedSeconds / 60
            val secs = state.timerElapsedSeconds % 60
            AppCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.tr("Quick Study Timer", "কুইক স্টাডি টাইমার"),
                            style = MaterialTheme.typography.titleMedium
                        )
                        Text(
                            text = "%02d:%02d • %s".format(mins, secs, state.timerSubjectId),
                            style = MaterialTheme.typography.headlineMedium,
                            color = EmeraldPrimary
                        )
                    }
                    Row {
                        IconButton(onClick = onToggleTimer) {
                            Icon(
                                imageVector = if (state.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                                contentDescription = "Start/Pause"
                            )
                        }
                        if (state.timerElapsedSeconds > 0) {
                            IconButton(onClick = onStopAndSaveTimer) {
                                Icon(Icons.Default.Stop, contentDescription = "Stop & Save")
                            }
                        }
                    }
                }
            }
        }

        item {
            HubNavCard(
                icon = Icons.Default.MenuBook,
                title = strings.syllabusTitle,
                subtitle = strings.tr(
                    "4 Subjects • $totalChapters official & custom chapters with strict completion checks",
                    "৪টি বিষয় • $totalChapters টি অফিসিয়াল ও কাস্টম অধ্যায়"
                ),
                badge = "${state.chapters.map { it.completionPercent }.average().takeIf { !it.isNaN() }?.toInt() ?: 0}%",
                onClick = onOpenSyllabus
            )
        }
        item {
            HubNavCard(
                icon = Icons.Default.CalendarMonth,
                title = strings.plannerTitle,
                subtitle = strings.tr(
                    "Daily/Weekly/Monthly targets, Morning/Evening/Night shifts, Calendar & Productivity",
                    "দৈনিক/সাপ্তাহিক/মাসিক টার্গেট, সকাল/বিকেল/রাত শিফট ও ক্যালেন্ডার"
                ),
                badge = "$pendingGoals ${strings.tr("open", "বাকি")}",
                onClick = onOpenPlanner
            )
        }
        item {
            HubNavCard(
                icon = Icons.Default.Calculate,
                title = strings.mathTrackerTitle,
                subtitle = strings.tr(
                    "26 chapters • Accuracy, avg solving time, formula revision & PYQ progress",
                    "২৬টি অধ্যায় • সঠিকতা, গড় সময়, সূত্র রিভিশন ও PYQ অগ্রগতি"
                ),
                badge = "${state.chapters.count { it.subjectId == "MATHEMATICS" }} ${strings.tr("ch", "অধ্যায়")}",
                onClick = onOpenMathTracker
            )
        }
        item {
            HubNavCard(
                icon = Icons.Default.Psychology,
                title = strings.reasoningTrackerTitle,
                subtitle = strings.tr(
                    "20 chapters • Chapter-wise statistics & practice history",
                    "২০টি অধ্যায় • অধ্যায়ভিত্তিক পরিসংখ্যান ও অনুশীলনের ইতিহাস"
                ),
                badge = "${state.chapters.count { it.subjectId == "REASONING" }} ${strings.tr("ch", "অধ্যায়")}",
                onClick = onOpenReasoningTracker
            )
        }
        item {
            HubNavCard(
                icon = Icons.Default.Functions,
                title = strings.formulaBankTitle,
                subtitle = strings.tr(
                    "7 searchable sections • Bookmarks, math symbols & Bengali notes",
                    "৭টি সার্চযোগ্য বিভাগ • বুকমার্ক, গাণিতিক চিহ্ন ও বাংলা নোটস"
                ),
                badge = "${state.notes.size} ${strings.tr("notes", "নোটস")}",
                onClick = onOpenFormulaBank
            )
        }
    }
}

@Composable
private fun HubNavCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String,
    onClick: () -> Unit
) {
    AppCard(onClick = onClick) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary
            )
            Spacer(modifier = Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(2.dp))
                Text(subtitle, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(modifier = Modifier.width(8.dp))
            StatusPill(text = badge, color = SubtleBlue)
        }
    }
}
