package com.xiloapps.sweetfocus.ui.screens.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.xiloapps.sweetfocus.data.repository.InMemoryStudySessionRepository
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun historyScreen_whenEmpty_displaysNoSessionsMessage() {
        val emptyRepository = InMemoryStudySessionRepository()
        
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(repository = emptyRepository)
            }
        }

        composeTestRule.onNodeWithText("No study sessions yet").assertIsDisplayed()
    }

    @Test
    fun historyScreen_withSessions_displaysList() {
        val repository = InMemoryStudySessionRepository()
        repository.saveSession(
            StudySession(
                id = "1",
                subject = "Mathematics",
                focusMinutes = 25,
                breakMinutes = 5,
                completedAt = System.currentTimeMillis()
            )
        )
        repository.saveSession(
            StudySession(
                id = "2",
                subject = "Science",
                focusMinutes = 30,
                breakMinutes = 5,
                completedAt = System.currentTimeMillis()
            )
        )
        
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(repository = repository)
            }
        }

        composeTestRule.onNodeWithText("Mathematics").assertIsDisplayed()
        composeTestRule.onNodeWithText("Science").assertIsDisplayed()
        composeTestRule.onNodeWithText("25 min").assertIsDisplayed()
        composeTestRule.onNodeWithText("30 min").assertIsDisplayed()
    }
}
