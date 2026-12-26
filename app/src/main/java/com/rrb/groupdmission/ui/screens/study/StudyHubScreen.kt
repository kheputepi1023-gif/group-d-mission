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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.ui.components.EdTechGridCard
import com.rrb.groupdmission.ui.components.GradientActionButton
import com.rrb.groupdmission.ui.components.GradientHeroCard
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CyanVivid
import com.rrb.groupdmission.ui.theme.DeepBlue
import com.rrb.groupdmission.ui.theme.EmeraldDark
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.IndigoVivid
import com.rrb.groupdmission.ui.theme.OrangeVivid
import com.rrb.groupdmission.ui.theme.RoseVivid
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.theme.TealVivid
import com.rrb.groupdmission.ui.theme.VioletVivid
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
    val avgProgress = state.chapters.map { it.completionPercent }.average().takeIf { !it.isNaN() }?.toInt() ?: 0

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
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

        // Gradient Live Study Timer Hero
        item {
            val mins = state.timerElapsedSeconds / 60
            val secs = state.timerElapsedSeconds % 60
            GradientHeroCard(
                gradientColors = listOf(EmeraldDark, TealVivid, DeepBlue)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = strings.tr("Quick Study Timer", "কুইক স্টাডি টাইমার"),
                            style = MaterialTheme.typography.titleMedium,
                            color = Color.White.copy(alpha = 0.9f)
                        )
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Text(
                            text = state.timerSubjectId,
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        GradientActionButton(
                            text = if (state.timerRunning) strings.tr("Pause", "বিরতি") else strings.tr("Start", "শুরু"),
                            icon = if (state.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow,
                            gradientColors = listOf(IndigoVivid, VioletVivid),
                            onClick = onToggleTimer
                        )
                        if (state.timerElapsedSeconds > 0) {
                            GradientActionButton(
                                text = strings.save,
                                icon = Icons.Default.Stop,
                                gradientColors = listOf(OrangeVivid, RoseVivid),
                                onClick = onStopAndSaveTimer
                            )
                        }
                    }
                }
            }
        }

        item {
            SectionHeader(title = strings.tr("Study Modules", "পড়াশোনার মডিউল"))
        }

        // 2-Column Colorful Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EdTechGridCard(
                        title = strings.syllabusTitle,
                        subtitle = strings.tr("$totalChapters chapters & progress", "$totalChapters টি অধ্যায় ও নোটস"),
                        badgeText = "$avgProgress%",
                        icon = Icons.Default.MenuBook,
                        gradientColors = listOf(IndigoVivid, DeepBlue),
                        onClick = onOpenSyllabus,
                        modifier = Modifier.weight(1f)
                    )
                    EdTechGridCard(
                        title = strings.plannerTitle,
                        subtitle = strings.tr("Shifts, goals & calendar", "শিফট রুটিন ও ক্যালেন্ডার"),
                        badgeText = "$pendingGoals ${strings.tr("open", "বাকি")}",
                        icon = Icons.Default.CalendarMonth,
                        gradientColors = listOf(EmeraldPrimary, TealVivid),
                        onClick = onOpenPlanner,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    EdTechGridCard(
                        title = strings.mathTrackerTitle,
                        subtitle = strings.tr("26 chapters & speed", "২৬টি অধ্যায় ও সূত্র"),
                        badgeText = "${state.chapters.count { it.subjectId == "MATHEMATICS" }} ${strings.tr("ch", "অধ্যায়")}",
                        icon = Icons.Default.Calculate,
                        gradientColors = listOf(CyanVivid, SubtleBlue),
                        onClick = onOpenMathTracker,
                        modifier = Modifier.weight(1f)
                    )
                    EdTechGridCard(
                        title = strings.reasoningTrackerTitle,
                        subtitle = strings.tr("20 chapters & drills", "২০টি অধ্যায় ও পরিসংখ্যান"),
                        badgeText = "${state.chapters.count { it.subjectId == "REASONING" }} ${strings.tr("ch", "অধ্যায়")}",
                        icon = Icons.Default.Psychology,
                        gradientColors = listOf(VioletVivid, RoseVivid),
                        onClick = onOpenReasoningTracker,
                        modifier = Modifier.weight(1f)
                    )
                }
                EdTechGridCard(
                    title = strings.formulaBankTitle,
                    subtitle = strings.tr(
                        "7 searchable sections • Bookmarks, math symbols & Bengali notes",
                        "৭টি সার্চযোগ্য বিভাগ • বুকমার্ক, গাণিতিক চিহ্ন ও বাংলা নোটস"
                    ),
                    badgeText = "${state.notes.size} ${strings.tr("notes", "নোটস")}",
                    icon = Icons.Default.Functions,
                    gradientColors = listOf(AmberWarning, OrangeVivid),
                    onClick = onOpenFormulaBank,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }
    }
}
