package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class TimerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun timerScreen_displaysInitialState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        composeTestRule.onNodeWithText("Mathematics").assertIsDisplayed()
        composeTestRule.onNodeWithText("FOCUS SESSION").assertIsDisplayed()
        composeTestRule.onNodeWithText("25:00").assertIsDisplayed()
        composeTestRule.onNodeWithText("Session 1 of 4").assertIsDisplayed()
        composeTestRule.onNodeWithText("Resume").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stop").assertIsDisplayed()
    }

    @Test
    fun timerScreen_displaysCustomArguments() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    subject = "Design Study",
                    focusMinutes = 45,
                    breakMinutes = 10
                )
            }
        }

        composeTestRule.onNodeWithText("Design Study").assertIsDisplayed()
        composeTestRule.onNodeWithText("45:00").assertIsDisplayed()
    }

    @Test
    fun timerScreen_clickingResume_changesToPause() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        composeTestRule.onNodeWithText("Resume").performClick()
        composeTestRule.onNodeWithText("Pause").assertIsDisplayed()
    }

    @Test
    fun timerScreen_clickingStop_resetsTimer() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        // Start timer
        composeTestRule.onNodeWithText("Resume").performClick()
        composeTestRule.onNodeWithText("Pause").assertIsDisplayed()

        // Stop timer
        composeTestRule.onNodeWithText("Stop").performClick()
        
        // Should be back to initial state
        composeTestRule.onNodeWithText("Resume").assertIsDisplayed()
        composeTestRule.onNodeWithText("25:00").assertIsDisplayed()
    }
}
