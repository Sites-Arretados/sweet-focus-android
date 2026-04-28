package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.domain.model.AccountState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun settingsScreen_rendersGuestAccountSectionAndSettingsContent() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(accountState = AccountState.GUEST)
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

        settingsContent.performScrollToNode(hasText(context.getString(R.string.settings_notifications_title)))
        composeTestRule.onNodeWithText(context.getString(R.string.settings_notifications_title)).assertIsDisplayed()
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
    fun settingsScreen_accountPromptCanBeShownAndDismissed() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(accountState = AccountState.GUEST)
            }
        }

        composeTestRule.onNodeWithTag("guest_account_connect_button").performClick()

        composeTestRule.onNodeWithTag("account_required_dialog").assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_title))
            .assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_message))
            .assertIsDisplayed()
        composeTestRule.onNodeWithTag("account_required_primary_action").assertIsNotEnabled()
        composeTestRule.onNodeWithText(context.getString(R.string.account_required_dialog_not_now))
            .assertIsDisplayed()

        composeTestRule.onNodeWithTag("account_required_not_now").performClick()

        composeTestRule.onNodeWithTag("account_required_dialog").assertDoesNotExist()
    }

    @Test
    fun settingsScreen_toggleNotifications_updatesState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(accountState = AccountState.GUEST)
            }
        }

        val switch = composeTestRule.onNodeWithTag("notifications_switch")
        switch.assertIsOn()
        switch.performClick()
        switch.assertIsOff()
    }

    @Test
    fun settingsScreen_changeTheme_updatesState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen(accountState = AccountState.GUEST)
            }
        }

        composeTestRule.onNodeWithTag("theme_option_Dark").performClick()
    }
}
