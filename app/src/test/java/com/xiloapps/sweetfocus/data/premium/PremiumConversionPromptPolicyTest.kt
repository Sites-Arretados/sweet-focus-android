package com.xiloapps.sweetfocus.data.premium

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class PremiumConversionPromptPolicyTest {

    @Test
    fun `home prompt appears after enough sessions for free user`() {
        val decision = PremiumConversionPromptPolicy.shouldShowHomePrompt(
            totalSessions = 5,
            currentStreak = 1,
            premiumStatus = PremiumEntitlementStatus.FREE,
            promptState = PremiumConversionPromptState()
        )

        assertEquals(PremiumConversionPromptVariant.MOMENTUM, decision?.variant)
        assertEquals(PremiumPaywallTrigger.PROGRESS, decision?.trigger)
    }

    @Test
    fun `home prompt appears after streak milestone for free user`() {
        val decision = PremiumConversionPromptPolicy.shouldShowHomePrompt(
            totalSessions = 2,
            currentStreak = 3,
            premiumStatus = PremiumEntitlementStatus.FREE,
            promptState = PremiumConversionPromptState()
        )

        assertEquals(PremiumConversionPromptVariant.CONSISTENCY, decision?.variant)
        assertEquals(PremiumPaywallTrigger.VALUE, decision?.trigger)
    }

    @Test
    fun `home prompt does not appear for premium user or after it was shown`() {
        assertNull(
            PremiumConversionPromptPolicy.shouldShowHomePrompt(
                totalSessions = 20,
                currentStreak = 7,
                premiumStatus = PremiumEntitlementStatus.ACTIVE,
                promptState = PremiumConversionPromptState()
            )
        )

        assertNull(
            PremiumConversionPromptPolicy.shouldShowHomePrompt(
                totalSessions = 20,
                currentStreak = 7,
                premiumStatus = PremiumEntitlementStatus.FREE,
                promptState = PremiumConversionPromptState(homePromptShown = true)
            )
        )
    }
}

