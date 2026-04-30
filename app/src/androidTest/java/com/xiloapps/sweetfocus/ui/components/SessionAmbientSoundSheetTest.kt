package com.xiloapps.sweetfocus.ui.components

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.sessionimmersion.AmbientSoundPreset
import com.xiloapps.sweetfocus.data.sessionimmersion.SessionImmersionUiState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class SessionAmbientSoundSheetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun ambientSheet_showsCuratedPresetSet() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SessionAmbientSoundSheet(
                    uiState = SessionImmersionUiState(
                        ambientEnabled = true,
                        ambientSoundPreset = AmbientSoundPreset.RAIN,
                        ambientVolume = 42
                    ),
                    onDismiss = {},
                    onAmbientEnabledChange = {},
                    onPresetSelected = {},
                    onVolumeChange = {}
                )
            }
        }

        composeTestRule.onNodeWithTag("ambient_sound_sheet").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.session_ambient_rain)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.session_ambient_forest)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.session_ambient_brown_noise)).assertIsDisplayed()
    }
}
