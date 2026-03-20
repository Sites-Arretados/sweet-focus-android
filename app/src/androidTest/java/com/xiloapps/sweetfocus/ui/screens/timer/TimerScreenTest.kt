package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class TimerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun timerScreen_initialState_showsStart() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(subject = "Math")
            }
        }

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("READY TO FOCUS")
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Start")
    }

    @Test
    fun timerScreen_clickingStart_changesToPauseAndFocusing() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        composeTestRule.onNodeWithTag("primary_timer_button").performClick()

        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Pause")
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("FOCUSING")
    }

    @Test
    fun timerScreen_clickingPause_changesToResumeAndPaused() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        // Start
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        // Pause
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()

        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Resume")
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("PAUSED")
    }

    @Test
    fun timerScreen_stopBeforeProgress_resetsImmediately() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(focusMinutes = 25)
            }
        }

        // Click Stop without starting
        composeTestRule.onNodeWithTag("stop_timer_button").performClick()

        // Should still be in initial state
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Start")
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("25:00")
    }

    @Test
    fun timerScreen_stopAfterProgress_showsConfirmation() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        // Start
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        
        // Advance clock to ensure progress (remainingSeconds < totalDurationSeconds)
        composeTestRule.mainClock.advanceTimeBy(2000L)
        
        // Stop
        composeTestRule.onNodeWithTag("stop_timer_button").performClick()

        // Dialog should be visible
        composeTestRule.onNodeWithText("Stop Session?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Are you sure you want to stop this session? Your progress will be lost.").assertIsDisplayed()
    }

    @Test
    fun timerScreen_confirmStop_resetsTimer() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(focusMinutes = 25)
            }
        }

        // Start
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        
        // Advance clock
        composeTestRule.mainClock.advanceTimeBy(2000L)
        
        // Stop
        composeTestRule.onNodeWithTag("stop_timer_button").performClick()
        // Confirm
        composeTestRule.onNodeWithTag("confirm_stop_button").performClick()

        // Should be reset
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Start")
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("25:00")
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("READY TO FOCUS")
    }

    @Test
    fun timerScreen_completion_showsCompletedState() {
        // Use a very short timer for testing completion
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(focusMinutes = 0) // Should result in 0 seconds
            }
        }

        // It might immediately be 00:00
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("00:00")
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
    }
}
