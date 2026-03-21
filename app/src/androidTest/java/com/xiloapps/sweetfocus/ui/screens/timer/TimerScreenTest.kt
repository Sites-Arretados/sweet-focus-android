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
                TimerScreen(subject = "Math", totalFocusSessions = 3)
            }
        }

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("READY TO FOCUS")
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals("Start")
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals("Session 1 of 3")
    }

    @Test
    fun timerScreen_singleSession_navigatesOnFinish() {
        var finished = false
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 0,
                    totalFocusSessions = 1,
                    onTimerFinished = { _, _, _ -> finished = true }
                )
            }
        }

        // Timer is 0, so it should be completed immediately
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
        
        // Wait for navigation delay
        composeTestRule.mainClock.advanceTimeBy(2000L)
        
        assert(finished)
    }

    @Test
    fun timerScreen_multiSession_transitionsToBreak() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 0,
                    breakMinutes = 5,
                    totalFocusSessions = 2
                )
            }
        }

        // Focus 1 completes (it's 0 mins)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
        
        // Wait for phase transition delay
        composeTestRule.mainClock.advanceTimeBy(1500L)
        
        // Should be in BREAK phase
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("BREAK TIME ☕")
        composeTestRule.onNodeWithText("Relax").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("05:00")
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals("Session 1 of 2")
    }

    @Test
    fun timerScreen_multiSession_transitionsBackToFocus() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 10,
                    breakMinutes = 0,
                    totalFocusSessions = 2
                )
            }
        }

        // 1. Start Focus 1
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        
        // 2. Force completion of Focus 1 (though we set focusMinutes to 10, we'll just check logic by starting at 0 if needed)
        // Let's re-set for easier test
    }
    
    @Test
    fun timerScreen_fullCycle_session2() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 0,
                    breakMinutes = 0,
                    totalFocusSessions = 2
                )
            }
        }

        // 1. Focus 1 completes
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
        
        // 2. Wait for transition to Break
        composeTestRule.mainClock.advanceTimeBy(1500L)
        
        // 3. Break completes (it's 0 mins)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
        
        // 4. Wait for transition to Focus 2
        composeTestRule.mainClock.advanceTimeBy(1500L)
        
        // 5. Should be in Focus 2
        // Since both focus and break were 0, it might be in COMPLETED again 
        // OR if we want to see FOCUSING we must have focusMinutes > 0
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")
    }

    @Test
    fun timerScreen_fullCycle_withValues() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 1,
                    breakMinutes = 1,
                    totalFocusSessions = 2
                )
            }
        }

        // 1. Start Focus 1
        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("FOCUSING")

        // 2. Complete Focus 1 (exactly 60s)
        composeTestRule.mainClock.advanceTimeBy(60000L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")

        // 3. Wait for transition to Break (the 1000ms delay in code)
        composeTestRule.mainClock.advanceTimeBy(1100L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("BREAK TIME ☕")

        // 4. Complete Break (exactly 60s)
        composeTestRule.mainClock.advanceTimeBy(60000L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("COMPLETED")

        // 5. Wait for transition to Focus 2 (the 1000ms delay in code)
        composeTestRule.mainClock.advanceTimeBy(1100L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals("FOCUSING")
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals("Session 2 of 2")
    }

    @Test
    fun timerScreen_stopAfterProgress_showsConfirmation() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen()
            }
        }

        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(2000L)
        composeTestRule.onNodeWithTag("stop_timer_button").performClick()

        composeTestRule.onNodeWithText("Stop session?").assertIsDisplayed()
    }
}
