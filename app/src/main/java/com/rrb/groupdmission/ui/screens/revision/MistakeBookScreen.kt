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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.ErrorOutline
import androidx.compose.material.icons.filled.PlayArrow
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
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.RevisionUiState

@Composable
fun MistakeBookScreen(
    state: RevisionUiState,
    onBack: () -> Unit,
    onAddManualMistake: (String, String, String, String, String, String, MistakeCategory, String) -> Unit,
    onUpdateMistake: (MistakeEntity) -> Unit,
    onResolveMistake: (MistakeEntity, Boolean) -> Unit,
    onDeleteMistake: (MistakeEntity) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    var selectedCategory by remember { mutableStateOf<MistakeCategory?>(null) }
    var repeatedOnly by remember { mutableStateOf(false) }
    var showResolved by remember { mutableStateOf(false) }
    var editingMistake by remember { mutableStateOf<MistakeEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var revisionQuizList by remember { mutableStateOf<List<MistakeEntity>?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val filtered = state.mistakes.filter { m ->
        (selectedCategory == null || m.mistakeCategory == selectedCategory) &&
            (!repeatedOnly || m.repeatCount >= 2) &&
            (showResolved || !m.isResolved)
    }

    revisionQuizList?.let { itemsForTest ->
        MistakeRevisionTestRunner(
            mistakes = itemsForTest,
            onResolve = { m -> onResolveMistake(m, true) },
            onBack = { revisionQuizList = null }
        )
        return
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.mistakeBookTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add Mistake")
            }
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                AppCard {
                    Text(strings.tr("Mistake Analytics & Revision Test", "ভুলের বিশ্লেষণ ও রিভিশন টেস্ট"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.tr(
                            "Active: ${state.mistakes.count { !it.isResolved }} • Frequently Repeated (2+): ${state.repeatedMistakesCount}",
                            "অ্যাক্টিভ: ${state.mistakes.count { !it.isResolved }}টি • বারবার ভুল (২+): ${state.repeatedMistakesCount}টি"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Button(
                        onClick = { revisionQuizList = filtered.filter { !it.isResolved }.ifEmpty { filtered } },
                        enabled = filtered.isNotEmpty()
                    ) {
                        Icon(Icons.Default.PlayArrow, null)
                        Text(" ${strings.tr("Start Mistake Revision Test", "ভুলের রিভিশন টেস্ট শুরু")} (${filtered.size})")
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = repeatedOnly,
                            onClick = { repeatedOnly = !repeatedOnly },
                            label = { Text(strings.tr("Repeated (2+)", "বারবার ভুল (২+)")) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = showResolved,
                            onClick = { showResolved = !showResolved },
                            label = { Text(strings.tr("Include Resolved", "সমাধানকৃতসহ")) }
                        )
                    }
                    items(MistakeCategory.entries) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = if (selectedCategory == cat) null else cat },
                            label = { Text("${cat.code}: ${if (strings.isBn) cat.labelBn else cat.labelEn}") }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.ErrorOutline,
                        title = strings.tr("No Mistakes Found", "কোনো ভুল পাওয়া যায়নি"),
                        message = strings.tr(
                            "Wrong answers in Science/GK MCQs or Mock Tests are logged automatically here.",
                            "বিজ্ঞান/GK MCQ বা মক টেস্টে ভুল উত্তর দিলে এখানে অটো সেভ হবে।"
                        )
                    )
                }
            } else {
                items(filtered, key = { it.id }) { m ->
                    AppCard {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = "${m.mistakeCategory.code}: ${m.mistakeCategory.labelEn}", color = SubtleBlue)
                                if (m.repeatCount >= 2) {
                                    StatusPill(text = "Repeated ×${m.repeatCount}", color = CoralError)
                                }
                                if (m.isResolved) {
                                    StatusPill(text = "Resolved", color = EmeraldPrimary)
                                }
                            }
                            Row {
                                IconButton(onClick = { onResolveMistake(m, !m.isResolved) }) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Mark Resolved",
                                        tint = if (m.isResolved) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { editingMistake = m }) {
                                    Icon(Icons.Default.Edit, contentDescription = "Edit Note")
                                }
                                IconButton(onClick = { onDeleteMistake(m) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete")
                                }
                            }
                        }
                        Text(m.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.SemiBold)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text("Your answer: ${m.selectedOptionText}", color = CoralError, style = MaterialTheme.typography.bodyMedium)
                        Text("Correct answer: ${m.correctOptionText}", color = EmeraldPrimary, style = MaterialTheme.typography.bodyMedium)
                        if (m.explanation.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Explanation: ${m.explanation}", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        if (m.personalNote.isNotBlank()) {
                            Spacer(modifier = Modifier.height(4.dp))
                            Text("Personal Note: ${m.personalNote}", style = MaterialTheme.typography.bodyMedium, color = AmberWarning)
                        }
                        Text(
                            text = "${m.subjectId} • ${m.chapterName}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    editingMistake?.let { mistake ->
        EditMistakeDialog(
            mistake = mistake,
            onDismiss = { editingMistake = null },
            onSave = { updated ->
                onUpdateMistake(updated)
                editingMistake = null
            }
        )
    }

    if (showAddDialog) {
        AddMistakeDialog(
            onDismiss = { showAddDialog = false },
            onAdd = { subj, ch, q, sel, corr, exp, cat, note ->
                onAddManualMistake(subj, ch, q, sel, corr, exp, cat, note)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun MistakeRevisionTestRunner(
    mistakes: List<MistakeEntity>,
    onResolve: (MistakeEntity) -> Unit,
    onBack: () -> Unit
) {
    var index by remember { mutableIntStateOf(0) }
    var revealed by remember(index) { mutableStateOf(false) }
    val item = mistakes.getOrNull(index)
    if (item == null) {
        onBack()
        return
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Mistake Drill (${index + 1}/${mistakes.size})", onBack = onBack) }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatusPill(text = "${item.mistakeCategory.code}: ${item.mistakeCategory.labelEn}", color = CoralError)
            AppCard {
                Text(item.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(6.dp))
                Text("${item.subjectId} • ${item.chapterName}", style = MaterialTheme.typography.labelMedium)
            }

            if (!revealed) {
                Button(onClick = { revealed = true }, modifier = Modifier.fillMaxWidth()) {
                    Text("Reveal Answer & Explanation")
                }
            } else {
                AppCard {
                    Text("Correct Answer: ${item.correctOptionText}", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    Text("Previous Mistake: ${item.selectedOptionText}", color = CoralError)
                    if (item.explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(item.explanation)
                    }
                    if (item.personalNote.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text("Your Note: ${item.personalNote}", color = AmberWarning)
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = {
                            onResolve(item)
                            if (index < mistakes.lastIndex) index++ else onBack()
                        },
                        modifier = Modifier.weight(1f)
                    ) { Text("Mark Resolved & Next") }
                    Button(
                        onClick = { if (index < mistakes.lastIndex) index++ else onBack() },
                        modifier = Modifier.weight(1f)
                    ) { Text(if (index < mistakes.lastIndex) "Keep & Next" else "Finish") }
                }
            }
        }
    }
}

@Composable
private fun EditMistakeDialog(
    mistake: MistakeEntity,
    onDismiss: () -> Unit,
    onSave: (MistakeEntity) -> Unit
) {
    var category by remember { mutableStateOf(mistake.mistakeCategory) }
    var note by remember { mutableStateOf(mistake.personalNote) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Edit Mistake Note & Category") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MistakeCategory.entries) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = { category = cat },
                            label = { Text("${cat.code}: ${cat.labelEn}") }
                        )
                    }
                }
                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Personal Explanation / Note") },
                    minLines = 3
                )
            }
        },
        confirmButton = {
            Button(onClick = { onSave(mistake.copy(mistakeCategory = category, personalNote = note)) }) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
private fun AddMistakeDialog(
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, MistakeCategory, String) -> Unit
) {
    var subject by remember { mutableStateOf(SubjectId.MATHEMATICS.code) }
    var chapter by remember { mutableStateOf("") }
    var question by remember { mutableStateOf("") }
    var selected by remember { mutableStateOf("") }
    var correct by remember { mutableStateOf("") }
    var explanation by remember { mutableStateOf("") }
    var category by remember { mutableStateOf(MistakeCategory.C) }
    var note by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Mistake Manually") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(SubjectId.entries) { s ->
                        FilterChip(selected = subject == s.code, onClick = { subject = s.code }, label = { Text(s.name.take(7)) })
                    }
                }
                OutlinedTextField(value = chapter, onValueChange = { chapter = it }, label = { Text("Chapter") })
                OutlinedTextField(value = question, onValueChange = { question = it }, label = { Text("Question") })
                OutlinedTextField(value = selected, onValueChange = { selected = it }, label = { Text("Your Wrong Answer") })
                OutlinedTextField(value = correct, onValueChange = { correct = it }, label = { Text("Correct Answer") })
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") })
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(MistakeCategory.entries) { c ->
                        FilterChip(selected = category == c, onClick = { category = c }, label = { Text("${c.code}: ${c.labelEn}") })
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text("Personal Note") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(subject, chapter, question, selected, correct, explanation, category, note) },
                enabled = question.isNotBlank() && correct.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
