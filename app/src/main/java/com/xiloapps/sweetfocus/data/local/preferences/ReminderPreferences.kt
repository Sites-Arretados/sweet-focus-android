package com.xiloapps.sweetfocus.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit
import com.xiloapps.sweetfocus.reminders.ReminderConfig

interface ReminderConfigStore {
    fun getReminderConfig(): ReminderConfig
    fun setReminderConfig(config: ReminderConfig)
}

class ReminderPreferences(context: Context) : ReminderConfigStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getReminderConfig(): ReminderConfig {
        return ReminderConfig(
            enabled = preferences.getBoolean(KEY_ENABLED, false),
            hour = preferences.getInt(KEY_HOUR, DEFAULT_HOUR),
            minute = preferences.getInt(KEY_MINUTE, DEFAULT_MINUTE),
            tone = preferences.getString(KEY_TONE, DEFAULT_TONE) ?: DEFAULT_TONE,
            permissionDenied = preferences.getBoolean(KEY_PERMISSION_DENIED, false)
        )
    }

    override fun setReminderConfig(config: ReminderConfig) {
        preferences.edit(commit = true) {
            putBoolean(KEY_ENABLED, config.enabled)
            putInt(KEY_HOUR, config.hour)
            putInt(KEY_MINUTE, config.minute)
            putString(KEY_TONE, config.tone)
            putBoolean(KEY_PERMISSION_DENIED, config.permissionDenied)
        }
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_reminders"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_HOUR = "hour"
        private const val KEY_MINUTE = "minute"
        private const val KEY_TONE = "tone"
        private const val KEY_PERMISSION_DENIED = "permission_denied"
        private const val DEFAULT_HOUR = 18
        private const val DEFAULT_MINUTE = 30
        private const val DEFAULT_TONE = "Soft chime"
    }
}
