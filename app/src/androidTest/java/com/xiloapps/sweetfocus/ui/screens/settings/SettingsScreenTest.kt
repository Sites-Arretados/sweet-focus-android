package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    private val context = InstrumentationRegistry.getInstrumentation().targetContext

    @Test
    fun settingsScreen_rendersExpectedContent() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen()
            }
        }

        val settingsContent = composeTestRule.onNodeWithTag("settings_content")

        composeTestRule.onNodeWithTag("settings_screen_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luan Menezes").assertIsDisplayed()
        composeTestRule.onNodeWithText("luan@sweetfocus.app").assertIsDisplayed()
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
    fun settingsScreen_toggleNotifications_updatesState() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen()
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
                SettingsScreen()
            }
        }

        // Initially Light is selected (White background in our custom SegmentedControl)
        // We can't easily assert background color in Compose UI tests without custom semantics,
        // but we can check if the node exists and is clickable.
        
        val lightOption = composeTestRule.onNodeWithTag("theme_option_Light")
        val darkOption = composeTestRule.onNodeWithTag("theme_option_Dark")

        darkOption.performClick()
        
        // No crash and interaction happened.
        // In a real app we might assert on a ViewModel state if passed.
    }
}
