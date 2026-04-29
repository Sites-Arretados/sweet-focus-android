package com.xiloapps.sweetfocus.reminders

import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import com.xiloapps.sweetfocus.data.local.preferences.ReminderConfigStore
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ReminderSettingsCoordinator(
    private val reminderStore: ReminderConfigStore,
    private val reminderScheduler: ReminderScheduler,
    private val notificationsPermissionChecker: () -> Boolean,
    private val analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled()
) : ReminderSettingsController {
    private val _uiState = MutableStateFlow(reminderStore.getReminderConfig().toUiState())
    override val uiState: StateFlow<ReminderUiState> = _uiState.asStateFlow()

    override fun ensureNotificationChannel() {
        reminderScheduler.ensureNotificationChannel()
    }

    override fun onReminderToggleChanged(enabled: Boolean): ReminderToggleResult {
        return if (!enabled) {
            val updatedConfig = currentConfig().copy(enabled = false, permissionDenied = false)
            persistAndSync(updatedConfig)
            analytics.trackReminderDisabled("settings")
            ReminderToggleResult.Disabled
        } else if (notificationsPermissionChecker()) {
            val updatedConfig = currentConfig().copy(enabled = true, permissionDenied = false)
            persistAndSync(updatedConfig)
            analytics.trackReminderEnabled("settings")
            ReminderToggleResult.Enabled
        } else {
            val currentConfig = currentConfig().copy(enabled = false)
            reminderStore.setReminderConfig(currentConfig)
            refresh()
            ReminderToggleResult.NeedsPermission(previouslyDenied = currentConfig.permissionDenied)
        }
    }

    override fun onNotificationPermissionGranted() {
        val updatedConfig = currentConfig().copy(enabled = true, permissionDenied = false)
        persistAndSync(updatedConfig)
        analytics.trackReminderEnabled("settings")
    }

    override fun onNotificationPermissionDenied() {
        val updatedConfig = currentConfig().copy(enabled = false, permissionDenied = true)
        persistAndSync(updatedConfig)
        analytics.trackReminderDisabled("settings")
    }

    override fun updateReminderTime(hour: Int, minute: Int) {
        val updatedConfig = currentConfig().copy(hour = hour, minute = minute)
        persistAndSync(updatedConfig)
    }

    override fun refresh() {
        _uiState.value = reminderStore.getReminderConfig().toUiState()
    }

    private fun persistAndSync(config: ReminderConfig) {
        reminderStore.setReminderConfig(config)
        reminderScheduler.rescheduleFromConfig(config)
        refresh()
    }

    private fun currentConfig(): ReminderConfig = reminderStore.getReminderConfig()
}

private fun ReminderConfig.toUiState(): ReminderUiState {
    return ReminderUiState(
        enabled = enabled,
        hour = hour,
        minute = minute,
        tone = tone,
        permissionDenied = permissionDenied
    )
}
