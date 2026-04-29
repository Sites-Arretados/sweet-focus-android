package com.xiloapps.sweetfocus.data.backup

import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.data.local.preferences.AuthPreferences
import com.xiloapps.sweetfocus.data.local.preferences.OnboardingPreferences
import com.xiloapps.sweetfocus.data.local.preferences.ReminderPreferences
import com.xiloapps.sweetfocus.data.repository.StudySessionRepository
import kotlinx.coroutines.flow.first

class AppCloudBackupDataSource(
    private val studySessionRepository: StudySessionRepository,
    private val reminderPreferences: ReminderPreferences,
    private val authPreferences: AuthPreferences,
    private val onboardingPreferences: OnboardingPreferences
) : CloudBackupDataSource {
    override suspend fun exportSnapshot(): CloudBackupExport {
        val sessions = studySessionRepository.getSessions().first()
        val streak = studySessionRepository.getDailyStreak().first()
        val reminderConfig = reminderPreferences.getReminderConfig()
        val userProfile = authPreferences.getUserProfile()
        val displayName = onboardingPreferences.getDisplayName()
        val snapshot = CloudBackupSnapshot(
            schemaVersion = CURRENT_SCHEMA_VERSION,
            updatedAtMillis = System.currentTimeMillis(),
            accountEmail = userProfile?.email,
            userProfile = userProfile?.let { profile ->
                if (profile.name == displayName || displayName == null) {
                    profile
                } else {
                    profile.copy(name = displayName)
                }
            } ?: displayName?.let { name -> UserProfile(name = name, email = null, photoUrl = null) },
            sessions = sessions,
            dailyStreak = streak,
            reminderConfig = reminderConfig
        )

        return CloudBackupExport(
            snapshot = snapshot,
            preview = CloudBackupPreview(
                sessionCount = sessions.size,
                currentStreak = streak.currentStreak,
                hasReminderConfigured = reminderConfig.enabled
            )
        )
    }

    override suspend fun restoreSnapshot(snapshot: CloudBackupSnapshot) {
        studySessionRepository.replaceAllData(
            sessions = snapshot.sessions,
            dailyStreak = snapshot.dailyStreak
        )
        reminderPreferences.setReminderConfig(snapshot.reminderConfig)
        authPreferences.setUserProfile(snapshot.userProfile)
        snapshot.userProfile?.name?.let(onboardingPreferences::completeOnboarding)
    }

    override suspend fun hasLocalData(): Boolean {
        val sessions = studySessionRepository.getSessions().first()
        val streak = studySessionRepository.getDailyStreak().first()
        val reminderConfig = reminderPreferences.getReminderConfig()
        val hasProfile = authPreferences.getUserProfile() != null
        val hasOnboardingName = onboardingPreferences.getDisplayName() != null

        return sessions.isNotEmpty() ||
            streak.currentStreak > 0 ||
            reminderConfig.enabled ||
            hasProfile ||
            hasOnboardingName
    }

    companion object {
        private const val CURRENT_SCHEMA_VERSION = 1
    }
}
