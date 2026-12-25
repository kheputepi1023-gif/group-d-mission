package com.rrb.groupdmission.worker

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.rrb.groupdmission.MainActivity
import com.rrb.groupdmission.R
import com.rrb.groupdmission.data.local.GroupDMissionDatabase
import com.rrb.groupdmission.data.local.entity.ChapterStatus
import com.rrb.groupdmission.data.preferences.UserPreferencesRepository
import com.rrb.groupdmission.domain.RevisionBucket
import com.rrb.groupdmission.domain.RevisionScheduler
import kotlinx.coroutines.flow.first
import java.time.DayOfWeek
import java.time.LocalDate

class ReminderWorker(
    appContext: Context,
    params: WorkerParameters
) : CoroutineWorker(appContext, params) {

    override suspend fun doWork(): Result {
        val prefs = UserPreferencesRepository(applicationContext).preferencesFlow.first()
        if (!prefs.notificationsEnabled) return Result.success()

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val granted = ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!granted) return Result.success()
        }

        createNotificationChannels(applicationContext)
        val db = GroupDMissionDatabase.getInstance(applicationContext)
        val today = LocalDate.now()
        val todayStr = today.toString()

        val revisions = db.revisionDao().getAllOnce()
        val overdue = revisions.count { RevisionScheduler.classify(it, today) == RevisionBucket.OVERDUE }
        val dueToday = revisions.count { RevisionScheduler.classify(it, today) == RevisionBucket.DUE_TODAY }

        if (prefs.revisionReminderEnabled && (overdue > 0 || dueToday > 0)) {
            postNotification(
                id = 1001,
                channelId = CHANNEL_REVISION,
                title = "Revision Alert: ${overdue + dueToday} Due",
                body = "Overdue: $overdue | Due Today: $dueToday. Complete revisions to lock retention!"
            )
        }

        if (prefs.dailyReminderEnabled) {
            val pendingToday = db.studyGoalDao().getAllOnce()
                .count { it.dateKey == todayStr && !it.isCompleted }
            if (pendingToday > 0) {
                postNotification(
                    id = 1002,
                    channelId = CHANNEL_STUDY,
                    title = "Daily Study Targets",
                    body = "You have $pendingToday pending study task(s) scheduled for today."
                )
            }
        }

        if (prefs.mockReminderEnabled && today.dayOfWeek == DayOfWeek.SUNDAY) {
            postNotification(
                id = 1003,
                channelId = CHANNEL_MOCK,
                title = "Weekly CBT Mock Test Reminder",
                body = "Attempt your weekly 100-question RRB Group D CBT Mock Test today."
            )
        }

        if (prefs.syllabusReminderEnabled) {
            val pendingChapters = db.chapterDao().getAllOnce()
                .count { it.status != ChapterStatus.COMPLETED }
            if (pendingChapters > 0 && today.dayOfWeek == DayOfWeek.WEDNESDAY) {
                postNotification(
                    id = 1004,
                    channelId = CHANNEL_STUDY,
                    title = "Syllabus Checkpoint",
                    body = "$pendingChapters chapters are still in progress. Keep steady daily progress!"
                )
            }
        }

        return Result.success()
    }

    private fun postNotification(
        id: Int,
        channelId: String,
        title: String,
        body: String
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
            ContextCompat.checkSelfPermission(
                applicationContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            return
        }

        val intent = Intent(applicationContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
        }
        val pendingIntent = PendingIntent.getActivity(
            applicationContext,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(applicationContext, channelId)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle(title)
            .setContentText(body)
            .setStyle(NotificationCompat.BigTextStyle().bigText(body))
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(pendingIntent)
            .setAutoCancel(true)
            .build()

        try {
            NotificationManagerCompat.from(applicationContext).notify(id, notification)
        } catch (_: SecurityException) {
            // Permission revoked concurrently at runtime.
        }
    }

    companion object {
        const val CHANNEL_STUDY = "study_reminders"
        const val CHANNEL_REVISION = "revision_alerts"
        const val CHANNEL_MOCK = "mock_tests"

        fun createNotificationChannels(context: Context) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as? NotificationManager
                ?: return
            val channels = listOf(
                NotificationChannel(
                    CHANNEL_STUDY,
                    "Daily Study & Syllabus Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                ),
                NotificationChannel(
                    CHANNEL_REVISION,
                    "Overdue & Due Revision Alerts",
                    NotificationManager.IMPORTANCE_HIGH
                ),
                NotificationChannel(
                    CHANNEL_MOCK,
                    "Weekly Mock Test Reminders",
                    NotificationManager.IMPORTANCE_DEFAULT
                )
            )
            channels.forEach { manager.createNotificationChannel(it) }
        }
    }
}
