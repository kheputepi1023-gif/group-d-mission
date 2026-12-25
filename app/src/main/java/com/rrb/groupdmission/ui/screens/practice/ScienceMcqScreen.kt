package com.rrb.groupdmission.ui.screens.practice

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.BookmarkBorder
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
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
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.QuestionEntity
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
import com.rrb.groupdmission.ui.viewmodel.PracticeUiState
import com.rrb.groupdmission.ui.viewmodel.ScienceQuestionFilter

@Composable
fun ScienceMcqScreen(
    state: PracticeUiState,
    onBack: () -> Unit,
    onSubmitAttempt: (QuestionEntity, Int, Int, MistakeCategory) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onToggleMastered: (QuestionEntity) -> Unit,
    onImportText: (raw: String, isJson: Boolean, defaultSubjectId: String) -> Unit,
    onAddManualQuestion: (String, String, String, String, String, String, String, String, Int, String, String, Boolean, String?) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedBranch by remember { mutableStateOf("All") } // All, Physics, Chemistry, Biology
    var selectedFilter by remember { mutableStateOf(ScienceQuestionFilter.ALL) }
    var pyqOnly by remember { mutableStateOf(false) }

    var activeQuizList by remember { mutableStateOf<List<QuestionEntity>?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showManualAddDialog by remember { mutableStateOf(false) }

    val snackbarHostState = remember { SnackbarHostState() }
    LaunchedEffect(state.statusMessage) {
        state.statusMessage?.let {
            snackbarHostState.showSnackbar(it)
            onClearMessage()
        }
    }

    val openDocLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        uri ?: return@rememberLauncherForActivityResult
        val text = runCatching {
            context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use { it.readText() }
        }.getOrNull().orEmpty()
        if (text.isNotBlank()) {
            val isJson = text.trimStart().startsWith("[") || text.trimStart().startsWith("{")
            onImportText(text, isJson, SubjectId.SCIENCE.code)
        }
    }

    val scienceQuestions = state.questions.filter { it.subjectId == SubjectId.SCIENCE.code }
    val filtered = scienceQuestions.filter { q ->
        val branchOk = selectedBranch == "All" || q.subCategory.equals(selectedBranch, ignoreCase = true)
        val pyqOk = !pyqOnly || q.isPyq
        val filterOk = when (selectedFilter) {
            ScienceQuestionFilter.ALL -> true
            ScienceQuestionFilter.NEW -> q.attemptCount == 0
            ScienceQuestionFilter.INCORRECT -> q.lastAttemptCorrect == false
            ScienceQuestionFilter.BOOKMARKED -> q.isBookmarked
            ScienceQuestionFilter.MASTERED -> q.isMastered
            ScienceQuestionFilter.REVISION_PENDING -> q.needsRevision
        }
        branchOk && pyqOk && filterOk
    }

    val uniqueAttempted = scienceQuestions.count { it.attemptCount > 0 }
    val firstTimeCorrect = scienceQuestions.count { it.firstAttemptCorrect == true }
    val masteredCount = scienceQuestions.count { it.isMastered }
    val totalAttempts = scienceQuestions.sumOf { it.attemptCount }

    activeQuizList?.let { quizQuestions ->
        InteractiveMcqRunner(
            title = "Science Practice (${quizQuestions.size} Qs)",
            questions = quizQuestions,
            onBack = { activeQuizList = null },
            onSubmitAttempt = onSubmitAttempt,
            onToggleBookmark = onToggleBookmark
        )
        return
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = strings.scienceMcqTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Import CSV/JSON")
                    }
                    IconButton(onClick = { showManualAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add Question")
                    }
                }
            )
        },
        snackbarHost = { SnackbarHost(snackbarHostState) }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // 9000 Target Tracker Card
            item {
                AppCard {
                    Text(strings.tr("9,000 Science Question Target", "৯,০০০ বিজ্ঞান প্রশ্নের লক্ষ্য"), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.Bold)
                    Spacer(modifier = Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = { (uniqueAttempted / 9000f).coerceIn(0f, 1f) },
                        modifier = Modifier.fillMaxWidth()
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Text(
                        text = strings.tr(
                            "Bank: ${scienceQuestions.size} • Unique Attempted: $uniqueAttempted / 9000 • Mastered: $masteredCount",
                            "ব্যাংক: ${scienceQuestions.size} • ইউনিক সমাধান: $uniqueAttempted / ৯০০০ • আয়ত্ত: $masteredCount"
                        ),
                        style = MaterialTheme.typography.bodyMedium
                    )
                    Text(
                        text = strings.tr(
                            "First-time correct: $firstTimeCorrect • Total attempts (incl. repeats): $totalAttempts",
                            "প্রথমবারেই সঠিক: $firstTimeCorrect • মোট চেষ্টা (রিপিটসহ): $totalAttempts"
                        ),
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { activeQuizList = filtered.take(25) },
                            enabled = filtered.isNotEmpty()
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("${strings.tr("Practice", "অনুশীলন")} (${filtered.size})")
                        }
                        OutlinedButton(onClick = {
                            openDocLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                        }) {
                            Text(strings.tr("Import File", "ফাইল ইমপোর্ট"))
                        }
                    }
                }
            }

            // Branch chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(listOf("All", "Physics", "Chemistry", "Biology")) { branch ->
                        FilterChip(
                            selected = selectedBranch == branch,
                            onClick = { selectedBranch = branch },
                            label = { Text(branch) }
                        )
                    }
                    item {
                        FilterChip(
                            selected = pyqOnly,
                            onClick = { pyqOnly = !pyqOnly },
                            label = { Text("PYQ Only") }
                        )
                    }
                }
            }

            // Status filter chips
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(ScienceQuestionFilter.entries) { f ->
                        FilterChip(
                            selected = selectedFilter == f,
                            onClick = { selectedFilter = f },
                            label = { Text(f.name.replace('_', ' ')) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.UploadFile,
                        title = "No Questions Match Filter",
                        message = "Import a CSV/JSON bank or switch filters to practice."
                    )
                }
            } else {
                items(filtered.take(100), key = { it.uniqueId }) { q ->
                    AppCard(onClick = { activeQuizList = listOf(q) + filtered.filter { it.uniqueId != q.uniqueId }.take(19) }) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                StatusPill(text = q.subCategory, color = SubtleBlue)
                                if (q.isPyq) StatusPill(text = "PYQ", color = AmberWarning)
                                if (q.isMastered) StatusPill(text = "Mastered", color = EmeraldPrimary)
                                if (q.lastAttemptCorrect == false) StatusPill(text = "Needs Review", color = CoralError)
                            }
                            Row {
                                IconButton(onClick = { onToggleMastered(q) }) {
                                    Icon(
                                        Icons.Default.CheckCircle,
                                        contentDescription = "Toggle Mastered",
                                        tint = if (q.isMastered) EmeraldPrimary else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                IconButton(onClick = { onToggleBookmark(q) }) {
                                    Icon(
                                        if (q.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                                        contentDescription = "Bookmark",
                                        tint = if (q.isBookmarked) AmberWarning else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        }
                        Text(q.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "${q.uniqueId} • ${q.chapterName} • Attempts: ${q.attemptCount}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }

    if (showImportDialog) {
        PasteImportDialog(
            onDismiss = { showImportDialog = false },
            onImport = { raw, isJson ->
                onImportText(raw, isJson, SubjectId.SCIENCE.code)
                showImportDialog = false
            }
        )
    }

    if (showManualAddDialog) {
        ManualQuestionDialog(
            defaultSubject = SubjectId.SCIENCE.code,
            subCategories = listOf("Physics", "Chemistry", "Biology"),
            requirePublicationDate = false,
            onDismiss = { showManualAddDialog = false },
            onAdd = { subj, subCat, ch, qText, a, b, c, d, corr, exp, src, pyq, pubDate ->
                onAddManualQuestion(subj, subCat, ch, qText, a, b, c, d, corr, exp, src, pyq, pubDate)
                showManualAddDialog = false
            }
        )
    }
}

@Composable
fun InteractiveMcqRunner(
    title: String,
    questions: List<QuestionEntity>,
    onBack: () -> Unit,
    onSubmitAttempt: (QuestionEntity, Int, Int, MistakeCategory) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit
) {
    val strings = LocalAppStrings.current
    var index by remember { mutableIntStateOf(0) }
    var selectedOpt by remember(index) { mutableStateOf<Int?>(null) }
    var submitted by remember(index) { mutableStateOf(false) }
    var mistakeCategory by remember(index) { mutableStateOf(MistakeCategory.C) }
    var startMillis by remember(index) { mutableStateOf(System.currentTimeMillis()) }

    val q = questions.getOrNull(index)
    if (q == null) {
        onBack()
        return
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = "$title (${index + 1}/${questions.size})",
                onBack = onBack,
                actions = {
                    IconButton(onClick = { onToggleBookmark(q) }) {
                        Icon(
                            if (q.isBookmarked) Icons.Default.Bookmark else Icons.Default.BookmarkBorder,
                            contentDescription = "Bookmark"
                        )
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
                StatusPill(text = q.subCategory, color = SubtleBlue)
                StatusPill(text = q.difficulty.name, color = AmberWarning)
                if (q.isPyq) StatusPill(text = "PYQ", color = EmeraldPrimary)
            }

            AppCard {
                Text(q.questionText, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "${q.chapterName} • Source: ${q.source}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            val options = listOf(q.optionA, q.optionB, q.optionC, q.optionD)
            options.forEachIndexed { idx, optText ->
                val isSelected = selectedOpt == idx
                val isCorrectOpt = idx == q.correctOption
                val prefix = listOf("A", "B", "C", "D")[idx]
                val labelColor = when {
                    submitted && isCorrectOpt -> EmeraldPrimary
                    submitted && isSelected && !isCorrectOpt -> CoralError
                    isSelected -> SubtleBlue
                    else -> MaterialTheme.colorScheme.onSurface
                }

                AppCard(
                    onClick = { if (!submitted) selectedOpt = idx }
                ) {
                    Text(
                        text = "$prefix. $optText",
                        color = labelColor,
                        fontWeight = if (isSelected || (submitted && isCorrectOpt)) FontWeight.Bold else FontWeight.Normal
                    )
                }
            }

            if (!submitted) {
                Button(
                    onClick = {
                        val sel = selectedOpt ?: return@Button
                        submitted = true
                        val elapsed = ((System.currentTimeMillis() - startMillis) / 1000L).toInt().coerceAtLeast(1)
                        onSubmitAttempt(q, sel, elapsed, mistakeCategory)
                    },
                    enabled = selectedOpt != null,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(strings.tr("Check Answer", "উত্তর যাচাই করুন"))
                }
            } else {
                val correct = selectedOpt == q.correctOption
                AppCard {
                    Text(
                        text = if (correct) strings.tr("Correct! Well done.", "সঠিক উত্তর! দারুণ।")
                        else strings.tr("Incorrect — Logged to Smart Mistake Book", "ভুল উত্তর — ভুলের খাতায় সেভ হয়েছে"),
                        color = if (correct) EmeraldPrimary else CoralError,
                        fontWeight = FontWeight.Bold
                    )
                    if (q.explanation.isNotBlank()) {
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(q.explanation, style = MaterialTheme.typography.bodyMedium)
                    }
                    if (!correct) {
                        Spacer(modifier = Modifier.height(8.dp))
                        Text(strings.tr("Tag mistake type for future review:", "ভুলের ধরন চিহ্নিত করুন:"), style = MaterialTheme.typography.labelMedium)
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            items(MistakeCategory.entries) { cat ->
                                FilterChip(
                                    selected = mistakeCategory == cat,
                                    onClick = { mistakeCategory = cat },
                                    label = { Text("${cat.code}: ${if (strings.isBn) cat.labelBn else cat.labelEn}") }
                                )
                            }
                        }
                    }
                }
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    OutlinedButton(
                        onClick = { if (index > 0) index-- },
                        enabled = index > 0
                    ) { Text(strings.tr("Previous", "আগেরটি")) }
                    Button(
                        onClick = {
                            if (index < questions.lastIndex) index++ else onBack()
                        }
                    ) {
                        Text(if (index < questions.lastIndex) strings.tr("Next Question", "পরবর্তী প্রশ্ন") else strings.tr("Finish", "শেষ করুন"))
                    }
                }
            }
        }
    }
}

@Composable
fun PasteImportDialog(
    onDismiss: () -> Unit,
    onImport: (String, Boolean) -> Unit
) {
    var rawText by remember { mutableStateOf("") }
    var isJson by remember { mutableStateOf(false) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Paste CSV or JSON Questions") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    FilterChip(selected = !isJson, onClick = { isJson = false }, label = { Text("CSV") })
                    FilterChip(selected = isJson, onClick = { isJson = true }, label = { Text("JSON") })
                }
                Text(
                    text = if (isJson) {
                        "JSON array fields: uniqueId, questionText, optionA..D, correctOption (A/B/C/D), explanation, subject, subCategory, chapter, isPyq"
                    } else {
                        "CSV columns: uniqueId,questionText,optionA,optionB,optionC,optionD,correctOption,explanation,subject,subCategory,chapter,difficulty,source,isPyq,publicationDate"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                OutlinedTextField(
                    value = rawText,
                    onValueChange = { rawText = it },
                    label = { Text("Paste content here") },
                    minLines = 5
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onImport(rawText, isJson) },
                enabled = rawText.isNotBlank()
            ) { Text("Import") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}

@Composable
fun ManualQuestionDialog(
    defaultSubject: String,
    subCategories: List<String>,
    requirePublicationDate: Boolean,
    onDismiss: () -> Unit,
    onAdd: (String, String, String, String, String, String, String, String, Int, String, String, Boolean, String?) -> Unit
) {
    var subCat by remember { mutableStateOf(subCategories.firstOrNull() ?: "General") }
    var chapter by remember { mutableStateOf(subCat) }
    var qText by remember { mutableStateOf("") }
    var optA by remember { mutableStateOf("") }
    var optB by remember { mutableStateOf("") }
    var optC by remember { mutableStateOf("") }
    var optD by remember { mutableStateOf("") }
    var correctIdx by remember { mutableIntStateOf(0) }
    var explanation by remember { mutableStateOf("") }
    var source by remember { mutableStateOf("") }
    var pubDate by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Question Manually") },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(subCategories) { sc ->
                        FilterChip(
                            selected = subCat == sc,
                            onClick = { subCat = sc; chapter = sc },
                            label = { Text(sc) }
                        )
                    }
                }
                OutlinedTextField(value = qText, onValueChange = { qText = it }, label = { Text("Question Text") })
                OutlinedTextField(value = optA, onValueChange = { optA = it }, label = { Text("Option A") })
                OutlinedTextField(value = optB, onValueChange = { optB = it }, label = { Text("Option B") })
                OutlinedTextField(value = optC, onValueChange = { optC = it }, label = { Text("Option C") })
                OutlinedTextField(value = optD, onValueChange = { optD = it }, label = { Text("Option D") })
                Text("Correct Option:")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    listOf("A", "B", "C", "D").forEachIndexed { idx, lbl ->
                        FilterChip(selected = correctIdx == idx, onClick = { correctIdx = idx }, label = { Text(lbl) })
                    }
                }
                OutlinedTextField(value = explanation, onValueChange = { explanation = it }, label = { Text("Explanation") })
                OutlinedTextField(value = source, onValueChange = { source = it }, label = { Text("Source (e.g. PIB / NCERT / PYQ)") })
                if (requirePublicationDate || subCat == "Current Affairs") {
                    OutlinedTextField(
                        value = pubDate,
                        onValueChange = { pubDate = it },
                        label = { Text("Publication Date (YYYY-MM-DD)") }
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    onAdd(defaultSubject, subCat, chapter, qText, optA, optB, optC, optD, correctIdx, explanation, source, false, pubDate)
                },
                enabled = qText.isNotBlank() && optA.isNotBlank() && optB.isNotBlank() && optC.isNotBlank() && optD.isNotBlank()
            ) { Text("Save") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel") } }
    )
}
