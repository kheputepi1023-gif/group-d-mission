package com.rrb.groupdmission.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rrb.groupdmission.data.local.entity.FitnessRecordEntity
import com.rrb.groupdmission.data.local.entity.FitnessRecordType
import com.rrb.groupdmission.data.local.entity.WorkShift
import com.rrb.groupdmission.data.preferences.ExamCategory
import com.rrb.groupdmission.data.preferences.UserGender
import com.rrb.groupdmission.data.preferences.UserPreferences
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.data.remote.GeminiMentorClient
import com.rrb.groupdmission.data.remote.GeminiResult
import com.rrb.groupdmission.data.repository.MainRepository
import com.rrb.groupdmission.domain.BackupPayload
import com.rrb.groupdmission.domain.BackupSerializer
import com.rrb.groupdmission.domain.BackupValidationResult
import com.rrb.groupdmission.domain.MentorAnalyticsSnapshot
import com.rrb.groupdmission.domain.OfflineMentorEngine
import com.rrb.groupdmission.domain.PetStandards
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate

data class MentorChatEntry(
    val id: Long = System.currentTimeMillis(),
    val isUser: Boolean,
    val text: String,
    val sourceLabel: String
)

data class ProfileUiState(
    val preferences: UserPreferences = UserPreferences(),
    val fitnessRecords: List<FitnessRecordEntity> = emptyList(),
    val snapshot: MentorAnalyticsSnapshot? = null,
    val mentorMessages: List<MentorChatEntry> = emptyList(),
    val mentorLoading: Boolean = false,
    val pendingRestoreValidation: BackupValidationResult? = null,
    val statusMessage: String? = null
)

private data class MentorDbBundle(
    val chapters: List<com.rrb.groupdmission.data.local.entity.ChapterEntity>,
    val weeklyMin: Int,
    val streak: Int,
    val uniqueMcqs: Int,
    val correct: Int,
    val incorrect: Int,
    val mocks: List<com.rrb.groupdmission.data.local.entity.MockTestResultEntity>,
    val revisions: List<com.rrb.groupdmission.data.local.entity.RevisionEntity>,
    val goals: List<com.rrb.groupdmission.data.local.entity.StudyGoalEntity>,
    val mistakes: List<com.rrb.groupdmission.data.local.entity.MistakeEntity>
)

class ProfileViewModel(
    private val repository: MainRepository,
    private val preferencesRepository: UserPreferencesRepository,
    private val geminiClient: GeminiMentorClient
) : ViewModel() {

    private val mentorMessages = MutableStateFlow<List<MentorChatEntry>>(emptyList())
    private val mentorLoading = MutableStateFlow(false)
    private val pendingRestore = MutableStateFlow<BackupValidationResult?>(null)
    private val statusMessage = MutableStateFlow<String?>(null)

    private val dbPart1 = combine(
        repository.chapters,
        repository.observeStudyMinutesLast7Days(),
        repository.observeStudyStreak(),
        repository.uniqueMcqAttemptedCount,
        repository.totalCorrectCount
    ) { chapters, weeklyMin, streak, uniqueMcqs, correct ->
        Triple(chapters, weeklyMin to streak, uniqueMcqs to correct)
    }

    private val dbPart2 = combine(
        repository.totalIncorrectCount,
        repository.mockTestResults,
        repository.revisions,
        repository.studyGoals,
        repository.mistakes
    ) { incorrect, mocks, revisions, goals, mistakes ->
        listOf(incorrect, mocks, revisions, goals, mistakes)
    }

    @Suppress("UNCHECKED_CAST")
    private val snapshotFlow = combine(dbPart1, dbPart2) { p1, p2 ->
        val chapters = p1.first
        val (weeklyMin, streak) = p1.second
        val (uniqueMcqs, correct) = p1.third
        val incorrect = p2[0] as Int
        val mocks = p2[1] as List<com.rrb.groupdmission.data.local.entity.MockTestResultEntity>
        val revisions = p2[2] as List<com.rrb.groupdmission.data.local.entity.RevisionEntity>
        val goals = p2[3] as List<com.rrb.groupdmission.data.local.entity.StudyGoalEntity>
        val mistakes = p2[4] as List<com.rrb.groupdmission.data.local.entity.MistakeEntity>

        OfflineMentorEngine.buildSnapshot(
            chapters = chapters,
            studyMinutesLast7Days = weeklyMin,
            streakDays = streak,
            uniqueMcqsAttempted = uniqueMcqs,
            totalCorrect = correct,
            totalIncorrect = incorrect,
            mockResults = mocks,
            revisions = revisions,
            goals = goals,
            mistakes = mistakes
        )
    }

    private val uiExtrasFlow = combine(
        mentorMessages,
        mentorLoading,
        pendingRestore,
        statusMessage
    ) { msgs, loading, restore, status ->
        listOf(msgs, loading, restore, status)
    }

    @Suppress("UNCHECKED_CAST")
    val uiState: StateFlow<ProfileUiState> = combine(
        preferencesRepository.preferencesFlow,
        repository.fitnessRecords,
        snapshotFlow,
        uiExtrasFlow
    ) { prefs, fitness, snapshot, extras ->
        ProfileUiState(
            preferences = prefs,
            fitnessRecords = fitness,
            snapshot = snapshot,
            mentorMessages = extras[0] as List<MentorChatEntry>,
            mentorLoading = extras[1] as Boolean,
            pendingRestoreValidation = extras[2] as BackupValidationResult?,
            statusMessage = extras[3] as String?
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ProfileUiState())

    fun clearMessage() {
        statusMessage.value = null
    }

    fun updateProfile(userName: String, examTarget: String, category: ExamCategory, gender: UserGender) {
        viewModelScope.launch {
            preferencesRepository.updateProfile(userName, examTarget, category, gender)
            statusMessage.value = "Profile updated."
        }
    }

    fun setLanguage(code: String) {
        viewModelScope.launch {
            preferencesRepository.updateLanguage(code)
        }
    }

    fun setDarkTheme(isDark: Boolean) {
        viewModelScope.launch {
            preferencesRepository.updateTheme(isDark)
        }
    }

    fun updateSchedulePrefs(shift: WorkShift, studyHours: Float, sleepHours: Float) {
        viewModelScope.launch {
            preferencesRepository.updateSchedulePrefs(shift, studyHours, sleepHours)
            statusMessage.value = "Work shift & study preferences saved."
        }
    }

    fun updateNotifications(
        enabled: Boolean,
        daily: Boolean,
        revision: Boolean,
        mock: Boolean,
        syllabus: Boolean
    ) {
        viewModelScope.launch {
            preferencesRepository.updateNotifications(enabled, daily, revision, mock, syllabus)
        }
    }

    fun saveGeminiApiKey(rawKey: String) {
        viewModelScope.launch {
            preferencesRepository.saveGeminiApiKey(rawKey)
            statusMessage.value = if (rawKey.isBlank()) {
                "Gemini API key removed."
            } else {
                "Gemini API key encrypted with AndroidKeyStore and saved locally."
            }
        }
    }

    // --- PET Fitness ---
    fun addRunLog(distanceMeters: Int, durationSeconds: Int, notes: String) {
        if (distanceMeters <= 0 || durationSeconds <= 0) {
            statusMessage.value = "Distance and duration must be greater than zero."
            return
        }
        val equiv = PetStandards.calculateThousandMeterEquivalentSeconds(distanceMeters, durationSeconds)
        viewModelScope.launch {
            repository.addFitnessRecord(
                FitnessRecordEntity(
                    dateKey = LocalDate.now().toString(),
                    recordType = FitnessRecordType.RUN,
                    distanceMeters = distanceMeters,
                    durationSeconds = durationSeconds,
                    thousandMeterEquivalentSec = equiv,
                    notes = notes.trim()
                )
            )
            statusMessage.value = "Run logged (1000m pace: ${PetStandards.formatDuration(equiv)})."
        }
    }

    fun addStrengthOrRestLog(type: FitnessRecordType, summary: String, notes: String) {
        viewModelScope.launch {
            repository.addFitnessRecord(
                FitnessRecordEntity(
                    dateKey = LocalDate.now().toString(),
                    recordType = type,
                    strengthSummary = summary.trim().ifEmpty { if (type == FitnessRecordType.REST) "Recovery Rest Day" else "Strength & Carry Drill" },
                    notes = notes.trim()
                )
            )
            statusMessage.value = "Workout record saved."
        }
    }

    fun deleteFitnessRecord(record: FitnessRecordEntity) {
        viewModelScope.launch {
            repository.deleteFitnessRecord(record)
        }
    }

    // --- AI Mentor ---
    fun askAiMentor(prompt: String) {
        val question = prompt.trim()
        if (question.isEmpty()) return
        val snapshot = uiState.value.snapshot ?: return
        val prefs = uiState.value.preferences

        mentorMessages.value = mentorMessages.value + MentorChatEntry(
            isUser = true,
            text = question,
            sourceLabel = "You"
        )
        mentorLoading.value = true

        viewModelScope.launch {
            val isBn = prefs.languageCode == "bn"
            val apiKey = preferencesRepository.getDecryptedGeminiApiKey()
            val reply: Pair<String, String> = if (apiKey.isNotBlank()) {
                val contextPrompt = OfflineMentorEngine.buildPromptContext(snapshot, question, isBn)
                when (val res = geminiClient.generateMentorGuidance(
                    apiKey = apiKey,
                    model = prefs.geminiModel,
                    systemInstruction = if (isBn) {
                        "You are a factual, supportive RRB Group D study mentor. Always respond in natural Bengali (বাংলা). Only cite numbers present in the user's real database snapshot."
                    } else {
                        "You are a factual, supportive RRB Group D study mentor. Only cite numbers present in the user's real database snapshot."
                    },
                    userPrompt = contextPrompt
                )) {
                    is GeminiResult.Success -> res.text to "Gemini AI (${prefs.geminiModel})"
                    is GeminiResult.Failure -> {
                        val fallback = OfflineMentorEngine.generateOfflineAdvice(snapshot, question, isBn)
                        val prefix = if (isBn) {
                            "Gemini পাওয়া যায়নি (${res.reason})। অফলাইন মেন্টরে সুইচ করা হয়েছে:\n\n"
                        } else {
                            "Gemini unavailable (${res.reason}). Switched to Offline Mentor:\n\n"
                        }
                        "$prefix$fallback" to if (isBn) "অফলাইন ফ্যালব্যাক" else "Offline Fallback"
                    }
                }
            } else {
                OfflineMentorEngine.generateOfflineAdvice(snapshot, question, isBn) to
                    if (isBn) "অফলাইন মেন্টর (API Key নেই)" else "Offline Mentor (No API Key)"
            }

            mentorMessages.value = mentorMessages.value + MentorChatEntry(
                id = System.currentTimeMillis() + 1,
                isUser = false,
                text = reply.first,
                sourceLabel = reply.second
            )
            mentorLoading.value = false
        }
    }

    // --- Backup / Restore / Export ---
    suspend fun generateJsonBackup(): String {
        val payload = repository.createBackupPayload(uiState.value.preferences)
        return BackupSerializer.encode(payload)
    }

    suspend fun generateMistakesCsv(): String {
        val payload = repository.createBackupPayload(uiState.value.preferences)
        return BackupSerializer.exportMistakesToCsv(payload.mistakes)
    }

    suspend fun generateStudySessionsCsv(): String {
        val payload = repository.createBackupPayload(uiState.value.preferences)
        return BackupSerializer.exportStudySessionsToCsv(payload.studySessions)
    }

    suspend fun generateMockResultsCsv(): String {
        val payload = repository.createBackupPayload(uiState.value.preferences)
        return BackupSerializer.exportMockResultsToCsv(payload.mockTestResults)
    }

    fun stageRestoreJson(rawJson: String) {
        val validation = BackupSerializer.validateAndDecode(rawJson)
        if (!validation.isValid) {
            statusMessage.value = validation.error
            pendingRestore.value = null
        } else {
            pendingRestore.value = validation
        }
    }

    fun cancelPendingRestore() {
        pendingRestore.value = null
    }

    fun confirmRestore(payload: BackupPayload) {
        viewModelScope.launch {
            repository.restoreFromBackup(payload)
            pendingRestore.value = null
            statusMessage.value = "Backup restored cleanly."
        }
    }

    fun resetAllProgress() {
        viewModelScope.launch {
            repository.resetAllUserProgress()
            statusMessage.value = "All study progress reset to clean state."
        }
    }
}
