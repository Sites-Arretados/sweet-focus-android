package com.xiloapps.sweetfocus.data.backup

import com.xiloapps.sweetfocus.auth.AuthStore
import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Test
import com.xiloapps.sweetfocus.reminders.ReminderConfig

@OptIn(ExperimentalCoroutinesApi::class)
class CloudBackupCoordinatorTest {
    private class FakeAuthStore(
        private var profile: UserProfile? = null
    ) : AuthStore {
        override fun getUserProfile(): UserProfile? = profile
        override fun setUserProfile(profile: UserProfile?) {
            this.profile = profile
        }
        override fun clear() {
            profile = null
        }
    }

    private class FakeCloudBackupStore : CloudBackupStore {
        var storedSnapshot: CloudBackupSnapshot? = null
        override fun getSnapshot(): CloudBackupSnapshot? = storedSnapshot
        override fun setSnapshot(snapshot: CloudBackupSnapshot) {
            storedSnapshot = snapshot
        }
        override fun clearSnapshot() {
            storedSnapshot = null
        }
    }

    private class FakeCloudBackupDataSource(
        private val sessionsFlow: MutableStateFlow<List<StudySession>>,
        private val streakFlow: MutableStateFlow<DailyStreak>,
        private val profile: UserProfile?
    ) : CloudBackupDataSource {
        var restoreCount = 0

        override suspend fun exportSnapshot(): CloudBackupExport {
            val sessions = sessionsFlow.value
            val streak = streakFlow.value
            val snapshot = CloudBackupSnapshot(
                schemaVersion = 1,
                updatedAtMillis = 1L,
                accountEmail = profile?.email,
                userProfile = profile,
                sessions = sessions,
                dailyStreak = streak,
                reminderConfig = ReminderConfig()
            )
            return CloudBackupExport(
                snapshot = snapshot,
                preview = CloudBackupPreview(
                    sessionCount = sessions.size,
                    currentStreak = streak.currentStreak,
                    hasReminderConfigured = false
                )
            )
        }

        override suspend fun restoreSnapshot(snapshot: CloudBackupSnapshot) {
            restoreCount += 1
            sessionsFlow.value = snapshot.sessions
            streakFlow.value = snapshot.dailyStreak
        }

        override suspend fun hasLocalData(): Boolean {
            return sessionsFlow.value.isNotEmpty() || streakFlow.value.currentStreak > 0
        }
    }

    @Test
    fun syncNow_updatesBackupStoreAndLastSyncState() = runTest {
        val sessions = MutableStateFlow(
            listOf(
                StudySession("1", "Math", 25, 5, 1, 100L)
            )
        )
        val streak = MutableStateFlow(DailyStreak(currentStreak = 2, lastSessionDate = null))
        val authStore = FakeAuthStore(UserProfile("Luan", "luan@example.com", null))
        val backupStore = FakeCloudBackupStore()
        val dataSource = FakeCloudBackupDataSource(sessions, streak, authStore.getUserProfile())

        val coordinator = CloudBackupCoordinator(
            authStore = authStore,
            sessions = sessions,
            streak = streak,
            dataSource = dataSource,
            backupStore = backupStore,
            scope = this
        )

        try {
            coordinator.syncNow()
            advanceUntilIdle()

            assertNotNull(backupStore.storedSnapshot)
            assertEquals(1, backupStore.storedSnapshot?.sessions?.size)
            assertEquals(true, coordinator.uiState.value.hasBackup)
            assertNotNull(coordinator.uiState.value.lastSyncAtMillis)
            assertNull(coordinator.uiState.value.errorType)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun refresh_showsRestorePromptWhenBackupExistsAndLocalDataIsMissing() = runTest {
        val sessions = MutableStateFlow(emptyList<StudySession>())
        val streak = MutableStateFlow(DailyStreak(currentStreak = 0, lastSessionDate = null))
        val authStore = FakeAuthStore(UserProfile("Luan", "luan@example.com", null))
        val backupStore = FakeCloudBackupStore().apply {
            storedSnapshot = CloudBackupSnapshot(
                schemaVersion = 1,
                updatedAtMillis = 123L,
                accountEmail = "luan@example.com",
                userProfile = authStore.getUserProfile(),
                sessions = listOf(StudySession("1", "Math", 25, 5, 1, 100L)),
                dailyStreak = DailyStreak(currentStreak = 3, lastSessionDate = null),
                reminderConfig = ReminderConfig()
            )
        }
        val dataSource = FakeCloudBackupDataSource(sessions, streak, authStore.getUserProfile())

        val coordinator = CloudBackupCoordinator(
            authStore = authStore,
            sessions = sessions,
            streak = streak,
            dataSource = dataSource,
            backupStore = backupStore,
            scope = this
        )

        try {
            coordinator.refresh()
            advanceUntilIdle()

            assertNotNull(coordinator.uiState.value.restorePrompt)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun confirmRestore_replacesLocalDataWithCloudSnapshot() = runTest {
        val sessions = MutableStateFlow(emptyList<StudySession>())
        val streak = MutableStateFlow(DailyStreak(currentStreak = 0, lastSessionDate = null))
        val authStore = FakeAuthStore(UserProfile("Luan", "luan@example.com", null))
        val backupStore = FakeCloudBackupStore().apply {
            storedSnapshot = CloudBackupSnapshot(
                schemaVersion = 1,
                updatedAtMillis = 123L,
                accountEmail = "luan@example.com",
                userProfile = authStore.getUserProfile(),
                sessions = listOf(StudySession("1", "Math", 25, 5, 1, 100L)),
                dailyStreak = DailyStreak(currentStreak = 3, lastSessionDate = null),
                reminderConfig = ReminderConfig()
            )
        }
        val dataSource = FakeCloudBackupDataSource(sessions, streak, authStore.getUserProfile())

        val coordinator = CloudBackupCoordinator(
            authStore = authStore,
            sessions = sessions,
            streak = streak,
            dataSource = dataSource,
            backupStore = backupStore,
            scope = this
        )

        try {
            coordinator.requestRestore()
            advanceUntilIdle()
            coordinator.confirmRestore()
            advanceUntilIdle()

            assertEquals(1, dataSource.restoreCount)
            assertEquals(1, sessions.value.size)
            assertEquals(3, streak.value.currentStreak)
            assertNull(coordinator.uiState.value.restorePrompt)
        } finally {
            coordinator.close()
        }
    }

    @Test
    fun sessionChangesTriggerAutoSyncWhenSignedIn() = runTest {
        val sessions = MutableStateFlow(emptyList<StudySession>())
        val streak = MutableStateFlow(DailyStreak(currentStreak = 0, lastSessionDate = null))
        val authStore = FakeAuthStore(UserProfile("Luan", "luan@example.com", null))
        val backupStore = FakeCloudBackupStore()
        val dataSource = FakeCloudBackupDataSource(sessions, streak, authStore.getUserProfile())

        val coordinator = CloudBackupCoordinator(
            authStore = authStore,
            sessions = sessions,
            streak = streak,
            dataSource = dataSource,
            backupStore = backupStore,
            scope = this
        )

        try {
            sessions.value = listOf(
                StudySession("1", "Math", 25, 5, 1, 100L)
            )
            advanceUntilIdle()

            assertNotNull(backupStore.storedSnapshot)
            assertEquals(1, backupStore.storedSnapshot?.sessions?.size)
        } finally {
            coordinator.close()
        }
    }
}
