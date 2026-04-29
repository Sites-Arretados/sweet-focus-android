package com.xiloapps.sweetfocus.data.premium

data class PremiumProductInfo(
    val productId: String,
    val title: String,
    val formattedPrice: String,
    val description: String?,
    val offerToken: String?,
    val plans: List<PremiumPlanInfo> = emptyList()
)

data class PremiumPlanInfo(
    val planId: String,
    val title: String,
    val formattedPrice: String,
    val billingPeriodMonths: Int,
    val offerToken: String?,
    val isBestValue: Boolean = false,
    val description: String? = null
)

data class PremiumPurchaseRecord(
    val productIds: List<String>,
    val purchaseToken: String,
    val purchaseState: Int,
    val isAcknowledged: Boolean,
    val purchaseTimeMillis: Long
)

data class PremiumEntitlementSnapshot(
    val status: PremiumEntitlementStatus,
    val productId: String?,
    val purchaseToken: String?,
    val lastUpdatedAtMillis: Long,
    val lastRefreshAtMillis: Long,
    val productTitle: String?,
    val formattedPrice: String?,
    val isAcknowledged: Boolean
)

data class PremiumPaywallState(
    val entryPoint: PremiumPaywallEntryPoint,
    val feature: PremiumFeature? = null,
    val trigger: PremiumPaywallTrigger = PremiumPaywallTrigger.FEATURE
)

data class PremiumSubscriptionUiState(
    val status: PremiumEntitlementStatus = PremiumEntitlementStatus.FREE,
    val product: PremiumProductInfo? = null,
    val hasCachedPurchase: Boolean = false,
    val isLoadingProducts: Boolean = false,
    val isPurchasing: Boolean = false,
    val isRestoring: Boolean = false,
    val lastSyncAtMillis: Long? = null,
    val paywall: PremiumPaywallState? = null,
    val errorType: PremiumBillingErrorType? = null,
    val entitlementSnapshot: PremiumEntitlementSnapshot? = null
)

enum class PremiumEntitlementStatus {
    FREE,
    ACTIVE,
    PENDING,
    EXPIRED,
    UNAVAILABLE
}

enum class PremiumFeature {
    ADVANCED_ANALYTICS,
    UNLIMITED_PRESETS,
    PREMIUM_THEMES,
    AMBIENT_SOUNDS,
    FUTURE_TOOLS
}

enum class PremiumPaywallEntryPoint {
    SETTINGS_CARD,
    FEATURE_PROMPT,
    RESTORE_PROMPT,
    HOME_PROMPT,
    STATISTICS_PREVIEW
}

enum class PremiumPaywallTrigger {
    FEATURE,
    PROGRESS,
    VALUE,
    SETTINGS,
    RESTORE
}

enum class PremiumBillingErrorType {
    BILLING_UNAVAILABLE,
    PRODUCT_UNAVAILABLE,
    PURCHASE_CANCELED,
    PURCHASE_FAILED,
    RESTORE_FAILED
}

sealed class PremiumBillingResult<out T> {
    data class Success<T>(val value: T) : PremiumBillingResult<T>()
    data class Failure(
        val errorType: PremiumBillingErrorType,
        val message: String? = null,
        val responseCode: Int? = null
    ) : PremiumBillingResult<Nothing>()

    data object Canceled : PremiumBillingResult<Nothing>()
    data object Pending : PremiumBillingResult<Nothing>()
}
