package com.rrb.groupdmission.data.local.dao

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.McqAttemptEntity
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.MockTestResultEntity
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity
import kotlinx.coroutines.flow.Flow

@Dao
interface SubjectDao {
    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    fun observeAll(): Flow<List<SubjectEntity>>

    @Query("SELECT * FROM subjects ORDER BY sortOrder ASC")
    suspend fun getAllOnce(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAll(subjects: List<SubjectEntity>)
}

@Dao
interface ChapterDao {
    @Query("SELECT * FROM chapters ORDER BY sortOrder ASC, nameEn ASC")
    fun observeAll(): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters WHERE subjectId = :subjectId ORDER BY sortOrder ASC, nameEn ASC")
    fun observeBySubject(subjectId: String): Flow<List<ChapterEntity>>

    @Query("SELECT * FROM chapters ORDER BY sortOrder ASC")
    suspend fun getAllOnce(): List<ChapterEntity>

    @Query("SELECT * FROM chapters WHERE id = :id LIMIT 1")
    suspend fun getById(id: String): ChapterEntity?

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(chapters: List<ChapterEntity>)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(chapter: ChapterEntity)

    @Update
    suspend fun update(chapter: ChapterEntity)

    @Delete
    suspend fun delete(chapter: ChapterEntity)

    @Query("DELETE FROM chapters")
    suspend fun deleteAll()
}

@Dao
interface QuestionDao {
    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    fun observeAll(): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions WHERE subjectId = :subjectId ORDER BY createdAt DESC")
    fun observeBySubject(subjectId: String): Flow<List<QuestionEntity>>

    @Query("SELECT * FROM questions ORDER BY createdAt DESC")
    suspend fun getAllOnce(): List<QuestionEntity>

    @Query("SELECT * FROM questions WHERE uniqueId = :uniqueId LIMIT 1")
    suspend fun getById(uniqueId: String): QuestionEntity?

    @Query("SELECT uniqueId FROM questions")
    suspend fun getAllIds(): List<String>

    @Query("SELECT COUNT(*) FROM questions WHERE subjectId = 'SCIENCE'")
    fun observeScienceBankCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM questions WHERE subjectId = 'SCIENCE' AND attemptCount > 0")
    fun observeScienceUniqueAttemptedCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertAllIgnore(questions: List<QuestionEntity>): List<Long>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(question: QuestionEntity)

    @Update
    suspend fun update(question: QuestionEntity)

    @Query("DELETE FROM questions")
    suspend fun deleteAll()
}

@Dao
interface McqAttemptDao {
    @Query("SELECT * FROM mcq_attempts ORDER BY attemptedAt DESC LIMIT 200")
    fun observeRecent(): Flow<List<McqAttemptEntity>>

    @Query("SELECT * FROM mcq_attempts ORDER BY attemptedAt DESC")
    suspend fun getAllOnce(): List<McqAttemptEntity>

    @Query("SELECT COUNT(DISTINCT questionId) FROM mcq_attempts")
    fun observeUniqueAttemptedCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mcq_attempts")
    fun observeTotalAttemptsCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mcq_attempts WHERE isCorrect = 1")
    fun observeTotalCorrectCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM mcq_attempts WHERE isCorrect = 0")
    fun observeTotalIncorrectCount(): Flow<Int>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(attempt: McqAttemptEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(attempts: List<McqAttemptEntity>)

    @Query("DELETE FROM mcq_attempts")
    suspend fun deleteAll()
}

@Dao
interface StudyGoalDao {
    @Query("SELECT * FROM study_goals ORDER BY dateKey DESC, startTimeLabel ASC, id DESC")
    fun observeAll(): Flow<List<StudyGoalEntity>>

    @Query("SELECT * FROM study_goals WHERE scope = :scope AND dateKey = :dateKey ORDER BY startTimeLabel ASC, id ASC")
    fun observeByScopeAndDate(scope: GoalScope, dateKey: String): Flow<List<StudyGoalEntity>>

    @Query("SELECT * FROM study_goals ORDER BY id ASC")
    suspend fun getAllOnce(): List<StudyGoalEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(goal: StudyGoalEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(goals: List<StudyGoalEntity>)

    @Update
    suspend fun update(goal: StudyGoalEntity)

    @Delete
    suspend fun delete(goal: StudyGoalEntity)

    @Query("DELETE FROM study_goals WHERE scope = :scope AND dateKey = :dateKey AND isShiftSuggested = 1")
    suspend fun deleteShiftSuggestedForDate(scope: GoalScope, dateKey: String)

    @Query("DELETE FROM study_goals")
    suspend fun deleteAll()
}

@Dao
interface StudySessionDao {
    @Query("SELECT * FROM study_sessions ORDER BY startedAt DESC")
    fun observeAll(): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions WHERE dateKey = :dateKey ORDER BY startedAt DESC")
    fun observeByDate(dateKey: String): Flow<List<StudySessionEntity>>

    @Query("SELECT * FROM study_sessions ORDER BY startedAt DESC")
    suspend fun getAllOnce(): List<StudySessionEntity>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM study_sessions WHERE dateKey = :dateKey")
    fun observeMinutesForDate(dateKey: String): Flow<Int>

    @Query("SELECT COALESCE(SUM(durationMinutes), 0) FROM study_sessions WHERE dateKey >= :fromDateKey AND dateKey <= :toDateKey")
    fun observeMinutesInRange(fromDateKey: String, toDateKey: String): Flow<Int>

    @Query("SELECT DISTINCT dateKey FROM study_sessions ORDER BY dateKey DESC")
    fun observeDistinctStudyDates(): Flow<List<String>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(session: StudySessionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(sessions: List<StudySessionEntity>)

    @Delete
    suspend fun delete(session: StudySessionEntity)

    @Query("DELETE FROM study_sessions")
    suspend fun deleteAll()
}

@Dao
interface MistakeDao {
    @Query("SELECT * FROM mistakes ORDER BY isResolved ASC, repeatCount DESC, lastMistakeAt DESC")
    fun observeAll(): Flow<List<MistakeEntity>>

    @Query("SELECT * FROM mistakes WHERE questionId = :questionId LIMIT 1")
    suspend fun getByQuestionId(questionId: String): MistakeEntity?

    @Query("SELECT * FROM mistakes ORDER BY id ASC")
    suspend fun getAllOnce(): List<MistakeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(mistake: MistakeEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(mistakes: List<MistakeEntity>)

    @Update
    suspend fun update(mistake: MistakeEntity)

    @Delete
    suspend fun delete(mistake: MistakeEntity)

    @Query("DELETE FROM mistakes")
    suspend fun deleteAll()
}

@Dao
interface RevisionDao {
    @Query("SELECT * FROM revisions ORDER BY isCompleted ASC, scheduledDate ASC")
    fun observeAll(): Flow<List<RevisionEntity>>

    @Query("SELECT * FROM revisions WHERE isCompleted = 0 ORDER BY scheduledDate ASC")
    fun observePending(): Flow<List<RevisionEntity>>

    @Query("SELECT * FROM revisions WHERE chapterId = :chapterId AND isCompleted = 0 LIMIT 1")
    suspend fun getActiveByChapter(chapterId: String): RevisionEntity?

    @Query("SELECT * FROM revisions ORDER BY id ASC")
    suspend fun getAllOnce(): List<RevisionEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(revision: RevisionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(revisions: List<RevisionEntity>)

    @Update
    suspend fun update(revision: RevisionEntity)

    @Delete
    suspend fun delete(revision: RevisionEntity)

    @Query("DELETE FROM revisions")
    suspend fun deleteAll()
}

@Dao
interface MockTestDao {
    @Query("SELECT * FROM mock_test_results ORDER BY takenAt DESC")
    fun observeAll(): Flow<List<MockTestResultEntity>>

    @Query("SELECT * FROM mock_test_results WHERE id = :id LIMIT 1")
    suspend fun getById(id: Long): MockTestResultEntity?

    @Query("SELECT * FROM mock_test_results ORDER BY takenAt DESC")
    suspend fun getAllOnce(): List<MockTestResultEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(result: MockTestResultEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(results: List<MockTestResultEntity>)

    @Delete
    suspend fun delete(result: MockTestResultEntity)

    @Query("DELETE FROM mock_test_results")
    suspend fun deleteAll()
}

@Dao
interface NoteDao {
    @Query("SELECT * FROM notes ORDER BY isBookmarked DESC, updatedAt DESC")
    fun observeAll(): Flow<List<NoteEntity>>

    @Query("SELECT * FROM notes ORDER BY id ASC")
    suspend fun getAllOnce(): List<NoteEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(note: NoteEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllIgnore(notes: List<NoteEntity>)

    @Delete
    suspend fun delete(note: NoteEntity)

    @Query("DELETE FROM notes")
    suspend fun deleteAll()
}

@Dao
interface FitnessDao {
    @Query("SELECT * FROM fitness_records ORDER BY dateKey DESC, createdAt DESC")
    fun observeAll(): Flow<List<FitnessRecordEntity>>

    @Query("SELECT * FROM fitness_records ORDER BY id ASC")
    suspend fun getAllOnce(): List<FitnessRecordEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insert(record: FitnessRecordEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(records: List<FitnessRecordEntity>)

    @Delete
    suspend fun delete(record: FitnessRecordEntity)

    @Query("DELETE FROM fitness_records")
    suspend fun deleteAll()
}
