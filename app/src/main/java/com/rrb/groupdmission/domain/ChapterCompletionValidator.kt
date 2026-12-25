package com.rrb.groupdmission.domain

import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.ChapterStatus

data class CompletionValidationResult(
    val isAllowed: Boolean,
    val missingRequirements: List<String>
)

/**
 * Enforces the rule that a chapter cannot be marked COMPLETED merely from watching a lesson.
 * Requires concept study, meaningful practice, PYQ coverage, and revision completion.
 */
object ChapterCompletionValidator {

    const val MIN_PRACTICE_PERCENT = 60
    const val MIN_PYQ_PERCENT = 50

    fun validateCompletion(chapter: ChapterEntity): CompletionValidationResult {
        val missing = mutableListOf<String>()
        if (!chapter.conceptCompleted) {
            missing += "Concept study must be completed"
        }
        if (chapter.practicePercent < MIN_PRACTICE_PERCENT) {
            missing += "Practice progress must be at least $MIN_PRACTICE_PERCENT% (currently ${chapter.practicePercent}%)"
        }
        if (chapter.pyqPercent < MIN_PYQ_PERCENT) {
            missing += "PYQ progress must be at least $MIN_PYQ_PERCENT% (currently ${chapter.pyqPercent}%)"
        }
        if (!chapter.revisionDone) {
            missing += "At least one revision cycle must be completed"
        }
        return CompletionValidationResult(
            isAllowed = missing.isEmpty(),
            missingRequirements = missing
        )
    }

    fun inferAppropriateStatus(chapter: ChapterEntity): ChapterStatus {
        val validation = validateCompletion(chapter)
        return when {
            validation.isAllowed -> ChapterStatus.COMPLETED
            chapter.revisionDone || (chapter.practicePercent >= MIN_PRACTICE_PERCENT && chapter.pyqPercent >= MIN_PYQ_PERCENT) ->
                ChapterStatus.REVISION
            chapter.practicePercent > 0 || chapter.pyqPercent > 0 || chapter.questionsSolved > 0 ->
                ChapterStatus.PRACTICE
            chapter.conceptCompleted -> ChapterStatus.LEARNING
            else -> ChapterStatus.NOT_STARTED
        }
    }
}
