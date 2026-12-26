package com.rrb.groupdmission.ui.screens.revision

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
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Warning
import com.rrb.groupdmission.ui.components.ColorIconBadge
import com.rrb.groupdmission.ui.theme.RoseVivid
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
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
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.RevisionUiState
import kotlin.math.roundToInt

@Composable
fun RevisionHubScreen(
    state: RevisionUiState,
    onScheduleManual: (ChapterEntity, Int, String) -> Unit,
    onCompleteRevision: (RevisionEntity, Float) -> Unit,
    onDeleteRevision: (RevisionEntity) -> Unit,
    onOpenMistakeBook: () -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    var showScheduleDialog by remember { mutableStateOf(false) }
    var completingRevision by remember { mutableStateOf<RevisionEntity?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    Scaffold(
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showScheduleDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Schedule Revision")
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
            item {
                Text(strings.revisionEngineTitle, style = MaterialTheme.typography.headlineMedium)
                Text(
                    text = strings.tr(
                        "Spaced Repetition: D1 → D3 → D7 → D15 → D30 (auto-adjusted by accuracy)",
                        "স্পেসড রিপিটেশন: D1 → D3 → D7 → D15 → D30 (সঠিকতা অনুযায়ী অটো অ্যাডজাস্ট হয়)"
                    ),
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = strings.tr("Overdue", "বকেয়া"),
                        value = "${state.overdueRevisions.size}",
                        accent = CoralError,
                        icon = Icons.Default.Warning,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.tr("Due Today", "আজকের"),
                        value = "${state.dueTodayRevisions.size}",
                        accent = AmberWarning,
                        icon = Icons.Default.Schedule,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.tr("Upcoming", "আসন্ন"),
                        value = "${state.upcomingRevisions.size}",
                        accent = SubtleBlue,
                        icon = Icons.Default.EventAvailable,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            // Smart Mistake Book Entry Card
            item {
                AppCard(accentColor = RoseVivid, onClick = onOpenMistakeBook) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            ColorIconBadge(
                                icon = Icons.Default.ErrorOutline,
                                gradientColors = listOf(RoseVivid, CoralError)
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            Column {
                                Text(strings.mistakeBookTitle, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                                Text(
                                    text = strings.tr(
                                        "${state.mistakes.count { !it.isResolved }} active mistakes • ${state.repeatedMistakesCount} repeated",
                                        "${state.mistakes.count { !it.isResolved }}টি অ্যাক্টিভ ভুল • ${state.repeatedMistakesCount}টি বারবার হয়েছে"
                                    ),
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }
                        StatusPill(text = strings.tr("Open", "খুলুন"), color = CoralError)
                    }
                }
            }

            if (state.overdueRevisions.isNotEmpty()) {
                item { SectionHeader(title = "Overdue Revisions (${state.overdueRevisions.size})") }
                items(state.overdueRevisions, key = { "ov_${it.id}" }) { rev ->
                    RevisionItemCard(
                        revision = rev,
                        badgeColor = CoralError,
                        badgeLabel = "OVERDUE • ${rev.scheduledDate}",
                        onComplete = { completingRevision = rev },
                        onDelete = { onDeleteRevision(rev) }
                    )
                }
            }

            if (state.dueTodayRevisions.isNotEmpty()) {
                item { SectionHeader(title = "Due Today (${state.dueTodayRevisions.size})") }
                items(state.dueTodayRevisions, key = { "dt_${it.id}" }) { rev ->
                    RevisionItemCard(
                        revision = rev,
                        badgeColor = AmberWarning,
                        badgeLabel = "DUE TODAY • D${rev.intervalDays}",
                        onComplete = { completingRevision = rev },
                        onDelete = { onDeleteRevision(rev) }
                    )
                }
            }

            if (state.upcomingRevisions.isNotEmpty()) {
                item { SectionHeader(title = "Upcoming Revisions (${state.upcomingRevisions.size})") }
                items(state.upcomingRevisions, key = { "up_${it.id}" }) { rev ->
                    RevisionItemCard(
                        revision = rev,
                        badgeColor = SubtleBlue,
                        badgeLabel = "${rev.scheduledDate} • D${rev.intervalDays}",
                        onComplete = { completingRevision = rev },
                        onDelete = { onDeleteRevision(rev) }
                    )
                }
            }

            if (state.overdueRevisions.isEmpty() && state.dueTodayRevisions.isEmpty() && state.upcomingRevisions.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.EventAvailable,
                        title = strings.tr("No Active Revisions", "কোনো বাকি রিভিশন নেই"),
                        message = strings.tr(
                            "Tap + to schedule a chapter revision, or practice chapters to trigger spaced repetition.",
                            "অধ্যায়ের রিভিশন যোগ করতে + চাপুন অথবা অনুশীলন শুরু করুন।"
                        )
                    )
                }
            }

            if (state.completedRevisions.isNotEmpty()) {
                item { SectionHeader(title = "Completed History (${state.completedRevisions.size})") }
                items(state.completedRevisions.take(10), key = { "done_${it.id}" }) { rev ->
                    AppCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column {
                                Text(rev.chapterName, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Completed ${rev.completedDate ?: rev.scheduledDate} • Accuracy: ${"%.0f".format(rev.lastAccuracyPercent ?: 0f)}%",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = EmeraldPrimary
                                )
                            }
                            StatusPill(text = "D${rev.intervalDays}", color = EmeraldPrimary)
                        }
                    }
                }
            }
        }
    }

    if (showScheduleDialog) {
        ManualRevisionDialog(
            chapters = state.chapters,
            onDismiss = { showScheduleDialog = false },
            onSchedule = { ch, days, notes ->
                onScheduleManual(ch, days, notes)
                showScheduleDialog = false
            }
        )
    }

    completingRevision?.let { rev ->
        CompleteRevisionDialog(
            revision = rev,
            onDismiss = { completingRevision = null },
            onConfirm = { acc ->
                onCompleteRevision(rev, acc)
                completingRevision = null
            }
        )
    }
}

@Composable
private fun RevisionItemCard(
    revision: RevisionEntity,
    badgeColor: androidx.compose.ui.graphics.Color,
    badgeLabel: String,
    onComplete: () -> Unit,
    onDelete: () -> Unit
) {
    AppCard {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Column(modifier = Modifier.weight(1f)) {
                StatusPill(text = badgeLabel, color = badgeColor)
                Spacer(modifier = Modifier.height(6.dp))
                Text(revision.chapterName, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    text = "${revision.subjectId} • Last acc: ${revision.lastAccuracyPercent?.let { "${"%.0f".format(it)}%" } ?: "N/A"}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Row {
                OutlinedButton(onClick = onComplete) {
                    Icon(Icons.Default.Check, null)
                    Text(" Done")
                }
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                }
            }
        }
    }
}

@Composable
private fun ManualRevisionDialog(
    chapters: List<ChapterEntity>,
    onDismiss: () -> Unit,
    onSchedule: (ChapterEntity, Int, String) -> Unit
) {
    var selectedChapter by remember { mutableStateOf(chapters.firstOrNull()) }
    var daysOffset by remember { mutableIntStateOf(0) }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Schedule Manual Revision") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Select Chapter:")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(chapters.take(40)) { ch ->
                        FilterChip(
                            selected = selectedChapter?.id == ch.id,
                            onClick = { selectedChapter = ch },
                            label = { Text(ch.nameEn) }
                        )
                    }
                }
                Text("Schedule When:")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(listOf(0 to "Today", 1 to "D+1", 3 to "D+3", 7 to "D+7", 15 to "D+15")) { (d, lbl) ->
                        FilterChip(selected = daysOffset == d, onClick = { daysOffset = d }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Focus Notes") })
            }
        },
        confirmButton = {
            Button(
                onClick = { selectedChapter?.let { onSchedule(it, daysOffset, notes) } },
                enabled = selectedChapter != null
            ) { Text("Schedule") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun CompleteRevisionDialog(
    revision: RevisionEntity,
    onDismiss: () -> Unit,
    onConfirm: (Float) -> Unit
) {
    var accuracy by remember { mutableIntStateOf(80) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Complete Revision: ${revision.chapterName}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Recall / Revision Quiz Accuracy: $accuracy%")
                Slider(
                    value = accuracy.toFloat(),
                    onValueChange = { accuracy = it.roundToInt() },
                    valueRange = 0f..100f
                )
                val hint = when {
                    accuracy >= 90 -> "≥90% accuracy → Next interval will jump longer!"
                    accuracy >= 70 -> "70–89% accuracy → Continues standard D1/D3/D7/D15/D30 interval."
                    else -> "<70% accuracy → Earlier reinforcement revision will be scheduled."
                }
                Text(hint, style = MaterialTheme.typography.labelMedium, color = SubtleBlue)
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(accuracy.toFloat()) }) { Text("Confirm & Schedule Next") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
