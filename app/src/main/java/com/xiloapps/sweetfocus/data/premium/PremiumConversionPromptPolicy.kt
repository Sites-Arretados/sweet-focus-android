package com.xiloapps.sweetfocus.data.premium

enum class PremiumConversionPromptVariant {
    MOMENTUM,
    CONSISTENCY
}

data class PremiumConversionPromptDecision(
    val variant: PremiumConversionPromptVariant,
    val trigger: PremiumPaywallTrigger
)

object PremiumConversionPromptPolicy {
    private const val MIN_SESSION_THRESHOLD = 5
    private const val MIN_STREAK_THRESHOLD = 3

    fun shouldShowHomePrompt(
        totalSessions: Int,
        currentStreak: Int,
        premiumStatus: PremiumEntitlementStatus,
        promptState: PremiumConversionPromptState
    ): PremiumConversionPromptDecision? {
        if (premiumStatus == PremiumEntitlementStatus.ACTIVE || promptState.homePromptShown) {
            return null
        }

        return when {
            totalSessions >= MIN_SESSION_THRESHOLD -> PremiumConversionPromptDecision(
                variant = PremiumConversionPromptVariant.MOMENTUM,
                trigger = PremiumPaywallTrigger.PROGRESS
            )

            currentStreak >= MIN_STREAK_THRESHOLD -> PremiumConversionPromptDecision(
                variant = PremiumConversionPromptVariant.CONSISTENCY,
                trigger = PremiumPaywallTrigger.VALUE
            )

            else -> null
        }
    }
}

