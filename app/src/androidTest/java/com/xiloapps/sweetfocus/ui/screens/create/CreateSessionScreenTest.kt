package com.xiloapps.sweetfocus.ui.screens.create

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class CreateSessionScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun createSessionScreen_displaysInitialState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(onStartFocus = { _, _, _, _ -> })
            }
        }

        composeTestRule.onNodeWithText("Create Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Set up your focus time").assertIsDisplayed()
        composeTestRule.onNodeWithTag("subject_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("break_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sessions_stepper").assertIsDisplayed()
        composeTestRule.onNodeWithTag("session_summary").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_focus_button").assertIsDisplayed()
    }

    @Test
    fun createSessionScreen_stepperInput_updatesState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(onStartFocus = { _, _, _, _ -> })
            }
        }

        // Subject Input
        composeTestRule.onNodeWithTag("subject_input").performTextInput("Kotlin Study")

        // Focus Stepper (initial 25, click plus once -> 26)
        composeTestRule.onNodeWithTag("focus_plus").performClick()
        composeTestRule.onNodeWithTag("focus_value").assertTextEquals("26")

        // Break Stepper (initial 5, click minus once -> 4)
        composeTestRule.onNodeWithTag("break_minus").performClick()
        composeTestRule.onNodeWithTag("break_value").assertTextEquals("4")

        // Sessions Stepper (initial 3, click plus once -> 4)
        composeTestRule.onNodeWithTag("sessions_plus").performClick()
        composeTestRule.onNodeWithTag("sessions_value").assertTextEquals("4")
    }

    @Test
    fun createSessionScreen_startFocus_triggersCallback() {
        var capturedSubject = ""
        var capturedFocus = 0
        var capturedBreak = 0
        var capturedSessions = 0

        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(
                    onStartFocus = { subject, focus, breakTime, totalSessions ->
                        capturedSubject = subject
                        capturedFocus = focus
                        capturedBreak = breakTime
                        capturedSessions = totalSessions
                    }
                )
            }
        }

        composeTestRule.onNodeWithTag("subject_input").performTextInput("Design")
        
        // Change Focus to 30 (initial 25 + 5 clicks)
        repeat(5) {
            composeTestRule.onNodeWithTag("focus_plus").performClick()
        }
        
        // Change Break to 10 (initial 5 + 5 clicks)
        repeat(5) {
            composeTestRule.onNodeWithTag("break_plus").performClick()
        }

        // Change Sessions to 1 (initial 3 - 2 clicks)
        repeat(2) {
            composeTestRule.onNodeWithTag("sessions_minus").performClick()
        }

        composeTestRule.onNodeWithTag("start_focus_button").performClick()

        assertEquals("Design", capturedSubject)
        assertEquals(30, capturedFocus)
        assertEquals(10, capturedBreak)
        assertEquals(1, capturedSessions)
    }

    @Test
    fun createSessionScreen_summaryUpdates() {
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(onStartFocus = { _, _, _, _ -> })
            }
        }

        // Initial: 3 sessions, 25 focus, 5 break -> 3*25 + 2*5 = 85min = 1h 25min
        composeTestRule.onNodeWithTag("session_summary").assertTextContains("1h 25min", substring = true)

        // Change sessions to 1 -> 25min
        repeat(2) {
            composeTestRule.onNodeWithTag("sessions_minus").performClick()
        }
        composeTestRule.onNodeWithTag("session_summary").assertTextContains("25min", substring = true)
    }

    @Test
    fun createSessionScreen_discardDialog_onCancelWithChanges() {
        var backed = false
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(
                    onStartFocus = { _, _, _, _ -> },
                    onBack = { backed = true }
                )
            }
        }

        // 1. Make a change
        composeTestRule.onNodeWithTag("subject_input").performTextInput("Change")

        // 2. Click Cancel
        composeTestRule.onNodeWithTag("cancel_button").performClick()

        // 3. Verify dialog shows
        composeTestRule.onNodeWithText("Discard session setup?").assertIsDisplayed()
        composeTestRule.onNodeWithText("Your changes won't be saved.").assertIsDisplayed()

        // 4. Click Keep Editing
        composeTestRule.onNodeWithTag("cancel_button").performClick() // Tag for secondary button in dialog is "cancel_button"
        composeTestRule.onNodeWithText("Discard session setup?").assertDoesNotExist()
        assert(!backed)

        // 5. Click Cancel again then Discard
        composeTestRule.onNodeWithTag("cancel_button").performClick()
        composeTestRule.onNodeWithTag("confirm_discard_button").performClick()
        assert(backed)
    }

    @Test
    fun createSessionScreen_noDialog_onCancelWithoutChanges() {
        var backed = false
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(
                    onStartFocus = { _, _, _, _ -> },
                    onBack = { backed = true }
                )
            }
        }

        // Click Cancel without any changes
        composeTestRule.onNodeWithTag("cancel_button").performClick()
        
        // Should back immediately
        assert(backed)
        composeTestRule.onNodeWithText("Discard session setup?").assertDoesNotExist()
    }
}
