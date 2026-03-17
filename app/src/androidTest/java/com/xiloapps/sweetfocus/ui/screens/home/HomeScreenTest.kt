package com.xiloapps.sweetfocus.ui.screens.home

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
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
}
