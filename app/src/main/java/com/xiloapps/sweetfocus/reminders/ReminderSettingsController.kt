package com.xiloapps.sweetfocus.reminders

import kotlinx.coroutines.flow.StateFlow

data class ReminderUiState(
    val enabled: Boolean = false,
    val hour: Int = 18,
    val minute: Int = 30,
    val tone: String = "Soft chime",
    val permissionDenied: Boolean = false
)

sealed interface ReminderToggleResult {
    data object Enabled : ReminderToggleResult
    data object Disabled : ReminderToggleResult
    data class NeedsPermission(val previouslyDenied: Boolean) : ReminderToggleResult
}

interface ReminderSettingsController {
    val uiState: StateFlow<ReminderUiState>
    fun ensureNotificationChannel()
    fun onReminderToggleChanged(enabled: Boolean): ReminderToggleResult
    fun onNotificationPermissionGranted()
    fun onNotificationPermissionDenied()
    fun updateReminderTime(hour: Int, minute: Int)
    fun refresh()
}
