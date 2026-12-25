package com.rrb.groupdmission

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.MockTestMode
import com.rrb.groupdmission.data.local.entity.QuestionEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.data.local.entity.WorkShift
import com.rrb.groupdmission.domain.BackupPayload
import com.rrb.groupdmission.domain.BackupSerializer
import com.rrb.groupdmission.domain.ChapterCompletionValidator
import com.rrb.groupdmission.domain.MockTestScorer
import com.rrb.groupdmission.domain.OfflineMentorEngine
import com.rrb.groupdmission.domain.PetStandards
import com.rrb.groupdmission.domain.QuestionImporter
import com.rrb.groupdmission.domain.RevisionBucket
import com.rrb.groupdmission.domain.RevisionScheduler
import com.rrb.groupdmission.domain.ShiftScheduleGenerator
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import java.time.LocalDate

class DomainLogicUnitTests {

    @Test
    fun chapterCannotCompleteFromLessonAlone() {
        val lessonOnly = ChapterEntity(
            id = "math_1",
            subjectId = SubjectId.MATHEMATICS.code,
            subCategory = "Mathematics",
            nameEn = "Number System",
            nameBn = "সংখ্যা পদ্ধতি",
            description = "Test",
            conceptCompleted = true,
            practicePercent = 10,
            pyqPercent = 0,
            revisionDone = false
        )
        val result = ChapterCompletionValidator.validateCompletion(lessonOnly)
        assertFalse(result.isAllowed)
        assertTrue(result.missingRequirements.size >= 3)

        val ready = lessonOnly.copy(
            practicePercent = 70,
            pyqPercent = 60,
            revisionDone = true
        )
        assertTrue(ChapterCompletionValidator.validateCompletion(ready).isAllowed)
    }

    @Test
    fun shiftScheduleGeneratorRespectsWorkAndSleep() {
        val today = LocalDate.of(2026, 12, 25)
        val plan = ShiftScheduleGenerator.generateForShift(
            date = today,
            shift = WorkShift.NIGHT_SHIFT,
            sleepHours = 7.5f,
            requestedStudyHours = 12f, // unrealistic request should be capped
            prioritizedChapters = emptyList()
        )
        assertTrue(plan.goals.isNotEmpty())
        assertTrue(plan.shiftWindow.maxRealisticStudyMinutes <= 8 * 60 + 30)
        assertTrue(plan.goals.all { it.isShiftSuggested && it.dateKey == "2026-12-25" })
    }

    @Test
    fun revisionSchedulerAdjustsByAccuracy() {
        assertEquals(7, RevisionScheduler.computeNextInterval(1, 95f))
        assertEquals(3, RevisionScheduler.computeNextInterval(1, 75f))
        assertEquals(1, RevisionScheduler.computeNextInterval(3, 50f))
        assertEquals(3, RevisionScheduler.computeNextInterval(7, 55f))

        val today = LocalDate.of(2026, 12, 25)
        val overdue = RevisionEntity(
            subjectId = "MATHEMATICS",
            chapterId = "math_1",
            chapterName = "Number System",
            intervalDays = 3,
            scheduledDate = "2026-12-20"
        )
        val dueToday = overdue.copy(scheduledDate = "2026-12-25")
        val upcoming = overdue.copy(scheduledDate = "2026-12-28")

        assertEquals(RevisionBucket.OVERDUE, RevisionScheduler.classify(overdue, today))
        assertEquals(RevisionBucket.DUE_TODAY, RevisionScheduler.classify(dueToday, today))
        assertEquals(RevisionBucket.UPCOMING, RevisionScheduler.classify(upcoming, today))
    }

    @Test
    fun mockTestScorerComputesOneThirdNegativeMarking() {
        val q1 = sampleQuestion("Q1", 0, SubjectId.MATHEMATICS.code)
        val q2 = sampleQuestion("Q2", 1, SubjectId.SCIENCE.code)
        val q3 = sampleQuestion("Q3", 2, SubjectId.SCIENCE.code)
        val q4 = sampleQuestion("Q4", 3, SubjectId.REASONING.code)

        val result = MockTestScorer.evaluateTest(
            title = "Test",
            mode = MockTestMode.CUSTOM,
            questions = listOf(q1, q2, q3, q4),
            selectedAnswers = mapOf(
                "Q1" to 0, // correct
                "Q2" to 1, // correct
                "Q3" to 0  // incorrect (-1/3)
                // Q4 unattempted
            ),
            negativeMarkingRatio = 1f / 3f,
            timeSpentSeconds = 120L,
            durationLimitSeconds = 600L
        )
        assertEquals(2, result.correctCount)
        assertEquals(1, result.incorrectCount)
        assertEquals(1, result.unattemptedCount)
        assertEquals(2f, result.rawScore, 0.01f)
        assertEquals(1.666f, result.netScore, 0.01f)
        assertEquals(66.66f, result.accuracyPercent, 0.1f)
    }

    @Test
    fun csvAndJsonImporterDetectsDuplicatesAndSupportsBengali() {
        val csv = """
            uniqueId,questionText,optionA,optionB,optionC,optionD,correctOption,explanation,subject,subCategory,chapter,difficulty,source,isPyq
            SCI-1,"বল (Force)-এর SI একক কী?",Joule,Newton,Watt,Pascal,B,"বলের SI একক নিউটন।",SCIENCE,Physics,Force,EASY,NCERT,true
            SCI-1,"বল (Force)-এর SI একক কী?",Joule,Newton,Watt,Pascal,B,"Duplicate row",SCIENCE,Physics,Force,EASY,NCERT,true
        """.trimIndent()

        val result = QuestionImporter.importFromCsv(csv, existingIds = setOf("EXISTING-1"))
        assertEquals(1, result.validQuestions.size)
        assertEquals(1, result.duplicateCount)
        assertEquals(0, result.invalidCount)
        assertTrue(result.validQuestions.first().questionText.contains("বল"))
    }

    @Test
    fun backupSerializerRoundTripAndValidation() {
        val payload = BackupPayload(
            chapters = listOf(
                ChapterEntity(
                    id = "math_1",
                    subjectId = "MATHEMATICS",
                    subCategory = "Math",
                    nameEn = "Percentage",
                    nameBn = "শতকরা",
                    description = "Desc"
                )
            )
        )
        val encoded = BackupSerializer.encode(payload)
        val decoded = BackupSerializer.validateAndDecode(encoded)
        assertTrue(decoded.isValid)
        assertEquals("শতকরা", decoded.payload?.chapters?.first()?.nameBn)

        val bad = BackupSerializer.validateAndDecode("""{"appId":"wrong.app","schemaVersion":1}""")
        assertFalse(bad.isValid)
    }

    @Test
    fun petStandardsAndOfflineMentorProduceFactualResults() {
        val pace = PetStandards.calculateThousandMeterEquivalentSeconds(distanceMeters = 500, durationSeconds = 120)
        assertEquals(240, pace)

        val snapshot = OfflineMentorEngine.buildSnapshot(
            chapters = emptyList(),
            studyMinutesLast7Days = 120,
            streakDays = 2,
            uniqueMcqsAttempted = 0,
            totalCorrect = 0,
            totalIncorrect = 0,
            mockResults = emptyList(),
            revisions = emptyList(),
            goals = emptyList(),
            mistakes = emptyList()
        )
        val advice = OfflineMentorEngine.generateOfflineAdvice(snapshot, "How am I doing?")
        assertTrue(advice.contains("Offline AI Mentor Analysis"))
    }

    private fun sampleQuestion(id: String, correct: Int, subject: String) = QuestionEntity(
        uniqueId = id,
        subjectId = subject,
        subCategory = "Sub",
        chapterName = "Ch",
        questionText = "Q $id",
        optionA = "A",
        optionB = "B",
        optionC = "C",
        optionD = "D",
        correctOption = correct,
        explanation = "Exp"
    )
}
