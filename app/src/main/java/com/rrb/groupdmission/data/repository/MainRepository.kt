package com.rrb.groupdmission.data.repository

import androidx.room.withTransaction
import com.rrb.groupdmission.data.local.GroupDMissionDatabase
import com.rrb.groupdmission.data.local.SeedData
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.ChapterStatus
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.McqAttemptEntity
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity
import com.rrb.groupdmission.data.local.entity.WorkShift
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.domain.BackupPayload
import com.rrb.groupdmission.domain.ChapterCompletionValidator
import com.rrb.groupdmission.domain.CompletionValidationResult
import com.rrb.groupdmission.domain.QuestionReviewItem
import com.rrb.groupdmission.domain.RevisionScheduler
import com.rrb.groupdmission.domain.ShiftScheduleGenerator
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import java.time.LocalDate

class MainRepository(
    private val db: GroupDMissionDatabase,
    private val prefsRepo: UserPreferencesRepository
) {
    val subjects: Flow<List<SubjectEntity>> = db.subjectDao().observeAll()
    val chapters: Flow<List<ChapterEntity>> = db.chapterDao().observeAll()
    val questions: Flow<List<QuestionEntity>> = db.questionDao().observeAll()
    val scienceBankCount: Flow<Int> = db.questionDao().observeScienceBankCount()
    val scienceUniqueAttempted: Flow<Int> = db.questionDao().observeScienceUniqueAttemptedCount()
    val uniqueMcqAttemptedCount: Flow<Int> = db.mcqAttemptDao().observeUniqueAttemptedCount()
    val totalAttemptsCount: Flow<Int> = db.mcqAttemptDao().observeTotalAttemptsCount()
    val totalCorrectCount: Flow<Int> = db.mcqAttemptDao().observeTotalCorrectCount()
    val totalIncorrectCount: Flow<Int> = db.mcqAttemptDao().observeTotalIncorrectCount()
    val studyGoals: Flow<List<StudyGoalEntity>> = db.studyGoalDao().observeAll()
    val studySessions: Flow<List<StudySessionEntity>> = db.studySessionDao().observeAll()
    val mistakes: Flow<List<MistakeEntity>> = db.mistakeDao().observeAll()
    val revisions: Flow<List<RevisionEntity>> = db.revisionDao().observeAll()
    val mockTestResults: Flow<List<MockTestResultEntity>> = db.mockTestDao().observeAll()
    val notes: Flow<List<NoteEntity>> = db.noteDao().observeAll()
    val fitnessRecords: Flow<List<FitnessRecordEntity>> = db.fitnessDao().observeAll()

    fun observeStudyMinutesToday(today: LocalDate = LocalDate.now()): Flow<Int> =
        db.studySessionDao().observeMinutesForDate(today.toString())

    fun observeStudyMinutesLast7Days(today: LocalDate = LocalDate.now()): Flow<Int> =
        db.studySessionDao().observeMinutesInRange(
            fromDateKey = today.minusDays(6).toString(),
            toDateKey = today.toString()
        )

    fun observeStudyStreak(today: LocalDate = LocalDate.now()): Flow<Int> =
        db.studySessionDao().observeDistinctStudyDates().map { dateKeys ->
            calculateStreak(dateKeys, today)
        }

    fun calculateStreak(dateKeysDesc: List<String>, today: LocalDate = LocalDate.now()): Int {
        if (dateKeysDesc.isEmpty()) return 0
        val parsed = dateKeysDesc.mapNotNull { runCatching { LocalDate.parse(it) }.getOrNull() }.toSet()
        var cursor = if (today in parsed) today else if (today.minusDays(1) in parsed) today.minusDays(1) else return 0
        var streak = 0
        while (cursor in parsed) {
            streak++
            cursor = cursor.minusDays(1)
        }
        return streak
    }

    /**
     * Idempotent first-run database initialization. Never overwrites existing user records.
     */
    suspend fun ensureSeeded() {
        db.withTransaction {
            if (db.subjectDao().getAllOnce().isEmpty()) {
                db.subjectDao().insertAll(SeedData.subjects())
            }
            if (db.chapterDao().getAllOnce().isEmpty()) {
                db.chapterDao().insertAllIgnore(SeedData.chapters())
            }
            if (db.questionDao().getAllIds().isEmpty()) {
                db.questionDao().insertAllIgnore(SeedData.starterQuestions())
            }
            if (db.noteDao().getAllOnce().isEmpty()) {
                db.noteDao().insertAllIgnore(SeedData.starterNotes())
            }
        }
    }

    // --- Chapters & Syllabus ---

    suspend fun updateChapter(chapter: ChapterEntity): CompletionValidationResult {
        if (chapter.status == ChapterStatus.COMPLETED) {
            val validation = ChapterCompletionValidator.validateCompletion(chapter)
            if (!validation.isAllowed) {
                return validation
            }
        }
        db.chapterDao().update(chapter.copy(updatedAt = System.currentTimeMillis()))
        // Auto-schedule revision when chapter enters PRACTICE or REVISION
        if (chapter.status == ChapterStatus.REVISION || chapter.practicePercent >= 60) {
            ensureRevisionScheduled(
                subjectId = chapter.subjectId,
                chapterId = chapter.id,
                chapterName = chapter.nameEn,
                accuracyPercent = chapter.accuracyPercent.takeIf { chapter.questionsSolved > 0 } ?: 75f
            )
        }
        return CompletionValidationResult(isAllowed = true, missingRequirements = emptyList())
    }

    suspend fun addCustomChapter(
        subjectId: String,
        subCategory: String,
        nameEn: String,
        nameBn: String,
        description: String
    ) {
        val cleanEn = nameEn.trim()
        if (cleanEn.isEmpty()) return
        val entity = ChapterEntity(
            id = "custom_${System.currentTimeMillis()}",
            subjectId = subjectId,
            subCategory = subCategory.ifBlank { "Custom" },
            nameEn = cleanEn,
            nameBn = nameBn.trim().ifEmpty { cleanEn },
            description = description.trim(),
            isCustom = true,
            sortOrder = 999
        )
        db.chapterDao().upsert(entity)
    }

    suspend fun deleteCustomChapter(chapter: ChapterEntity) {
        if (chapter.isCustom) {
            db.chapterDao().delete(chapter)
        }
    }

    suspend fun logChapterPractice(
        chapter: ChapterEntity,
        solved: Int,
        correct: Int,
        incorrect: Int,
        durationMinutes: Int,
        notes: String = ""
    ) {
        if (solved <= 0) return
        val safeCorrect = correct.coerceIn(0, solved)
        val safeIncorrect = incorrect.coerceIn(0, solved - safeCorrect)
        val addedSeconds = (durationMinutes.coerceAtLeast(1) * 60L)

        db.withTransaction {
            val newSolved = chapter.questionsSolved + solved
            val newCorrect = chapter.correctAnswers + safeCorrect
            val newIncorrect = chapter.incorrectAnswers + safeIncorrect
            val newPracticePct = (chapter.practicePercent + (solved / 2).coerceAtLeast(5)).coerceAtMost(100)
            val updatedChapter = chapter.copy(
                questionsSolved = newSolved,
                correctAnswers = newCorrect,
                incorrectAnswers = newIncorrect,
                totalTimeSeconds = chapter.totalTimeSeconds + addedSeconds,
                practicePercent = newPracticePct,
                status = if (chapter.status == ChapterStatus.NOT_STARTED) ChapterStatus.PRACTICE else chapter.status,
                updatedAt = System.currentTimeMillis()
            )
            db.chapterDao().update(updatedChapter)
            db.studySessionDao().insert(
                StudySessionEntity(
                    dateKey = LocalDate.now().toString(),
                    subjectId = chapter.subjectId,
                    chapterId = chapter.id,
                    chapterName = chapter.nameEn,
                    durationMinutes = durationMinutes.coerceAtLeast(1),
                    questionsSolved = solved,
                    correctAnswers = safeCorrect,
                    notes = notes.ifBlank { "Chapter practice logged" }
                )
            )
        }

        val sessionAcc = (safeCorrect * 100f) / solved
        ensureRevisionScheduled(
            subjectId = chapter.subjectId,
            chapterId = chapter.id,
            chapterName = chapter.nameEn,
            accuracyPercent = sessionAcc
        )
    }

    // --- Study Goals & Sessions ---

    suspend fun addStudyGoal(goal: StudyGoalEntity) {
        db.studyGoalDao().insert(goal)
    }

    suspend fun updateStudyGoal(goal: StudyGoalEntity) {
        db.studyGoalDao().update(goal)
    }

    suspend fun deleteStudyGoal(goal: StudyGoalEntity) {
        db.studyGoalDao().delete(goal)
    }

    suspend fun generateShiftScheduleForDate(
        date: LocalDate,
        shift: WorkShift,
        sleepHours: Float,
        studyHours: Float
    ): String {
        val chaptersList = db.chapterDao().getAllOnce()
        val prioritized = chaptersList
            .filter { it.status != ChapterStatus.COMPLETED }
            .sortedWith(compareBy<ChapterEntity> { it.completionPercent }.thenBy { it.accuracyPercent })
            .take(4)

        val plan = ShiftScheduleGenerator.generateForShift(
            date = date,
            shift = shift,
            sleepHours = sleepHours,
            requestedStudyHours = studyHours,
            prioritizedChapters = prioritized
        )
        db.withTransaction {
            db.studyGoalDao().deleteShiftSuggestedForDate(GoalScope.DAILY, date.toString())
            db.studyGoalDao().insertAll(plan.goals)
        }
        return plan.note
    }

    suspend fun logStudySession(session: StudySessionEntity) {
        db.studySessionDao().insert(session)
    }

    suspend fun deleteStudySession(session: StudySessionEntity) {
        db.studySessionDao().delete(session)
    }

    // --- Questions & MCQ Attempts ---

    suspend fun getAllQuestionIds(): Set<String> = db.questionDao().getAllIds().toSet()

    suspend fun importQuestions(questions: List<QuestionEntity>): Int {
        if (questions.isEmpty()) return 0
        val inserted = db.questionDao().insertAllIgnore(questions)
        return inserted.count { it != -1L }
    }

    suspend fun addManualQuestion(question: QuestionEntity) {
        db.questionDao().upsert(question)
    }

    suspend fun toggleQuestionBookmark(question: QuestionEntity) {
        db.questionDao().update(question.copy(isBookmarked = !question.isBookmarked))
    }

    suspend fun toggleQuestionMastered(question: QuestionEntity) {
        db.questionDao().update(question.copy(isMastered = !question.isMastered))
    }

    /**
     * Records a single MCQ attempt. Updates question statistics without duplicating the question row,
     * logs the attempt history, and automatically captures mistakes into the Smart Mistake Book.
     */
    suspend fun recordMcqAttempt(
        question: QuestionEntity,
        selectedOption: Int,
        timeSpentSeconds: Int,
        defaultMistakeCategory: MistakeCategory = MistakeCategory.C
    ) {
        val isCorrect = selectedOption == question.correctOption
        val now = System.currentTimeMillis()
        db.withTransaction {
            db.mcqAttemptDao().insert(
                McqAttemptEntity(
                    questionId = question.uniqueId,
                    subjectId = question.subjectId,
                    chapterId = question.chapterId,
                    selectedOption = selectedOption,
                    isCorrect = isCorrect,
                    timeSpentSeconds = timeSpentSeconds.coerceAtLeast(1),
                    attemptedAt = now
                )
            )

            val newAttemptCount = question.attemptCount + 1
            val newCorrectCount = question.correctCount + if (isCorrect) 1 else 0
            val firstCorrect = question.firstAttemptCorrect ?: isCorrect
            val mastered = isCorrect && newCorrectCount >= 2

            db.questionDao().update(
                question.copy(
                    attemptCount = newAttemptCount,
                    correctCount = newCorrectCount,
                    firstAttemptCorrect = firstCorrect,
                    lastAttemptCorrect = isCorrect,
                    lastAttemptAt = now,
                    isMastered = mastered || question.isMastered,
                    needsRevision = !isCorrect
                )
            )

            question.chapterId?.let { chId ->
                db.chapterDao().getById(chId)?.let { ch ->
                    db.chapterDao().update(
                        ch.copy(
                            questionsSolved = ch.questionsSolved + 1,
                            correctAnswers = ch.correctAnswers + if (isCorrect) 1 else 0,
                            incorrectAnswers = ch.incorrectAnswers + if (!isCorrect) 1 else 0,
                            totalTimeSeconds = ch.totalTimeSeconds + timeSpentSeconds.coerceAtLeast(1),
                            updatedAt = now
                        )
                    )
                }
            }

            if (!isCorrect) {
                upsertMistakeInternal(
                    questionId = question.uniqueId,
                    questionText = question.questionText,
                    selectedOptionText = question.optionText(selectedOption),
                    correctOptionText = question.optionText(question.correctOption),
                    explanation = question.explanation,
                    subjectId = question.subjectId,
                    chapterId = question.chapterId,
                    chapterName = question.chapterName,
                    category = defaultMistakeCategory
                )
            }
        }
    }

    private suspend fun upsertMistakeInternal(
        questionId: String,
        questionText: String,
        selectedOptionText: String,
        correctOptionText: String,
        explanation: String,
        subjectId: String,
        chapterId: String?,
        chapterName: String,
        category: MistakeCategory
    ) {
        val existing = db.mistakeDao().getByQuestionId(questionId)
        val now = System.currentTimeMillis()
        if (existing != null) {
            db.mistakeDao().update(
                existing.copy(
                    selectedOptionText = selectedOptionText,
                    repeatCount = existing.repeatCount + 1,
                    isResolved = false,
                    lastMistakeAt = now
                )
            )
        } else {
            db.mistakeDao().upsert(
                MistakeEntity(
                    questionId = questionId,
                    questionText = questionText,
                    selectedOptionText = selectedOptionText,
                    correctOptionText = correctOptionText,
                    explanation = explanation,
                    subjectId = subjectId,
                    chapterId = chapterId,
                    chapterName = chapterName,
                    mistakeCategory = category,
                    lastMistakeAt = now,
                    createdAt = now
                )
            )
        }
    }

    // --- Mistakes ---

    suspend fun addManualMistake(mistake: MistakeEntity) {
        val existing = db.mistakeDao().getByQuestionId(mistake.questionId)
        if (existing != null) {
            db.mistakeDao().update(
                existing.copy(
                    repeatCount = existing.repeatCount + 1,
                    isResolved = false,
                    mistakeCategory = mistake.mistakeCategory,
                    personalNote = mistake.personalNote.ifBlank { existing.personalNote },
                    lastMistakeAt = System.currentTimeMillis()
                )
            )
        } else {
            db.mistakeDao().upsert(mistake)
        }
    }

    suspend fun updateMistake(mistake: MistakeEntity) {
        db.mistakeDao().update(mistake)
    }

    suspend fun deleteMistake(mistake: MistakeEntity) {
        db.mistakeDao().delete(mistake)
    }

    // --- Revisions (duplicate-free) ---

    suspend fun ensureRevisionScheduled(
        subjectId: String,
        chapterId: String,
        chapterName: String,
        accuracyPercent: Float
    ) {
        val existing = db.revisionDao().getActiveByChapter(chapterId)
        val today = LocalDate.now()
        if (existing != null) {
            // Avoid duplicate active revisions; shorten date only if accuracy < 70%
            if (accuracyPercent < 70f) {
                val earlierDate = RevisionScheduler.nextScheduledDate(today, 1).toString()
                if (earlierDate < existing.scheduledDate) {
                    db.revisionDao().update(
                        existing.copy(
                            intervalDays = 1,
                            scheduledDate = earlierDate,
                            lastAccuracyPercent = accuracyPercent
                        )
                    )
                }
            }
            return
        }

        val initialInterval = when {
            accuracyPercent >= 90f -> 3
            accuracyPercent >= 70f -> 1
            else -> 1
        }
        db.revisionDao().upsert(
            RevisionEntity(
                subjectId = subjectId,
                chapterId = chapterId,
                chapterName = chapterName,
                intervalDays = initialInterval,
                scheduledDate = RevisionScheduler.nextScheduledDate(today, initialInterval).toString(),
                lastAccuracyPercent = accuracyPercent
            )
        )
    }

    suspend fun scheduleManualRevision(
        subjectId: String,
        chapterId: String,
        chapterName: String,
        scheduledDate: LocalDate,
        notes: String
    ) {
        val existing = db.revisionDao().getActiveByChapter(chapterId)
        if (existing != null) {
            db.revisionDao().update(
                existing.copy(
                    scheduledDate = scheduledDate.toString(),
                    notes = notes
                )
            )
        } else {
            db.revisionDao().upsert(
                RevisionEntity(
                    subjectId = subjectId,
                    chapterId = chapterId,
                    chapterName = chapterName,
                    intervalDays = 1,
                    scheduledDate = scheduledDate.toString(),
                    notes = notes
                )
            )
        }
    }

    suspend fun completeRevisionAndScheduleNext(revision: RevisionEntity, postAccuracy: Float) {
        val today = LocalDate.now()
        val nextInterval = RevisionScheduler.computeNextInterval(revision.intervalDays, postAccuracy)
        val nextDate = RevisionScheduler.nextScheduledDate(today, nextInterval)

        db.withTransaction {
            db.revisionDao().update(
                revision.copy(
                    isCompleted = true,
                    completedDate = today.toString(),
                    lastAccuracyPercent = postAccuracy
                )
            )
            // Update chapter revisionDone flag
            db.chapterDao().getById(revision.chapterId)?.let { ch ->
                db.chapterDao().update(
                    ch.copy(revisionDone = true, updatedAt = System.currentTimeMillis())
                )
            }
            // Schedule next spaced-repetition cycle if no other active revision exists
            if (db.revisionDao().getActiveByChapter(revision.chapterId) == null) {
                db.revisionDao().upsert(
                    RevisionEntity(
                        subjectId = revision.subjectId,
                        chapterId = revision.chapterId,
                        chapterName = revision.chapterName,
                        intervalDays = nextInterval,
                        scheduledDate = nextDate.toString(),
                        lastAccuracyPercent = postAccuracy,
                        notes = revision.notes
                    )
                )
            }
        }
    }

    suspend fun deleteRevision(revision: RevisionEntity) {
        db.revisionDao().delete(revision)
    }

    // --- Mock Tests ---

    suspend fun saveMockTestResult(
        result: MockTestResultEntity,
        reviews: List<QuestionReviewItem>,
        autoLogMistakes: Boolean = true
    ): Long {
        return db.withTransaction {
            val id = db.mockTestDao().insert(result)
            if (autoLogMistakes) {
                reviews.filter { it.selectedOption != null && !it.isCorrect }.forEach { item ->
                    upsertMistakeInternal(
                        questionId = item.questionId,
                        questionText = item.questionText,
                        selectedOptionText = item.selectedOptionText,
                        correctOptionText = item.correctOptionText,
                        explanation = item.explanation,
                        subjectId = item.subjectId,
                        chapterId = item.chapterId,
                        chapterName = item.chapterName,
                        category = MistakeCategory.C
                    )
                }
            }
            id
        }
    }

    suspend fun deleteMockTestResult(result: MockTestResultEntity) {
        db.mockTestDao().delete(result)
    }

    // --- Notes ---

    suspend fun saveNote(note: NoteEntity) {
        db.noteDao().upsert(note.copy(updatedAt = System.currentTimeMillis()))
    }

    suspend fun deleteNote(note: NoteEntity) {
        db.noteDao().delete(note)
    }

    // --- Fitness ---

    suspend fun addFitnessRecord(record: FitnessRecordEntity) {
        db.fitnessDao().insert(record)
    }

    suspend fun deleteFitnessRecord(record: FitnessRecordEntity) {
        db.fitnessDao().delete(record)
    }

    // --- Backup & Restore ---

    suspend fun createBackupPayload(preferences: com.rrb.groupdmission.data.preferences.UserPreferences): BackupPayload {
        return BackupPayload(
            preferences = preferences,
            chapters = db.chapterDao().getAllOnce(),
            questions = db.questionDao().getAllOnce(),
            mcqAttempts = db.mcqAttemptDao().getAllOnce(),
            studyGoals = db.studyGoalDao().getAllOnce(),
            studySessions = db.studySessionDao().getAllOnce(),
            mistakes = db.mistakeDao().getAllOnce(),
            revisions = db.revisionDao().getAllOnce(),
            mockTestResults = db.mockTestDao().getAllOnce(),
            notes = db.noteDao().getAllOnce(),
            fitnessRecords = db.fitnessDao().getAllOnce()
        )
    }

    suspend fun restoreFromBackup(payload: BackupPayload) {
        db.withTransaction {
            db.subjectDao().insertAll(SeedData.subjects())
            db.mcqAttemptDao().deleteAll()
            db.studyGoalDao().deleteAll()
            db.studySessionDao().deleteAll()
            db.mistakeDao().deleteAll()
            db.revisionDao().deleteAll()
            db.mockTestDao().deleteAll()
            db.noteDao().deleteAll()
            db.fitnessDao().deleteAll()
            db.questionDao().deleteAll()
            db.chapterDao().deleteAll()

            db.chapterDao().insertAllIgnore(payload.chapters.ifEmpty { SeedData.chapters() })
            db.questionDao().insertAllIgnore(payload.questions)
            db.mcqAttemptDao().insertAll(payload.mcqAttempts)
            db.studyGoalDao().insertAll(payload.studyGoals)
            db.studySessionDao().insertAll(payload.studySessions)
            db.mistakeDao().insertAll(payload.mistakes)
            db.revisionDao().insertAll(payload.revisions)
            db.mockTestDao().insertAll(payload.mockTestResults)
            db.noteDao().insertAllIgnore(payload.notes)
            db.fitnessDao().insertAll(payload.fitnessRecords)
        }
        prefsRepo.restorePreferences(payload.preferences)
    }

    suspend fun resetAllUserProgress() {
        db.withTransaction {
            db.mcqAttemptDao().deleteAll()
            db.studyGoalDao().deleteAll()
            db.studySessionDao().deleteAll()
            db.mistakeDao().deleteAll()
            db.revisionDao().deleteAll()
            db.mockTestDao().deleteAll()
            db.fitnessDao().deleteAll()
            db.noteDao().deleteAll()
            db.questionDao().deleteAll()
            db.chapterDao().deleteAll()

            db.subjectDao().insertAll(SeedData.subjects())
            db.chapterDao().insertAllIgnore(SeedData.chapters())
            db.questionDao().insertAllIgnore(SeedData.starterQuestions())
            db.noteDao().insertAllIgnore(SeedData.starterNotes())
        }
    }
}
