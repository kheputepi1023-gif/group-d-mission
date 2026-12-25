package com.rrb.groupdmission.ui.screens.study

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Pause
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Stop
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.data.local.entity.WorkShift
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.components.subjectDisplayName
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.StudyUiState
import java.time.LocalDate
import java.time.temporal.WeekFields
import java.util.Locale

@Composable
fun PlannerScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onSetTimerSubject: (String) -> Unit,
    onToggleTimer: () -> Unit,
    onStopAndSaveTimer: () -> Unit,
    onAddGoal: (GoalScope, String, String, String, Int, String, String) -> Unit,
    onUpdateGoal: (StudyGoalEntity) -> Unit,
    onToggleGoal: (StudyGoalEntity) -> Unit,
    onDeleteGoal: (StudyGoalEntity) -> Unit,
    onGenerateShiftSchedule: (LocalDate, WorkShift, Float, Float) -> Unit,
    onLogManualSession: (String, String, String, Int, String) -> Unit,
    onDeleteSession: (StudySessionEntity) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = state.preferences.languageCode == "bn"
    val today = remember { LocalDate.now() }
    var selectedDate by remember { mutableStateOf(today) }
    var selectedScope by remember { mutableStateOf(GoalScope.DAILY) }
    var showAddGoalDialog by remember { mutableStateOf(false) }
    var showLogSessionDialog by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<StudyGoalEntity?>(null) }

    var selectedShift by remember(state.preferences.workShift) { mutableStateOf(state.preferences.workShift) }
    var studyHours by remember(state.preferences.dailyStudyHours) { mutableFloatStateOf(state.preferences.dailyStudyHours) }
    var sleepHours by remember(state.preferences.sleepHours) { mutableFloatStateOf(state.preferences.sleepHours) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val activeDateKey = when (selectedScope) {
        GoalScope.DAILY -> selectedDate.toString()
        GoalScope.WEEKLY -> {
            val weekNum = selectedDate.get(WeekFields.of(Locale.getDefault()).weekOfWeekBasedYear())
            "${selectedDate.year}-W%02d".format(weekNum)
        }
        GoalScope.MONTHLY -> "%04d-%02d".format(selectedDate.year, selectedDate.monthValue)
    }

    val scopedGoals = state.goals.filter { it.scope == selectedScope && it.dateKey == activeDateKey }
    val daySessions = state.sessions.filter { it.dateKey == selectedDate.toString() }
    val dayPlannedMinutes = scopedGoals.sumOf { it.plannedMinutes }
    val dayActualMinutes = daySessions.sumOf { it.durationMinutes }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.plannerTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddGoalDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Target")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Study Timer Card
            item {
                val mins = state.timerElapsedSeconds / 60
                val secs = state.timerElapsedSeconds % 60
                AppCard {
                    Text(strings.tr("Live Study Timer", "লাইভ স্টাডি টাইমার"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(SubjectId.entries) { subj ->
                            FilterChip(
                                selected = state.timerSubjectId == subj.code,
                                onClick = { onSetTimerSubject(subj.code) },
                                label = { Text(subjectDisplayName(subj.code, isBn)) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "%02d:%02d".format(mins, secs),
                            style = MaterialTheme.typography.headlineMedium,
                            color = EmeraldPrimary
                        )
                        Row {
                            Button(onClick = onToggleTimer) {
                                Icon(if (state.timerRunning) Icons.Default.Pause else Icons.Default.PlayArrow, null)
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(if (state.timerRunning) strings.tr("Pause", "বিরতি") else strings.tr("Start", "শুরু"))
                            }
                            if (state.timerElapsedSeconds > 0) {
                                Spacer(modifier = Modifier.width(8.dp))
                                OutlinedButton(onClick = onStopAndSaveTimer) {
                                    Icon(Icons.Default.Stop, null)
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(strings.save)
                                }
                            }
                        }
                    }
                }
            }

            // 7-day Study Calendar strip
            item {
                SectionHeader(title = strings.tr("Study Calendar & Daily Report", "স্টাডি ক্যালেন্ডার ও দৈনিক রিপোর্ট"))
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items((-3..3).map { today.plusDays(it.toLong()) }) { date ->
                        val isSel = date == selectedDate
                        val hasStudy = state.sessions.any { it.dateKey == date.toString() }
                        FilterChip(
                            selected = isSel,
                            onClick = { selectedDate = date },
                            label = {
                                Text(
                                    text = "${date.dayOfMonth}/${date.monthValue}" + if (hasStudy) " •" else ""
                                )
                            }
                        )
                    }
                }
                Spacer(modifier = Modifier.height(6.dp))
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.tr("Report for $selectedDate", "$selectedDate এর রিপোর্ট"), fontWeight = FontWeight.SemiBold)
                            Text(
                                text = strings.tr(
                                    "Planned: ${dayPlannedMinutes}m • Actual Studied: ${dayActualMinutes}m",
                                    "পরিকল্পিত: ${dayPlannedMinutes} মি • প্রকৃত পড়া: ${dayActualMinutes} মি"
                                ),
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = { showLogSessionDialog = true }) {
                            Text(strings.tr("Log Time", "সময় যোগ"))
                        }
                    }
                }
            }

            // Work-Shift Schedule Generator
            item {
                AppCard {
                    Text(
                        text = strings.tr("Work-Shift Smart Schedule Generator", "কাজের শিফট অনুযায়ী স্মার্ট রুটিন"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        items(WorkShift.entries) { shift ->
                            val label = when (shift) {
                                WorkShift.MORNING_SHIFT -> strings.tr("Morning (7AM–3PM)", "সকাল (৭টা–৩টা)")
                                WorkShift.EVENING_SHIFT -> strings.tr("Evening (3PM–11PM)", "বিকেল (৩টা–১১টা)")
                                WorkShift.NIGHT_SHIFT -> strings.tr("Night (11PM–7AM)", "রাত (১১টা–৭টা)")
                            }
                            FilterChip(
                                selected = selectedShift == shift,
                                onClick = { selectedShift = shift },
                                label = { Text(label) }
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("${strings.tr("Target Study Hours", "দৈনিক পড়ার লক্ষ্য")}: ${"%.1f".format(studyHours)} ${strings.tr("h/day", "ঘণ্টা")}")
                    Slider(value = studyHours, onValueChange = { studyHours = it }, valueRange = 1f..8f, steps = 13)
                    Text("${strings.tr("Sleep Window", "ঘুমের সময়")}: ${"%.1f".format(sleepHours)} ${strings.tr("h/day", "ঘণ্টা")}")
                    Slider(value = sleepHours, onValueChange = { sleepHours = it }, valueRange = 6f..9.5f, steps = 6)
                    Button(
                        onClick = { onGenerateShiftSchedule(selectedDate, selectedShift, sleepHours, studyHours) },
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Icon(Icons.Default.AutoAwesome, null)
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.tr("Generate Realistic Schedule for $selectedDate", "$selectedDate এর জন্য রুটিন তৈরি করুন"))
                    }
                }
            }

            // Scope filter (Daily / Weekly / Monthly)
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoalScope.entries.forEach { scope ->
                        FilterChip(
                            selected = selectedScope == scope,
                            onClick = { selectedScope = scope },
                            label = { Text(scope.name) }
                        )
                    }
                }
                Text(
                    text = "Period: $activeDateKey (${scopedGoals.count { it.isCompleted }}/${scopedGoals.size} done)",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            items(scopedGoals, key = { it.id }) { goal ->
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(checked = goal.isCompleted, onCheckedChange = { onToggleGoal(goal) })
                        Column(modifier = Modifier.weight(1f)) {
                            Text(goal.title, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${subjectDisplayName(goal.subjectId, isBn)} • ${goal.plannedMinutes}m" +
                                    if (goal.startTimeLabel.isNotBlank()) " • ${goal.startTimeLabel}–${goal.endTimeLabel}" else "",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (goal.isShiftSuggested) {
                                Spacer(modifier = Modifier.height(2.dp))
                                StatusPill(text = "Shift Suggested (Editable)", color = SubtleBlue)
                            }
                        }
                        IconButton(onClick = { editingGoal = goal }) {
                            Icon(Icons.Default.Edit, contentDescription = "Edit task")
                        }
                        IconButton(onClick = { onDeleteGoal(goal) }) {
                            Icon(Icons.Default.Delete, contentDescription = "Delete task")
                        }
                    }
                }
            }

            // Study History for selected day
            item {
                SectionHeader(title = "Study History ($selectedDate)")
            }
            items(daySessions, key = { it.id }) { sess ->
                AppCard {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(sess.chapterName.ifBlank { sess.subjectId }, fontWeight = FontWeight.SemiBold)
                            Text(
                                text = "${subjectDisplayName(sess.subjectId, isBn)} • ${sess.durationMinutes} min • ${sess.notes}",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        IconButton(onClick = { onDeleteSession(sess) }) {
                            Icon(Icons.Default.Delete, null)
                        }
                    }
                }
            }
        }
    }

    if (showAddGoalDialog) {
        GoalDialog(
            titleLabel = "Add ${selectedScope.name} Target",
            initialGoal = null,
            onDismiss = { showAddGoalDialog = false },
            onConfirm = { subj, title, mins, start, end ->
                onAddGoal(selectedScope, activeDateKey, subj, title, mins, start, end)
                showAddGoalDialog = false
            }
        )
    }

    editingGoal?.let { existing ->
        GoalDialog(
            titleLabel = "Edit Target",
            initialGoal = existing,
            onDismiss = { editingGoal = null },
            onConfirm = { subj, title, mins, start, end ->
                onUpdateGoal(
                    existing.copy(
                        subjectId = subj,
                        title = title,
                        plannedMinutes = mins,
                        startTimeLabel = start,
                        endTimeLabel = end
                    )
                )
                editingGoal = null
            }
        )
    }

    if (showLogSessionDialog) {
        LogStudySessionDialog(
            dateKey = selectedDate.toString(),
            onDismiss = { showLogSessionDialog = false },
            onSave = { subj, chName, mins, notes ->
                onLogManualSession(selectedDate.toString(), subj, chName, mins, notes)
                showLogSessionDialog = false
            }
        )
    }
}

@Composable
private fun GoalDialog(
    titleLabel: String,
    initialGoal: StudyGoalEntity?,
    onDismiss: () -> Unit,
    onConfirm: (String, String, Int, String, String) -> Unit
) {
    var subject by remember { mutableStateOf(initialGoal?.subjectId ?: SubjectId.MATHEMATICS.code) }
    var title by remember { mutableStateOf(initialGoal?.title ?: "") }
    var minutes by remember { mutableStateOf((initialGoal?.plannedMinutes ?: 60).toString()) }
    var start by remember { mutableStateOf(initialGoal?.startTimeLabel ?: "") }
    var end by remember { mutableStateOf(initialGoal?.endTimeLabel ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(titleLabel) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SubjectId.entries) { s ->
                        FilterChip(
                            selected = subject == s.code,
                            onClick = { subject = s.code },
                            label = { Text(s.name.take(6)) }
                        )
                    }
                }
                OutlinedTextField(value = title, onValueChange = { title = it }, label = { Text("Task Title") })
                OutlinedTextField(value = minutes, onValueChange = { minutes = it.filter(Char::isDigit) }, label = { Text("Planned Minutes") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(value = start, onValueChange = { start = it }, label = { Text("Start (e.g. 17:00)") }, modifier = Modifier.weight(1f))
                    OutlinedTextField(value = end, onValueChange = { end = it }, label = { Text("End (18:00)") }, modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            Button(
                onClick = { onConfirm(subject, title, minutes.toIntOrNull() ?: 60, start, end) },
                enabled = title.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun LogStudySessionDialog(
    dateKey: String,
    onDismiss: () -> Unit,
    onSave: (String, String, Int, String) -> Unit
) {
    var subject by remember { mutableStateOf(SubjectId.MATHEMATICS.code) }
    var chapter by remember { mutableStateOf("") }
    var mins by remember { mutableStateOf("45") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Study Session ($dateKey)") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SubjectId.entries) { s ->
                        FilterChip(selected = subject == s.code, onClick = { subject = s.code }, label = { Text(s.name.take(6)) })
                    }
                }
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter / Topic") })
                OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit) }, label = { Text("Duration (Minutes)") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(onClick = { onSave(subject, chapter, mins.toIntOrNull() ?: 30, notes) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
