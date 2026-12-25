package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.MistakeCategory
import com.rrb.groupdmission.data.local.entity.MistakeEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.repository.MainRepository
import com.rrb.groupdmission.domain.RevisionBucket
import com.rrb.groupdmission.domain.RevisionScheduler
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class RevisionUiState(
    val overdueRevisions: List<RevisionEntity> = emptyList(),
    val dueTodayRevisions: List<RevisionEntity> = emptyList(),
    val upcomingRevisions: List<RevisionEntity> = emptyList(),
    val completedRevisions: List<RevisionEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val mistakes: List<MistakeEntity> = emptyList(),
    val repeatedMistakesCount: Int = 0,
    val statusMessage: String? = null
)

class RevisionViewModel(
    private val repository: MainRepository
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)

    val uiState: StateFlow<RevisionUiState> = combine(
        repository.revisions,
        repository.chapters,
        repository.mistakes,
        statusMessage
    ) { revisions, chapters, mistakes, msg ->
        val today = LocalDate.now()
        RevisionUiState(
            overdueRevisions = revisions.filter { RevisionScheduler.classify(it, today) == RevisionBucket.OVERDUE },
            dueTodayRevisions = revisions.filter { RevisionScheduler.classify(it, today) == RevisionBucket.DUE_TODAY },
            upcomingRevisions = revisions.filter { RevisionScheduler.classify(it, today) == RevisionBucket.UPCOMING },
            completedRevisions = revisions.filter { RevisionScheduler.classify(it, today) == RevisionBucket.COMPLETED },
            chapters = chapters,
            mistakes = mistakes,
            repeatedMistakesCount = mistakes.count { !it.isResolved && it.repeatCount >= 2 },
            statusMessage = msg
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), RevisionUiState())

    fun clearMessage() {
        statusMessage.value = null
    }

    fun scheduleManualRevision(chapter: ChapterEntity, daysFromNow: Int, notes: String) {
        viewModelScope.launch {
            val targetDate = LocalDate.now().plusDays(daysFromNow.coerceAtLeast(0).toLong())
            repository.scheduleManualRevision(
                subjectId = chapter.subjectId,
                chapterId = chapter.id,
                chapterName = chapter.nameEn,
                scheduledDate = targetDate,
                notes = notes.trim()
            )
            statusMessage.value = "Revision scheduled for ${chapter.nameEn} on $targetDate"
        }
    }

    fun completeRevision(revision: RevisionEntity, postAccuracy: Float) {
        viewModelScope.launch {
            repository.completeRevisionAndScheduleNext(revision, postAccuracy)
            val nextDays = RevisionScheduler.computeNextInterval(revision.intervalDays, postAccuracy)
            statusMessage.value = "Revision completed! Next cycle scheduled in $nextDays day(s)."
        }
    }

    fun deleteRevision(revision: RevisionEntity) {
        viewModelScope.launch {
            repository.deleteRevision(revision)
        }
    }

    fun addManualMistake(
        subjectId: String,
        chapterName: String,
        questionText: String,
        selectedAnswer: String,
        correctAnswer: String,
        explanation: String,
        category: MistakeCategory,
        personalNote: String
    ) {
        if (questionText.isBlank() || correctAnswer.isBlank()) {
            statusMessage.value = "Question text and correct answer are required."
            return
        }
        viewModelScope.launch {
            repository.addManualMistake(
                MistakeEntity(
                    questionId = "MIST-${System.currentTimeMillis()}",
                    questionText = questionText.trim(),
                    selectedOptionText = selectedAnswer.trim().ifEmpty { "Manual Log" },
                    correctOptionText = correctAnswer.trim(),
                    explanation = explanation.trim(),
                    subjectId = subjectId,
                    chapterName = chapterName.trim().ifEmpty { "General" },
                    mistakeCategory = category,
                    personalNote = personalNote.trim()
                )
            )
            statusMessage.value = "Mistake saved to Smart Mistake Book."
        }
    }

    fun updateMistake(mistake: MistakeEntity) {
        viewModelScope.launch {
            repository.updateMistake(mistake)
            statusMessage.value = "Mistake updated."
        }
    }

    fun resolveMistake(mistake: MistakeEntity, resolved: Boolean) {
        viewModelScope.launch {
            repository.updateMistake(mistake.copy(isResolved = resolved))
        }
    }

    fun deleteMistake(mistake: MistakeEntity) {
        viewModelScope.launch {
            repository.deleteMistake(mistake)
        }
    }
}
