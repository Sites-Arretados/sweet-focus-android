package com.xiloapps.sweetfocus.data.backup

import kotlinx.coroutines.flow.StateFlow

interface CloudBackupController {
    val uiState: StateFlow<CloudBackupUiState>
    fun refresh()
    fun requestRestore()
    fun dismissRestore()
    fun clearError()
    suspend fun syncNow()
    suspend fun confirmRestore()
}
