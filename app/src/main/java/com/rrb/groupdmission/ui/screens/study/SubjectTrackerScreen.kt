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
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AddCircleOutline
import androidx.compose.material.icons.filled.Functions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatMetricTile
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.StudyUiState

@Composable
fun SubjectTrackerScreen(
    subjectId: String,
    state: StudyUiState,
    onBack: () -> Unit,
    onUpdateChapter: (ChapterEntity) -> Unit,
    onLogPractice: (ChapterEntity, solved: Int, correct: Int, incorrect: Int, durationMin: Int, notes: String) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val isBn = state.preferences.languageCode == "bn"
    val isMath = subjectId == SubjectId.MATHEMATICS.code
    val title = if (isMath) strings.mathTrackerTitle else strings.reasoningTrackerTitle

    val chapters = state.chapters.filter { it.subjectId == subjectId }
    val history = state.sessions.filter { it.subjectId == subjectId }.take(15)
    val totalSolved = chapters.sumOf { it.questionsSolved }
    val totalCorrect = chapters.sumOf { it.correctAnswers }
    val totalAccuracy = if (totalSolved > 0) (totalCorrect * 100f) / totalSolved else 0f

    var practiceTargetChapter by remember { mutableStateOf<ChapterEntity?>(null) }
    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = title, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            item {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    StatMetricTile(
                        label = strings.tr("Questions Solved", "সমাধান করা প্রশ্ন"),
                        value = "$totalSolved",
                        subtitle = "$totalCorrect ${strings.tr("correct", "সঠিক")}",
                        accent = EmeraldPrimary,
                        modifier = Modifier.weight(1f)
                    )
                    StatMetricTile(
                        label = strings.tr("Overall Accuracy", "সামগ্রিক সঠিকতা"),
                        value = "${"%.1f".format(totalAccuracy)}%",
                        subtitle = "${chapters.size} ${strings.tr("chapters", "অধ্যায়")}",
                        accent = SubtleBlue,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            item { SectionHeader(title = strings.tr("Chapter-wise Performance", "অধ্যায়ভিত্তিক পারফরম্যান্স")) }

            items(chapters, key = { it.id }) { ch ->
                AppCard {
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
                                text = "Solved: ${ch.questionsSolved} (✓${ch.correctAnswers}/✗${ch.incorrectAnswers}) • Acc: ${"%.1f".format(ch.accuracyPercent)}%",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = "Avg Time: ${"%.0f".format(ch.avgSolvingTimeSeconds)}s/Q • PYQ: ${ch.pyqPercent}% • Test: ${ch.testScorePercent}%",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        OutlinedButton(onClick = { practiceTargetChapter = ch }) {
                            Icon(Icons.Default.AddCircleOutline, null)
                            Text(strings.tr(" Log", " লগ"))
                        }
                    }

                    if (isMath) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Default.Functions, null, tint = AmberWarning)
                                Checkbox(
                                    checked = ch.formulaRevised,
                                    onCheckedChange = { onUpdateChapter(ch.copy(formulaRevised = it)) }
                                )
                                Text(strings.tr("Formula Revised", "সূত্র রিভিশন হয়েছে"), style = MaterialTheme.typography.labelMedium)
                            }
                            StatusPill(
                                text = "${ch.completionPercent}%",
                                color = if (ch.completionPercent >= 75) EmeraldPrimary else SubtleBlue
                            )
                        }
                    }
                }
            }

            if (history.isNotEmpty()) {
                item { SectionHeader(title = "Recent Practice History") }
                items(history, key = { it.id }) { sess ->
                    AppCard {
                        Text(sess.chapterName, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "${sess.dateKey} • ${sess.durationMinutes} min • Solved ${sess.questionsSolved} (✓${sess.correctAnswers})",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    practiceTargetChapter?.let { ch ->
        LogChapterPracticeDialog(
            chapter = ch,
            onDismiss = { practiceTargetChapter = null },
            onSubmit = { solved, correct, incorrect, mins, notes ->
                onLogPractice(ch, solved, correct, incorrect, mins, notes)
                practiceTargetChapter = null
            }
        )
    }
}

@Composable
private fun LogChapterPracticeDialog(
    chapter: ChapterEntity,
    onDismiss: () -> Unit,
    onSubmit: (Int, Int, Int, Int, String) -> Unit
) {
    var solved by remember { mutableStateOf("20") }
    var correct by remember { mutableStateOf("16") }
    var mins by remember { mutableStateOf("25") }
    var notes by remember { mutableStateOf("") }

    val s = solved.toIntOrNull() ?: 0
    val c = (correct.toIntOrNull() ?: 0).coerceIn(0, s)
    val inc = (s - c).coerceAtLeast(0)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Log Practice: ${chapter.nameEn}") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = solved, onValueChange = { solved = it.filter(Char::isDigit) }, label = { Text("Questions Solved") })
                OutlinedTextField(value = correct, onValueChange = { correct = it.filter(Char::isDigit) }, label = { Text("Correct Answers (Incorrect auto = $inc)") })
                OutlinedTextField(value = mins, onValueChange = { mins = it.filter(Char::isDigit) }, label = { Text("Time Taken (Minutes)") })
                OutlinedTextField(value = notes, onValueChange = { notes = it }, label = { Text("Notes (optional)") })
            }
        },
        confirmButton = {
            Button(
                onClick = { onSubmit(s, c, inc, mins.toIntOrNull() ?: 15, notes) },
                enabled = s > 0
            ) { Text("Save Log") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
