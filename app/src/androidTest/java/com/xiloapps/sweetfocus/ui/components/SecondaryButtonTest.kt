package com.xiloapps.sweetfocus.ui.components

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import org.junit.Rule
import org.junit.Test

class SecondaryButtonTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun secondaryButton_displaysGivenText() {
        // Render SecondaryButton with text "Cancel"
        composeTestRule.setContent {
            SecondaryButton(
                text = "Cancel",
                onClick = {}
            )
        }

        // Assert that a node with this text exists and is displayed
        composeTestRule.onNodeWithText("Cancel").assertIsDisplayed()
    }

    @Test
    fun secondaryButton_onClickTriggersCallback() {
        var clicked = false

        // Pass onClick that sets clicked = true
        composeTestRule.setContent {
            SecondaryButton(
                text = "Cancel",
                onClick = { clicked = true }
            )
        }

        // Perform click on the button
        composeTestRule.onNodeWithText("Cancel").performClick()

        // Assert that clicked == true
        assert(clicked)
    }
}
