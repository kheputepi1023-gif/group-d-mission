package com.rrb.groupdmission.ui.screens.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.BarChartEntry
import com.rrb.groupdmission.ui.components.CircularProgressRing
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.HorizontalBarChart
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.subjectDisplayName
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.HomeUiState

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun HomeScreen(
    state: HomeUiState,
    onToggleGoal: (StudyGoalEntity) -> Unit,
    onNavigatePlanner: () -> Unit,
    onNavigateScienceMcq: () -> Unit,
    onNavigateMockTest: () -> Unit,
    onNavigateMistakeBook: () -> Unit,
    onNavigateRevision: () -> Unit,
    onNavigateAiMentor: () -> Unit,
    onNavigatePet: () -> Unit,
    onNavigateFormulas: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = state.preferences.languageCode == "bn"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = strings.appTitle,
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "${state.preferences.userName} • ${state.preferences.examTarget}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                StatusPill(text = strings.offlineReady, color = EmeraldPrimary)
            }
        }

        // Overall preparation hero card
        item {
            AppCard {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressRing(percent = state.overallPreparationPercent)
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = strings.overallPreparation,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            text = "${strings.studyStreak}: ${state.studyStreakDays} ${strings.tr("day(s)", "দিন")}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.primary,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = "${strings.mockAverage}: ${"%.2f".format(state.mockTestAverageNet)} (${state.mockTestsTaken} ${strings.tr("tests", "টি টেস্ট")})",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Core real-time stats grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = strings.dailyStudyTime,
                        value = "${state.dailyStudyMinutes}${strings.tr("m", "মি")}",
                        subtitle = "${strings.weeklyStudyHours}: ${"%.1f".format(state.weeklyStudyHours)}${strings.tr("h", "ঘ")}",
                        accent = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.totalMcqsSolved,
                        value = "${state.uniqueMcqsSolved}",
                        subtitle = "✓ ${state.totalCorrectMcqs}  •  ✗ ${state.totalIncorrectMcqs}",
                        accent = SubtleBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = strings.accuracy,
                        value = "${"%.1f".format(state.overallAccuracyPercent)}%",
                        subtitle = "${state.totalCorrectMcqs}/${state.totalCorrectMcqs + state.totalIncorrectMcqs} ${strings.tr("attempts", "চেষ্টা")}",
                        accent = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.todaysTargets,
                        value = "${state.completedTasksToday}/${state.todaysTargetsCount}",
                        subtitle = "${strings.pendingTasks}: ${state.pendingTasksToday}",
                        accent = if (state.pendingTasksToday > 0) AmberWarning else EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Quick Action Buttons
        item {
            SectionHeader(title = strings.quickActions)
            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                AssistChip(
                    onClick = onNavigatePlanner,
                    label = { Text(strings.tr("Study Timer & Plan", "স্টাডি টাইমার ও রুটিন")) },
                    leadingIcon = { Icon(Icons.Default.PlayArrow, null) }
                )
                AssistChip(
                    onClick = onNavigateScienceMcq,
                    label = { Text(strings.tr("Science MCQs", "বিজ্ঞান MCQ")) },
                    leadingIcon = { Icon(Icons.Default.Quiz, null) }
                )
                AssistChip(
                    onClick = onNavigateMockTest,
                    label = { Text(strings.tr("CBT Mock Test", "CBT মক টেস্ট")) },
                    leadingIcon = { Icon(Icons.Default.CheckCircle, null) }
                )
                AssistChip(
                    onClick = onNavigateMistakeBook,
                    label = { Text(strings.tr("Mistake Book", "ভুলের খাতা")) },
                    leadingIcon = { Icon(Icons.Default.ErrorOutline, null) }
                )
                AssistChip(
                    onClick = onNavigateAiMentor,
                    label = { Text(strings.tr("AI Mentor", "AI মেন্টর")) },
                    leadingIcon = { Icon(Icons.Default.AutoAwesome, null) }
                )
                AssistChip(
                    onClick = onNavigateFormulas,
                    label = { Text(strings.tr("Formulas", "সূত্র ব্যাংক")) },
                    leadingIcon = { Icon(Icons.Default.Functions, null) }
                )
                AssistChip(
                    onClick = onNavigatePet,
                    label = { Text(strings.tr("PET Tracker", "PET ফিটনেস")) },
                    leadingIcon = { Icon(Icons.Default.DirectionsRun, null) }
                )
            }
        }

        // Subject-wise completion chart
        item {
            SectionHeader(title = strings.subjectCompletion)
            Spacer(modifier = Modifier.height(6.dp))
            AppCard {
                val entries = state.subjectSummaries.map { s ->
                    val color = when (s.subjectId) {
                        SubjectId.MATHEMATICS.code -> EmeraldPrimary
                        SubjectId.REASONING.code -> SubtleBlue
                        SubjectId.SCIENCE.code -> AmberWarning
                        else -> MaterialTheme.colorScheme.primary
                    }
                    BarChartEntry(
                        label = if (isBn) s.nameBn else s.nameEn,
                        value = s.completionPercent.toFloat(),
                        color = color
                    )
                }
                HorizontalBarChart(entries = entries, maxValue = 100f)
            }
        }

        // Today's study targets
        item {
            SectionHeader(
                title = strings.todaysTargets,
                actionLabel = strings.tr("Planner", "প্ল্যানার"),
                onActionClick = onNavigatePlanner
            )
        }
        if (state.todaysGoals.isEmpty()) {
            item {
                EmptyStateCard(
                    icon = Icons.Outlined.RadioButtonUnchecked,
                    title = strings.tr("No Targets for Today", "আজকের জন্য কোনো টার্গেট নেই"),
                    message = strings.tr(
                        "Open Study Planner to create tasks or generate a shift-based study schedule.",
                        "টাস্ক যোগ করতে বা শিফট অনুযায়ী রুটিন বানাতে স্টাডি প্ল্যানার খুলুন।"
                    )
                )
            }
        } else {
            items(state.todaysGoals, key = { it.id }) { goal ->
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = goal.isCompleted,
                            onCheckedChange = { onToggleGoal(goal) }
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = goal.title,
                                style = MaterialTheme.typography.bodyLarge,
                                fontWeight = FontWeight.Medium
                            )
                            Text(
                                text = buildString {
                                    append(subjectDisplayName(goal.subjectId, isBn))
                                    append(" • ${goal.plannedMinutes} min")
                                    if (goal.startTimeLabel.isNotBlank()) {
                                        append(" • ${goal.startTimeLabel}-${goal.endTimeLabel}")
                                    }
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        // Upcoming Revisions
        item {
            SectionHeader(
                title = "${strings.upcomingRevisions} (${state.overdueRevisionsCount} ${strings.tr("overdue", "বকেয়া")})",
                actionLabel = strings.tr("Open", "খুলুন"),
                onActionClick = onNavigateRevision
            )
            Spacer(modifier = Modifier.height(6.dp))
            if (state.upcomingRevisions.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.Schedule,
                    title = strings.tr("No Pending Revisions", "কোনো বাকি রিভিশন নেই"),
                    message = strings.tr(
                        "Revisions appear automatically as you practice chapters or schedule them manually.",
                        "অধ্যায় অনুশীলন করলে বা ম্যানুয়ালি সেট করলে এখানে রিভিশন দেখাবে।"
                    )
                )
            } else {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.upcomingRevisions.forEach { rev ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(rev.chapterName, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${subjectDisplayName(rev.subjectId, isBn)} • D${rev.intervalDays}",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = rev.scheduledDate,
                                    color = if (rev.scheduledDate < java.time.LocalDate.now().toString()) CoralError else SubtleBlue
                                )
                            }
                        }
                    }
                }
            }
        }

        // Weakest Chapters
        item {
            SectionHeader(title = strings.weakestChapters)
            Spacer(modifier = Modifier.height(6.dp))
            if (state.weakestChapters.isEmpty()) {
                EmptyStateCard(
                    icon = Icons.Default.ErrorOutline,
                    title = strings.tr("No Weak Chapters Flagged", "কোনো দুর্বল অধ্যায় চিহ্নিত হয়নি"),
                    message = strings.noDataYet
                )
            } else {
                AppCard {
                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        state.weakestChapters.forEach { ch ->
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(if (isBn) ch.nameBn else ch.nameEn, fontWeight = FontWeight.SemiBold)
                                    Text(
                                        text = "${subjectDisplayName(ch.subjectId, isBn)} • ${ch.questionsSolved} Qs",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = "${"%.0f".format(ch.accuracyPercent)}% acc",
                                    color = if (ch.accuracyPercent < 60f) CoralError else AmberWarning
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
