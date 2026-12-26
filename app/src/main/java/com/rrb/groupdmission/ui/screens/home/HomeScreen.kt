package com.rrb.groupdmission.ui.screens.home

import androidx.compose.foundation.background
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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Biotech
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material.icons.filled.LocalFireDepartment
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Quiz
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.TrendingUp
import androidx.compose.material.icons.outlined.RadioButtonUnchecked
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.BarChartEntry
import com.rrb.groupdmission.ui.components.CircularProgressRing
import com.rrb.groupdmission.ui.components.EdTechGridCard
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.GradientActionButton
import com.rrb.groupdmission.ui.components.GradientHeroCard
import com.rrb.groupdmission.ui.components.HorizontalBarChart
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.subjectDisplayName
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.CyanVivid
import com.rrb.groupdmission.ui.theme.DeepBlue
import com.rrb.groupdmission.ui.theme.EmeraldDark
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.GoldVivid
import com.rrb.groupdmission.ui.theme.IndigoVivid
import com.rrb.groupdmission.ui.theme.OrangeVivid
import com.rrb.groupdmission.ui.theme.RoseVivid
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.theme.TealVivid
import com.rrb.groupdmission.ui.theme.VioletVivid
import com.rrb.groupdmission.ui.viewmodel.HomeUiState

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
    val initial = state.preferences.userName.firstOrNull()?.uppercaseChar()?.toString() ?: "A"

    LazyColumn(
        modifier = Modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Colorful Profile Header
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(CircleShape)
                            .background(Brush.linearGradient(listOf(IndigoVivid, VioletVivid, EmeraldPrimary))),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = initial,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column {
                        Text(
                            text = strings.appTitle,
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.ExtraBold,
                            color = MaterialTheme.colorScheme.onBackground
                        )
                        Text(
                            text = "${state.preferences.userName} • ${state.preferences.examTarget}",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
                StatusPill(
                    text = "${state.studyStreakDays} ${strings.tr("day", "দিন")}",
                    color = OrangeVivid
                )
            }
        }

        // Vibrant EdTech Gradient Hero Card
        item {
            GradientHeroCard(
                gradientColors = listOf(IndigoVivid, DeepBlue, TealVivid)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    CircularProgressRing(
                        percent = state.overallPreparationPercent,
                        size = 104.dp,
                        strokeWidth = 10.dp,
                        arcColors = listOf(GoldVivid, EmeraldPrimary, Color.White),
                        trackColor = Color.White.copy(alpha = 0.22f),
                        textColor = Color.White
                    )
                    Spacer(modifier = Modifier.width(16.dp))
                    Column(
                        modifier = Modifier.weight(1f),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Surface(
                            color = Color.White.copy(alpha = 0.18f),
                            shape = MaterialTheme.shapes.small
                        ) {
                            Text(
                                text = strings.offlineReady,
                                color = Color.White,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                            )
                        }
                        Text(
                            text = strings.overallPreparation,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.White
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(
                                Icons.Default.LocalFireDepartment,
                                contentDescription = null,
                                tint = GoldVivid,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "${strings.studyStreak}: ${state.studyStreakDays} ${strings.tr("day(s)", "দিন")}",
                                style = MaterialTheme.typography.bodyMedium,
                                color = Color.White.copy(alpha = 0.95f),
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                        Text(
                            text = "${strings.mockAverage}: ${"%.2f".format(state.mockTestAverageNet)} (${state.mockTestsTaken} ${strings.tr("tests", "টি টেস্ট")})",
                            style = MaterialTheme.typography.labelMedium,
                            color = Color.White.copy(alpha = 0.85f)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(14.dp))
                GradientActionButton(
                    text = strings.tr("Start Today's Study Session", "আজকের পড়াশোনা শুরু করুন"),
                    gradientColors = listOf(EmeraldPrimary, TealVivid),
                    icon = Icons.Default.PlayArrow,
                    onClick = onNavigatePlanner,
                    modifier = Modifier.fillMaxWidth()
                )
            }
        }

        // Colorful 2x2 Metrics Grid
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
                        icon = Icons.Default.Timer,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.totalMcqsSolved,
                        value = "${state.uniqueMcqsSolved}",
                        subtitle = "✓ ${state.totalCorrectMcqs}  •  ✗ ${state.totalIncorrectMcqs}",
                        accent = SubtleBlue,
                        icon = Icons.Default.Quiz,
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
                        accent = VioletVivid,
                        icon = Icons.Default.TrendingUp,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.todaysTargets,
                        value = "${state.completedTasksToday}/${state.todaysTargetsCount}",
                        subtitle = "${strings.pendingTasks}: ${state.pendingTasksToday}",
                        accent = if (state.pendingTasksToday > 0) OrangeVivid else EmeraldPrimary,
                        icon = Icons.Default.CheckCircle,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // 2-Column Colorful EdTech Quick Actions Grid
        item {
            SectionHeader(title = strings.quickActions)
            Spacer(modifier = Modifier.height(10.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EdTechGridCard(
                        title = strings.tr("Science 9000 MCQ", "বিজ্ঞান ৯০০০ MCQ"),
                        subtitle = strings.tr("Physics, Chem & Bio", "পদার্থ, রসায়ন ও জীব"),
                        badgeText = strings.tr("Practice", "অনুশীলন"),
                        icon = Icons.Default.Biotech,
                        gradientColors = listOf(TealVivid, EmeraldDark),
                        onClick = onNavigateScienceMcq,
                        modifier = Modifier.weight(1f)
                    )
                    EdTechGridCard(
                        title = strings.tr("CBT Mock Test", "CBT মক টেস্ট"),
                        subtitle = strings.tr("100Q • 90m • -1/3", "১০০ প্রশ্ন • ৯০ মি"),
                        badgeText = "${state.mockTestsTaken}",
                        icon = Icons.Default.CheckCircle,
                        gradientColors = listOf(IndigoVivid, DeepBlue),
                        onClick = onNavigateMockTest,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EdTechGridCard(
                        title = strings.tr("Mistake Book", "ভুলের খাতা"),
                        subtitle = strings.tr("C/F/S/Q/M Review", "ভুল বিশ্লেষণ ও টেস্ট"),
                        badgeText = strings.tr("Fix", "সংশোধন"),
                        icon = Icons.Default.ErrorOutline,
                        gradientColors = listOf(RoseVivid, CoralError),
                        onClick = onNavigateMistakeBook,
                        modifier = Modifier.weight(1f)
                    )
                    EdTechGridCard(
                        title = strings.tr("AI Study Mentor", "AI স্টাডি মেন্টর"),
                        subtitle = strings.tr("Smart Strategy", "ব্যক্তিগত গাইড"),
                        badgeText = "AI",
                        icon = Icons.Default.AutoAwesome,
                        gradientColors = listOf(VioletVivid, IndigoVivid),
                        onClick = onNavigateAiMentor,
                        modifier = Modifier.weight(1f)
                    )
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    EdTechGridCard(
                        title = strings.tr("Formula Bank", "সূত্র ও নোটস"),
                        subtitle = strings.tr("7 Note Sections", "৭টি বিভাগ ও বুকমার্ক"),
                        badgeText = strings.tr("Notes", "নোটস"),
                        icon = Icons.Default.Functions,
                        gradientColors = listOf(AmberWarning, OrangeVivid),
                        onClick = onNavigateFormulas,
                        modifier = Modifier.weight(1f)
                    )
                    EdTechGridCard(
                        title = strings.tr("PET Fitness", "PET ফিটনেস"),
                        subtitle = strings.tr("1000m Run & Carry", "১০০০ মি দৌড় ও ওজন"),
                        badgeText = "PET",
                        icon = Icons.Default.DirectionsRun,
                        gradientColors = listOf(CyanVivid, SubtleBlue),
                        onClick = onNavigatePet,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        // Subject-wise completion chart
        item {
            SectionHeader(title = strings.subjectCompletion)
            Spacer(modifier = Modifier.height(8.dp))
            AppCard(accentColor = IndigoVivid) {
                val entries = state.subjectSummaries.map { s ->
                    val color = when (s.subjectId) {
                        SubjectId.MATHEMATICS.code -> EmeraldPrimary
                        SubjectId.REASONING.code -> IndigoVivid
                        SubjectId.SCIENCE.code -> OrangeVivid
                        else -> RoseVivid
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
                AppCard(accentColor = if (goal.isCompleted) EmeraldPrimary else AmberWarning) {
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
                                fontWeight = FontWeight.SemiBold
                            )
                            Text(
                                text = buildString {
                                    append(subjectDisplayName(goal.subjectId, isBn))
                                    append(" • ${goal.plannedMinutes} ${strings.tr("min", "মি")}")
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
                AppCard(accentColor = SubtleBlue) {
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
                AppCard(accentColor = RoseVivid) {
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
                                        text = "${subjectDisplayName(ch.subjectId, isBn)} • ${ch.questionsSolved} Q",
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                StatusPill(
                                    text = "${"%.0f".format(ch.accuracyPercent)}%",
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
