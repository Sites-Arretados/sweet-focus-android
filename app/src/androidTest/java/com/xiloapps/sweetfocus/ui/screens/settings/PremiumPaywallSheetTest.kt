package com.xiloapps.sweetfocus.ui.screens.settings

import androidx.compose.ui.test.assertIsDisplayed
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.test.onNodeWithText
import com.xiloapps.sweetfocus.data.premium.PremiumPlanInfo
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallEntryPoint
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallState
import com.xiloapps.sweetfocus.data.premium.PremiumPaywallTrigger
import com.xiloapps.sweetfocus.data.premium.PremiumProductInfo
import com.xiloapps.sweetfocus.data.premium.PremiumSubscriptionUiState
import com.xiloapps.sweetfocus.ui.theme.SweetFocusTheme
import org.junit.Rule
import org.junit.Test

class PremiumPaywallSheetTest {

    @get:Rule
    val composeTestRule = createComposeRule()

    @Test
    fun paywallSheet_displaysPlanChoicesAndTrustSignals() {
        val uiState = PremiumSubscriptionUiState(
            product = PremiumProductInfo(
                productId = "sweet_focus_premium",
                title = "Sweet Focus Premium",
                formattedPrice = "$4.99",
                description = "Premium tools",
                offerToken = "monthly-token",
                plans = listOf(
                    PremiumPlanInfo(
                        planId = "monthly",
                        title = "Sweet Focus Premium",
                        formattedPrice = "$4.99",
                        billingPeriodMonths = 1,
                        offerToken = "monthly-token"
                    ),
                    PremiumPlanInfo(
                        planId = "yearly",
                        title = "Sweet Focus Premium",
                        formattedPrice = "$29.99",
                        billingPeriodMonths = 12,
                        offerToken = "yearly-token",
                        isBestValue = true
                    )
                )
            ),
            paywall = PremiumPaywallState(
                entryPoint = PremiumPaywallEntryPoint.SETTINGS_CARD,
                trigger = PremiumPaywallTrigger.SETTINGS
            )
        )

        composeTestRule.setContent {
            SweetFocusTheme {
                PremiumPaywallSheet(
                    uiState = uiState,
                    onDismiss = {},
                    onUpgradeClick = {},
                    onRestoreClick = {}
                )
            }
        }

        composeTestRule.waitForIdle()
        composeTestRule.onNodeWithText("Monthly").assertIsDisplayed()
        composeTestRule.onNodeWithText("Yearly").assertIsDisplayed()
        composeTestRule.onNodeWithText("Best value").assertIsDisplayed()
        composeTestRule.onNodeWithText("Secure Google Play billing").assertExists()
        composeTestRule.onNodeWithText("Restore purchases").assertExists()
    }
}
