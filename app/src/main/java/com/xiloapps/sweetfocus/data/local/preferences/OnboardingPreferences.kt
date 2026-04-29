package com.xiloapps.sweetfocus.data.local.preferences

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

class OnboardingPreferences(context: Context) {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    fun initializeIfNeeded() {
        if (preferences.getBoolean(KEY_INITIALIZED, false)) {
            return
        }

        preferences.edit(commit = true) {
            putBoolean(KEY_INITIALIZED, true)
                .putBoolean(KEY_ONBOARDING_COMPLETE, !isFreshInstall())
        }
    }

    fun isOnboardingComplete(): Boolean = preferences.getBoolean(KEY_ONBOARDING_COMPLETE, false)

    fun getDisplayName(): String? {
        val storedName = preferences.getString(KEY_DISPLAY_NAME, null)?.trim().orEmpty()
        return storedName.ifBlank { null }
    }

    fun setDisplayName(displayName: String?) {
        preferences.edit(commit = true) {
            if (displayName.isNullOrBlank()) {
                remove(KEY_DISPLAY_NAME)
            } else {
                putString(KEY_DISPLAY_NAME, displayName.trim())
            }
        }
    }

    fun completeOnboarding(displayName: String) {
        preferences.edit(commit = true) {
            putString(KEY_DISPLAY_NAME, displayName.trim())
                .putBoolean(KEY_ONBOARDING_COMPLETE, true)
        }
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    fun setStateForTesting(onboardingComplete: Boolean, displayName: String? = null) {
        preferences.edit(commit = true) {
            putBoolean(KEY_INITIALIZED, true)
                .putBoolean(KEY_ONBOARDING_COMPLETE, onboardingComplete)
                .putString(KEY_DISPLAY_NAME, displayName?.trim())
        }
    }

    @Suppress("DEPRECATION")
    private fun isFreshInstall(): Boolean {
        val packageInfo = appContext.packageManager.getPackageInfo(appContext.packageName, 0)
        return packageInfo.lastUpdateTime - packageInfo.firstInstallTime <= FRESH_INSTALL_THRESHOLD_MS
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_onboarding"
        private const val KEY_INITIALIZED = "initialized"
        private const val KEY_ONBOARDING_COMPLETE = "onboarding_complete"
        private const val KEY_DISPLAY_NAME = "display_name"
        private const val FRESH_INSTALL_THRESHOLD_MS = 5_000L
    }
}
