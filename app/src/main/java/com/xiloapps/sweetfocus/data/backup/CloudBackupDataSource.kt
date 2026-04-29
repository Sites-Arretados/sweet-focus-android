package com.xiloapps.sweetfocus.data.backup

interface CloudBackupDataSource {
    suspend fun exportSnapshot(): CloudBackupExport
    suspend fun restoreSnapshot(snapshot: CloudBackupSnapshot)
    suspend fun hasLocalData(): Boolean
}

