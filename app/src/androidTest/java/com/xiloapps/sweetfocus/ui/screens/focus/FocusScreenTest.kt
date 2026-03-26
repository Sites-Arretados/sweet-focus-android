package com.xiloapps.sweetfocus.ui.screens.focus

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class FocusScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun focusScreen_showsIdleState_whenNoSessionExists() {
        composeTestRule.setContent {
            SweetFocusTheme {
                FocusScreen(
                    activeSession = null,
                    currentRoute = SweetFocusDestinations.FOCUS
                )
            }
        }

        composeTestRule.onNodeWithTag("focus_idle_title").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.focus_idle_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.focus_idle_message)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_idle_cta").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertDoesNotExist()
    }

    @Test
    fun focusScreen_showsActiveSession_whenSessionExists() {
        composeTestRule.setContent {
            SweetFocusTheme {
                FocusScreen(
                    activeSession = StudySessionConfig(
                        subject = "Math",
                        mode = SessionMode.TIMER,
                        focusMinutes = 25,
                        breakMinutes = 5,
                        totalFocusSessions = 3
                    ),
                    currentRoute = SweetFocusDestinations.FOCUS
                )
            }
        }

        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertIsDisplayed()
        composeTestRule.onNodeWithTag("focus_idle_title").assertDoesNotExist()
    }

    @Test
    fun focusScreen_idleCta_opensCreateSession() {
        var navigatedRoute: String? = null

        composeTestRule.setContent {
            SweetFocusTheme {
                FocusScreen(
                    activeSession = null,
                    currentRoute = SweetFocusDestinations.FOCUS,
                    onCreateSession = { navigatedRoute = SweetFocusDestinations.CREATE_SESSION }
                )
            }
        }

        composeTestRule.onNodeWithTag("focus_idle_cta").performClick()

        assertEquals(SweetFocusDestinations.CREATE_SESSION, navigatedRoute)
    }

    @Test
    fun focusScreen_showsIdleState_whenActiveSessionIsInvalid() {
        composeTestRule.setContent {
            SweetFocusTheme {
                FocusScreen(
                    activeSession = StudySessionConfig(
                        subject = "Math",
                        mode = SessionMode.TIMER,
                        focusMinutes = 0,
                        breakMinutes = 0,
                        totalFocusSessions = 0
                    ),
                    currentRoute = SweetFocusDestinations.FOCUS
                )
            }
        }

        composeTestRule.onNodeWithTag("focus_idle_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertDoesNotExist()
    }
}
