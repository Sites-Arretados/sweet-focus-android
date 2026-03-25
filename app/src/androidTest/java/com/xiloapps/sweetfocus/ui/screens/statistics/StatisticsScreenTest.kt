package com.xiloapps.sweetfocus.ui.screens.statistics

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class StatisticsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun statisticsScreen_whenEmpty_displaysEmptyState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(sessions = emptyList())
            }
        }

        composeTestRule.onNodeWithText("No data to show").assertIsDisplayed()
        composeTestRule.onNodeWithText("Complete your first focus session to see your study statistics").assertIsDisplayed()
    }

    @Test
    fun statisticsScreen_withSessions_displaysStats() {
        val sessions = listOf(
            StudySession(
                id = "1",
                subject = "Mathematics",
                focusMinutes = 25,
                breakMinutes = 5,
                totalFocusSessions = 1,
                completedAt = System.currentTimeMillis()
            ),
            StudySession(
                id = "2",
                subject = "Science",
                focusMinutes = 35,
                breakMinutes = 5,
                totalFocusSessions = 1,
                completedAt = System.currentTimeMillis()
            )
        )
        
        composeTestRule.setContent {
            SweetFocusTheme {
                StatisticsScreen(sessions = sessions)
            }
        }

        // Check Overview
        composeTestRule.onNodeWithText("2").assertIsDisplayed() // Total Sessions
        composeTestRule.onNodeWithText("60 min").assertIsDisplayed() // Total Focus

        // Check Subject Distribution
        composeTestRule.onNodeWithText("Mathematics").assertIsDisplayed()
        composeTestRule.onNodeWithText("25 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("Science").assertIsDisplayed()
        composeTestRule.onNodeWithText("35 min").assertIsDisplayed()
    }
}
