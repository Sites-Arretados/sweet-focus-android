package com.xiloapps.sweetfocus.data.sessionimmersion

import androidx.annotation.RawRes
import androidx.annotation.StringRes
import com.xiloapps.sweetfocus.R

data class SessionImmersionUiState(
    val autoAdvancePhases: Boolean = false,
    val transitionSoundEnabled: Boolean = true,
    val vibrationEnabled: Boolean = true,
    val ambientEnabled: Boolean = false,
    val ambientSoundPreset: AmbientSoundPreset = AmbientSoundPreset.RAIN,
    val ambientVolume: Int = 42
)

enum class AmbientSoundPreset(
    val preferenceKey: String,
    @param:StringRes val labelRes: Int,
    @param:RawRes val soundRes: Int?
) {
    RAIN("rain", R.string.session_ambient_rain, R.raw.session_ambient_rain),
    CAFE("cafe", R.string.session_ambient_cafe, R.raw.session_ambient_cafe),
    FOREST("forest", R.string.session_ambient_forest, R.raw.session_ambient_forest),
    BROWN_NOISE("brown_noise", R.string.session_ambient_brown_noise, R.raw.session_ambient_brown_noise),
    WHITE_NOISE("white_noise", R.string.session_ambient_white_noise, R.raw.session_ambient_white_noise);

    companion object {
        fun fromPreferenceKey(key: String?): AmbientSoundPreset {
            return entries.firstOrNull { it.preferenceKey == key } ?: RAIN
        }
    }
}
