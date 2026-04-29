package com.xiloapps.sweetfocus.data.premium

enum class PremiumPaywallEventType {
    OPENED,
    DISMISSED,
    PLAN_SELECTED,
    PURCHASE_STARTED,
    PURCHASE_COMPLETED,
    PURCHASE_CANCELED,
    RESTORE_STARTED,
    RESTORE_COMPLETED
}

data class PremiumPaywallEvent(
    val type: PremiumPaywallEventType,
    val entryPoint: PremiumPaywallEntryPoint,
    val trigger: PremiumPaywallTrigger,
    val planId: String? = null,
    val productId: String? = null
)

interface PremiumPaywallEventReporter {
    fun report(event: PremiumPaywallEvent)
}

object NoOpPremiumPaywallEventReporter : PremiumPaywallEventReporter {
    override fun report(event: PremiumPaywallEvent) = Unit
}
