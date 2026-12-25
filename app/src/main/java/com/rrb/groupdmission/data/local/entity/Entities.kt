package com.rrb.groupdmission.data.local.entity

import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Index
import androidx.room.PrimaryKey
import kotlinx.serialization.Serializable

@Serializable
enum class SubjectId(val code: String) {
    MATHEMATICS("MATHEMATICS"),
    REASONING("REASONING"),
    SCIENCE("SCIENCE"),
    GENERAL_AWARENESS("GENERAL_AWARENESS")
}

@Serializable
enum class ChapterStatus {
    NOT_STARTED,
    LEARNING,
    PRACTICE,
    REVISION,
    COMPLETED
}

@Serializable
enum class DifficultyLevel {
    EASY,
    MEDIUM,
    HARD
}

@Serializable
enum class MistakeCategory(val code: String, val labelEn: String, val labelBn: String) {
    C("C", "Concept Error", "ধারণাগত ভুল"),
    F("F", "Formula Error", "সূত্রের ভুল"),
    S("S", "Calculation Error", "গণনার ভুল"),
    Q("Q", "Question Understanding Error", "প্রশ্ন বোঝার ভুল"),
    M("M", "Memory Error", "স্মৃতিজনিত ভুল")
}

@Serializable
enum class GoalScope {
    DAILY,
    WEEKLY,
    MONTHLY
}

@Serializable
enum class WorkShift(val startHour: Int, val endHour: Int) {
    MORNING_SHIFT(7, 15),
    EVENING_SHIFT(15, 23),
    NIGHT_SHIFT(23, 7)
}

@Serializable
enum class MockTestMode {
    FULL_CBT,
    SUBJECT_WISE,
    CHAPTER_WISE,
    PYQ,
    CUSTOM
}

@Serializable
enum class NoteCategory(val labelEn: String, val labelBn: String) {
    MATH_FORMULAS("Mathematics Formulas", "গণিতের সূত্র"),
    PHYSICS_FORMULAS("Physics Formulas", "পদার্থবিজ্ঞানের সূত্র"),
    CHEMISTRY_NOTES("Chemistry Notes", "রসায়ন নোটস"),
    BIOLOGY_FACTS("Biology Facts", "জীববিজ্ঞানের তথ্য"),
    HISTORY_NOTES("History Notes", "ইতিহাস নোটস"),
    GEOGRAPHY_NOTES("Geography Notes", "ভূগোল নোটস"),
    POLITY_NOTES("Polity Notes", "সংবিধান ও রাজনীতি নোটস")
}

@Serializable
enum class FitnessRecordType {
    RUN,
    STRENGTH,
    REST
}

@Serializable
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey val id: String,
    val nameEn: String,
    val nameBn: String,
    val targetQuestions: Int,
    val sortOrder: Int
)

@Serializable
@Entity(
    tableName = "chapters",
    foreignKeys = [
        ForeignKey(
            entity = SubjectEntity::class,
            parentColumns = ["id"],
            childColumns = ["subjectId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("subjectId")]
)
data class ChapterEntity(
    @PrimaryKey val id: String,
    val subjectId: String,
    val subCategory: String,
    val nameEn: String,
    val nameBn: String,
    val description: String,
    val status: ChapterStatus = ChapterStatus.NOT_STARTED,
    val conceptCompleted: Boolean = false,
    val practicePercent: Int = 0,
    val pyqPercent: Int = 0,
    val testScorePercent: Int = 0,
    val revisionDone: Boolean = false,
    val formulaRevised: Boolean = false,
    val questionsSolved: Int = 0,
    val correctAnswers: Int = 0,
    val incorrectAnswers: Int = 0,
    val totalTimeSeconds: Long = 0L,
    val personalNotes: String = "",
    val isCustom: Boolean = false,
    val sortOrder: Int = 0,
    val updatedAt: Long = System.currentTimeMillis()
) {
    val completionPercent: Int
        get() {
            val conceptScore = if (conceptCompleted) 25 else 0
            val practiceScore = (practicePercent.coerceIn(0, 100) * 0.30).toInt()
            val pyqScore = (pyqPercent.coerceIn(0, 100) * 0.25).toInt()
            val testScore = (testScorePercent.coerceIn(0, 100) * 0.10).toInt()
            val revScore = if (revisionDone) 10 else 0
            return (conceptScore + practiceScore + pyqScore + testScore + revScore).coerceIn(0, 100)
        }

    val accuracyPercent: Float
        get() = if (questionsSolved > 0) (correctAnswers * 100f) / questionsSolved else 0f

    val avgSolvingTimeSeconds: Float
        get() = if (questionsSolved > 0) totalTimeSeconds.toFloat() / questionsSolved else 0f
}

@Serializable
@Entity(
    tableName = "questions",
    indices = [Index("subjectId"), Index("subCategory"), Index("chapterId")]
)
data class QuestionEntity(
    @PrimaryKey val uniqueId: String,
    val subjectId: String,
    val subCategory: String,
    val chapterId: String? = null,
    val chapterName: String,
    val questionText: String,
    val optionA: String,
    val optionB: String,
    val optionC: String,
    val optionD: String,
    val correctOption: Int, // 0 = A, 1 = B, 2 = C, 3 = D
    val explanation: String,
    val difficulty: DifficultyLevel = DifficultyLevel.MEDIUM,
    val source: String = "Practice Bank",
    val isPyq: Boolean = false,
    val publicationDate: String? = null,
    val isBookmarked: Boolean = false,
    val isMastered: Boolean = false,
    val needsRevision: Boolean = false,
    val attemptCount: Int = 0,
    val correctCount: Int = 0,
    val firstAttemptCorrect: Boolean? = null,
    val lastAttemptCorrect: Boolean? = null,
    val lastAttemptAt: Long? = null,
    val createdAt: Long = System.currentTimeMillis()
) {
    fun optionText(index: Int): String = when (index) {
        0 -> optionA
        1 -> optionB
        2 -> optionC
        3 -> optionD
        else -> ""
    }
}

@Serializable
@Entity(
    tableName = "mcq_attempts",
    foreignKeys = [
        ForeignKey(
            entity = QuestionEntity::class,
            parentColumns = ["uniqueId"],
            childColumns = ["questionId"],
            onDelete = ForeignKey.CASCADE
        )
    ],
    indices = [Index("questionId"), Index("subjectId"), Index("attemptedAt")]
)
data class McqAttemptEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val subjectId: String,
    val chapterId: String? = null,
    val selectedOption: Int,
    val isCorrect: Boolean,
    val timeSpentSeconds: Int,
    val attemptedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "study_goals",
    indices = [Index("scope"), Index("dateKey"), Index("subjectId")]
)
data class StudyGoalEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val scope: GoalScope,
    val dateKey: String,
    val subjectId: String,
    val chapterId: String? = null,
    val chapterName: String = "",
    val title: String,
    val plannedMinutes: Int,
    val actualMinutes: Int = 0,
    val startTimeLabel: String = "",
    val endTimeLabel: String = "",
    val isShiftSuggested: Boolean = false,
    val isCompleted: Boolean = false,
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "study_sessions",
    indices = [Index("dateKey"), Index("subjectId"), Index("chapterId")]
)
data class StudySessionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val subjectId: String,
    val chapterId: String? = null,
    val chapterName: String = "",
    val durationMinutes: Int,
    val questionsSolved: Int = 0,
    val correctAnswers: Int = 0,
    val notes: String = "",
    val startedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "mistakes",
    indices = [Index(value = ["questionId"], unique = true), Index("subjectId"), Index("mistakeCategory")]
)
data class MistakeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val questionId: String,
    val questionText: String,
    val selectedOptionText: String,
    val correctOptionText: String,
    val explanation: String,
    val subjectId: String,
    val chapterId: String? = null,
    val chapterName: String,
    val mistakeCategory: MistakeCategory = MistakeCategory.C,
    val personalNote: String = "",
    val repeatCount: Int = 1,
    val isResolved: Boolean = false,
    val lastMistakeAt: Long = System.currentTimeMillis(),
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "revisions",
    indices = [Index("chapterId"), Index("scheduledDate"), Index("isCompleted")]
)
data class RevisionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val subjectId: String,
    val chapterId: String,
    val chapterName: String,
    val intervalDays: Int,
    val scheduledDate: String,
    val isCompleted: Boolean = false,
    val completedDate: String? = null,
    val lastAccuracyPercent: Float? = null,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "mock_test_results",
    indices = [Index("mode"), Index("takenAt")]
)
data class MockTestResultEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val mode: MockTestMode,
    val totalQuestions: Int,
    val attemptedCount: Int,
    val correctCount: Int,
    val incorrectCount: Int,
    val unattemptedCount: Int,
    val rawScore: Float,
    val netScore: Float,
    val negativeMarkingRatio: Float,
    val accuracyPercent: Float,
    val timeSpentSeconds: Long,
    val durationLimitSeconds: Long,
    val subjectBreakdownJson: String,
    val questionReviewJson: String,
    val takenAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "notes",
    indices = [Index("category"), Index("isBookmarked")]
)
data class NoteEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: NoteCategory,
    val title: String,
    val content: String,
    val isBookmarked: Boolean = false,
    val updatedAt: Long = System.currentTimeMillis()
)

@Serializable
@Entity(
    tableName = "fitness_records",
    indices = [Index("dateKey"), Index("recordType")]
)
data class FitnessRecordEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val dateKey: String,
    val recordType: FitnessRecordType,
    val distanceMeters: Int = 0,
    val durationSeconds: Int = 0,
    val thousandMeterEquivalentSec: Int = 0,
    val strengthSummary: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
