package com.xiloapps.sweetfocus.reminders

import android.Manifest
import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.annotation.RequiresPermission
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.xiloapps.sweetfocus.data.analytics.AnalyticsIntentExtras
import com.xiloapps.sweetfocus.MainActivity
import com.xiloapps.sweetfocus.R
import java.time.LocalDateTime
import java.time.ZoneId

class AndroidReminderScheduler(
    private val context: Context
) : ReminderScheduler {
    private val appContext = context.applicationContext
    private val alarmManager = appContext.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    override fun ensureNotificationChannel() {
        if (Build.VERSION.SDK_INT < Build.VERSION_CODES.O) {
            return
        }

        val channel = NotificationChannel(
            DAILY_REMINDER_CHANNEL_ID,
            appContext.getString(R.string.notification_channel_reminders_name),
            NotificationManager.IMPORTANCE_DEFAULT
        ).apply {
            description = appContext.getString(R.string.notification_channel_reminders_description)
        }

        val notificationManager =
            appContext.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        notificationManager.createNotificationChannel(channel)
    }

    override fun scheduleDailyReminder(config: ReminderConfig) {
        if (!config.enabled) {
            cancelDailyReminder()
            return
        }

        val nextTriggerAtMillis = nextTriggerAtMillis(config.hour, config.minute)
        val pendingIntent = dailyReminderPendingIntent()
        alarmManager.cancel(pendingIntent)

        try {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerAtMillis,
                pendingIntent
            )
        } catch (_: SecurityException) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                nextTriggerAtMillis,
                pendingIntent
            )
        }
    }

    override fun cancelDailyReminder() {
        alarmManager.cancel(dailyReminderPendingIntent())
    }

    override fun rescheduleFromConfig(config: ReminderConfig) {
        if (config.enabled) {
            scheduleDailyReminder(config)
        } else {
            cancelDailyReminder()
        }
    }

    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    fun postDailyReminderNotification() {
        ensureNotificationChannel()
        if (!canPostNotifications()) {
            return
        }

        val openAppIntent = Intent(appContext, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            putExtra(AnalyticsIntentExtras.EXTRA_NOTIFICATION_SOURCE, "reminders")
        }
        val contentIntent = PendingIntent.getActivity(
            appContext,
            REQUEST_CODE_OPEN_APP,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(appContext, DAILY_REMINDER_CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_stat_notification)
            .setContentTitle(appContext.getString(R.string.notification_daily_reminder_title))
            .setContentText(appContext.getString(R.string.notification_daily_reminder_body))
            .setStyle(
                NotificationCompat.BigTextStyle()
                    .bigText(appContext.getString(R.string.notification_daily_reminder_body))
            )
            .setPriority(NotificationCompat.PRIORITY_DEFAULT)
            .setContentIntent(contentIntent)
            .setAutoCancel(true)
            .build()

        NotificationManagerCompat.from(appContext).notify(DAILY_REMINDER_NOTIFICATION_ID, notification)
    }

    private fun canPostNotifications(): Boolean {
        return Build.VERSION.SDK_INT < Build.VERSION_CODES.TIRAMISU ||
            ContextCompat.checkSelfPermission(
                appContext,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
    }

    private fun nextTriggerAtMillis(hour: Int, minute: Int): Long {
        val now = LocalDateTime.now()
        var next = now
            .withHour(hour)
            .withMinute(minute)
            .withSecond(0)
            .withNano(0)

        if (!next.isAfter(now)) {
            next = next.plusDays(1)
        }

        return next.atZone(ZoneId.systemDefault()).toInstant().toEpochMilli()
    }

    private fun dailyReminderPendingIntent(): PendingIntent {
        val intent = Intent(appContext, DailyReminderReceiver::class.java)
        return PendingIntent.getBroadcast(
            appContext,
            REQUEST_CODE_DAILY_REMINDER,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )
    }

    companion object {
        const val DAILY_REMINDER_CHANNEL_ID = "daily_reminders"
        private const val DAILY_REMINDER_NOTIFICATION_ID = 2001
        private const val REQUEST_CODE_DAILY_REMINDER = 3001
        private const val REQUEST_CODE_OPEN_APP = 3002
    }
}
