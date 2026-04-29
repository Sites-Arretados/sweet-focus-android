package com.xiloapps.sweetfocus.data.premium

internal fun PremiumEntitlementStatus.canAccessPremiumFeature(): Boolean {
    return this == PremiumEntitlementStatus.ACTIVE
}

internal fun PremiumSubscriptionUiState.canAccess(feature: PremiumFeature): Boolean {
    return status.canAccessPremiumFeature()
}

