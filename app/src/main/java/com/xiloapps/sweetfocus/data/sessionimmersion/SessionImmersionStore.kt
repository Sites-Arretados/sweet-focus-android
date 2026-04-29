package com.xiloapps.sweetfocus.data.sessionimmersion

import android.content.Context
import android.content.SharedPreferences
import androidx.core.content.edit

interface SessionImmersionStore {
    fun getSessionImmersionState(): SessionImmersionUiState
    fun setSessionImmersionState(state: SessionImmersionUiState)
}

class SharedPreferencesSessionImmersionStore(context: Context) : SessionImmersionStore {
    private val appContext = context.applicationContext
    private val preferences: SharedPreferences =
        appContext.getSharedPreferences(PREFERENCES_NAME, Context.MODE_PRIVATE)

    override fun getSessionImmersionState(): SessionImmersionUiState {
        return SessionImmersionUiState(
            autoAdvancePhases = preferences.getBoolean(KEY_AUTO_ADVANCE, DEFAULT_AUTO_ADVANCE),
            transitionSoundEnabled = preferences.getBoolean(
                KEY_TRANSITION_SOUND,
                DEFAULT_TRANSITION_SOUND
            ),
            vibrationEnabled = preferences.getBoolean(KEY_VIBRATION, DEFAULT_VIBRATION),
            ambientEnabled = preferences.getBoolean(KEY_AMBIENT_ENABLED, DEFAULT_AMBIENT_ENABLED),
            ambientSoundPreset = AmbientSoundPreset.fromPreferenceKey(
                preferences.getString(KEY_AMBIENT_PRESET, DEFAULT_AMBIENT_PRESET)
            ),
            ambientVolume = preferences.getInt(KEY_AMBIENT_VOLUME, DEFAULT_AMBIENT_VOLUME)
                .coerceIn(0, 100)
        )
    }

    override fun setSessionImmersionState(state: SessionImmersionUiState) {
        preferences.edit(commit = true) {
            putBoolean(KEY_AUTO_ADVANCE, state.autoAdvancePhases)
            putBoolean(KEY_TRANSITION_SOUND, state.transitionSoundEnabled)
            putBoolean(KEY_VIBRATION, state.vibrationEnabled)
            putBoolean(KEY_AMBIENT_ENABLED, state.ambientEnabled)
            putString(KEY_AMBIENT_PRESET, state.ambientSoundPreset.preferenceKey)
            putInt(KEY_AMBIENT_VOLUME, state.ambientVolume.coerceIn(0, 100))
        }
    }

    fun clearForTesting() {
        preferences.edit(commit = true) { clear() }
    }

    companion object {
        private const val PREFERENCES_NAME = "sweet_focus_session_immersion"
        private const val KEY_AUTO_ADVANCE = "auto_advance"
        private const val KEY_TRANSITION_SOUND = "transition_sound"
        private const val KEY_VIBRATION = "vibration"
        private const val KEY_AMBIENT_ENABLED = "ambient_enabled"
        private const val KEY_AMBIENT_PRESET = "ambient_preset"
        private const val KEY_AMBIENT_VOLUME = "ambient_volume"
        private const val DEFAULT_AUTO_ADVANCE = false
        private const val DEFAULT_TRANSITION_SOUND = true
        private const val DEFAULT_VIBRATION = true
        private const val DEFAULT_AMBIENT_ENABLED = false
        private const val DEFAULT_AMBIENT_PRESET = "rain"
        private const val DEFAULT_AMBIENT_VOLUME = 42
    }
}
