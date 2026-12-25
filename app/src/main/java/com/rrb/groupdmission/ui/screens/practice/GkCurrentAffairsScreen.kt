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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material.icons.filled.Public
import androidx.compose.material.icons.filled.UploadFile
import androidx.compose.material3.Button
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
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
import com.rrb.groupdmission.ui.theme.EmeraldPrimary
import com.rrb.groupdmission.ui.theme.SubtleBlue
import com.rrb.groupdmission.ui.viewmodel.PracticeUiState

private val GA_CATEGORIES = listOf(
    "All",
    "Indian History",
    "Geography",
    "Indian Polity",
    "Economics",
    "General Knowledge",
    "Science & Technology",
    "Sports",
    "Awards",
    "Books and Authors",
    "Important Days",
    "Government Schemes",
    "Railway GK",
    "Current Affairs"
)

@Composable
fun GkCurrentAffairsScreen(
    state: PracticeUiState,
    onBack: () -> Unit,
    onSubmitAttempt: (QuestionEntity, Int, Int, MistakeCategory) -> Unit,
    onToggleBookmark: (QuestionEntity) -> Unit,
    onImportText: (String, Boolean, String) -> Unit,
    onAddManualQuestion: (String, String, String, String, String, String, String, String, Int, String, String, Boolean, String?) -> Unit,
    onClearMessage: () -> Unit
) {
    val strings = LocalAppStrings.current
    val context = LocalContext.current
    var selectedCategory by remember { mutableStateOf("All") }
    var activeQuizList by remember { mutableStateOf<List<QuestionEntity>?>(null) }
    var showImportDialog by remember { mutableStateOf(false) }
    var showAddDialog by remember { mutableStateOf(false) }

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
            onImportText(text, isJson, SubjectId.GENERAL_AWARENESS.code)
        }
    }

    val gaQuestions = state.questions.filter { it.subjectId == SubjectId.GENERAL_AWARENESS.code }
    val filtered = gaQuestions.filter {
        selectedCategory == "All" || it.subCategory.equals(selectedCategory, ignoreCase = true)
    }

    activeQuizList?.let { quiz ->
        InteractiveMcqRunner(
            title = "GA & Current Affairs",
            questions = quiz,
            onBack = { activeQuizList = null },
            onSubmitAttempt = onSubmitAttempt,
            onToggleBookmark = onToggleBookmark
        )
        return
    }

    Scaffold(
        topBar = {
            SubScreenTopBar(
                title = strings.gkCaTitle,
                onBack = onBack,
                actions = {
                    IconButton(onClick = { showImportDialog = true }) {
                        Icon(Icons.Default.UploadFile, contentDescription = "Import")
                    }
                    IconButton(onClick = { showAddDialog = true }) {
                        Icon(Icons.Default.Add, contentDescription = "Add GK/CA")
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
            item {
                AppCard {
                    Text(
                        text = strings.tr(
                            "13 Official GK & Current Affairs Categories",
                            "১৩টি অফিসিয়াল সাধারণ জ্ঞান ও সাম্প্রতিক ঘটনাবলি বিভাগ"
                        ),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = strings.tr(
                            "Current affairs items strictly display their stored publication date & source.",
                            "সাম্প্রতিক ঘটনাবলিতে প্রকাশের তারিখ ও সূত্র স্পষ্টভাবে দেখানো হয়।"
                        ),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Button(
                            onClick = { activeQuizList = filtered },
                            enabled = filtered.isNotEmpty()
                        ) {
                            Icon(Icons.Default.PlayArrow, null)
                            Text(" ${strings.tr("Quiz", "কুইজ")} (${filtered.size})")
                        }
                        OutlinedButton(onClick = {
                            openDocLauncher.launch(arrayOf("text/*", "application/json", "*/*"))
                        }) {
                            Text(strings.tr("Import File", "ফাইল ইমপোর্ট"))
                        }
                    }
                }
            }

            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GA_CATEGORIES) { cat ->
                        FilterChip(
                            selected = selectedCategory == cat,
                            onClick = { selectedCategory = cat },
                            label = { Text(cat) }
                        )
                    }
                }
            }

            if (filtered.isEmpty()) {
                item {
                    EmptyStateCard(
                        icon = Icons.Default.Public,
                        title = "No Questions in $selectedCategory",
                        message = "Tap + to add dated Current Affairs or GK items, or import a CSV/JSON bank."
                    )
                }
            } else {
                items(filtered, key = { it.uniqueId }) { q ->
                    AppCard(onClick = { activeQuizList = listOf(q) + filtered.filter { it.uniqueId != q.uniqueId } }) {
                        Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            StatusPill(text = q.subCategory, color = SubtleBlue)
                            if (!q.publicationDate.isNullOrBlank()) {
                                StatusPill(text = "Published: ${q.publicationDate}", color = EmeraldPrimary)
                            }
                            if (q.isPyq) StatusPill(text = "PYQ", color = AmberWarning)
                        }
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(q.questionText, style = MaterialTheme.typography.bodyLarge, fontWeight = FontWeight.Medium)
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "Source: ${q.source} • Correct: ${q.optionText(q.correctOption)}",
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
                onImportText(raw, isJson, SubjectId.GENERAL_AWARENESS.code)
                showImportDialog = false
            }
        )
    }

    if (showAddDialog) {
        ManualQuestionDialog(
            defaultSubject = SubjectId.GENERAL_AWARENESS.code,
            subCategories = GA_CATEGORIES.drop(1),
            requirePublicationDate = true,
            onDismiss = { showAddDialog = false },
            onAdd = { subj, subCat, ch, qText, a, b, c, d, corr, exp, src, pyq, pubDate ->
                onAddManualQuestion(subj, subCat, ch, qText, a, b, c, d, corr, exp, src, pyq, pubDate)
                showAddDialog = false
            }
        )
    }
}
