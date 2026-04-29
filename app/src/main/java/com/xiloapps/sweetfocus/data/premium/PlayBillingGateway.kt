package com.xiloapps.sweetfocus.data.premium

import android.app.Activity
import android.content.Context
import android.content.Intent
import android.net.Uri
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.android.billingclient.api.Purchase
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.channels.BufferOverflow
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withContext
import kotlin.coroutines.resume

class PlayBillingGateway(
    context: Context,
    private val defaultProductId: String = PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID,
    @Suppress("unused")
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : PremiumBillingGateway {
    private val appContext = context.applicationContext
    private val purchaseUpdatesFlow = MutableSharedFlow<PremiumPurchaseUpdate>(
        extraBufferCapacity = 1,
        onBufferOverflow = BufferOverflow.DROP_OLDEST
    )
    override val purchaseUpdates: Flow<PremiumPurchaseUpdate> = purchaseUpdatesFlow.asSharedFlow()

    private var billingClient: BillingClient? = null
    private var cachedProductDetails: ProductDetails? = null

    override suspend fun connect(): PremiumBillingResult<Unit> {
        val client = ensureBillingClient()
        return when (client.startConnectionAwait()) {
            BillingClient.BillingResponseCode.OK -> PremiumBillingResult.Success(Unit)
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.BILLING_UNAVAILABLE,
                responseCode = BillingClient.BillingResponseCode.SERVICE_DISCONNECTED
            )
            else -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.BILLING_UNAVAILABLE,
                responseCode = BillingClient.BillingResponseCode.ERROR
            )
        }
    }

    override suspend fun loadProduct(productId: String): PremiumBillingResult<PremiumProductInfo> {
        val client = ensureBillingClient()
        return when (val response = client.queryProductDetailsAwait(productId)) {
            is PremiumBillingResult.Success -> {
                val details = response.value
                cachedProductDetails = details
                PremiumBillingResult.Success(details.toPremiumProductInfo())
            }
            is PremiumBillingResult.Failure -> response
            PremiumBillingResult.Canceled -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE,
                responseCode = BillingClient.BillingResponseCode.USER_CANCELED
            )
            PremiumBillingResult.Pending -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE,
                responseCode = BillingClient.BillingResponseCode.OK
            )
        }
    }

    override suspend fun queryPurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>> {
        val client = ensureBillingClient()
        return client.queryPurchasesAwait()
    }

    override suspend fun launchPurchase(
        activity: Activity,
        product: PremiumProductInfo,
        selectedOfferToken: String?
    ): PremiumBillingResult<Unit> {
        val client = ensureBillingClient()
        val details = cachedProductDetails
            ?: return PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE
            )

        val offerToken = selectedOfferToken
            ?: product.offerToken
            ?: details.subscriptionOfferDetails?.firstOrNull()?.offerToken
            ?: return PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE
            )

        val params = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(
                listOf(
                    BillingFlowParams.ProductDetailsParams.newBuilder()
                        .setProductDetails(details)
                        .setOfferToken(offerToken)
                        .build()
                )
            )
            .build()

        return when (client.launchBillingFlow(activity, params).responseCode) {
            BillingClient.BillingResponseCode.OK -> PremiumBillingResult.Success(Unit)
            BillingClient.BillingResponseCode.USER_CANCELED -> PremiumBillingResult.Canceled
            BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE,
            BillingClient.BillingResponseCode.SERVICE_DISCONNECTED -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.BILLING_UNAVAILABLE,
                responseCode = BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE
            )
            else -> PremiumBillingResult.Failure(
                errorType = PremiumBillingErrorType.PURCHASE_FAILED,
                responseCode = BillingClient.BillingResponseCode.ERROR
            )
        }
    }

    override suspend fun acknowledgePurchase(purchaseToken: String): PremiumBillingResult<Unit> {
        val client = ensureBillingClient()
        return client.acknowledgePurchaseAwait(purchaseToken)
    }

    override suspend fun restorePurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>> {
        return queryPurchases()
    }

    override fun manageSubscriptionIntent(context: Context, productId: String?): Intent {
        val packageName = context.packageName
        val targetProductId = productId ?: defaultProductId
        val uri = Uri.parse("https://play.google.com/store/account/subscriptions?package=$packageName&sku=$targetProductId")
        return Intent(Intent.ACTION_VIEW, uri).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
    }

    override fun close() {
        billingClient?.endConnection()
        billingClient = null
    }

    private suspend fun ensureBillingClient(): BillingClient {
        return billingClient ?: withContext(Dispatchers.IO) {
            BillingClient.newBuilder(appContext)
                .setListener { billingResult, purchases ->
                    val mappedPurchases = purchases.orEmpty().map { it.toPremiumPurchaseRecord() }
                    purchaseUpdatesFlow.tryEmit(
                        PremiumPurchaseUpdate(
                            responseCode = billingResult.responseCode,
                            purchases = mappedPurchases
                        )
                    )
                }
                .enablePendingPurchases(
                    PendingPurchasesParams.newBuilder()
                        .enableOneTimeProducts()
                        .enablePrepaidPlans()
                        .build()
                )
                .enableAutoServiceReconnection()
                .build()
                .also { billingClient = it }
        }
    }

    private suspend fun BillingClient.startConnectionAwait(): Int {
        val result = CompletableDeferred<Int>()
        startConnection(
            object : com.android.billingclient.api.BillingClientStateListener {
                override fun onBillingSetupFinished(billingResult: BillingResult) {
                    result.complete(billingResult.responseCode)
                }

                override fun onBillingServiceDisconnected() {
                    result.complete(BillingClient.BillingResponseCode.SERVICE_DISCONNECTED)
                }
            }
        )
        return result.await()
    }

    private suspend fun BillingClient.queryProductDetailsAwait(productId: String): PremiumBillingResult<ProductDetails> {
        return suspendCancellableCoroutine { continuation ->
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(productId)
                            .setProductType(BillingClient.ProductType.SUBS)
                            .build()
                    )
                )
                .build()

            queryProductDetailsAsync(params) { billingResult, queryProductDetailsResult ->
                if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    continuation.resume(
                        PremiumBillingResult.Failure(
                            errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE,
                            responseCode = billingResult.responseCode,
                            message = billingResult.debugMessage
                        )
                    )
                    return@queryProductDetailsAsync
                }

                val productDetails = queryProductDetailsResult.productDetailsList.firstOrNull()
                if (productDetails == null) {
                    continuation.resume(
                        PremiumBillingResult.Failure(
                            errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE,
                            responseCode = billingResult.responseCode,
                            message = "No subscription product details available"
                        )
                    )
                    return@queryProductDetailsAsync
                }

                continuation.resume(PremiumBillingResult.Success(productDetails))
            }
        }
    }

    private suspend fun BillingClient.queryPurchasesAwait(): PremiumBillingResult<List<PremiumPurchaseRecord>> {
        return suspendCancellableCoroutine { continuation ->
            val params = QueryPurchasesParams.newBuilder()
                .setProductType(BillingClient.ProductType.SUBS)
                .build()

            queryPurchasesAsync(params) { billingResult, purchases ->
                if (billingResult.responseCode != BillingClient.BillingResponseCode.OK) {
                    continuation.resume(
                        PremiumBillingResult.Failure(
                            errorType = PremiumBillingErrorType.BILLING_UNAVAILABLE,
                            responseCode = billingResult.responseCode,
                            message = billingResult.debugMessage
                        )
                    )
                    return@queryPurchasesAsync
                }

                continuation.resume(
                    PremiumBillingResult.Success(
                        purchases.map { it.toPremiumPurchaseRecord() }
                    )
                )
            }
        }
    }

    private suspend fun BillingClient.acknowledgePurchaseAwait(purchaseToken: String): PremiumBillingResult<Unit> {
        return suspendCancellableCoroutine { continuation ->
            acknowledgePurchase(
                AcknowledgePurchaseParams.newBuilder()
                    .setPurchaseToken(purchaseToken)
                    .build()
            ) { billingResult ->
                if (billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
                    continuation.resume(PremiumBillingResult.Success(Unit))
                } else {
                    continuation.resume(
                        PremiumBillingResult.Failure(
                            errorType = PremiumBillingErrorType.PURCHASE_FAILED,
                            responseCode = billingResult.responseCode,
                            message = billingResult.debugMessage
                        )
                    )
                }
            }
        }
    }

    private fun ProductDetails.toPremiumProductInfo(): PremiumProductInfo {
        val offerDetails = subscriptionOfferDetails.orEmpty()
        val mappedPlans = offerDetails.mapNotNull { offer ->
            val pricingPhase = offer.pricingPhases.pricingPhaseList.firstOrNull() ?: return@mapNotNull null
            val billingPeriodMonths = pricingPhase.billingPeriod.toBillingPeriodMonths()
            PremiumPlanInfo(
                planId = offer.basePlanId ?: offer.offerToken ?: pricingPhase.billingPeriod,
                title = title,
                formattedPrice = pricingPhase.formattedPrice,
                billingPeriodMonths = billingPeriodMonths,
                offerToken = offer.offerToken,
                isBestValue = billingPeriodMonths >= 12,
                description = description
            )
        }.sortedBy { it.billingPeriodMonths }
        val primaryPlan = mappedPlans.firstOrNull { it.isBestValue } ?: mappedPlans.firstOrNull()
        val formattedPrice = primaryPlan?.formattedPrice ?: title

        return PremiumProductInfo(
            productId = productId,
            title = title,
            formattedPrice = formattedPrice,
            description = description,
            offerToken = primaryPlan?.offerToken,
            plans = mappedPlans
        )
    }

    private fun String.toBillingPeriodMonths(): Int {
        val regex = Regex("""P(?:(\d+)Y)?(?:(\d+)M)?""")
        val match = regex.matchEntire(this) ?: return 1
        val years = match.groupValues.getOrNull(1)?.toIntOrNull() ?: 0
        val months = match.groupValues.getOrNull(2)?.toIntOrNull() ?: 0
        return (years * 12 + months).coerceAtLeast(1)
    }

    private fun Purchase.toPremiumPurchaseRecord(): PremiumPurchaseRecord {
        return PremiumPurchaseRecord(
            productIds = products,
            purchaseToken = purchaseToken,
            purchaseState = purchaseState,
            isAcknowledged = isAcknowledged,
            purchaseTimeMillis = purchaseTime
        )
    }
}
