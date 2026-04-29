package com.xiloapps.sweetfocus.data.premium

import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class PremiumFeatureGateTest {
    @Test
    fun activePremiumUser_canAccessAdvancedAnalytics() {
        val uiState = PremiumSubscriptionUiState(status = PremiumEntitlementStatus.ACTIVE)

        assertTrue(uiState.canAccess(PremiumFeature.ADVANCED_ANALYTICS))
    }

    @Test
    fun freeUser_cannotAccessAdvancedAnalytics() {
        val uiState = PremiumSubscriptionUiState(status = PremiumEntitlementStatus.FREE)

        assertFalse(uiState.canAccess(PremiumFeature.ADVANCED_ANALYTICS))
    }
}
