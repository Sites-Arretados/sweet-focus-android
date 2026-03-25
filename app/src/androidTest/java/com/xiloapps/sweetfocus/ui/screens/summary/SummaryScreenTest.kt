package com.xiloapps.sweetfocus.ui.screens.summary

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class SummaryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun summaryScreen_displaysSessionInfo() {
        val subject = "Science"
        val focus = 45
        val breakTime = 10

        composeTestRule.setContent {
            SweetFocusTheme {
                SummaryScreen(
                    subject = subject,
                    focusMinutes = focus,
                    breakMinutes = breakTime,
                    totalFocusSessions = 1,
                    onSave = {},
                    onDiscard = {}
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.summary_well_done)).assertIsDisplayed()
        composeTestRule.onNodeWithText(subject).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duration_minutes_full, focus)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duration_minutes_full, breakTime)).assertIsDisplayed()
    }

    @Test
    fun summaryScreen_displaysSaveAndDiscardButtons() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SummaryScreen(
                    subject = "Math",
                    focusMinutes = 25,
                    breakMinutes = 5,
                    totalFocusSessions = 1,
                    onSave = {},
                    onDiscard = {}
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_save_session)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_discard)).assertIsDisplayed()
    }

    @Test
    fun summaryScreen_clickingSave_triggersCallback() {
        var saveClicked = false
        composeTestRule.setContent {
            SweetFocusTheme {
                SummaryScreen(
                    subject = "Math",
                    focusMinutes = 25,
                    breakMinutes = 5,
                    totalFocusSessions = 1,
                    onSave = { saveClicked = true },
                    onDiscard = {}
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_save_session)).performClick()
        assertTrue(saveClicked)
    }

    @Test
    fun summaryScreen_clickingDiscard_triggersCallback() {
        var discardClicked = false
        composeTestRule.setContent {
            SweetFocusTheme {
                SummaryScreen(
                    subject = "Math",
                    focusMinutes = 25,
                    breakMinutes = 5,
                    totalFocusSessions = 1,
                    onSave = {},
                    onDiscard = { discardClicked = true }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_discard)).performClick()
        assertTrue(discardClicked)
    }
}
