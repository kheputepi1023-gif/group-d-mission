package com.rrb.groupdmission.ui.screens.practice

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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Assessment
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.GridView
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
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
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.MockTestMode
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.domain.FullCbtConfig
import com.rrb.groupdmission.domain.MockTestScorer
import com.rrb.groupdmission.domain.PetStandards
import com.rrb.groupdmission.ui.components.AppCard
import com.rrb.groupdmission.ui.components.EmptyStateCard
import com.rrb.groupdmission.ui.components.ScoreLineChart
import com.rrb.groupdmission.ui.components.SectionHeader
import com.rrb.groupdmission.ui.components.StatusPill
import com.rrb.groupdmission.ui.components.SubScreenTopBar
import com.rrb.groupdmission.ui.i18n.LocalAppStrings
import com.rrb.groupdmission.ui.theme.AmberWarning
import com.rrb.groupdmission.ui.theme.CoralError
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.ActiveMockSession
import com.rrb.groupdmission.ui.viewmodel.PracticeUiState

@Composable
fun MockTestScreen(
    state: PracticeUiState,
    onBack: () -> Unit,
    onStartFullCbt: (FullCbtConfig) -> Unit,
    onStartFilteredMock: (String, MockTestMode, List<QuestionEntity>, Int, Float) -> Unit,
    onSelectOption: (String, Int) -> Unit,
    onClearResponse: (String) -> Unit,
    onToggleMarkReview: (String) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmitMock: () -> Unit,
    onAbandonMock: () -> Unit,
    onDeleteMockResult: (MockTestResultEntity) -> Unit,
    onClearLatestCompleted: () -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    var inspectingResult by remember { mutableStateOf<MockTestResultEntity?>(null) }
    var showCustomDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    LaunchedEffect(state.latestCompletedMock) {
        state.latestCompletedMock?.let {
            inspectingResult = it
            onClearLatestCompleted()
        }
    }

    state.activeMock?.let { session ->
        ActiveCbtExamScreen(
            session = session,
            onSelectOption = onSelectOption,
            onClearResponse = onClearResponse,
            onToggleMarkReview = onToggleMarkReview,
            onNavigateQuestion = onNavigateQuestion,
            onSubmit = onSubmitMock,
            onAbandon = onAbandonMock
        )
        return
    }

    inspectingResult?.let { result ->
        MockResultDetailScreen(
            result = result,
            onBack = { inspectingResult = null }
        )
        return
    }

    Scaffold(
        topBar = { SubScreenTopBar(title = strings.mockTestsTitle, onBack = onBack) },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            // Full CBT Card
            item {
                AppCard {
                    Text(
                        text = strings.tr("Full CBT Mock Test (RRB Pattern)", "পূর্ণ CBT মক টেস্ট (RRB প্যাটার্ন)"),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.tr(
                            "Math: 25 • Reasoning: 30 • Science: 25 • GA: 20 (Total 100 Qs • 90 min • -1/3 Negative Marking)",
                            "গণিত: ২৫ • রিজনিং: ৩০ • বিজ্ঞান: ২৫ • GK: ২০ (মোট ১০০ প্রশ্ন • ৯০ মিনিট • -১/৩ নেগেটিভ)"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = strings.tr(
                            "Available local questions: ${state.questions.size} (Import more via Science/GK CSV/JSON for full 100Q sets).",
                            "লোকাল প্রশ্ন আছে: ${state.questions.size}টি (পূর্ণ ১০০ প্রশ্নের জন্য Science/GK থেকে CSV/JSON ইমপোর্ট করুন)।"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = SubtleBlue
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(onClick = { onStartFullCbt(FullCbtConfig()) }) {
                            Icon(Icons.Default.PlayArrow, null)
                            Text(strings.tr(" Start CBT", " CBT শুরু করুন"))
                        }
                        OutlinedButton(onClick = { showCustomDialog = true }) {
                            Text(strings.tr("Custom / Chapter", "কাস্টম / অধ্যায়"))
                        }
                    }
                }
            }

            // Quick Mode Launchers
            item {
                SectionHeader(title = strings.tr("Quick Test Modes", "দ্রুত টেস্ট মোড"))
                Spacer(modifier = Modifier.height(6.dp))
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(SubjectId.entries) { subj ->
                        val qList = state.questions.filter { it.subjectId == subj.code }
                        OutlinedButton(
                            onClick = {
                                onStartFilteredMock(
                                    "${subj.name} Subject Test",
                                    MockTestMode.SUBJECT_WISE,
                                    qList.take(25),
                                    25,
                                    1f / 3f
                                )
                            },
                            enabled = qList.isNotEmpty()
                        ) {
                            Text("${subj.name.take(7)} (${qList.size})")
                        }
                    }
                    item {
                        val pyqs = state.questions.filter { it.isPyq }
                        OutlinedButton(
                            onClick = {
                                onStartFilteredMock(
                                    "PYQ Practice Test",
                                    MockTestMode.PYQ,
                                    pyqs.take(30),
                                    30,
                                    1f / 3f
                                )
                            },
                            enabled = pyqs.isNotEmpty()
                        ) {
                            Text("PYQ Test (${pyqs.size})")
                        }
                    }
                }
            }

            // Score Improvement Chart
            if (state.mockResults.isNotEmpty()) {
                item {
                    SectionHeader(title = strings.tr("Score Improvement Trend", "স্কোর উন্নতির গ্রাফ"))
                    Spacer(modifier = Modifier.height(6.dp))
                    AppCard {
                        val chronological = state.mockResults.reversed()
                        ScoreLineChart(
                            scores = chronological.map { it.netScore },
                            labels = chronological.mapIndexed { i, _ -> "T${i + 1}" }
                        )
                    }
                }
            }

            item { SectionHeader(title = "${strings.tr("Mock Test History", "মক টেস্ট ইতিহাস")} (${state.mockResults.size})") }
            if (state.mockResults.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Assessment,
                        title = strings.tr("No Mock Tests Recorded", "কোনো মক টেস্ট রেকর্ড নেই"),
                        message = strings.tr(
                            "Complete a CBT, Subject, or PYQ mock test to view net scores and question-wise review.",
                            "নেট স্কোর ও প্রশ্নভিত্তিক রিভিউ দেখতে একটি CBT, বিষয়ভিত্তিক বা PYQ মক টেস্ট দিন।"
                        )
                    )
                }
            } else {
                items(state.mockResults, key = { it.id }) { res ->
                    AppCard(onClick = { inspectingResult = res }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Column(modifier = Modifier.weight(1f)) {
                                Text(res.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                                Text(
                                    text = "Net: ${"%.2f".format(res.netScore)} / ${res.totalQuestions} • Acc: ${"%.1f".format(res.accuracyPercent)}%",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = EmeraldPrimary
                                )
                                Text(
                                    text = "✓${res.correctCount} • ✗${res.incorrectCount} • Skip ${res.unattemptedCount} • Time ${PetStandards.formatDuration(res.timeSpentSeconds.toInt())}",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            IconButton(onClick = { onDeleteMockResult(res) }) {
                                Icon(Icons.Default.Delete, contentDescription = "Delete result")
                            }
                        }
                    }
                }
            }
        }
    }

    if (showCustomDialog) {
        CustomMockConfigDialog(
            state = state,
            onDismiss = { showCustomDialog = false },
            onLaunch = { title, mode, questions, durationMin, negRatio ->
                showCustomDialog = false
                onStartFilteredMock(title, mode, questions, durationMin, negRatio)
            }
        )
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ActiveCbtExamScreen(
    session: ActiveMockSession,
    onSelectOption: (String, Int) -> Unit,
    onClearResponse: (String) -> Unit,
    onToggleMarkReview: (String) -> Unit,
    onNavigateQuestion: (Int) -> Unit,
    onSubmit: () -> Unit,
    onAbandon: () -> Unit
) {
    var showPalette by remember { mutableStateOf(false) }
    var showSubmitConfirm by remember { mutableStateOf(false) }
    var showAbandonConfirm by remember { mutableStateOf(false) }

    val q = session.questions[session.currentIndex]
    val selected = session.selectedAnswers[q.uniqueId]
    val marked = q.uniqueId in session.markedForReview

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "⏱ ${PetStandards.formatDuration(session.remainingSeconds.toInt())} • Q${session.currentIndex + 1}/${session.questions.size}",
                onBack = { showAbandonConfirm = true },
                actions = {
                    IconButton(onClick = { showPalette = true }) {
                        Icon(Icons.Default.GridView, contentDescription = "Question Palette")
                    }
                    TextButton(onClick = { showSubmitConfirm = true }) {
                        Text("SUBMIT", fontWeight = FontWeight.Bold)
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                StatusPill(text = q.subjectId, color = SubtleBlue)
                StatusPill(text = q.chapterName, color = EmeraldPrimary)
                if (marked) StatusPill(text = "Marked for Review", color = AmberWarning)
            }

            AppCard {
                Text(q.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
            }

            listOf(q.optionA, q.optionB, q.optionC, q.optionD).forEachIndexed { idx, optText ->
                val isSelected = selected == idx
                val prefix = listOf("A", "B", "C", "D")[idx]
                AppCard(onClick = { onSelectOption(q.uniqueId, idx) }) {
                    Text(
                        text = "$prefix. $optText",
                        fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                        color = if (isSelected) EmeraldPrimary else MaterialTheme.colorScheme.onSurface
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                OutlinedButton(
                    onClick = { onClearResponse(q.uniqueId) },
                    modifier = Modifier.weight(1f),
                    enabled = selected != null
                ) { Text("Clear") }
                OutlinedButton(
                    onClick = { onToggleMarkReview(q.uniqueId) },
                    modifier = Modifier.weight(1f)
                ) { Text(if (marked) "Unmark" else "Mark Review") }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                OutlinedButton(
                    onClick = { onNavigateQuestion(session.currentIndex - 1) },
                    enabled = session.currentIndex > 0
                ) { Text("Previous") }
                Button(
                    onClick = {
                        if (session.currentIndex < session.questions.lastIndex) {
                            onNavigateQuestion(session.currentIndex + 1)
                        } else {
                            showSubmitConfirm = true
                        }
                    }
                ) {
                    Text(if (session.currentIndex < session.questions.lastIndex) "Save & Next" else "Review & Submit")
                }
            }
        }
    }

    if (showPalette) {
        AlertDialog(
            onDismissRequest = { showPalette = false },
            title = { Text("Question Palette (${session.selectedAnswers.size}/${session.questions.size} answered)") },
            text = {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    session.questions.forEachIndexed { idx, item ->
                        val isAns = item.uniqueId in session.selectedAnswers
                        val isMarked = item.uniqueId in session.markedForReview
                        FilterChip(
                            selected = idx == session.currentIndex || isAns,
                            onClick = {
                                onNavigateQuestion(idx)
                                showPalette = false
                            },
                            label = {
                                Text("${idx + 1}" + if (isMarked) "*" else "")
                            }
                        )
                    }
                }
            },
            confirmButton = {
                TextButton(onClick = { showPalette = false }) { Text("Close") }
            }
        )
    }

    if (showSubmitConfirm) {
        AlertDialog(
            onDismissRequest = { showSubmitConfirm = false },
            title = { Text("Submit Mock Test?") },
            text = {
                Text("Answered: ${session.selectedAnswers.size} / ${session.questions.size}\nUnattempted: ${session.questions.size - session.selectedAnswers.size}")
            },
            confirmButton = {
                Button(onClick = {
                    showSubmitConfirm = false
                    onSubmit()
                }) { Text("Submit Now") }
            },
            dismissButton = {
                TextButton(onClick = { showSubmitConfirm = false }) { Text("Continue Test") }
            }
        )
    }

    if (showAbandonConfirm) {
        AlertDialog(
            onDismissRequest = { showAbandonConfirm = false },
            title = { Text("Exit Test?") },
            text = { Text("Your current attempt will not be saved if you exit without submitting.") },
            confirmButton = {
                TextButton(onClick = {
                    showAbandonConfirm = false
                    onAbandon()
                }) { Text("Exit", color = CoralError) }
            },
            dismissButton = {
                TextButton(onClick = { showAbandonConfirm = false }) { Text("Resume") }
            }
        )
    }
}

@Composable
private fun MockResultDetailScreen(
    result: MockTestResultEntity,
    onBack: () -> Unit
) {
    val breakdowns = remember(result) { MockTestScorer.parseBreakdowns(result.subjectBreakdownJson) }
    val reviews = remember(result) { MockTestScorer.parseReviews(result.questionReviewJson) }

    Scaffold(
        topBar = { SubScreenTopBar(title = "Test Analysis", onBack = onBack) }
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
                    Text(result.title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    Text("Net Score: ${"%.2f".format(result.netScore)} (Raw: ${"%.1f".format(result.rawScore)})", color = EmeraldPrimary, fontWeight = FontWeight.Bold)
                    Text("Accuracy: ${"%.1f".format(result.accuracyPercent)}% • Time: ${PetStandards.formatDuration(result.timeSpentSeconds.toInt())}")
                    Text("Correct: ${result.correctCount} • Incorrect: ${result.incorrectCount} • Unattempted: ${result.unattemptedCount}")
                }
            }

            if (breakdowns.isNotEmpty()) {
                item { SectionHeader(title = "Subject-wise Breakdown") }
                items(breakdowns) { b ->
                    AppCard {
                        Text(b.subjectId, fontWeight = FontWeight.SemiBold)
                        Text(
                            text = "Net: ${"%.2f".format(b.netScore)} • ✓${b.correct} ✗${b.incorrect} Skip ${b.unattempted} • Acc: ${"%.1f".format(b.accuracyPercent)}%",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            item { SectionHeader(title = "Question-wise Review (${reviews.size})") }
            items(reviews) { r ->
                val color = when {
                    r.selectedOption == null -> MaterialTheme.colorScheme.onSurfaceVariant
                    r.isCorrect -> EmeraldPrimary
                    else -> CoralError
                }
                AppCard {
                    StatusPill(
                        text = when {
                            r.selectedOption == null -> "Unattempted"
                            r.isCorrect -> "Correct"
                            else -> "Incorrect (Added to Mistake Book)"
                        },
                        color = color
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(r.questionText, fontWeight = FontWeight.SemiBold)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text("Your answer: ${r.selectedOptionText}", color = color)
                    Text("Correct answer: ${r.correctOptionText}", color = EmeraldPrimary)
                    if (r.explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(r.explanation, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
            }
        }
    }
}

@Composable
private fun CustomMockConfigDialog(
    state: PracticeUiState,
    onDismiss: () -> Unit,
    onLaunch: (String, MockTestMode, List<QuestionEntity>, Int, Float) -> Unit
) {
    var selectedSubject by remember { mutableStateOf("ALL") }
    var selectedChapterName by remember { mutableStateOf("ALL") }
    var questionCount by remember { mutableStateOf("25") }
    var durationMin by remember { mutableStateOf("25") }
    var negRatio by remember { mutableFloatStateOf(1f / 3f) }

    val availableChapters = state.questions
        .filter { selectedSubject == "ALL" || it.subjectId == selectedSubject }
        .map { it.chapterName }
        .distinct()

    val matchingQuestions = state.questions.filter { q ->
        (selectedSubject == "ALL" || q.subjectId == selectedSubject) &&
            (selectedChapterName == "ALL" || q.chapterName == selectedChapterName)
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Configure Custom / Chapter Test") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text("Subject:")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    item {
                        FilterChip(
                            selected = selectedSubject == "ALL",
                            onClick = { selectedSubject = "ALL"; selectedChapterName = "ALL" },
                            label = { Text("All") }
                        )
                    }
                    items(SubjectId.entries) { s ->
                        FilterChip(
                            selected = selectedSubject == s.code,
                            onClick = { selectedSubject = s.code; selectedChapterName = "ALL" },
                            label = { Text(s.name.take(7)) }
                        )
                    }
                }
                if (availableChapters.isNotEmpty()) {
                    Text("Chapter:")
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        item {
                            FilterChip(
                                selected = selectedChapterName == "ALL",
                                onClick = { selectedChapterName = "ALL" },
                                label = { Text("All") }
                            )
                        }
                        items(availableChapters) { ch ->
                            FilterChip(
                                selected = selectedChapterName == ch,
                                onClick = { selectedChapterName = ch },
                                label = { Text(ch) }
                            )
                        }
                    }
                }
                Text("Matching questions available: ${matchingQuestions.size}")
                OutlinedTextField(value = questionCount, onValueChange = { questionCount = it.filter(Char::isDigit) }, label = { Text("Max Questions") })
                OutlinedTextField(value = durationMin, onValueChange = { durationMin = it.filter(Char::isDigit) }, label = { Text("Duration (Minutes)") })
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    FilterChip(selected = negRatio > 0.3f, onClick = { negRatio = 1f / 3f }, label = { Text("-1/3") })
                    FilterChip(selected = negRatio in 0.2f..0.3f, onClick = { negRatio = 0.25f }, label = { Text("-1/4") })
                    FilterChip(selected = negRatio == 0f, onClick = { negRatio = 0f }, label = { Text("No Neg") })
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val count = (questionCount.toIntOrNull() ?: 20).coerceAtLeast(1)
                    val dur = (durationMin.toIntOrNull() ?: 20).coerceAtLeast(5)
                    val mode = if (selectedChapterName != "ALL") MockTestMode.CHAPTER_WISE else MockTestMode.CUSTOM
                    val title = if (selectedChapterName != "ALL") "$selectedChapterName Test" else "Custom Mock Test"
                    onLaunch(title, mode, matchingQuestions.take(count), dur, negRatio)
                },
                enabled = matchingQuestions.isNotEmpty()
            ) { Text("Start Test") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
