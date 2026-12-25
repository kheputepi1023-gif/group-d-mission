package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.MockTestMode
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class SubjectScoreBreakdown(
    val subjectId: String,
    val total: Int,
    val attempted: Int,
    val correct: Int,
    val incorrect: Int,
    val unattempted: Int,
    val netScore: Float,
    val accuracyPercent: Float
)

@Serializable
data class QuestionReviewItem(
    val questionId: String,
    val subjectId: String,
    val chapterId: String?,
    val chapterName: String,
    val questionText: String,
    val selectedOption: Int?, // null = unattempted
    val correctOption: Int,
    val selectedOptionText: String,
    val correctOptionText: String,
    val explanation: String,
    val isCorrect: Boolean
)

data class FullCbtConfig(
    val mathCount: Int = 25,
    val reasoningCount: Int = 30,
    val scienceCount: Int = 25,
    val gaCount: Int = 20,
    val durationMinutes: Int = 90,
    val negativeMarkingRatio: Float = 1f / 3f
) {
    val totalQuestions: Int get() = mathCount + reasoningCount + scienceCount + gaCount
}

object MockTestScorer {

    private val json = Json { encodeDefaults = true }

    fun buildFullCbtQuestionSet(
        allQuestions: List<QuestionEntity>,
        config: FullCbtConfig = FullCbtConfig()
    ): List<QuestionEntity> {
        val bySubject = allQuestions.groupBy { it.subjectId }
        val math = bySubject[SubjectId.MATHEMATICS.code].orEmpty().shuffled().take(config.mathCount)
        val reasoning = bySubject[SubjectId.REASONING.code].orEmpty().shuffled().take(config.reasoningCount)
        val science = bySubject[SubjectId.SCIENCE.code].orEmpty().shuffled().take(config.scienceCount)
        val ga = bySubject[SubjectId.GENERAL_AWARENESS.code].orEmpty().shuffled().take(config.gaCount)
        return math + reasoning + science + ga
    }

    fun evaluateTest(
        title: String,
        mode: MockTestMode,
        questions: List<QuestionEntity>,
        selectedAnswers: Map<String, Int>, // questionId -> optionIndex 0..3
        negativeMarkingRatio: Float,
        timeSpentSeconds: Long,
        durationLimitSeconds: Long
    ): MockTestResultEntity {
        var correctCount = 0
        var incorrectCount = 0
        var unattemptedCount = 0

        val reviews = mutableListOf<QuestionReviewItem>()
        val perSubjectMap = linkedMapOf<String, MutableList<Pair<QuestionEntity, Int?>>>()

        questions.forEach { q ->
            val selected = selectedAnswers[q.uniqueId]
            val isCorrect = selected != null && selected == q.correctOption
            when {
                selected == null -> unattemptedCount++
                isCorrect -> correctCount++
                else -> incorrectCount++
            }
            perSubjectMap.getOrPut(q.subjectId) { mutableListOf() }.add(q to selected)
            reviews += QuestionReviewItem(
                questionId = q.uniqueId,
                subjectId = q.subjectId,
                chapterId = q.chapterId,
                chapterName = q.chapterName,
                questionText = q.questionText,
                selectedOption = selected,
                correctOption = q.correctOption,
                selectedOptionText = selected?.let { q.optionText(it) } ?: "Unattempted",
                correctOptionText = q.optionText(q.correctOption),
                explanation = q.explanation,
                isCorrect = isCorrect
            )
        }

        val attemptedCount = correctCount + incorrectCount
        val rawScore = correctCount.toFloat()
        val netScore = rawScore - (incorrectCount * negativeMarkingRatio)
        val accuracy = if (attemptedCount > 0) (correctCount * 100f) / attemptedCount else 0f

        val breakdowns = perSubjectMap.map { (subjectId, pairs) ->
            val sCorrect = pairs.count { (q, sel) -> sel != null && sel == q.correctOption }
            val sIncorrect = pairs.count { (q, sel) -> sel != null && sel != q.correctOption }
            val sAttempted = sCorrect + sIncorrect
            val sUnattempted = pairs.size - sAttempted
            val sNet = sCorrect - (sIncorrect * negativeMarkingRatio)
            val sAcc = if (sAttempted > 0) (sCorrect * 100f) / sAttempted else 0f
            SubjectScoreBreakdown(
                subjectId = subjectId,
                total = pairs.size,
                attempted = sAttempted,
                correct = sCorrect,
                incorrect = sIncorrect,
                unattempted = sUnattempted,
                netScore = sNet,
                accuracyPercent = sAcc
            )
        }

        return MockTestResultEntity(
            title = title,
            mode = mode,
            totalQuestions = questions.size,
            attemptedCount = attemptedCount,
            correctCount = correctCount,
            incorrectCount = incorrectCount,
            unattemptedCount = unattemptedCount,
            rawScore = rawScore,
            netScore = netScore,
            negativeMarkingRatio = negativeMarkingRatio,
            accuracyPercent = accuracy,
            timeSpentSeconds = timeSpentSeconds,
            durationLimitSeconds = durationLimitSeconds,
            subjectBreakdownJson = json.encodeToString(breakdowns),
            questionReviewJson = json.encodeToString(reviews)
        )
    }

    fun parseBreakdowns(rawJson: String): List<SubjectScoreBreakdown> =
        runCatching { json.decodeFromString<List<SubjectScoreBreakdown>>(rawJson) }.getOrDefault(emptyList())

    fun parseReviews(rawJson: String): List<QuestionReviewItem> =
        runCatching { json.decodeFromString<List<QuestionReviewItem>>(rawJson) }.getOrDefault(emptyList())
}
