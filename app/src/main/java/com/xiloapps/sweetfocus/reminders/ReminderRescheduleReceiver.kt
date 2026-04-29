package com.xiloapps.sweetfocus.reminders

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences

class ReminderRescheduleReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val reminderPreferences = ReminderPreferences(appContext)
        val scheduler = AndroidReminderScheduler(appContext)
        scheduler.ensureNotificationChannel()
        scheduler.rescheduleFromConfig(reminderPreferences.getReminderConfig())
    }
}
