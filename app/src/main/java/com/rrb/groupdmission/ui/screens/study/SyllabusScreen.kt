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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import com.rrb.groupdmission.data.local.entity.ChapterStatus
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.components.subjectDisplayName
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.StudyUiState
import kotlin.math.roundToInt

@Composable
fun SyllabusScreen(
    state: StudyUiState,
    onBack: () -> Unit,
    onUpdateChapter: (ChapterEntity) -> Unit,
    onAddCustomChapter: (subjectId: String, subCategory: String, nameEn: String, nameBn: String, desc: String) -> Unit,
    onDeleteCustomChapter: (ChapterEntity) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = state.preferences.languageCode == "bn"
    var selectedSubject by remember { mutableStateOf(SubjectId.MATHEMATICS.code) }
    var searchQuery by remember { mutableStateOf("") }
    var editingChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val filtered = state.chapters.filter { ch ->
        ch.subjectId == selectedSubject && (searchQuery.isBlank() ||
            ch.nameEn.contains(searchQuery, ignoreCase = true) ||
            ch.nameBn.contains(searchQuery, ignoreCase = true))
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.syllabusTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) },
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddDialog = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add custom chapter")
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
        ) {
            LazyRow(
                contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(SubjectId.entries) { subj ->
                    FilterChip(
                        selected = selectedSubject == subj.code,
                        onClick = { selectedSubject = subj.code },
                        label = { Text(subjectDisplayName(subj.code, isBn)) }
                    )
                }
            }

            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 6.dp),
                placeholder = { Text(strings.tr("Search chapters...", "অধ্যায় খুঁজুন...")) },
                leadingIcon = { Icon(Icons.Default.Search, null) },
                singleLine = true
            )

            LazyColumn(
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                items(filtered, key = { it.id }) { ch ->
                    val statusColor = when (ch.status) {
                        ChapterStatus.COMPLETED -> EmeraldPrimary
                        ChapterStatus.REVISION -> SubtleBlue
                        ChapterStatus.PRACTICE -> AmberWarning
                        ChapterStatus.LEARNING -> MaterialTheme.colorScheme.secondary
                        ChapterStatus.NOT_STARTED -> MaterialTheme.colorScheme.onSurfaceVariant
                    }
                    AppCard(onClick = { editingChapter = ch }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = if (isBn) ch.nameBn else ch.nameEn,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.SemiBold
                                )
                                Text(
                                    text = "${ch.subCategory} • ${ch.description}",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    maxLines = 2
                                )
                            }
                            if (ch.isCustom) {
                                IconButton(onClick = { onDeleteCustomChapter(ch) }) {
                                    Icon(Icons.Default.Delete, contentDescription = "Delete custom chapter")
                                }
                            }
                        }
                        Spacer(modifier = Modifier.height(8.dp))
                        LinearProgressIndicator(
                            progress = { ch.completionPercent / 100f },
                            modifier = Modifier.fillMaxWidth()
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(text = ch.status.name.replace('_', ' '), color = statusColor)
                            Text(
                                text = "${ch.completionPercent}% • ${strings.tr("Practice", "অনুশীলন")} ${ch.practicePercent}% • PYQ ${ch.pyqPercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }
    }

    editingChapter?.let { chapter ->
        ChapterEditorDialog(
            chapter = chapter,
            onDismiss = { editingChapter = null },
            onSave = { updated ->
                onUpdateChapter(updated)
                editingChapter = null
            }
        )
    }

    if (showAddDialog) {
        AddCustomChapterDialog(
            defaultSubject = selectedSubject,
            onDismiss = { showAddDialog = false },
            onAdd = { subj, subCat, en, bn, desc ->
                onAddCustomChapter(subj, subCat, en, bn, desc)
                showAddDialog = false
            }
        )
    }
}

@Composable
private fun ChapterEditorDialog(
    chapter: ChapterEntity,
    onDismiss: () -> Unit,
    onSave: (ChapterEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    var status by remember { mutableStateOf(chapter.status) }
    var conceptDone by remember { mutableStateOf(chapter.conceptCompleted) }
    var revisionDone by remember { mutableStateOf(chapter.revisionDone) }
    var practicePct by remember { mutableIntStateOf(chapter.practicePercent) }
    var pyqPct by remember { mutableIntStateOf(chapter.pyqPercent) }
    var testPct by remember { mutableIntStateOf(chapter.testScorePercent) }
    var notes by remember { mutableStateOf(chapter.personalNotes) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (strings.isBn) chapter.nameBn else chapter.nameEn) },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    strings.tr(
                        "Status (COMPLETED requires Concept, >=60% Practice, >=50% PYQ & Revision):",
                        "স্ট্যাটাস (COMPLETED করতে কনসেপ্ট, ≥৬০% প্র্যাকটিস, ≥৫০% PYQ ও রিভিশন লাগবে):"
                    ),
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ChapterStatus.entries) { st ->
                        FilterChip(
                            selected = status == st,
                            onClick = { status = st },
                            label = { Text(st.name.replace('_', ' ')) }
                        )
                    }
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = conceptDone, onCheckedChange = { conceptDone = it })
                    Text(strings.tr("Concept Study Completed", "কনসেপ্ট পড়া সম্পন্ন"))
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(checked = revisionDone, onCheckedChange = { revisionDone = it })
                    Text(strings.tr("Revision Completed", "রিভিশন সম্পন্ন"))
                }
                Text("${strings.tr("Practice Completion", "অনুশীলন অগ্রগতি")}: $practicePct%")
                Slider(
                    value = practicePct.toFloat(),
                    onValueChange = { practicePct = it.roundToInt() },
                    valueRange = 0f..100f
                )
                Text("${strings.tr("PYQ Completion", "PYQ অগ্রগতি")}: $pyqPct%")
                Slider(
                    value = pyqPct.toFloat(),
                    onValueChange = { pyqPct = it.roundToInt() },
                    valueRange = 0f..100f
                )
                Text("${strings.tr("Chapter Test Score", "অধ্যায় টেস্ট স্কোর")}: $testPct%")
                Slider(
                    value = testPct.toFloat(),
                    onValueChange = { testPct = it.roundToInt() },
                    valueRange = 0f..100f
                )
                OutlinedTextField(
                    value = notes,
                    onValueChange = { notes = it },
                    label = { Text(strings.tr("Personal Notes", "নিজস্ব নোটস")) },
                    modifier = Modifier.fillMaxWidth(),
                    minLines = 2
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                onSave(
                    chapter.copy(
                        status = status,
                        conceptCompleted = conceptDone,
                        revisionDone = revisionDone,
                        practicePercent = practicePct,
                        pyqPercent = pyqPct,
                        testScorePercent = testPct,
                        personalNotes = notes
                    )
                )
            }) {
                Text(strings.save)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel) }
        }
    )
}

@Composable
private fun AddCustomChapterDialog(
    defaultSubject: String,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String) -> Unit
) {
    var nameEn by remember { mutableStateOf("") }
    var nameBn by remember { mutableStateOf("") }
    var subCat by remember { mutableStateOf("Custom") }
    var desc by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Custom Chapter / Topic") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = nameEn, onValueChange = { nameEn = it }, label = { Text("Topic Name (English)") })
                OutlinedTextField(value = nameBn, onValueChange = { nameBn = it }, label = { Text("Topic Name (Bengali optional)") })
                OutlinedTextField(value = subCat, onValueChange = { subCat = it }, label = { Text("Sub-category") })
                OutlinedTextField(value = desc, onValueChange = { desc = it }, label = { Text("Description") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onAdd(defaultSubject, subCat, nameEn, nameBn, desc) },
                enabled = nameEn.isNotBlank()
            ) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
