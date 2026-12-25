package com.rrb.groupdmission

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rrb.groupdmission.data.local.GroupDMissionDatabase
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.data.repository.MainRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class DatabaseAndNavigationInstrumentedTest {

    private lateinit var db: GroupDMissionDatabase
    private lateinit var repository: MainRepository

    @Before
    fun setup() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        db = Room.inMemoryDatabaseBuilder(context, GroupDMissionDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        repository = MainRepository(db, UserPreferencesRepository(context))
    }

    @After
    fun tearDown() {
        db.close()
    }

    @Test
    fun seedingAndRepeatedMcqAttemptDoNotDuplicateUniqueCount() = runBlocking {
        repository.ensureSeeded()
        val chapters = db.chapterDao().getAllOnce()
        assertTrue(chapters.size >= 60)
        assertTrue(chapters.any { it.nameBn == "সংখ্যা পদ্ধতি" })

        val q = QuestionEntity(
            uniqueId = "TEST-Q-1",
            subjectId = SubjectId.SCIENCE.code,
            subCategory = "Physics",
            chapterId = "sci_phy_1",
            chapterName = "Units, Measurements & Motion",
            questionText = "জুলের একক কী?",
            optionA = "বল",
            optionB = "কার্য ও শক্তি",
            optionC = "ক্ষমতা",
            optionD = "ত্বরণ",
            correctOption = 1,
            explanation = "কার্য ও শক্তির SI একক জুল।"
        )
        repository.addManualQuestion(q)

        // Attempt 1 (incorrect) + Attempt 2 (correct) on same question
        repository.recordMcqAttempt(q, selectedOption = 0, timeSpentSeconds = 10)
        val updatedQ = db.questionDao().getById("TEST-Q-1")!!
        repository.recordMcqAttempt(updatedQ, selectedOption = 1, timeSpentSeconds = 8)

        assertEquals(1, db.mcqAttemptDao().observeUniqueAttemptedCount().first())
        assertEquals(2, db.mcqAttemptDao().observeTotalAttemptsCount().first())
        assertEquals(1, db.mistakeDao().getAllOnce().size)
    }

    @Test
    fun duplicateActiveRevisionsArePrevented() = runBlocking {
        repository.ensureSeeded()
        repository.ensureRevisionScheduled("MATHEMATICS", "math_1", "Number System", 60f)
        repository.ensureRevisionScheduled("MATHEMATICS", "math_1", "Number System", 55f)
        val active = db.revisionDao().observePending().first()
        assertEquals(1, active.count { it.chapterId == "math_1" })
    }
}
