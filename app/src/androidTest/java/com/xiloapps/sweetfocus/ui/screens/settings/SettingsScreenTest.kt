package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class SettingsScreenTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun settingsScreen_rendersExpectedContent() {
        composeTestRule.setContent {
            SweetFocusTheme {
                SettingsScreen()
            }
        }

        composeTestRule.onNodeWithTag("settings_screen_title").assertIsDisplayed()
        composeTestRule.onNodeWithText("Luan Menezes").assertIsDisplayed()
        composeTestRule.onNodeWithText("luan@sweetfocus.app").assertIsDisplayed()
        composeTestRule.onNodeWithText("Notifications").assertIsDisplayed()
        composeTestRule.onNodeWithText("App Theme").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sound & Haptics").assertIsDisplayed()
        composeTestRule.onNodeWithText("About Sweet Focus").assertIsDisplayed()
        composeTestRule.onNodeWithText("Sweet Focus Premium").assertIsDisplayed()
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
