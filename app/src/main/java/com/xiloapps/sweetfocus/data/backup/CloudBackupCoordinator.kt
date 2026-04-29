package com.xiloapps.sweetfocus.data.backup

import com.xiloapps.sweetfocus.auth.AuthStore
import com.xiloapps.sweetfocus.data.analytics.SweetFocusAnalytics
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.StudySession
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.launch

class CloudBackupCoordinator(
    private val authStore: AuthStore,
    sessions: Flow<List<StudySession>>,
    streak: Flow<DailyStreak>,
    private val dataSource: CloudBackupDataSource,
    private val backupStore: CloudBackupStore,
    private val analytics: SweetFocusAnalytics = SweetFocusAnalytics.disabled(),
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : CloudBackupController {
    private val _uiState = MutableStateFlow(initialState())
    override val uiState: StateFlow<CloudBackupUiState> = _uiState.asStateFlow()
    private val syncObserverJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
        combine(sessions, streak) { sessionList, streakValue ->
            sessionList.size to streakValue.currentStreak
        }
            .distinctUntilChanged()
            .collectLatest {
                val hasLocalData = it.first > 0 || it.second > 0
                if (isSignedIn() && hasLocalData) {
                    syncNow()
                }
            }
    }

    init {
        refresh()
    }

    override fun refresh() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            val snapshot = backupStore.getSnapshot()
            val signedIn = isSignedIn()
            val hasLocalData = dataSource.hasLocalData()
            val restorePrompt = when {
                signedIn && snapshot != null && !hasLocalData -> CloudBackupRestorePrompt(
                    accountEmail = snapshot.accountEmail,
                    lastSyncAtMillis = snapshot.updatedAtMillis,
                    hasLocalData = false
                )
                else -> null
            }

            _uiState.value = _uiState.value.copy(
                isSignedIn = signedIn,
                accountEmail = authStore.getUserProfile()?.email,
                hasBackup = snapshot != null,
                hasLocalData = hasLocalData,
                lastSyncAtMillis = snapshot?.updatedAtMillis,
                restorePrompt = restorePrompt,
                errorType = null
            )
        }
    }

    override fun requestRestore() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            if (!isSignedIn()) {
                return@launch
            }
            val snapshot = backupStore.getSnapshot() ?: return@launch
            _uiState.value = _uiState.value.copy(
                restorePrompt = CloudBackupRestorePrompt(
                    accountEmail = snapshot.accountEmail,
                    lastSyncAtMillis = snapshot.updatedAtMillis,
                    hasLocalData = dataSource.hasLocalData()
                )
            )
        }
    }

    override fun dismissRestore() {
        _uiState.value = _uiState.value.copy(restorePrompt = null)
    }

    override fun clearError() {
        _uiState.value = _uiState.value.copy(errorType = null)
    }

    override suspend fun syncNow() {
        val signedIn = isSignedIn()
        if (!signedIn) {
            _uiState.value = _uiState.value.copy(
                isSignedIn = false,
                errorType = CloudBackupErrorType.SIGN_IN_REQUIRED
            )
            return
        }

        analytics.trackSyncStarted()
        _uiState.value = _uiState.value.copy(isSyncing = true, errorType = null)
        try {
            val snapshot = dataSource.exportSnapshot()
            val syncedAtMillis = System.currentTimeMillis()
            backupStore.setSnapshot(snapshot.snapshot.copy(updatedAtMillis = syncedAtMillis))
            _uiState.value = _uiState.value.copy(
                hasBackup = true,
                hasLocalData = true,
                lastSyncAtMillis = syncedAtMillis,
                isSyncing = false,
                restorePrompt = null,
                errorType = null
            )
            analytics.trackSyncCompleted()
        } catch (_: Exception) {
            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                errorType = CloudBackupErrorType.SYNC_FAILED
            )
            analytics.trackSyncFailed()
        }
    }

    override suspend fun confirmRestore() {
        val snapshot = backupStore.getSnapshot()
        if (snapshot == null) {
            _uiState.value = _uiState.value.copy(
                errorType = CloudBackupErrorType.RESTORE_FAILED,
                restorePrompt = null
            )
            return
        }

        _uiState.value = _uiState.value.copy(isSyncing = true, errorType = null)
        try {
            dataSource.restoreSnapshot(snapshot)
            val restoredAtMillis = System.currentTimeMillis()
            backupStore.setSnapshot(snapshot.copy(updatedAtMillis = restoredAtMillis))
            _uiState.value = _uiState.value.copy(
                hasBackup = true,
                hasLocalData = true,
                lastSyncAtMillis = restoredAtMillis,
                isSyncing = false,
                restorePrompt = null,
                errorType = null
            )
            analytics.trackRestoreFromCloud()
        } catch (_: Exception) {
            _uiState.value = _uiState.value.copy(
                isSyncing = false,
                errorType = CloudBackupErrorType.RESTORE_FAILED
            )
        }
    }

    fun close() {
        syncObserverJob.cancel()
    }

    private fun initialState(): CloudBackupUiState {
        val profile = authStore.getUserProfile()
        val snapshot = backupStore.getSnapshot()
        return CloudBackupUiState(
            isSignedIn = profile != null,
            accountEmail = profile?.email,
            hasBackup = snapshot != null,
            hasLocalData = false,
            lastSyncAtMillis = snapshot?.updatedAtMillis
        )
    }

    private fun isSignedIn(): Boolean = authStore.getUserProfile() != null
}
