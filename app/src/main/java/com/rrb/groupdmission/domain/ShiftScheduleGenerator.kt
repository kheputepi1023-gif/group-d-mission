package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.SubjectId
import com.rrb.groupdmission.data.local.entity.WorkShift
import java.time.LocalDate
import kotlin.math.min
import kotlin.math.roundToInt

data class ShiftWindow(
    val workWindowLabel: String,
    val sleepWindowLabel: String,
    val maxRealisticStudyMinutes: Int,
    val studySlots: List<Pair<Int, Int>> // Pair of (startHour24, durationMinutes)
)

data class GeneratedSchedulePlan(
    val shiftWindow: ShiftWindow,
    val goals: List<StudyGoalEntity>,
    val note: String
)

/**
 * Generates realistic, editable daily study blocks tailored to work shifts (Morning/Evening/Night)
 * and sleep requirements without forcing unhealthy or impossible schedules.
 */
object ShiftScheduleGenerator {

    fun generateForShift(
        date: LocalDate,
        shift: WorkShift,
        sleepHours: Float,
        requestedStudyHours: Float,
        prioritizedChapters: List<ChapterEntity>
    ): GeneratedSchedulePlan {
        val clampedSleep = sleepHours.coerceIn(6.0f, 9.5f)
        val sleepMinutes = (clampedSleep * 60).roundToInt()
        // 8h work + sleep + 2.5h commute/meals/personal care = realistic cap
        val availableMinutes = (24 * 60 - 8 * 60 - sleepMinutes - 150).coerceAtLeast(90)
        val desiredMinutes = (requestedStudyHours.coerceIn(1.0f, 10.0f) * 60).roundToInt()
        val realisticMinutes = min(desiredMinutes, availableMinutes)

        val window = buildShiftWindow(shift, clampedSleep, realisticMinutes)

        val fallbackSubjects = listOf(
            SubjectId.MATHEMATICS.code to "Mathematics Practice",
            SubjectId.SCIENCE.code to "General Science Concepts & MCQ",
            SubjectId.REASONING.code to "Reasoning Drill",
            SubjectId.GENERAL_AWARENESS.code to "GA & Current Affairs Revision"
        )

        val dateKey = date.toString()
        val goals = window.studySlots.mapIndexed { index, (startMinuteOfDay, durationMin) ->
            val chapter = prioritizedChapters.getOrNull(index)
            val subjectId = chapter?.subjectId ?: fallbackSubjects[index % fallbackSubjects.size].first
            val title = chapter?.let { "${it.nameEn} Study & Practice" }
                ?: fallbackSubjects[index % fallbackSubjects.size].second
            val startLabel = formatMinutesOfDay(startMinuteOfDay)
            val endLabel = formatMinutesOfDay((startMinuteOfDay + durationMin) % (24 * 60))

            StudyGoalEntity(
                scope = GoalScope.DAILY,
                dateKey = dateKey,
                subjectId = subjectId,
                chapterId = chapter?.id,
                chapterName = chapter?.nameEn ?: "",
                title = title,
                plannedMinutes = durationMin,
                startTimeLabel = startLabel,
                endTimeLabel = endLabel,
                isShiftSuggested = true,
                isCompleted = false
            )
        }

        val cappedNote = if (desiredMinutes > availableMinutes) {
            "Target capped at ${realisticMinutes / 60}h ${realisticMinutes % 60}m to protect ${clampedSleep}h sleep and work recovery."
        } else {
            "Balanced ${realisticMinutes / 60}h ${realisticMinutes % 60}m schedule generated around your shift & sleep window."
        }

        return GeneratedSchedulePlan(
            shiftWindow = window,
            goals = goals,
            note = cappedNote
        )
    }

    private fun buildShiftWindow(
        shift: WorkShift,
        sleepHours: Float,
        totalStudyMinutes: Int
    ): ShiftWindow {
        val sleepMin = (sleepHours * 60).roundToInt()
        return when (shift) {
            WorkShift.MORNING_SHIFT -> {
                // Work: 07:00 - 15:00. Sleep: 22:30 -> (22:30 + sleep)
                val sleepStart = 22 * 60 + 30
                val sleepEnd = (sleepStart + sleepMin) % (24 * 60)
                val candidateBlocks = listOf(
                    16 * 60 + 15, // 16:15 post-work afternoon block
                    18 * 60 + 30, // 18:30 evening block
                    20 * 60 + 45, // 20:45 night revision block
                    5 * 60 + 45   // 05:45 quick morning formula slot if needed
                )
                ShiftWindow(
                    workWindowLabel = "07:00 – 15:00 (Morning Shift)",
                    sleepWindowLabel = "${formatMinutesOfDay(sleepStart)} – ${formatMinutesOfDay(sleepEnd)}",
                    maxRealisticStudyMinutes = totalStudyMinutes,
                    studySlots = distributeMinutes(candidateBlocks, totalStudyMinutes)
                )
            }

            WorkShift.EVENING_SHIFT -> {
                // Work: 15:00 - 23:00. Sleep: 00:00 - 07:30
                val sleepStart = 0
                val sleepEnd = sleepMin
                val candidateBlocks = listOf(
                    sleepEnd + 45,       // Morning fresh block (~08:15)
                    10 * 60 + 45,        // Late morning block
                    12 * 60 + 45,        // Pre-lunch block
                    23 * 60 + 25         // Short wind-down revision if needed
                )
                ShiftWindow(
                    workWindowLabel = "15:00 – 23:00 (Evening Shift)",
                    sleepWindowLabel = "${formatMinutesOfDay(sleepStart)} – ${formatMinutesOfDay(sleepEnd)}",
                    maxRealisticStudyMinutes = totalStudyMinutes,
                    studySlots = distributeMinutes(candidateBlocks, totalStudyMinutes)
                )
            }

            WorkShift.NIGHT_SHIFT -> {
                // Work: 23:00 - 07:00. Sleep: 08:00 - 15:30
                val sleepStart = 8 * 60
                val sleepEnd = sleepStart + sleepMin
                val candidateBlocks = listOf(
                    sleepEnd + 30,       // Post-sleep afternoon block (~16:00)
                    18 * 60 + 15,        // Evening block
                    20 * 60 + 15,        // Dinner-after block
                    21 * 60 + 30         // Pre-shift light revision
                )
                ShiftWindow(
                    workWindowLabel = "23:00 – 07:00 (Night Shift)",
                    sleepWindowLabel = "${formatMinutesOfDay(sleepStart)} – ${formatMinutesOfDay(sleepEnd)}",
                    maxRealisticStudyMinutes = totalStudyMinutes,
                    studySlots = distributeMinutes(candidateBlocks, totalStudyMinutes)
                )
            }
        }
    }

    private fun distributeMinutes(
        starts: List<Int>,
        totalMinutes: Int
    ): List<Pair<Int, Int>> {
        if (totalMinutes <= 0) return emptyList()
        val maxBlock = 90
        val minBlock = 30
        val count = when {
            totalMinutes <= 90 -> 1
            totalMinutes <= 180 -> 2
            totalMinutes <= 300 -> 3
            else -> min(4, starts.size)
        }
        val base = (totalMinutes / count).coerceIn(minBlock, maxBlock)
        var remainder = totalMinutes - base * count
        return starts.take(count).map { start ->
            val extra = if (remainder > 0) {
                val add = min(remainder, maxBlock - base)
                remainder -= add
                add
            } else 0
            start % (24 * 60) to (base + extra)
        }
    }

    fun formatMinutesOfDay(totalMinutes: Int): String {
        val normalized = ((totalMinutes % (24 * 60)) + (24 * 60)) % (24 * 60)
        val hours = normalized / 60
        val mins = normalized % 60
        return "%02d:%02d".format(hours, mins)
    }
}
