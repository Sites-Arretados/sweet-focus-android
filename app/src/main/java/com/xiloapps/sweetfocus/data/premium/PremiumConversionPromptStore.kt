package com.xiloapps.sweetfocus.data.premium

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

data class PremiumConversionPromptState(
    val homePromptShown: Boolean = false
)

interface PremiumConversionPromptStore {
    fun getState(): PremiumConversionPromptState
    fun markHomePromptShown()
    fun clear()
}

class SharedPreferencesPremiumConversionPromptStore(context: Context) : PremiumConversionPromptStore {
    private val preferences: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getState(): PremiumConversionPromptState {
        return PremiumConversionPromptState(
            homePromptShown = preferences.getBoolean(KEY_HOME_PROMPT_SHOWN, false)
        )
    }

    override fun markHomePromptShown() {
        preferences.edit(commit = true) {
            putBoolean(KEY_HOME_PROMPT_SHOWN, true)
        }
    }

    override fun clear() {
        preferences.edit(commit = true) {
            clear()
        }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_premium_promotion"
        private const val KEY_HOME_PROMPT_SHOWN = "home_prompt_shown"
    }
}

