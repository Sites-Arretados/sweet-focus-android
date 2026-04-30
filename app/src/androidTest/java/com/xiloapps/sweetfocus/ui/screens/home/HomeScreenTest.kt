package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.DailyStreak
import com.xiloapps.sweetfocus.domain.model.SessionMode
import com.xiloapps.sweetfocus.domain.model.StudySession
import com.xiloapps.sweetfocus.domain.model.StudySessionConfig
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.viewmodel.FakeStudySessionRepository
import com.xiloapps.sweetfocus.ui.viewmodel.StudySessionViewModel
import java.time.LocalDate
import java.time.ZoneId
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test

class HomeScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun homeScreen_displaysFallbackGreeting_whenNameIsMissing() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen()
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.hi_there)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.ready_to_focus)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysPersonalizedGreeting_whenNameExists() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(greetingName = "Willi")
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.hi_name, "Willi")).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.ready_to_focus)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysFocusCard() {
        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen()
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.deep_focus_default)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_new_session)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_goToActiveSessionCta_navigatesToFocus() {
        var navigatedRoute: String? = null
        val activeSession = StudySessionConfig("Math", SessionMode.TIMER, 25, 5, 1)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(
                    activeSessionConfig = activeSession,
                    onNavigate = { navigatedRoute = it }
                )
            }
        }

        composeTestRule.onNodeWithText(
            context.getString(R.string.btn_go_to_active_session)
        ).assertIsDisplayed().performClick()

        assertTrue(navigatedRoute == SweetFocusDestinations.FOCUS)
    }

    @Test
    fun homeScreen_displaysStatsCard() {
        val today = LocalDate.of(2026, 4, 28)
        val repository = FakeStudySessionRepository { today }
        repository.setSessions(
            listOf(
                StudySession("1", "Math", 50, 5, 1, atLocalNoon(today)),
                StudySession("2", "Design", 25, 5, 1, atLocalNoon(today.minusDays(1)))
            )
        )
        repository.setDailyStreak(DailyStreak(currentStreak = 2, lastSessionDate = today))
        val viewModel = StudySessionViewModel(repository, todayProvider = { today })

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("today_progress_section").performScrollTo()
        composeTestRule.onNodeWithText(context.getString(R.string.home_today_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.total_focus_label)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.duration_minutes_short, 50)).assertIsDisplayed()
    }

    @Test
    fun homeScreen_displaysStreakStat() {
        val today = LocalDate.of(2026, 4, 28)
        val repository = FakeStudySessionRepository { today }
        repository.setDailyStreak(DailyStreak(currentStreak = 3, lastSessionDate = today))
        val viewModel = StudySessionViewModel(repository, todayProvider = { today })

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("streak_stat").assertIsDisplayed()
        composeTestRule.onNodeWithText(
            context.resources.getQuantityString(R.plurals.home_streak_days, 3, 3)
        ).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.home_streak_label_multiple)).assertIsDisplayed()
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
        composeTestRule.onNodeWithText(context.getString(R.string.last_session_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText("Kotlin • " + context.getString(R.string.duration_minutes_short, 30)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_last_session)).assertIsDisplayed()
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
    fun homeScreen_hidesLastSessionCard_whenHistoryContainsOnlyInvalidSession() {
        val repository = FakeStudySessionRepository()
        repository.setSessions(listOf(StudySession("1", "Broken", 0, 0, 0, 123456789L)))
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

        composeTestRule.onNodeWithTag("quick_presets_section").performScrollTo()
        composeTestRule.onNodeWithText(context.getString(R.string.quick_start_title)).assertIsDisplayed()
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

        composeTestRule.onNodeWithText(context.getString(R.string.quick_start_title)).assertDoesNotExist()
    }

    @Test
    fun homeScreen_filtersInvalidQuickPresetHistory() {
        val repository = FakeStudySessionRepository()
        repository.setSessions(
            listOf(
                StudySession("1", "Broken", 0, 0, 0, 100L),
                StudySession("2", "Kotlin", 25, 5, 3, 90L)
            )
        )
        val viewModel = StudySessionViewModel(repository)

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("preset_chip_25_5_3").assertIsDisplayed()
        composeTestRule.onNodeWithTag("preset_chip_0_0_0").assertDoesNotExist()
        composeTestRule.onNodeWithText("0 / 0").assertDoesNotExist()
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
                    onStartSession = { navRoute = SweetFocusDestinations.FOCUS }
                )
            }
        }

        composeTestRule.onNodeWithTag("preset_chip_25_5_3").performClick()

        assertTrue(navRoute == SweetFocusDestinations.FOCUS)
    }

    @Test
    fun homeScreen_rendersWeeklyProgressAndNudgeSections() {
        val today = LocalDate.of(2026, 4, 28)
        val repository = FakeStudySessionRepository { today }
        repository.setSessions(
            listOf(
                StudySession("1", "Math", 30, 5, 1, atLocalNoon(today)),
                StudySession("2", "Design", 45, 5, 1, atLocalNoon(today.minusDays(1))),
                StudySession("3", "Design", 20, 5, 1, atLocalNoon(today.minusDays(1)))
            )
        )
        repository.setDailyStreak(DailyStreak(currentStreak = 4, lastSessionDate = today))
        val viewModel = StudySessionViewModel(repository, todayProvider = { today })

        composeTestRule.setContent {
            SweetFocusTheme {
                HomeScreen(studyViewModel = viewModel)
            }
        }

        composeTestRule.onNodeWithTag("weekly_progress_section").performScrollTo()
        composeTestRule.onNodeWithText(context.getString(R.string.home_weekly_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText("95").assertIsDisplayed()
        composeTestRule.onNodeWithTag("gentle_daily_nudge").performScrollTo()
        composeTestRule.onNodeWithText(context.getString(R.string.home_nudge_progress_today)).assertIsDisplayed()
    }

    private fun atLocalNoon(date: LocalDate): Long {
        return date.atTime(12, 0)
            .atZone(ZoneId.systemDefault())
            .toInstant()
            .toEpochMilli()
    }
}
