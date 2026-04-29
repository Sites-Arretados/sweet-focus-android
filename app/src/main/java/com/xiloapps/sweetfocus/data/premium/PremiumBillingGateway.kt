package com.xiloapps.sweetfocus.data.premium

import android.app.Activity
import android.content.Context
import android.content.Intent
import kotlinx.coroutines.flow.Flow

data class PremiumPurchaseUpdate(
    val responseCode: Int,
    val purchases: List<PremiumPurchaseRecord>
)

interface PremiumBillingGateway {
    val purchaseUpdates: Flow<PremiumPurchaseUpdate>

    suspend fun connect(): PremiumBillingResult<Unit>
    suspend fun loadProduct(productId: String = DEFAULT_PREMIUM_PRODUCT_ID): PremiumBillingResult<PremiumProductInfo>
    suspend fun queryPurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>>
    suspend fun launchPurchase(
        activity: Activity,
        product: PremiumProductInfo,
        selectedOfferToken: String? = null
    ): PremiumBillingResult<Unit>
    suspend fun acknowledgePurchase(purchaseToken: String): PremiumBillingResult<Unit>
    suspend fun restorePurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>>
    fun manageSubscriptionIntent(context: Context, productId: String? = null): Intent
    fun close()

    companion object {
        const val DEFAULT_PREMIUM_PRODUCT_ID = "sweet_focus_premium"
    }
}
