package com.xiloapps.sweetfocus.reminders

import android.Manifest
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.annotation.RequiresPermission
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences

class DailyReminderReceiver : BroadcastReceiver() {
    @RequiresPermission(Manifest.permission.POST_NOTIFICATIONS)
    override fun onReceive(context: Context, intent: Intent?) {
        val appContext = context.applicationContext
        val reminderPreferences = ReminderPreferences(appContext)
        val scheduler = AndroidReminderScheduler(appContext)

        scheduler.postDailyReminderNotification()
        scheduler.rescheduleFromConfig(reminderPreferences.getReminderConfig())
    }
}
