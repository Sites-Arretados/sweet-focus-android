package com.xiloapps.sweetfocus.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class PrimaryButtonTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun primaryButton_displaysGivenText() {
        // Render PrimaryButton with text "Start Focus"
        composeTestRule.setContent {
            PrimaryButton(
                text = "Start Focus",
                onClick = {}
            )
        }

        // Assert that a node with this text exists and is displayed
        composeTestRule.onNodeWithText("Start Focus").assertIsDisplayed()
    }

    @Test
    fun primaryButton_onClickTriggersCallback() {
        var clicked = false

        // Pass onClick that sets clicked = true
        composeTestRule.setContent {
            PrimaryButton(
                text = "Click Me",
                onClick = { clicked = true }
            )
        }

        // Perform click on the button
        composeTestRule.onNodeWithText("Click Me").performClick()

        // Assert that clicked == true
        assert(clicked)
    }
}
