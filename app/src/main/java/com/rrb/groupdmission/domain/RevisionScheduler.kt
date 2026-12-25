package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.RevisionEntity
import java.time.LocalDate

enum class RevisionBucket {
    OVERDUE,
    DUE_TODAY,
    UPCOMING,
    COMPLETED
}

/**
 * Spaced-repetition revision scheduler using standard D1, D3, D7, D15, D30 intervals
 * adjusted dynamically based on the user's accuracy.
 */
object RevisionScheduler {

    val DEFAULT_INTERVALS = listOf(1, 3, 7, 15, 30)

    fun computeNextInterval(currentIntervalDays: Int, accuracyPercent: Float): Int {
        val currentIdx = DEFAULT_INTERVALS.indexOfFirst { it >= currentIntervalDays }
            .let { if (it == -1) DEFAULT_INTERVALS.lastIndex else it }

        return when {
            accuracyPercent >= 90f -> {
                val jumpedIdx = (currentIdx + 2).coerceAtMost(DEFAULT_INTERVALS.lastIndex)
                DEFAULT_INTERVALS[jumpedIdx]
            }
            accuracyPercent >= 70f -> {
                val nextIdx = (currentIdx + 1).coerceAtMost(DEFAULT_INTERVALS.lastIndex)
                DEFAULT_INTERVALS[nextIdx]
            }
            else -> {
                // Below 70% accuracy: schedule an earlier reinforcement revision
                if (currentIdx <= 1) 1 else DEFAULT_INTERVALS[currentIdx - 1]
            }
        }
    }

    fun nextScheduledDate(fromDate: LocalDate, intervalDays: Int): LocalDate {
        return fromDate.plusDays(intervalDays.coerceAtLeast(1).toLong())
    }

    fun classify(revision: RevisionEntity, today: LocalDate = LocalDate.now()): RevisionBucket {
        if (revision.isCompleted) return RevisionBucket.COMPLETED
        val due = runCatching { LocalDate.parse(revision.scheduledDate) }.getOrNull() ?: today
        return when {
            due.isBefore(today) -> RevisionBucket.OVERDUE
            due.isEqual(today) -> RevisionBucket.DUE_TODAY
            else -> RevisionBucket.UPCOMING
        }
    }
}
