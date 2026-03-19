package com.xiloapps.sweetfocus.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeBottomNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeBottomNavigation_displaysAllItems() {
        composeTestRule.setContent {
            HomeBottomNavigation(
                currentRoute = SweetFocusDestinations.HOME,
                onNavigate = {}
            )
        }

        composeTestRule.onNodeWithText("Timer").assertIsDisplayed()
        composeTestRule.onNodeWithText("History").assertIsDisplayed()
        composeTestRule.onNodeWithText("Stats").assertIsDisplayed()
        composeTestRule.onNodeWithText("Settings").assertIsDisplayed()
    }

    @Test
    fun homeBottomNavigation_clickingItem_triggersCallback() {
        var navigatedRoute: String? = null
        composeTestRule.setContent {
            HomeBottomNavigation(
                currentRoute = SweetFocusDestinations.HOME,
                onNavigate = { navigatedRoute = it }
            )
        }

        composeTestRule.onNodeWithText("History").performClick()
        assertEquals(SweetFocusDestinations.HISTORY, navigatedRoute)

        composeTestRule.onNodeWithText("Stats").performClick()
        assertEquals(SweetFocusDestinations.STATISTICS, navigatedRoute)

        composeTestRule.onNodeWithText("Settings").performClick()
        assertEquals(SweetFocusDestinations.SETTINGS, navigatedRoute)

        composeTestRule.onNodeWithText("Timer").performClick()
        assertEquals(SweetFocusDestinations.HOME, navigatedRoute)
    }
}
