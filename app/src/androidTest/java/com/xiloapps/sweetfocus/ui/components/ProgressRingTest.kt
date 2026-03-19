package com.xiloapps.sweetfocus.ui.components

import androidx.compose.material3.Text
import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import org.junit.Rule
import org.junit.Test

class ProgressRingTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun progressRing_rendersContent() {
        val testText = "25:00"
        composeTestRule.setContent {
            ProgressRing(progress = 0.5f) {
                Text(text = testText)
            }
        }

        composeTestRule.onNodeWithText(testText).assertIsDisplayed()
    }
}
