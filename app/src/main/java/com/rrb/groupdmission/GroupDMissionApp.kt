package com.rrb.groupdmission

import android.app.Application
import com.rrb.groupdmission.data.local.GroupDMissionDatabase
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.data.remote.GeminiMentorClient
import com.rrb.groupdmission.data.repository.MainRepository
import com.rrb.groupdmission.worker.ReminderScheduler
import com.rrb.groupdmission.worker.ReminderWorker
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

class AppContainer(application: Application) {
    val database: GroupDMissionDatabase = GroupDMissionDatabase.getInstance(application)
    val preferencesRepository: UserPreferencesRepository = UserPreferencesRepository(application)
    val repository: MainRepository = MainRepository(database, preferencesRepository)
    val geminiClient: GeminiMentorClient = GeminiMentorClient()
}

class GroupDMissionApp : Application() {
    lateinit var container: AppContainer
        private set

    private val appScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this)
        ReminderWorker.createNotificationChannels(this)
        ReminderScheduler.schedulePeriodicReminders(this)
        appScope.launch {
            container.repository.ensureSeeded()
        }
    }
}
