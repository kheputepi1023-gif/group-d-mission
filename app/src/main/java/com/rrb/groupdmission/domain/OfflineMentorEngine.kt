package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import java.time.LocalDate

data class MentorAnalyticsSnapshot(
    val overallPreparationPercent: Int,
    val subjectCompletionMap: Map<String, Int>,
    val totalStudyMinutesLast7Days: Int,
    val currentStreakDays: Int,
    val uniqueMcqsAttempted: Int,
    val totalCorrectMcqs: Int,
    val totalIncorrectMcqs: Int,
    val overallAccuracyPercent: Float,
    val mockTestCount: Int,
    val averageMockNetScore: Float,
    val overdueRevisionsCount: Int,
    val dueTodayRevisionsCount: Int,
    val pendingGoalsCount: Int,
    val weakestChapters: List<ChapterEntity>,
    val mistakeCategoryCounts: Map<MistakeCategory, Int>,
    val topRepeatedMistakes: List<MistakeEntity>,
    val latestMockResult: MockTestResultEntity?
)

object OfflineMentorEngine {

    fun buildPromptContext(snapshot: MentorAnalyticsSnapshot, userQuestion: String): String {
        val weakText = if (snapshot.weakestChapters.isEmpty()) {
            "None recorded yet (no chapter practice data logged yet)."
        } else {
            snapshot.weakestChapters.joinToString("; ") {
                "${it.nameEn} (${it.subjectId}, completion=${it.completionPercent}%, accuracy=${"%.1f".format(it.accuracyPercent)}%, solved=${it.questionsSolved})"
            }
        }

        val mistakeBreakdown = snapshot.mistakeCategoryCounts.entries.joinToString(", ") {
            "${it.key.labelEn}=${it.value}"
        }.ifEmpty { "No mistakes logged yet" }

        return """
            You are the AI Study Mentor for an RRB Group D aspirant.
            CRITICAL RULE: Base all advice strictly on the verified database metrics below. Never invent statistics.

            REAL USER PROGRESS SNAPSHOT:
            - Overall Syllabus Completion: ${snapshot.overallPreparationPercent}%
            - Subject Completions: ${snapshot.subjectCompletionMap.entries.joinToString { "${it.key}=${it.value}%" }}
            - Study Time (Last 7 Days): ${snapshot.totalStudyMinutesLast7Days} minutes
            - Current Study Streak: ${snapshot.currentStreakDays} days
            - Unique MCQs Attempted: ${snapshot.uniqueMcqsAttempted} | Correct: ${snapshot.totalCorrectMcqs} | Incorrect: ${snapshot.totalIncorrectMcqs} | Accuracy: ${"%.1f".format(snapshot.overallAccuracyPercent)}%
            - Mock Tests Taken: ${snapshot.mockTestCount} | Avg Net Score: ${"%.2f".format(snapshot.averageMockNetScore)}
            - Overdue Revisions: ${snapshot.overdueRevisionsCount} | Due Today: ${snapshot.dueTodayRevisionsCount}
            - Pending Daily Goals: ${snapshot.pendingGoalsCount}
            - Weakest Chapters: $weakText
            - Mistake Pattern Breakdown: $mistakeBreakdown

            USER REQUEST:
            $userQuestion

            Provide concise, practical, actionable guidance with bullet points covering weak chapter recovery, backlog clearing, accuracy fixes, and next-step actions.
        """.trimIndent()
    }

    fun generateOfflineAdvice(
        snapshot: MentorAnalyticsSnapshot,
        userQuestion: String
    ): String {
        val lines = mutableListOf<String>()
        lines += "Offline AI Mentor Analysis (Based on Your Real Local Database)"
        lines += ""

        // 1. Weak chapter detection
        if (snapshot.weakestChapters.isNotEmpty()) {
            lines += "1. Weak Chapters Needing Immediate Focus:"
            snapshot.weakestChapters.take(3).forEach { ch ->
                lines += "   • ${ch.nameEn} (${ch.subjectId}): ${ch.completionPercent}% complete, ${"%.1f".format(ch.accuracyPercent)}% accuracy across ${ch.questionsSolved} Qs."
            }
        } else {
            lines += "1. Weak Chapters: Start logging chapter practice or MCQs to identify weak spots accurately."
        }
        lines += ""

        // 2. Mistake diagnosis
        val dominantMistake = snapshot.mistakeCategoryCounts.maxByOrNull { it.value }
        if (dominantMistake != null && dominantMistake.value > 0) {
            val fix = when (dominantMistake.key) {
                MistakeCategory.C -> "Re-read core NCERT/concept notes before jumping to timed MCQs."
                MistakeCategory.F -> "Revise the Formula Bank daily for 15 minutes and write formulas from memory."
                MistakeCategory.S -> "Slow down arithmetic steps slightly and verify unit conversions (km/h ↔ m/s)."
                MistakeCategory.Q -> "Underline keywords like 'NOT', 'incorrect', or units before selecting an option."
                MistakeCategory.M -> "Use spaced repetition (D1/D3/D7) and short active-recall flashcards."
            }
            lines += "2. Primary Mistake Pattern: ${dominantMistake.key.labelEn} (${dominantMistake.value} times). Action: $fix"
        } else {
            lines += "2. Mistake Analysis: No mistakes logged yet. Any wrong MCQ will auto-appear in your Mistake Book."
        }
        lines += ""

        // 3. Revision & Backlog
        lines += "3. Revision & Backlog Status:"
        if (snapshot.overdueRevisionsCount > 0 || snapshot.dueTodayRevisionsCount > 0) {
            lines += "   • Clear ${snapshot.overdueRevisionsCount} overdue and ${snapshot.dueTodayRevisionsCount} due-today revisions before starting new chapters."
        } else {
            lines += "   • Your revision queue is clean today!"
        }
        if (snapshot.pendingGoalsCount > 0) {
            lines += "   • ${snapshot.pendingGoalsCount} study tasks are still pending—tackle the shortest task first to build momentum."
        }
        lines += ""

        // 4. Mock test & accuracy advice
        lines += "4. Mock Test & Accuracy Strategy:"
        if (snapshot.mockTestCount == 0) {
            lines += "   • Take a diagnostic Subject-wise or CBT Mock Test to benchmark speed and negative-marking control (-1/3)."
        } else {
            val acc = snapshot.overallAccuracyPercent
            val pacingAdvice = when {
                acc < 65f -> "Accuracy is ${"%.1f".format(acc)}%. Avoid blind guessing because each wrong answer costs -0.33 marks."
                acc < 80f -> "Accuracy is ${"%.1f".format(acc)}%. Review repeated mistakes in your Mistake Book to push above 85%."
                else -> "Strong accuracy (${"%.1f".format(acc)}%). Focus on speed and full 100-question stamina."
            }
            lines += "   • $pacingAdvice (Avg Mock Net Score: ${"%.2f".format(snapshot.averageMockNetScore)})"
        }

        if (userQuestion.isNotBlank()) {
            lines += ""
            lines += "Note on your question (\"${userQuestion.take(60)}\"): Configure your Gemini API key in Profile → AI Mentor Settings when online for conversational deep-dives."
        }

        return lines.joinToString("\n")
    }

    fun buildSnapshot(
        chapters: List<ChapterEntity>,
        studyMinutesLast7Days: Int,
        streakDays: Int,
        uniqueMcqsAttempted: Int,
        totalCorrect: Int,
        totalIncorrect: Int,
        mockResults: List<MockTestResultEntity>,
        revisions: List<RevisionEntity>,
        goals: List<StudyGoalEntity>,
        mistakes: List<MistakeEntity>,
        today: LocalDate = LocalDate.now()
    ): MentorAnalyticsSnapshot {
        val overallPrep = if (chapters.isEmpty()) 0 else chapters.map { it.completionPercent }.average().toInt()
        val subjectMap = chapters.groupBy { it.subjectId }
            .mapValues { (_, list) -> if (list.isEmpty()) 0 else list.map { it.completionPercent }.average().toInt() }

        val attempted = totalCorrect + totalIncorrect
        val overallAcc = if (attempted > 0) (totalCorrect * 100f) / attempted else 0f
        val avgMock = if (mockResults.isEmpty()) 0f else mockResults.map { it.netScore }.average().toFloat()

        val overdueCount = revisions.count { RevisionScheduler.classify(it, today) == RevisionBucket.OVERDUE }
        val dueTodayCount = revisions.count { RevisionScheduler.classify(it, today) == RevisionBucket.DUE_TODAY }
        val pendingGoals = goals.count { !it.isCompleted && it.dateKey == today.toString() }

        val weakest = chapters
            .filter { it.questionsSolved > 0 || it.completionPercent in 1..60 }
            .sortedWith(compareBy<ChapterEntity> { it.accuracyPercent }.thenBy { it.completionPercent })
            .take(5)

        val mistakeCounts = mistakes.groupingBy { it.mistakeCategory }.eachCount()
        val repeatedMistakes = mistakes.filter { !it.isResolved && it.repeatCount >= 2 }.take(5)

        return MentorAnalyticsSnapshot(
            overallPreparationPercent = overallPrep,
            subjectCompletionMap = subjectMap,
            totalStudyMinutesLast7Days = studyMinutesLast7Days,
            currentStreakDays = streakDays,
            uniqueMcqsAttempted = uniqueMcqsAttempted,
            totalCorrectMcqs = totalCorrect,
            totalIncorrectMcqs = totalIncorrect,
            overallAccuracyPercent = overallAcc,
            mockTestCount = mockResults.size,
            averageMockNetScore = avgMock,
            overdueRevisionsCount = overdueCount,
            dueTodayRevisionsCount = dueTodayCount,
            pendingGoalsCount = pendingGoals,
            weakestChapters = weakest,
            mistakeCategoryCounts = mistakeCounts,
            topRepeatedMistakes = repeatedMistakes,
            latestMockResult = mockResults.firstOrNull()
        )
    }
}
