package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.pressBack
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.viewmodel.FakeStudySessionRepository
import org.junit.Rule
import org.junit.Test

class SweetFocusNavGraphTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun createSession_startSession_navigatesToFocusAndRemovesCreateFromBackStack() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SweetFocusNavGraph(repository = FakeStudySessionRepository())
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_focus_session)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertIsDisplayed()

        composeTestRule.onNodeWithTag("subject_input").performTextInput("Math")
        composeTestRule.onNodeWithTag("start_focus_button").performScrollTo()
        composeTestRule.onNodeWithTag("start_focus_button").performClick()

        composeTestRule.onNodeWithTag("timer_display_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertDoesNotExist()

        pressBack()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_focus_session)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertDoesNotExist()
    }
}
