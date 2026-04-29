package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.auth.AuthController
import com.xiloapps.sweetfocus.auth.AuthUiState
import com.xiloapps.sweetfocus.auth.UserProfile
import com.xiloapps.sweetfocus.reminders.ReminderSettingsController
import com.xiloapps.sweetfocus.reminders.ReminderToggleResult
import com.xiloapps.sweetfocus.reminders.ReminderUiState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    private class FakeReminderController(
        initialState: ReminderUiState = ReminderUiState(enabled = true, hour = 18, minute = 30)
    ) : ReminderSettingsController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<ReminderUiState> = stateFlow

        var lastToggle: Boolean? = null
        var timeUpdated: Pair<Int, Int>? = null
        var nextToggleResult: ReminderToggleResult = ReminderToggleResult.Enabled
        var permissionGrantedCount = 0
        var permissionDeniedCount = 0

        override fun ensureNotificationChannel() = Unit

        override fun onReminderToggleChanged(enabled: Boolean): ReminderToggleResult {
            lastToggle = enabled
            if (nextToggleResult == ReminderToggleResult.Enabled) {
                stateFlow.value = stateFlow.value.copy(enabled = true, permissionDenied = false)
            }
            if (nextToggleResult == ReminderToggleResult.Disabled) {
                stateFlow.value = stateFlow.value.copy(enabled = false, permissionDenied = false)
            }
            return nextToggleResult
        }

        override fun onNotificationPermissionGranted() {
            permissionGrantedCount += 1
            stateFlow.value = stateFlow.value.copy(enabled = true, permissionDenied = false)
        }

        override fun onNotificationPermissionDenied() {
            permissionDeniedCount += 1
            stateFlow.value = stateFlow.value.copy(enabled = false, permissionDenied = true)
        }

        override fun updateReminderTime(hour: Int, minute: Int) {
            timeUpdated = hour to minute
            stateFlow.value = stateFlow.value.copy(hour = hour, minute = minute)
        }

        override fun refresh() = Unit
    }

    private class FakeAuthController(
        initialState: AuthUiState = AuthUiState()
    ) : AuthController {
        private val stateFlow = MutableStateFlow(initialState)
        override val uiState: StateFlow<AuthUiState> = stateFlow

        var signInCalled = false
        var signOutCalled = false

        override suspend fun signIn(context: android.content.Context) {
            signInCalled = true
        }

        override fun signOut() {
            signOutCalled = true
            stateFlow.value = AuthUiState(userProfile = null)
        }

        override fun refresh() = Unit
    }

    @Test
    fun settingsScreen_rendersGuestAccountSectionAndSettingsContent() {
        val reminderController = FakeReminderController()
        val authController = FakeAuthController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    reminderController = reminderController
                )
            }
        }

        val settingsContent = composeTestRule.onNodeWithTag("settings_content")

        composeTestRule.onNodeWithTag("settings_screen_title").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_account_guest_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_account_guest_subtitle))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_local_only").assertIsDisplayed()
        composeTestRule.onNodeWithTag("guest_account_connect_button").assertIsDisplayed()

        composeTestRule.onNodeWithTag("reminder_settings_section").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_daily_reminder_title)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_daily_reminder_time_label)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_theme_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_theme_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_sound_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_sound_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_about_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_about_title)).assertIsDisplayed()
        settingsContent.performScrollToNode(hasText(context.getString(R.string.premium_card_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.premium_card_title)).assertIsDisplayed()
    }

    @Test
    fun settingsScreen_rendersSignedInAccountSection() {
        val profile = UserProfile("Luan Menezes", "luan@gmail.com", null)
        val authController = FakeAuthController(AuthUiState(userProfile = profile))
        
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    reminderController = FakeReminderController()
                )
            }
        }

        composeTestRule.onNodeWithTag("signed_in_account_card").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luan Menezes").assertIsDisplayed()
        composeTestRule.onNodeWithText("luan@gmail.com").assertIsDisplayed()
        composeTestRule.onNodeWithTag("manage_account_button").assertIsDisplayed()
        composeTestRule.onNodeWithTag("sign_out_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_accountPromptCanBeShownAndDismissed() {
        val reminderController = FakeReminderController()
        val authController = FakeAuthController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = authController,
                    reminderController = reminderController
                )
            }
        }

        composeTestRule.onNodeWithTag("guest_account_connect_button").performClick()

        composeTestRule.onNodeWithTag("account_required_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_message))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_required_primary_action").assertIsEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_not_now))
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("account_required_not_now").performClick()

        composeTestRule.onNodeWithTag("account_required_dialog").assertDoesNotExist()
    }

    @Test
    fun settingsScreen_toggleReminder_updatesState() {
        val reminderController = FakeReminderController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    reminderController = reminderController
                )
            }
        }

        val switch = composeTestRule.onNodeWithTag("daily_reminder_switch")
        switch.assertIsOn()
        switch.performClick()
        assert(reminderController.lastToggle == false)
    }

    @Test
    fun settingsScreen_showsDisabledReminderState_whenRemindersAreOff() {
        val reminderController = FakeReminderController(ReminderUiState(enabled = false, permissionDenied = false))

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    reminderController = reminderController
                )
            }
        }

        composeTestRule.onNodeWithTag("disabled_reminder_state").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.settings_reminder_disabled_title))
            .assertIsDisplayed()
    }

    @Test
    fun settingsScreen_showsPermissionRetryState_whenPermissionWasDenied() {
        val reminderController = FakeReminderController(
            ReminderUiState(enabled = false, permissionDenied = true)
        )

        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    reminderController = reminderController
                )
            }
        }

        composeTestRule.onNodeWithText(
            context.getString(R.string.settings_reminder_permission_denied_title)
        ).assertIsDisplayed()
        composeTestRule.onNodeWithTag("reminder_retry_button").assertIsDisplayed()
    }

    @Test
    fun settingsScreen_changeTheme_updatesState() {
        val reminderController = FakeReminderController()
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(
                    authController = FakeAuthController(),
                    reminderController = reminderController
                )
            }
        }

        composeTestRule.onNodeWithTag("theme_option_Dark").performClick()
    }
}
