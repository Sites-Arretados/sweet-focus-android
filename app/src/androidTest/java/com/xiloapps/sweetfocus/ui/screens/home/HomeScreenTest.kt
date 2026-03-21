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

    @Test
    fun homeScreen_showsQuickPresets_whenHistoryExists() {
        val repository = FakeStudySessionRepository()
        val sessions = listOf(
            StudySession("1", "Kotlin", 25, 5, 3, 100L),
            StudySession("2", "Design", 50, 10, 1, 90L)
        )
        repository.setSessions(sessions)
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Quick Start").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_chip_25_5_3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_chip_50_10_1").assertIsDisplayed()
        
        composeTestRule.onNodeWithText("25 / 5").assertIsDisplayed()
        composeTestRule.onNodeWithText("×3").assertIsDisplayed()
    }

    @Test
    fun homeScreen_hidesQuickPresets_whenNoHistory() {
        val repository = FakeStudySessionRepository()
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithText("Quick Start").assertDoesNotExist()
    }

    @Test
    fun homeScreen_presetClick_triggersNavigation() {
        val repository = FakeStudySessionRepository()
        val session = StudySession("1", "Kotlin", 25, 5, 3, 100L)
        repository.setSessions(listOf(session))
        
        var navRoute: String? = null
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(
                    studyViewModel = viewModel,
                    onNavigate = { navRoute = it }
                )
            }
        }

        composeTestRule.onNodeWithTag("preset_chip_25_5_3").performClick()
        
        // timer/{subject}/{focusMinutes}/{breakMinutes}/{totalFocusSessions}
        assert(navRoute?.startsWith("timer/Kotlin/25/5/3") == true)
    }
}
