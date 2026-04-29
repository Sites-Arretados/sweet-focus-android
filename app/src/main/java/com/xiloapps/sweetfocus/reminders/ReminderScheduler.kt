package com.xiloapps.sweetfocus.reminders

interface ReminderScheduler {
    fun ensureNotificationChannel()
    fun scheduleDailyReminder(config: ReminderConfig)
    fun cancelDailyReminder()
    fun rescheduleFromConfig(config: ReminderConfig)
}
