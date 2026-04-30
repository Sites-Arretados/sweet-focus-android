package com.xiloapps.sweetfocus.ui.screens.history

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class HistoryScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun historyScreen_whenEmpty_displaysEmptyState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(sessions = emptyList())
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.history_empty_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.history_empty_message)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_new_session)).assertIsDisplayed()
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

        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_new_session)).performClick()
        assert(navigatedRoute == SweetFocusDestinations.CREATE_SESSION)
    }

    @Test
    fun historyScreen_whenActiveSession_exists_goesToFocus() {
        var navigatedRoute: String? = null
        val activeSession = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 1)

        composeTestRule.setContent {
            SweetFocusTheme {
                HistoryScreen(
                    sessions = emptyList(),
                    activeSessionConfig = activeSession,
                    onNavigate = { navigatedRoute = it }
                )
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_go_to_active_session))
            .assertIsDisplayed()
            .performClick()

        assert(navigatedRoute == SweetFocusDestinations.FOCUS)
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
        composeTestRule.onNodeWithText(context.getString(R.string.duration_minutes_short, 25)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duration_minutes_short, 30)).assertIsDisplayed()
    }
}
