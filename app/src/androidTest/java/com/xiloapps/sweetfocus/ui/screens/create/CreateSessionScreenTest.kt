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

        composeTestRule.onNodeWithText("New Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("What are you focusing on?").assertIsDisplayed()
        composeTestRule.onNodeWithTag("subject_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("break_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sessions_input").assertIsDisplayed()
        composeTestRule.onNodeWithTag("start_focus_button").assertIsDisplayed()
    }

    @Test
    fun createSessionScreen_userInput_updatesState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(onStartFocus = { _, _, _, _ -> })
            }
        }

        composeTestRule.onNodeWithTag("subject_input").performTextInput("Kotlin Study")
        composeTestRule.onNodeWithTag("focus_input").performTextClearance()
        composeTestRule.onNodeWithTag("focus_input").performTextInput("50")
        composeTestRule.onNodeWithTag("break_input").performTextClearance()
        composeTestRule.onNodeWithTag("break_input").performTextInput("15")
        composeTestRule.onNodeWithTag("sessions_input").performTextClearance()
        composeTestRule.onNodeWithTag("sessions_input").performTextInput("4")

        composeTestRule.onNodeWithTag("subject_input").assertTextContains("Kotlin Study")
        composeTestRule.onNodeWithTag("focus_input").assertTextContains("50")
        composeTestRule.onNodeWithTag("break_input").assertTextContains("15")
        composeTestRule.onNodeWithTag("sessions_input").assertTextContains("4")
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
        composeTestRule.onNodeWithTag("focus_input").performTextClearance()
        composeTestRule.onNodeWithTag("focus_input").performTextInput("30")
        composeTestRule.onNodeWithTag("break_input").performTextClearance()
        composeTestRule.onNodeWithTag("break_input").performTextInput("10")
        composeTestRule.onNodeWithTag("sessions_input").performTextClearance()
        composeTestRule.onNodeWithTag("sessions_input").performTextInput("3")

        composeTestRule.onNodeWithTag("start_focus_button").performClick()

        assertEquals("Design", capturedSubject)
        assertEquals(30, capturedFocus)
        assertEquals(10, capturedBreak)
        assertEquals(3, capturedSessions)
    }

    @Test
    fun createSessionScreen_emptySubject_usesDefault() {
        var capturedSubject = ""

        composeTestRule.setContent {
            SweetFocusTheme {
                CreateSessionScreen(
                    onStartFocus = { subject, _, _, _ ->
                        capturedSubject = subject
                    }
                )
            }
        }

        // Subject remains empty
        composeTestRule.onNodeWithTag("start_focus_button").performClick()

        assertEquals("Deep Focus", capturedSubject)
    }
}
