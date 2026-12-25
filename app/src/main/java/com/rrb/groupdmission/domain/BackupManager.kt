package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.McqAttemptEntity
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.preferences.UserPreferences
import kotlinx.serialization.Serializable
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Serializable
data class BackupPayload(
    val schemaVersion: Int = CURRENT_SCHEMA_VERSION,
    val appId: String = "com.rrb.groupdmission",
    val exportedAt: Long = System.currentTimeMillis(),
    val preferences: UserPreferences = UserPreferences(),
    val chapters: List<ChapterEntity> = emptyList(),
    val questions: List<QuestionEntity> = emptyList(),
    val mcqAttempts: List<McqAttemptEntity> = emptyList(),
    val studyGoals: List<StudyGoalEntity> = emptyList(),
    val studySessions: List<StudySessionEntity> = emptyList(),
    val mistakes: List<MistakeEntity> = emptyList(),
    val revisions: List<RevisionEntity> = emptyList(),
    val mockTestResults: List<MockTestResultEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val fitnessRecords: List<FitnessRecordEntity> = emptyList()
) {
    companion object {
        const val CURRENT_SCHEMA_VERSION = 1
    }
}

data class BackupValidationResult(
    val isValid: Boolean,
    val payload: BackupPayload? = null,
    val summary: String = "",
    val error: String = ""
)

object BackupSerializer {
    private val json = Json {
        prettyPrint = true
        ignoreUnknownKeys = true
        encodeDefaults = true
    }

    fun encode(payload: BackupPayload): String = json.encodeToString(payload)

    fun validateAndDecode(rawJson: String): BackupValidationResult {
        if (rawJson.isBlank()) {
            return BackupValidationResult(isValid = false, error = "Backup file is empty.")
        }
        val payload = runCatching {
            json.decodeFromString<BackupPayload>(rawJson)
        }.getOrElse { err ->
            return BackupValidationResult(
                isValid = false,
                error = "Corrupt or incompatible JSON backup: ${err.message}"
            )
        }

        if (payload.appId != "com.rrb.groupdmission") {
            return BackupValidationResult(
                isValid = false,
                error = "This file does not belong to Group D Mission."
            )
        }
        if (payload.schemaVersion > BackupPayload.CURRENT_SCHEMA_VERSION || payload.schemaVersion < 1) {
            return BackupValidationResult(
                isValid = false,
                error = "Unsupported backup schema version: ${payload.schemaVersion}"
            )
        }

        // Deduplicate questions and chapters by primary key
        val uniqueQuestions = payload.questions.distinctBy { it.uniqueId }
        val uniqueChapters = payload.chapters.distinctBy { it.id }
        val uniqueMistakes = payload.mistakes.distinctBy { it.questionId }
        val sanitized = payload.copy(
            chapters = uniqueChapters,
            questions = uniqueQuestions,
            mistakes = uniqueMistakes
        )

        val summary = buildString {
            append("Chapters: ${sanitized.chapters.size}, ")
            append("Questions: ${sanitized.questions.size}, ")
            append("Sessions: ${sanitized.studySessions.size}, ")
            append("Mistakes: ${sanitized.mistakes.size}, ")
            append("Mocks: ${sanitized.mockTestResults.size}, ")
            append("Notes: ${sanitized.notes.size}")
        }
        return BackupValidationResult(isValid = true, payload = sanitized, summary = summary)
    }

    fun exportMistakesToCsv(mistakes: List<MistakeEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("QuestionID,Subject,Chapter,Category,RepeatCount,Resolved,SelectedAnswer,CorrectAnswer,PersonalNote")
        mistakes.forEach { m ->
            sb.appendLine(
                listOf(
                    m.questionId,
                    m.subjectId,
                    m.chapterName,
                    m.mistakeCategory.name,
                    m.repeatCount.toString(),
                    m.isResolved.toString(),
                    m.selectedOptionText,
                    m.correctOptionText,
                    m.personalNote
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    fun exportStudySessionsToCsv(sessions: List<StudySessionEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("Date,Subject,Chapter,DurationMinutes,QuestionsSolved,CorrectAnswers,Notes")
        sessions.forEach { s ->
            sb.appendLine(
                listOf(
                    s.dateKey,
                    s.subjectId,
                    s.chapterName,
                    s.durationMinutes.toString(),
                    s.questionsSolved.toString(),
                    s.correctAnswers.toString(),
                    s.notes
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    fun exportMockResultsToCsv(results: List<MockTestResultEntity>): String {
        val sb = StringBuilder()
        sb.appendLine("Title,Mode,TotalQuestions,Attempted,Correct,Incorrect,RawScore,NetScore,AccuracyPercent,TimeSpentSeconds")
        results.forEach { r ->
            sb.appendLine(
                listOf(
                    r.title,
                    r.mode.name,
                    r.totalQuestions.toString(),
                    r.attemptedCount.toString(),
                    r.correctCount.toString(),
                    r.incorrectCount.toString(),
                    "%.2f".format(r.rawScore),
                    "%.2f".format(r.netScore),
                    "%.2f".format(r.accuracyPercent),
                    r.timeSpentSeconds.toString()
                ).joinToString(",") { csvEscape(it) }
            )
        }
        return sb.toString()
    }

    private fun csvEscape(value: String): String {
        val cleaned = value.replace("\r", " ").replace("\n", " ")
        return "\"${cleaned.replace("\"", "\"\"")}\""
    }
}
