package com.rrb.groupdmission.data.preferences

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.floatPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import com.rrb.groupdmission.data.local.entity.WorkShift
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import kotlinx.serialization.Serializable

private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "group_d_mission_prefs")

@Serializable
enum class ExamCategory {
    UR, OBC, SC, ST, EWS, PWBD
}

@Serializable
enum class UserGender {
    MALE, FEMALE
}

@Serializable
data class UserPreferences(
    val userName: String = "Aspirant",
    val examTarget: String = "RRB Group D",
    val category: ExamCategory = ExamCategory.UR,
    val gender: UserGender = UserGender.MALE,
    val languageCode: String = "bn",
    val isDarkTheme: Boolean = true,
    val dailyStudyHours: Float = 4.0f,
    val sleepHours: Float = 7.0f,
    val workShift: WorkShift = WorkShift.MORNING_SHIFT,
    val notificationsEnabled: Boolean = true,
    val dailyReminderEnabled: Boolean = true,
    val revisionReminderEnabled: Boolean = true,
    val mockReminderEnabled: Boolean = true,
    val syllabusReminderEnabled: Boolean = true,
    val hasGeminiKey: Boolean = false,
    val geminiModel: String = "gemini-2.0-flash"
)

class UserPreferencesRepository(private val context: Context) {

    private object Keys {
        val USER_NAME = stringPreferencesKey("user_name")
        val EXAM_TARGET = stringPreferencesKey("exam_target")
        val CATEGORY = stringPreferencesKey("category")
        val GENDER = stringPreferencesKey("gender")
        val LANGUAGE_CODE = stringPreferencesKey("language_code")
        val IS_DARK_THEME = booleanPreferencesKey("is_dark_theme")
        val DAILY_STUDY_HOURS = floatPreferencesKey("daily_study_hours")
        val SLEEP_HOURS = floatPreferencesKey("sleep_hours")
        val WORK_SHIFT = stringPreferencesKey("work_shift")
        val NOTIFICATIONS_ENABLED = booleanPreferencesKey("notifications_enabled")
        val DAILY_REMINDER = booleanPreferencesKey("daily_reminder")
        val REVISION_REMINDER = booleanPreferencesKey("revision_reminder")
        val MOCK_REMINDER = booleanPreferencesKey("mock_reminder")
        val SYLLABUS_REMINDER = booleanPreferencesKey("syllabus_reminder")
        val ENCRYPTED_GEMINI_KEY = stringPreferencesKey("encrypted_gemini_key")
        val GEMINI_MODEL = stringPreferencesKey("gemini_model")
    }

    val preferencesFlow: Flow<UserPreferences> = context.dataStore.data.map { prefs ->
        UserPreferences(
            userName = prefs[Keys.USER_NAME] ?: "Aspirant",
            examTarget = prefs[Keys.EXAM_TARGET] ?: "RRB Group D",
            category = prefs[Keys.CATEGORY]?.let { runCatching { ExamCategory.valueOf(it) }.getOrNull() }
                ?: ExamCategory.UR,
            gender = prefs[Keys.GENDER]?.let { runCatching { UserGender.valueOf(it) }.getOrNull() }
                ?: UserGender.MALE,
            languageCode = prefs[Keys.LANGUAGE_CODE] ?: "bn",
            isDarkTheme = prefs[Keys.IS_DARK_THEME] ?: true,
            dailyStudyHours = prefs[Keys.DAILY_STUDY_HOURS] ?: 4.0f,
            sleepHours = prefs[Keys.SLEEP_HOURS] ?: 7.0f,
            workShift = prefs[Keys.WORK_SHIFT]?.let { runCatching { WorkShift.valueOf(it) }.getOrNull() }
                ?: WorkShift.MORNING_SHIFT,
            notificationsEnabled = prefs[Keys.NOTIFICATIONS_ENABLED] ?: true,
            dailyReminderEnabled = prefs[Keys.DAILY_REMINDER] ?: true,
            revisionReminderEnabled = prefs[Keys.REVISION_REMINDER] ?: true,
            mockReminderEnabled = prefs[Keys.MOCK_REMINDER] ?: true,
            syllabusReminderEnabled = prefs[Keys.SYLLABUS_REMINDER] ?: true,
            hasGeminiKey = !prefs[Keys.ENCRYPTED_GEMINI_KEY].isNullOrBlank(),
            geminiModel = prefs[Keys.GEMINI_MODEL] ?: "gemini-2.0-flash"
        )
    }

    suspend fun getDecryptedGeminiApiKey(): String {
        val encrypted = context.dataStore.data.first()[Keys.ENCRYPTED_GEMINI_KEY].orEmpty()
        return KeyStoreCryptoManager.decrypt(encrypted)
    }

    suspend fun saveGeminiApiKey(rawKey: String) {
        val trimmed = rawKey.trim()
        val encrypted = if (trimmed.isEmpty()) "" else KeyStoreCryptoManager.encrypt(trimmed)
        context.dataStore.edit { prefs ->
            prefs[Keys.ENCRYPTED_GEMINI_KEY] = encrypted
        }
    }

    suspend fun updateProfile(
        userName: String,
        examTarget: String,
        category: ExamCategory,
        gender: UserGender
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = userName.trim().ifEmpty { "Aspirant" }
            prefs[Keys.EXAM_TARGET] = examTarget.trim().ifEmpty { "RRB Group D" }
            prefs[Keys.CATEGORY] = category.name
            prefs[Keys.GENDER] = gender.name
        }
    }

    suspend fun updateLanguage(languageCode: String) {
        context.dataStore.edit { it[Keys.LANGUAGE_CODE] = languageCode }
    }

    suspend fun updateTheme(isDark: Boolean) {
        context.dataStore.edit { it[Keys.IS_DARK_THEME] = isDark }
    }

    suspend fun updateSchedulePrefs(
        workShift: WorkShift,
        dailyStudyHours: Float,
        sleepHours: Float
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.WORK_SHIFT] = workShift.name
            prefs[Keys.DAILY_STUDY_HOURS] = dailyStudyHours.coerceIn(1.0f, 10.0f)
            prefs[Keys.SLEEP_HOURS] = sleepHours.coerceIn(5.0f, 10.0f)
        }
    }

    suspend fun updateNotifications(
        enabled: Boolean,
        daily: Boolean,
        revision: Boolean,
        mock: Boolean,
        syllabus: Boolean
    ) {
        context.dataStore.edit { prefs ->
            prefs[Keys.NOTIFICATIONS_ENABLED] = enabled
            prefs[Keys.DAILY_REMINDER] = daily
            prefs[Keys.REVISION_REMINDER] = revision
            prefs[Keys.MOCK_REMINDER] = mock
            prefs[Keys.SYLLABUS_REMINDER] = syllabus
        }
    }

    suspend fun restorePreferences(backupPrefs: UserPreferences) {
        context.dataStore.edit { prefs ->
            prefs[Keys.USER_NAME] = backupPrefs.userName
            prefs[Keys.EXAM_TARGET] = backupPrefs.examTarget
            prefs[Keys.CATEGORY] = backupPrefs.category.name
            prefs[Keys.GENDER] = backupPrefs.gender.name
            prefs[Keys.LANGUAGE_CODE] = backupPrefs.languageCode
            prefs[Keys.IS_DARK_THEME] = backupPrefs.isDarkTheme
            prefs[Keys.DAILY_STUDY_HOURS] = backupPrefs.dailyStudyHours
            prefs[Keys.SLEEP_HOURS] = backupPrefs.sleepHours
            prefs[Keys.WORK_SHIFT] = backupPrefs.workShift.name
            prefs[Keys.NOTIFICATIONS_ENABLED] = backupPrefs.notificationsEnabled
            prefs[Keys.DAILY_REMINDER] = backupPrefs.dailyReminderEnabled
            prefs[Keys.REVISION_REMINDER] = backupPrefs.revisionReminderEnabled
            prefs[Keys.MOCK_REMINDER] = backupPrefs.mockReminderEnabled
            prefs[Keys.SYLLABUS_REMINDER] = backupPrefs.syllabusReminderEnabled
        }
    }
}
