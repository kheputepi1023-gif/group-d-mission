package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.GoalScope
import com.rrb.groupdmission.data.local.entity.NoteCategory
import com.rrb.groupdmission.data.local.entity.NoteEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.StudySessionEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity
import com.rrb.groupdmission.data.local.entity.WorkShift
import com.rrb.groupdmission.data.preferences.UserPreferences
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.data.repository.MainRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

data class StudyUiState(
    val subjects: List<SubjectEntity> = emptyList(),
    val chapters: List<ChapterEntity> = emptyList(),
    val goals: List<StudyGoalEntity> = emptyList(),
    val sessions: List<StudySessionEntity> = emptyList(),
    val notes: List<NoteEntity> = emptyList(),
    val preferences: UserPreferences = UserPreferences(),
    val statusMessage: String? = null,
    val timerRunning: Boolean = false,
    val timerElapsedSeconds: Long = 0L,
    val timerSubjectId: String = "MATHEMATICS",
    val timerChapterName: String = ""
)

private data class StudyTimerState(
    val running: Boolean = false,
    val elapsedSeconds: Long = 0L,
    val subjectId: String = "MATHEMATICS",
    val chapterName: String = ""
)

class StudyViewModel(
    private val repository: MainRepository,
    private val preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val statusMessage = MutableStateFlow<String?>(null)
    private val timerState = MutableStateFlow(StudyTimerState())
    private var timerJob: Job? = null

    private val baseDataFlow = combine(
        repository.subjects,
        repository.chapters,
        repository.studyGoals,
        repository.studySessions,
        repository.notes
    ) { subjects, chapters, goals, sessions, notes ->
        StudyDataBundle(subjects, chapters, goals, sessions, notes)
    }

    val uiState: StateFlow<StudyUiState> = combine(
        baseDataFlow,
        preferencesRepository.preferencesFlow,
        statusMessage,
        timerState
    ) { data, prefs, msg, timer ->
        StudyUiState(
            subjects = data.subjects,
            chapters = data.chapters,
            goals = data.goals,
            sessions = data.sessions,
            notes = data.notes,
            preferences = prefs,
            statusMessage = msg,
            timerRunning = timer.running,
            timerElapsedSeconds = timer.elapsedSeconds,
            timerSubjectId = timer.subjectId,
            timerChapterName = timer.chapterName
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), StudyUiState())

    private data class StudyDataBundle(
        val subjects: List<SubjectEntity>,
        val chapters: List<ChapterEntity>,
        val goals: List<StudyGoalEntity>,
        val sessions: List<StudySessionEntity>,
        val notes: List<NoteEntity>
    )

    fun clearMessage() {
        statusMessage.value = null
    }

    // --- Syllabus ---
    fun updateChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            val res = repository.updateChapter(chapter)
            if (!res.isAllowed) {
                statusMessage.value = "Cannot mark COMPLETED yet: ${res.missingRequirements.joinToString("; ")}"
            } else {
                statusMessage.value = "Saved chapter '${chapter.nameEn}'"
            }
        }
    }

    fun addCustomChapter(
        subjectId: String,
        subCategory: String,
        nameEn: String,
        nameBn: String,
        description: String
    ) {
        viewModelScope.launch {
            repository.addCustomChapter(subjectId, subCategory, nameEn, nameBn, description)
            statusMessage.value = "Added custom chapter '$nameEn'"
        }
    }

    fun deleteCustomChapter(chapter: ChapterEntity) {
        viewModelScope.launch {
            repository.deleteCustomChapter(chapter)
            statusMessage.value = "Deleted custom chapter '${chapter.nameEn}'"
        }
    }

    fun logChapterPractice(
        chapter: ChapterEntity,
        solved: Int,
        correct: Int,
        incorrect: Int,
        durationMinutes: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.logChapterPractice(chapter, solved, correct, incorrect, durationMinutes, notes)
            statusMessage.value = "Logged $solved questions for ${chapter.nameEn}"
        }
    }

    // --- Study Planner & Shift Generator ---
    fun addGoal(
        scope: GoalScope,
        dateKey: String,
        subjectId: String,
        chapterId: String?,
        chapterName: String,
        title: String,
        plannedMinutes: Int,
        startTime: String,
        endTime: String
    ) {
        viewModelScope.launch {
            repository.addStudyGoal(
                StudyGoalEntity(
                    scope = scope,
                    dateKey = dateKey,
                    subjectId = subjectId,
                    chapterId = chapterId,
                    chapterName = chapterName,
                    title = title.trim(),
                    plannedMinutes = plannedMinutes.coerceIn(10, 480),
                    startTimeLabel = startTime,
                    endTimeLabel = endTime,
                    isShiftSuggested = false
                )
            )
            statusMessage.value = "Study target added."
        }
    }

    fun toggleGoalCompleted(goal: StudyGoalEntity) {
        viewModelScope.launch {
            val nowDone = !goal.isCompleted
            val actual = if (nowDone && goal.actualMinutes == 0) goal.plannedMinutes else goal.actualMinutes
            repository.updateStudyGoal(goal.copy(isCompleted = nowDone, actualMinutes = actual))
            if (nowDone) {
                repository.logStudySession(
                    StudySessionEntity(
                        dateKey = if (goal.scope == GoalScope.DAILY) goal.dateKey else LocalDate.now().toString(),
                        subjectId = goal.subjectId,
                        chapterId = goal.chapterId,
                        chapterName = goal.chapterName.ifBlank { goal.title },
                        durationMinutes = actual.coerceAtLeast(1),
                        notes = "Completed task: ${goal.title}"
                    )
                )
            }
        }
    }

    fun updateGoal(goal: StudyGoalEntity) {
        viewModelScope.launch {
            repository.updateStudyGoal(goal)
            statusMessage.value = "Schedule updated."
        }
    }

    fun deleteGoal(goal: StudyGoalEntity) {
        viewModelScope.launch {
            repository.deleteStudyGoal(goal)
        }
    }

    fun generateShiftSchedule(date: LocalDate, shift: WorkShift, sleepHours: Float, studyHours: Float) {
        viewModelScope.launch {
            preferencesRepository.updateSchedulePrefs(shift, studyHours, sleepHours)
            val note = repository.generateShiftScheduleForDate(date, shift, sleepHours, studyHours)
            statusMessage.value = note
        }
    }

    fun logManualStudySession(
        dateKey: String,
        subjectId: String,
        chapterName: String,
        durationMinutes: Int,
        notes: String
    ) {
        viewModelScope.launch {
            repository.logStudySession(
                StudySessionEntity(
                    dateKey = dateKey,
                    subjectId = subjectId,
                    chapterName = chapterName,
                    durationMinutes = durationMinutes.coerceAtLeast(1),
                    notes = notes
                )
            )
            statusMessage.value = "Logged ${durationMinutes}m study session."
        }
    }

    fun deleteSession(session: StudySessionEntity) {
        viewModelScope.launch {
            repository.deleteStudySession(session)
        }
    }

    // --- Live Study Timer ---
    fun setTimerSubject(subjectId: String, chapterName: String = "") {
        timerState.update { it.copy(subjectId = subjectId, chapterName = chapterName) }
    }

    fun startOrPauseTimer() {
        val currentlyRunning = timerState.value.running
        if (currentlyRunning) {
            timerJob?.cancel()
            timerState.update { it.copy(running = false) }
        } else {
            timerState.update { it.copy(running = true) }
            timerJob = viewModelScope.launch {
                while (true) {
                    delay(1000L)
                    timerState.update { it.copy(elapsedSeconds = it.elapsedSeconds + 1) }
                }
            }
        }
    }

    fun stopAndSaveTimer() {
        timerJob?.cancel()
        val state = timerState.value
        val mins = (state.elapsedSeconds / 60).toInt().coerceAtLeast(1)
        if (state.elapsedSeconds >= 10) {
            viewModelScope.launch {
                repository.logStudySession(
                    StudySessionEntity(
                        dateKey = LocalDate.now().toString(),
                        subjectId = state.subjectId,
                        chapterName = state.chapterName.ifBlank { "Focused Study Timer" },
                        durationMinutes = mins,
                        notes = "Recorded via Study Timer"
                    )
                )
                statusMessage.value = "Saved ${mins}m timer session."
            }
        }
        timerState.value = StudyTimerState(subjectId = state.subjectId)
    }

    // --- Formula & Notes Bank ---
    fun saveNote(
        id: Long = 0,
        category: NoteCategory,
        title: String,
        content: String,
        isBookmarked: Boolean = false
    ) {
        if (title.isBlank() || content.isBlank()) {
            statusMessage.value = "Title and content are required."
            return
        }
        viewModelScope.launch {
            repository.saveNote(
                NoteEntity(
                    id = id,
                    category = category,
                    title = title.trim(),
                    content = content.trim(),
                    isBookmarked = isBookmarked
                )
            )
            statusMessage.value = "Note saved."
        }
    }

    fun toggleNoteBookmark(note: NoteEntity) {
        viewModelScope.launch {
            repository.saveNote(note.copy(isBookmarked = !note.isBookmarked))
        }
    }

    fun deleteNote(note: NoteEntity) {
        viewModelScope.launch {
            repository.deleteNote(note)
            statusMessage.value = "Note deleted."
        }
    }
}
