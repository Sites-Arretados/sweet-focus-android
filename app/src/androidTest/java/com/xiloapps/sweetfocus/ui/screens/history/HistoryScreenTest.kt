package com.xiloapps.sweetfocus.ui.screens.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun historyScreen_whenEmpty_displaysEmptyState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(sessions = emptyList())
            }
        }

        composeTestRule.onNodeWithText("No sessions yet").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start your first focus session and it will appear here").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start session").assertIsDisplayed()
    }

    @Test
    fun historyScreen_ctaClick_callsOnNavigate() {
        var navigatedRoute: String? = null
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(
                    sessions = emptyList(),
                    onNavigate = { navigatedRoute = it }
                )
            }
        }

        composeTestRule.onNodeWithText("Start session").performClick()
        assert(navigatedRoute == "create_session")
    }

    @Test
    fun historyScreen_withSessions_displaysList() {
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
                focusMinutes = 30,
                breakMinutes = 5,
                totalFocusSessions = 1,
                completedAt = System.currentTimeMillis()
            )
        )
        
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(sessions = sessions)
            }
        }

        composeTestRule.onNodeWithText("Mathematics").assertIsDisplayed()
        composeTestRule.onNodeWithText("Science").assertIsDisplayed()
        composeTestRule.onNodeWithText("25 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("30 min").assertIsDisplayed()
    }
}
