package com.xiloapps.sweetfocus.data.backup

import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.reminders.ReminderConfig

data class CloudBackupSnapshot(
    val schemaVersion: Int,
    val updatedAtMillis: Long,
    val accountEmail: String?,
    val userProfile: UserProfile?,
    val sessions: List<StudySession>,
    val dailyStreak: DailyStreak,
    val reminderConfig: ReminderConfig
)

data class CloudBackupUiState(
    val isSignedIn: Boolean = false,
    val accountEmail: String? = null,
    val hasBackup: Boolean = false,
    val hasLocalData: Boolean = false,
    val lastSyncAtMillis: Long? = null,
    val isSyncing: Boolean = false,
    val restorePrompt: CloudBackupRestorePrompt? = null,
    val errorType: CloudBackupErrorType? = null
)

data class CloudBackupRestorePrompt(
    val accountEmail: String?,
    val lastSyncAtMillis: Long?,
    val hasLocalData: Boolean
)

data class CloudBackupPreview(
    val sessionCount: Int,
    val currentStreak: Int,
    val hasReminderConfigured: Boolean
)

data class CloudBackupExport(
    val snapshot: CloudBackupSnapshot,
    val preview: CloudBackupPreview
)

enum class CloudBackupErrorType {
    SIGN_IN_REQUIRED,
    SYNC_FAILED,
    RESTORE_FAILED
}
