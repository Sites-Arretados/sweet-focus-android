package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.espresso.Espresso.pressBackUnconditionally
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.data.local.preferences.AccountPreferences
import com.xiloapps.sweetfocus.data.local.preferences.OnboardingPreferences
import com.xiloapps.sweetfocus.domain.model.AccountState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import com.xiloapps.sweetfocus.ui.viewmodel.FakeStudySessionRepository
import org.junit.After
import org.junit.Rule
import org.junit.Test

class SweetFocusNavGraphTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext
    private val onboardingPreferences = OnboardingPreferences(context)
    private val accountPreferences = AccountPreferences(context)

    @After
    fun tearDown() {
        onboardingPreferences.clearForTesting()
        accountPreferences.clearForTesting()
    }

    @Test
    fun coreFocusFlow_remainsAvailableWithoutLogin() {
        onboardingPreferences.setStateForTesting(onboardingComplete = true, displayName = "Alex")
        accountPreferences.clearForTesting()

        composeTestRule.setContent {
            SweetFocusTheme {
                SweetFocusNavGraph(repository = FakeStudySessionRepository())
            }
        }

        composeTestRule.runOnIdle {
            check(accountPreferences.getAccountState() == AccountState.GUEST)
        }

        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_focus_session)).performClick()
        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertIsDisplayed()

        composeTestRule.onNodeWithTag("subject_input").performTextInput("Math")
        composeTestRule.onNodeWithTag("start_focus_button").performScrollTo()
        composeTestRule.onNodeWithTag("start_focus_button").performClick()

        composeTestRule.onNodeWithTag("timer_display_text").assertIsDisplayed()
        composeTestRule.onNodeWithText("Math").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertDoesNotExist()

        pressBackUnconditionally()
        composeTestRule.waitForIdle()

        composeTestRule.onNodeWithText(context.getString(R.string.create_session_title)).assertDoesNotExist()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_focus_session)).performScrollTo()
        composeTestRule.onNodeWithText(context.getString(R.string.btn_start_focus_session)).assertIsDisplayed()
        composeTestRule.onNodeWithTag("timer_display_text").assertDoesNotExist()
    }

    @Test
    fun appStartsInGuestModeWithoutLoginGate() {
        onboardingPreferences.setStateForTesting(onboardingComplete = true, displayName = "Alex")
        accountPreferences.clearForTesting()

        composeTestRule.setContent {
            SweetFocusTheme {
                SweetFocusNavGraph(repository = FakeStudySessionRepository())
            }
        }

        composeTestRule.onNodeWithText(context.getString(R.string.hi_name, "Alex")).assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_name_title").assertDoesNotExist()
        composeTestRule.runOnIdle {
            check(accountPreferences.getAccountState() == AccountState.GUEST)
        }
    }

    @Test
    fun firstLaunch_onboardingCompletesWithoutRequiringLogin() {
        onboardingPreferences.setStateForTesting(onboardingComplete = false)
        accountPreferences.clearForTesting()

        composeTestRule.setContent {
            SweetFocusTheme {
                SweetFocusNavGraph(repository = FakeStudySessionRepository())
            }
        }

        composeTestRule.onNodeWithTag("onboarding_name_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_name_continue_button").assertIsNotEnabled()
        composeTestRule.onNodeWithTag("onboarding_name_input").performTextInput("Alex")
        composeTestRule.onNodeWithTag("onboarding_name_continue_button").assertIsEnabled()
        composeTestRule.onNodeWithTag("onboarding_name_continue_button").performClick()

        composeTestRule.onNodeWithTag("onboarding_intro_title").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.onboarding_intro_title, "Alex"))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_intro_finish_button").performScrollTo()
        composeTestRule.onNodeWithTag("onboarding_intro_finish_button").performClick()

        composeTestRule.onNodeWithText(context.getString(R.string.hi_name, "Alex")).assertIsDisplayed()
        composeTestRule.onNodeWithTag("onboarding_name_title").assertDoesNotExist()
        composeTestRule.runOnIdle {
            check(onboardingPreferences.isOnboardingComplete())
            check(onboardingPreferences.getDisplayName() == "Alex")
            check(accountPreferences.getAccountState() == AccountState.GUEST)
        }
    }
}
