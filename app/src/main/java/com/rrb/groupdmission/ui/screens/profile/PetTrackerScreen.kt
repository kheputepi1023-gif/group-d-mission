package com.rrb.groupdmission.ui.screens.profile

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsRun
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.FitnessRecordType
import com.rrb.groupdmission.domain.PetStandards
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.ProfileUiState
import java.time.LocalDate

@Composable
fun PetTrackerScreen(
    state: ProfileUiState,
    onBack: () -> Unit,
    onAddRunLog: (Int, Int, String) -> Unit,
    onAddStrengthOrRest: (FitnessRecordType, String, String) -> Unit,
    onDeleteRecord: (FitnessRecordEntity) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val req = PetStandards.getRequirement(state.preferences.gender, state.preferences.category, strings.isBn)
    var showAddDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val runs = state.fitnessRecords.filter { it.recordType == FitnessRecordType.RUN && it.thousandMeterEquivalentSec > 0 }
    val best1000m = runs.minOfOrNull { it.thousandMeterEquivalentSec }
    val weekStart = LocalDate.now().minusDays(6).toString()
    val weeklyDistance = state.fitnessRecords
        .filter { it.recordType == FitnessRecordType.RUN && it.dateKey >= weekStart }
        .sumOf { it.distanceMeters }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.petTrackerTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Log Workout")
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
                AppCard {
                    Text(
                        text = strings.tr(
                            "Official RRB Group D PET (${req.genderLabel} / ${state.preferences.category.name})",
                            "অফিসিয়াল RRB Group D PET নিয়ম (${req.genderLabel} / ${state.preferences.category.name})"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("• ${strings.tr("Weight Carry", "ওজন বহন")}: ${req.weightCarryRequirement}", style = MaterialTheme.typography.bodyMedium)
                    Text("• ${strings.tr("Running", "দৌড়")}: ${req.runRequirement}", style = MaterialTheme.typography.bodyMedium)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = req.exemptionNote,
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = strings.tr("Best 1000m Pace", "সেরা ১০০০ মিটার সময়"),
                        value = best1000m?.let { PetStandards.formatDuration(it) } ?: "--:--",
                        subtitle = "${strings.tr("Target", "লক্ষ্য")}: ${PetStandards.formatDuration(req.targetRunSeconds)}",
                        accent = if (best1000m != null && best1000m <= req.targetRunSeconds) EmeraldPrimary else AmberWarning,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.tr("Weekly Run Distance", "সাপ্তাহিক দৌড় দূরত্ব"),
                        value = "${"%.2f".format(weeklyDistance / 1000f)} km",
                        subtitle = "${runs.size} ${strings.tr("total runs", "টি দৌড়")}",
                        accent = SubtleBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { SectionHeader(title = strings.tr("Workout & Run History", "দৌড় ও ওয়ার্কআউট ইতিহাস")) }
            if (state.fitnessRecords.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.DirectionsRun,
                        title = strings.tr("No Workouts Logged Yet", "এখনো কোনো ওয়ার্কআউট লগ করা হয়নি"),
                        message = strings.tr(
                            "Tap + to log a 1000m run, weight-carry strength drill, or rest day.",
                            "১০০০ মিটার দৌড়, ওজন বহন বা বিশ্রামের দিন যোগ করতে + চাপুন।"
                        )
                    )
                }
            } else {
                items(state.fitnessRecords, key = { it.id }) { rec ->
                    AppCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                StatusPill(
                                    text = "${rec.dateKey} • ${rec.recordType.name}",
                                    color = when (rec.recordType) {
                                        FitnessRecordType.RUN -> EmeraldPrimary
                                        FitnessRecordType.STRENGTH -> SubtleBlue
                                        FitnessRecordType.REST -> AmberWarning
                                    }
                                )
                                Spacer(modifier = Modifier.height(4.dp))
                                if (rec.recordType == FitnessRecordType.RUN) {
                                    Text(
                                        text = "${rec.distanceMeters}m in ${PetStandards.formatDuration(rec.durationSeconds)} (1000m pace: ${PetStandards.formatDuration(rec.thousandMeterEquivalentSec)})",
                                        fontWeight = FontWeight.SemiBold
                                    )
                                } else {
                                    Text(rec.strengthSummary, fontWeight = FontWeight.SemiBold)
                                }
                                if (rec.notes.isNotBlank()) {
                                    Text(rec.notes, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            IconButton(onClick = { onDeleteRecord(rec) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        AddFitnessDialog(
            onDismiss = { showAddDialog = false },
            onSaveRun = { dist, sec, notes ->
                onAddRunLog(dist, sec, notes)
                showAddDialog = false
            },
            onSaveOther = { type, summary, notes ->
                onAddStrengthOrRest(type, summary, notes)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun AddFitnessDialog(
    onDismiss: () -> Unit,
    onSaveRun: (Int, Int, String) -> Unit,
    onSaveOther: (FitnessRecordType, String, String) -> Unit
) {
    var type by remember { mutableStateOf(FitnessRecordType.RUN) }
    var distance by remember { mutableStateOf("1000") }
    var mins by remember { mutableStateOf("4") }
    var secs by remember { mutableStateOf("15") }
    var strengthSummary by remember { mutableStateOf("35 kg carry 100m + squats") }
    var notes by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log PET Training") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FitnessRecordType.entries.forEach { t ->
                        FilterChip(selected = type == t, onClick = { type = t }, label = { Text(t.name) })
                    }
                }
                if (type == FitnessRecordType.RUN) {
                    OutlinedTextField(value = distance, onValueChange = { distance = it.filter(Char::isDigit) }, label = { Text("Distance (meters)") })
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit) }, label = { Text("Minutes") }, modifier = Modifier.weight(1f))
                        OutlinedTextField(value = secs, onValueChange = { secs = it.filter(Char::isDigit) }, label = { Text("Seconds") }, modifier = Modifier.weight(1f))
                    }
                } else {
                    OutlinedTextField(value = strengthSummary, onValueChange = { strengthSummary = it }, label = { Text("Workout / Rest Summary") })
                }
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes") })
            }
        },
        confirmButton = {
            Button(onClick = {
                if (type == FitnessRecordType.RUN) {
                    val d = distance.toIntOrNull() ?: 0
                    val totalSec = (mins.toIntOrNull() ?: 0) * 60 + (secs.toIntOrNull() ?: 0)
                    onSaveRun(d, totalSec, notes)
                } else {
                    onSaveOther(type, strengthSummary, notes)
                }
            }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
