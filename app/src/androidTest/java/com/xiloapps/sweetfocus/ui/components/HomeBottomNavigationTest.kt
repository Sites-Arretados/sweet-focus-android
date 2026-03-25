package com.xiloapps.sweetfocus.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.test.platform.app.InstrumentationRegistry
import com.xiloapps.sweetfocus.R
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test

class HomeBottomNavigationTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun homeBottomNavigation_displaysAllItems() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        composeTestRule.setContent {
            HomeBottomNavigation(
                currentRoute = SweetFocusDestinations.HOME,
                onNavigate = {}
            )
        }

        composeTestRule.onNodeWithText(context.getString(R.string.bottom_nav_home)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.bottom_nav_focus)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.bottom_nav_history)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.bottom_nav_stats)).assertIsDisplayed()
        composeTestRule.onNodeWithText(context.getString(R.string.bottom_nav_settings)).assertIsDisplayed()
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

        composeTestRule.onNodeWithTag("bottom_nav_${SweetFocusDestinations.HISTORY}").performClick()
        assertEquals(SweetFocusDestinations.HISTORY, navigatedRoute)

        composeTestRule.onNodeWithTag("bottom_nav_${SweetFocusDestinations.FOCUS}").performClick()
        assertEquals(SweetFocusDestinations.FOCUS, navigatedRoute)

        composeTestRule.onNodeWithTag("bottom_nav_${SweetFocusDestinations.STATISTICS}").performClick()
        assertEquals(SweetFocusDestinations.STATISTICS, navigatedRoute)

        composeTestRule.onNodeWithTag("bottom_nav_${SweetFocusDestinations.SETTINGS}").performClick()
        assertEquals(SweetFocusDestinations.SETTINGS, navigatedRoute)

        composeTestRule.onNodeWithTag("bottom_nav_${SweetFocusDestinations.HOME}").performClick()
        assertEquals(SweetFocusDestinations.HOME, navigatedRoute)
    }
}
