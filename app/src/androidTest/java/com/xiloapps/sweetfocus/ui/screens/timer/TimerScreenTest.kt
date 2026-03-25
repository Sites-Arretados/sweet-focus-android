package com.xiloapps.sweetfocus.ui.screens.timer

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class TimerScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun timerScreen_initialState_showsStart() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(subject = "Math", totalFocusSessions = 3)
            }
        }

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_ready).uppercase())
        composeTestRule.onNodeWithTag("primary_timer_button").assertTextEquals(context.getString(R.string.btn_start))
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals(context.getString(R.string.timer_session_progress, 1, 3))
    }

    @Test
    fun timerScreen_singleSession_navigatesOnFinish() {
        var finished = false
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    focusMinutes = 0,
                    totalFocusSessions = 1,
                    onTimerFinished = { _, _, _, _ -> finished = true }
                )
            }
        }

        // Timer is 0, so it should be completed immediately
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_completed).uppercase())
        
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
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_completed).uppercase())
        
        // Wait for phase transition delay
        composeTestRule.mainClock.advanceTimeBy(1500L)
        
        // Should be in BREAK phase
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_break).uppercase())
        composeTestRule.onNodeWithText(context.getString(R.string.timer_relax_phase)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("05:00")
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals(context.getString(R.string.timer_session_progress, 1, 2))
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
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_focusing).uppercase())

        // 2. Complete Focus 1 (exactly 60s)
        composeTestRule.mainClock.advanceTimeBy(60000L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_completed).uppercase())

        // 3. Wait for transition to Break (the 1000ms delay in code)
        composeTestRule.mainClock.advanceTimeBy(1100L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_break).uppercase())

        // 4. Complete Break (exactly 60s)
        composeTestRule.mainClock.advanceTimeBy(60000L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_completed).uppercase())

        // 5. Wait for transition to Focus 2 (the 1000ms delay in code)
        composeTestRule.mainClock.advanceTimeBy(1100L)
        composeTestRule.onNodeWithTag("timer_status_label").assertTextEquals(context.getString(R.string.timer_status_focusing).uppercase())
        composeTestRule.onNodeWithTag("session_progress_label").assertTextEquals(context.getString(R.string.timer_session_progress, 2, 2))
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

        composeTestRule.onNodeWithText(context.getString(R.string.stop_dialog_title)).assertIsDisplayed()
    }

    @Test
    fun timerScreen_stopwatch_countsUpCorrectly() {
        composeTestRule.mainClock.autoAdvance = false

        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    subject = "Reading",
                    mode = SessionMode.STOPWATCH
                )
            }
        }

        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_ready_stopwatch).uppercase())
        composeTestRule.onNodeWithTag("session_progress_label").assertDoesNotExist()
        composeTestRule.onNodeWithTag("timer_display_text").assertTextEquals("00:00")

        composeTestRule.onNodeWithTag("primary_timer_button").performClick()
        composeTestRule.mainClock.advanceTimeBy(3000L)
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithTag("timer_status_label")
            .assertTextEquals(context.getString(R.string.timer_status_tracking).uppercase())
        composeTestRule.onNodeWithTag("timer_display_text").assertTextContains("00:0", substring = true)
        composeTestRule.onNodeWithTag("timer_display_text").assert(hasText("00:00").not())
    }

    @Test
    fun timerScreen_timerMode_behaviorRemainsUnchanged() {
        composeTestRule.setContent {
            SweetFocusTheme {
                TimerScreen(
                    subject = "Math",
                    mode = SessionMode.TIMER,
                    totalFocusSessions = 2
                )
            }
        }

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_progress_label")
            .assertTextEquals(context.getString(R.string.timer_session_progress, 1, 2))
    }
}
