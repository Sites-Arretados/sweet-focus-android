package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel
import com.xiloapps.sweetfocus.ui.viewmodel.FakeStudySessionRepository
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeScreen_displaysGreeting() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen()
            }
        }

        composeTestRule.onNodeWithText("Hi, Luan 🌸").assertIsDisplayed()
        composeTestRule.onNodeWithText("Ready to focus today?").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysFocusCard() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen()
            }
        }

        composeTestRule.onNodeWithText("Deep Focus").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Focus Session").assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysStatsCard() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen()
            }
        }

        composeTestRule.onNodeWithText("Today's Progress").assertIsDisplayed()
        composeTestRule.onNodeWithText("Total Focus").assertIsDisplayed()
        composeTestRule.onNodeWithText("50 min").assertIsDisplayed()
    }

    @Test
    fun homeScreen_showsLastSessionCard_whenConfigExists() {
        val repository = FakeStudySessionRepository()
        val lastSession = StudySession("1", "Kotlin", 30, 10, 4, 123456789L)
        repository.setSessions(listOf(lastSession))
        
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("start_last_session_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Last Session").assertIsDisplayed()
        composeTestRule.onNodeWithText("Kotlin • 30min").assertIsDisplayed()
        composeTestRule.onNodeWithText("Start Last Session").assertIsDisplayed()
    }

    @Test
    fun homeScreen_hidesLastSessionCard_whenConfigIsNull() {
        val repository = FakeStudySessionRepository()
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("start_last_session_card").assertDoesNotExist()
    }
}
