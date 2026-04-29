package com.xiloapps.sweetfocus.reminders

data class ReminderConfig(
    val enabled: Boolean = false,
    val hour: Int = 18,
    val minute: Int = 30,
    val tone: String = "Soft chime",
    val permissionDenied: Boolean = false
)
