package com.xiloapps.sweetfocus.data.backup

interface CloudBackupStore {
    fun getSnapshot(): CloudBackupSnapshot?
    fun setSnapshot(snapshot: CloudBackupSnapshot)
    fun clearSnapshot()
}

