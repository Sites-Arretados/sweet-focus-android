package com.xiloapps.sweetfocus.data.backup

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class SharedPreferencesCloudBackupStore(context: Context) : CloudBackupStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getSnapshot(): CloudBackupSnapshot? {
        val raw = preferences.getString(KEY_SNAPSHOT, null) ?: return null
        return runCatching { CloudBackupSerializer.fromJson(raw) }.getOrNull()
    }

    override fun setSnapshot(snapshot: CloudBackupSnapshot) {
        preferences.edit(commit = true) {
            putString(KEY_SNAPSHOT, CloudBackupSerializer.toJson(snapshot))
        }
    }

    override fun clearSnapshot() {
        preferences.edit(commit = true) {
            remove(KEY_SNAPSHOT)
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_cloud_backup"
        private const val KEY_SNAPSHOT = "snapshot"
    }
}

