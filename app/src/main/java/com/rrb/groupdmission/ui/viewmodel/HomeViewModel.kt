package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rrb.groupdmission.data.local.entity.ChapterEntity
import com.rrb.groupdmission.data.local.entity.RevisionEntity
import com.rrb.groupdmission.data.local.entity.StudyGoalEntity
import com.rrb.groupdmission.data.local.entity.SubjectEntity
import com.rrb.groupdmission.data.preferences.UserPreferences
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.data.repository.MainRepository
import com.rrb.groupdmission.domain.RevisionBucket
import com.rrb.groupdmission.domain.RevisionScheduler
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import java.time.LocalDate

data class SubjectCompletionSummary(
    val subjectId: String,
    val nameEn: String,
    val nameBn: String,
    val completionPercent: Int,
    val completedChapters: Int,
    val totalChapters: Int
)

data class HomeUiState(
    val preferences: UserPreferences = UserPreferences(),
    val overallPreparationPercent: Int = 0,
    val subjectSummaries: List<SubjectCompletionSummary> = emptyList(),
    val todaysTargetsCount: Int = 0,
    val completedTasksToday: Int = 0,
    val pendingTasksToday: Int = 0,
    val todaysGoals: List<StudyGoalEntity> = emptyList(),
    val dailyStudyMinutes: Int = 0,
    val weeklyStudyHours: Float = 0f,
    val uniqueMcqsSolved: Int = 0,
    val totalCorrectMcqs: Int = 0,
    val totalIncorrectMcqs: Int = 0,
    val overallAccuracyPercent: Float = 0f,
    val mockTestAverageNet: Float = 0f,
    val mockTestsTaken: Int = 0,
    val studyStreakDays: Int = 0,
    val upcomingRevisions: List<RevisionEntity> = emptyList(),
    val overdueRevisionsCount: Int = 0,
    val weakestChapters: List<ChapterEntity> = emptyList()
)

private data class HomeCoreBundle(
    val subjects: List<SubjectEntity>,
    val chapters: List<ChapterEntity>,
    val goals: List<StudyGoalEntity>,
    val dailyMin: Int,
    val weeklyMin: Int
)

private data class HomeStatsBundle(
    val uniqueMcqs: Int,
    val correct: Int,
    val incorrect: Int,
    val streak: Int,
    val prefs: UserPreferences
)

class HomeViewModel(
    repository: MainRepository,
    preferencesRepository: UserPreferencesRepository
) : ViewModel() {

    private val coreFlow = combine(
        repository.subjects,
        repository.chapters,
        repository.studyGoals,
        repository.observeStudyMinutesToday(),
        repository.observeStudyMinutesLast7Days()
    ) { subjects, chapters, goals, dailyMin, weeklyMin ->
        HomeCoreBundle(subjects, chapters, goals, dailyMin, weeklyMin)
    }

    private val statsFlow = combine(
        repository.uniqueMcqAttemptedCount,
        repository.totalCorrectCount,
        repository.totalIncorrectCount,
        repository.observeStudyStreak(),
        preferencesRepository.preferencesFlow
    ) { uniqueMcqs, correct, incorrect, streak, prefs ->
        HomeStatsBundle(uniqueMcqs, correct, incorrect, streak, prefs)
    }

    val uiState: StateFlow<HomeUiState> = combine(
        coreFlow,
        statsFlow,
        repository.mockTestResults,
        repository.revisions
    ) { core, stats, mocks, revisions ->
        val today = LocalDate.now()
        val todayKey = today.toString()

        val overallPrep = if (core.chapters.isEmpty()) 0
        else core.chapters.map { it.completionPercent }.average().toInt()

        val subjectSummaries = core.subjects.map { subj ->
            val subjChapters = core.chapters.filter { it.subjectId == subj.id }
            val avg = if (subjChapters.isEmpty()) 0 else subjChapters.map { it.completionPercent }.average().toInt()
            val done = subjChapters.count { it.completionPercent >= 90 }
            SubjectCompletionSummary(
                subjectId = subj.id,
                nameEn = subj.nameEn,
                nameBn = subj.nameBn,
                completionPercent = avg,
                completedChapters = done,
                totalChapters = subjChapters.size
            )
        }

        val todayGoals = core.goals.filter { it.dateKey == todayKey }
        val completedToday = todayGoals.count { it.isCompleted }
        val pendingToday = todayGoals.count { !it.isCompleted }

        val totalMcqAttempts = stats.correct + stats.incorrect
        val accuracy = if (totalMcqAttempts > 0) (stats.correct * 100f) / totalMcqAttempts else 0f
        val mockAvg = if (mocks.isEmpty()) 0f else mocks.map { it.netScore }.average().toFloat()

        val pendingRevisions = revisions.filter { !it.isCompleted }
        val overdueCount = pendingRevisions.count { RevisionScheduler.classify(it, today) == RevisionBucket.OVERDUE }
        val upcoming = pendingRevisions.take(5)

        val weakest = core.chapters
            .filter { it.questionsSolved > 0 || it.completionPercent in 1..65 }
            .sortedWith(compareBy<ChapterEntity> { it.accuracyPercent }.thenBy { it.completionPercent })
            .take(4)

        HomeUiState(
            preferences = stats.prefs,
            overallPreparationPercent = overallPrep,
            subjectSummaries = subjectSummaries,
            todaysTargetsCount = todayGoals.size,
            completedTasksToday = completedToday,
            pendingTasksToday = pendingToday,
            todaysGoals = todayGoals,
            dailyStudyMinutes = core.dailyMin,
            weeklyStudyHours = core.weeklyMin / 60f,
            uniqueMcqsSolved = stats.uniqueMcqs,
            totalCorrectMcqs = stats.correct,
            totalIncorrectMcqs = stats.incorrect,
            overallAccuracyPercent = accuracy,
            mockTestAverageNet = mockAvg,
            mockTestsTaken = mocks.size,
            studyStreakDays = stats.streak,
            upcomingRevisions = upcoming,
            overdueRevisionsCount = overdueCount,
            weakestChapters = weakest
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), HomeUiState())
}
