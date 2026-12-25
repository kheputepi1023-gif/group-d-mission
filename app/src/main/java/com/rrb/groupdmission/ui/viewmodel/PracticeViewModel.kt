package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.DifficultyLevel
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MockTestMode
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.data.repository.MainRepository
import com.rrb.groupdmission.domain.FullCbtConfig
import com.rrb.groupdmission.domain.MockTestScorer
import com.rrb.groupdmission.domain.QuestionImporter
import com.rrb.groupdmission.domain.QuestionReviewItem
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class ScienceQuestionFilter {
    ALL,
    NEW,
    INCORRECT,
    BOOKMARKED,
    MASTERED,
    REVISION_PENDING
}

data class ActiveMockSession(
    val title: String,
    val mode: MockTestMode,
    val questions: List<QuestionEntity>,
    val currentIndex: Int = 0,
    val selectedAnswers: Map<String, Int> = emptyMap(),
    val markedForReview: Set<String> = emptySet(),
    val negativeMarkingRatio: Float = 1f / 3f,
    val durationLimitSeconds: Long = 90L * 60L,
    val remainingSeconds: Long = 90L * 60L,
    val isRunning: Boolean = true
)

data class PracticeUiState(
    val questions: List<QuestionEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val scienceBankCount: Int = 0,
    val scienceUniqueAttempted: Int = 0,
    val mockResults: List<MockTestResultEntity> = emptyList(),
    val activeMock: ActiveMockSession? = null,
    val latestCompletedMock: MockTestResultEntity? = null,
    val statusMessage: String? = null
)

class PracticeViewModel(
    private val repository: MainRepository
) : ViewModel() {

    private val activeMock = MutableStateFlow<ActiveMockSession?>(null)
    private val latestCompletedMock = MutableStateFlow<MockTestResultEntity?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)
    private var mockTimerJob: Job? = null

    private val baseFlow = combine(
        repository.questions,
        repository.chapters,
        repository.scienceBankCount,
        repository.scienceUniqueAttempted,
        repository.mockTestResults
    ) { questions, chapters, sciBank, sciAttempted, mocks ->
        PracticeBaseBundle(questions, chapters, sciBank, sciAttempted, mocks)
    }

    val uiState: StateFlow<PracticeUiState> = combine(
        baseFlow,
        activeMock,
        latestCompletedMock,
        statusMessage
    ) { base, mock, completed, msg ->
        PracticeUiState(
            questions = base.questions,
            chapters = base.chapters,
            scienceBankCount = base.sciBank,
            scienceUniqueAttempted = base.sciAttempted,
            mockResults = base.mocks,
            activeMock = mock,
            latestCompletedMock = completed,
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), PracticeUiState())

    private data class PracticeBaseBundle(
        val questions: List<QuestionEntity>,
        val chapters: List<ChapterEntity>,
        val sciBank: Int,
        val sciAttempted: Int,
        val mocks: List<MockTestResultEntity>
    )

    fun clearMessage() {
        statusMessage.value = null
    }

    fun clearLatestCompletedMock() {
        latestCompletedMock.value = null
    }

    fun submitMcqAttempt(
        question: QuestionEntity,
        selectedOption: Int,
        timeSpentSeconds: Int,
        mistakeCategory: MistakeCategory = MistakeCategory.C
    ) {
        viewModelScope.launch {
            repository.recordMcqAttempt(question, selectedOption, timeSpentSeconds, mistakeCategory)
        }
    }

    fun toggleBookmark(question: QuestionEntity) {
        viewModelScope.launch {
            repository.toggleQuestionBookmark(question)
        }
    }

    fun toggleMastered(question: QuestionEntity) {
        viewModelScope.launch {
            repository.toggleQuestionMastered(question)
        }
    }

    fun importQuestionsFromText(rawText: String, isJson: Boolean, defaultSubjectId: String) {
        viewModelScope.launch {
            val existingIds = repository.getAllQuestionIds()
            val result = if (isJson) {
                QuestionImporter.importFromJson(rawText, existingIds, defaultSubjectId)
            } else {
                QuestionImporter.importFromCsv(rawText, existingIds, defaultSubjectId)
            }
            val inserted = repository.importQuestions(result.validQuestions)
            val errDetail = if (result.errors.isNotEmpty()) " | First error: ${result.errors.first()}" else ""
            statusMessage.value =
                "Imported $inserted new question(s). Duplicates skipped: ${result.duplicateCount}, Invalid: ${result.invalidCount}$errDetail"
        }
    }

    fun addManualQuestion(
        subjectId: String,
        subCategory: String,
        chapterName: String,
        questionText: String,
        optionA: String,
        optionB: String,
        optionC: String,
        optionD: String,
        correctOption: Int,
        explanation: String,
        source: String,
        isPyq: Boolean,
        publicationDate: String?
    ) {
        if (questionText.isBlank() || optionA.isBlank() || optionB.isBlank() || optionC.isBlank() || optionD.isBlank()) {
            statusMessage.value = "Question text and all 4 options are required."
            return
        }
        viewModelScope.launch {
            val entity = QuestionEntity(
                uniqueId = "MAN-${System.currentTimeMillis()}",
                subjectId = subjectId,
                subCategory = subCategory.ifBlank { "General" },
                chapterName = chapterName.ifBlank { subCategory },
                questionText = questionText.trim(),
                optionA = optionA.trim(),
                optionB = optionB.trim(),
                optionC = optionC.trim(),
                optionD = optionD.trim(),
                correctOption = correctOption.coerceIn(0, 3),
                explanation = explanation.trim(),
                difficulty = DifficultyLevel.MEDIUM,
                source = source.ifBlank { "Manual Entry" },
                isPyq = isPyq,
                publicationDate = publicationDate?.trim()?.takeIf { it.isNotEmpty() }
            )
            repository.addManualQuestion(entity)
            statusMessage.value = "Question saved to bank."
        }
    }

    // --- Mock Test Engine ---
    fun startFullCbtMock(config: FullCbtConfig = FullCbtConfig()) {
        val all = uiState.value.questions
        val selected = MockTestScorer.buildFullCbtQuestionSet(all, config)
        if (selected.isEmpty()) {
            statusMessage.value = "No questions available in your local bank. Import or add questions first."
            return
        }
        val title = if (selected.size < config.totalQuestions) {
            "CBT Mock (${selected.size}/${config.totalQuestions} available Qs)"
        } else {
            "RRB Group D Full CBT Mock (100 Qs)"
        }
        launchMockSession(
            title = title,
            mode = MockTestMode.FULL_CBT,
            questions = selected,
            durationMinutes = config.durationMinutes,
            negativeMarkingRatio = config.negativeMarkingRatio
        )
    }

    fun startFilteredMock(
        title: String,
        mode: MockTestMode,
        questions: List<QuestionEntity>,
        durationMinutes: Int,
        negativeMarkingRatio: Float
    ) {
        if (questions.isEmpty()) {
            statusMessage.value = "No matching questions found for '$title'."
            return
        }
        launchMockSession(title, mode, questions.shuffled(), durationMinutes, negativeMarkingRatio)
    }

    private fun launchMockSession(
        title: String,
        mode: MockTestMode,
        questions: List<QuestionEntity>,
        durationMinutes: Int,
        negativeMarkingRatio: Float
    ) {
        val totalSec = durationMinutes.coerceAtLeast(5) * 60L
        activeMock.value = ActiveMockSession(
            title = title,
            mode = mode,
            questions = questions,
            negativeMarkingRatio = negativeMarkingRatio,
            durationLimitSeconds = totalSec,
            remainingSeconds = totalSec,
            isRunning = true
        )
        mockTimerJob?.cancel()
        mockTimerJob = viewModelScope.launch {
            while (true) {
                delay(1000L)
                val current = activeMock.value ?: break
                if (!current.isRunning) continue
                if (current.remainingSeconds <= 1L) {
                    submitActiveMock()
                    break
                } else {
                    activeMock.update { it?.copy(remainingSeconds = it.remainingSeconds - 1L) }
                }
            }
        }
    }

    fun selectMockOption(questionId: String, optionIndex: Int) {
        activeMock.update { session ->
            session ?: return@update null
            session.copy(selectedAnswers = session.selectedAnswers + (questionId to optionIndex))
        }
    }

    fun clearMockResponse(questionId: String) {
        activeMock.update { session ->
            session ?: return@update null
            session.copy(selectedAnswers = session.selectedAnswers - questionId)
        }
    }

    fun toggleMarkForReview(questionId: String) {
        activeMock.update { session ->
            session ?: return@update null
            val next = if (questionId in session.markedForReview) {
                session.markedForReview - questionId
            } else {
                session.markedForReview + questionId
            }
            session.copy(markedForReview = next)
        }
    }

    fun navigateMockQuestion(index: Int) {
        activeMock.update { session ->
            session ?: return@update null
            session.copy(currentIndex = index.coerceIn(0, session.questions.lastIndex))
        }
    }

    fun abandonMock() {
        mockTimerJob?.cancel()
        activeMock.value = null
    }

    fun submitActiveMock() {
        val session = activeMock.value ?: return
        mockTimerJob?.cancel()
        val timeSpent = (session.durationLimitSeconds - session.remainingSeconds).coerceAtLeast(1L)
        val result = MockTestScorer.evaluateTest(
            title = session.title,
            mode = session.mode,
            questions = session.questions,
            selectedAnswers = session.selectedAnswers,
            negativeMarkingRatio = session.negativeMarkingRatio,
            timeSpentSeconds = timeSpent,
            durationLimitSeconds = session.durationLimitSeconds
        )
        val reviews: List<QuestionReviewItem> = MockTestScorer.parseReviews(result.questionReviewJson)
        viewModelScope.launch {
            repository.saveMockTestResult(result, reviews, autoLogMistakes = true)
            // Also record individual attempts so unique MCQ counts stay accurate
            session.questions.forEach { q ->
                val sel = session.selectedAnswers[q.uniqueId]
                if (sel != null) {
                    repository.recordMcqAttempt(q, sel, (timeSpent / session.questions.size.coerceAtLeast(1)).toInt().coerceAtLeast(5))
                }
            }
            activeMock.value = null
            latestCompletedMock.value = result
            statusMessage.value = "Mock submitted! Net Score: ${"%.2f".format(result.netScore)}"
        }
    }

    fun deleteMockResult(result: MockTestResultEntity) {
        viewModelScope.launch {
            repository.deleteMockTestResult(result)
        }
    }

    fun subjectLabel(subjectId: String): String = when (subjectId) {
        SubjectId.MATHEMATICS.code -> "Mathematics"
        SubjectId.REASONING.code -> "Reasoning"
        SubjectId.SCIENCE.code -> "General Science"
        SubjectId.GENERAL_AWARENESS.code -> "General Awareness"
        else -> subjectId
    }
}
