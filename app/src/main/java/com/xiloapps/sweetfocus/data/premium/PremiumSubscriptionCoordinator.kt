package com.xiloapps.sweetfocus.data.premium

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.Purchase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch
import kotlinx.coroutines.flow.update

interface PremiumSubscriptionController {
    val uiState: StateFlow<PremiumSubscriptionUiState>

    fun refresh()
    fun requestUpgrade(entryPoint: PremiumPaywallEntryPoint, feature: PremiumFeature? = null)
    fun dismissPaywall()
    fun clearError()
    suspend fun upgrade(activity: Activity)
    suspend fun restorePurchases()
    fun manageSubscription(context: Context)
    fun canAccess(feature: PremiumFeature): Boolean
    fun close()
}

class PremiumSubscriptionCoordinator(
    private val billingGateway: PremiumBillingGateway,
    private val store: PremiumSubscriptionStore,
    private val scope: CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.IO)
) : PremiumSubscriptionController {
    private val _uiState = MutableStateFlow(loadInitialState())
    override val uiState: StateFlow<PremiumSubscriptionUiState> = _uiState.asStateFlow()
    private val purchaseUpdateJob = scope.launch(start = CoroutineStart.UNDISPATCHED) {
        billingGateway.purchaseUpdates.collectLatest { update ->
            when (update.responseCode) {
                BillingClient.BillingResponseCode.OK -> {
                    if (update.purchases.isNotEmpty()) {
                        handlePurchases(update.purchases)
                    } else {
                        refresh()
                    }
                }

                BillingClient.BillingResponseCode.USER_CANCELED -> {
                    _uiState.update { current ->
                        current.copy(
                            isPurchasing = false,
                            isRestoring = false,
                            errorType = PremiumBillingErrorType.PURCHASE_CANCELED,
                            paywall = current.paywall
                        )
                    }
                }

                BillingClient.BillingResponseCode.SERVICE_DISCONNECTED,
                BillingClient.BillingResponseCode.SERVICE_UNAVAILABLE -> {
                    _uiState.update { current ->
                        current.copy(
                            isPurchasing = false,
                            isRestoring = false,
                            errorType = PremiumBillingErrorType.BILLING_UNAVAILABLE
                        )
                    }
                }

                else -> {
                    _uiState.update { current ->
                        current.copy(
                            isPurchasing = false,
                            isRestoring = false,
                            errorType = PremiumBillingErrorType.PURCHASE_FAILED
                        )
                    }
                }
            }
        }
    }

    init {
        refresh()
    }

    override fun refresh() {
        scope.launch(start = CoroutineStart.UNDISPATCHED) {
            _uiState.update { it.copy(isLoadingProducts = true, errorType = null) }

            val productResult = billingGateway.loadProduct()
            when (productResult) {
                is PremiumBillingResult.Success -> {
                    _uiState.update { current ->
                        current.copy(
                            product = productResult.value,
                            isLoadingProducts = false
                        )
                    }
                }

                is PremiumBillingResult.Failure -> {
                    _uiState.update { current ->
                        current.copy(
                            isLoadingProducts = false,
                            status = if (current.status == PremiumEntitlementStatus.ACTIVE) current.status else PremiumEntitlementStatus.UNAVAILABLE,
                            errorType = productResult.errorType
                        )
                    }
                }

                PremiumBillingResult.Canceled,
                PremiumBillingResult.Pending -> {
                    _uiState.update { current ->
                        current.copy(
                            isLoadingProducts = false,
                            status = PremiumEntitlementStatus.UNAVAILABLE,
                            errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE
                        )
                    }
                }
            }

            val purchasesResult = billingGateway.queryPurchases()
            when (purchasesResult) {
                is PremiumBillingResult.Success -> handlePurchases(purchasesResult.value)
                is PremiumBillingResult.Failure -> {
                    _uiState.update { current ->
                        current.copy(
                            isLoadingProducts = false,
                            errorType = purchasesResult.errorType
                        )
                    }
                }

                PremiumBillingResult.Canceled,
                PremiumBillingResult.Pending -> Unit
            }
        }
    }

    override fun requestUpgrade(entryPoint: PremiumPaywallEntryPoint, feature: PremiumFeature?) {
        _uiState.update { current ->
            if (current.status == PremiumEntitlementStatus.ACTIVE) {
                current
            } else {
                current.copy(
                    paywall = PremiumPaywallState(
                        entryPoint = entryPoint,
                        feature = feature
                    ),
                    errorType = null
                )
            }
        }
    }

    override fun dismissPaywall() {
        _uiState.update { it.copy(paywall = null) }
    }

    override fun clearError() {
        _uiState.update { it.copy(errorType = null) }
    }

    override suspend fun upgrade(activity: Activity) {
        val product = uiState.value.product ?: when (val result = billingGateway.loadProduct()) {
            is PremiumBillingResult.Success -> {
                _uiState.update { it.copy(product = result.value, isLoadingProducts = false) }
                result.value
            }

            is PremiumBillingResult.Failure -> {
                _uiState.update { current ->
                    current.copy(
                        isPurchasing = false,
                        errorType = result.errorType,
                        isLoadingProducts = false
                    )
                }
                return
            }

            PremiumBillingResult.Canceled,
            PremiumBillingResult.Pending -> {
                _uiState.update { current ->
                    current.copy(
                        isPurchasing = false,
                        errorType = PremiumBillingErrorType.PRODUCT_UNAVAILABLE,
                        isLoadingProducts = false
                    )
                }
                return
            }
        }

        _uiState.update { it.copy(isPurchasing = true, errorType = null) }
        when (val result = billingGateway.launchPurchase(activity, product)) {
            is PremiumBillingResult.Success -> Unit
            is PremiumBillingResult.Canceled -> {
                _uiState.update { current ->
                    current.copy(isPurchasing = false, errorType = PremiumBillingErrorType.PURCHASE_CANCELED)
                }
            }
            is PremiumBillingResult.Failure -> {
                _uiState.update { current ->
                    current.copy(isPurchasing = false, errorType = result.errorType)
                }
            }
            PremiumBillingResult.Pending -> {
                _uiState.update { current ->
                    current.copy(
                        isPurchasing = false,
                        status = PremiumEntitlementStatus.PENDING,
                        errorType = null
                    )
                }
            }
        }
    }

    override suspend fun restorePurchases() {
        _uiState.update { it.copy(isRestoring = true, errorType = null) }
        when (val result = billingGateway.restorePurchases()) {
            is PremiumBillingResult.Success -> handlePurchases(result.value)
            is PremiumBillingResult.Failure -> {
                _uiState.update { current ->
                    current.copy(
                        isRestoring = false,
                        errorType = result.errorType
                    )
                }
            }
            PremiumBillingResult.Canceled,
            PremiumBillingResult.Pending -> Unit
        }
    }

    override fun manageSubscription(context: Context) {
        val productId = uiState.value.product?.productId
        val intent = billingGateway.manageSubscriptionIntent(context, productId)
        context.startActivity(intent)
    }

    override fun canAccess(feature: PremiumFeature): Boolean {
        return uiState.value.canAccess(feature)
    }

    override fun close() {
        purchaseUpdateJob.cancel()
        billingGateway.close()
    }

    private fun loadInitialState(): PremiumSubscriptionUiState {
        val snapshot = store.getSnapshot()
        return if (snapshot != null) {
            PremiumSubscriptionUiState(
                status = snapshot.status,
                hasCachedPurchase = snapshot.purchaseToken != null,
                lastSyncAtMillis = snapshot.lastRefreshAtMillis,
                entitlementSnapshot = snapshot,
                product = snapshot.toProductInfo()
            )
        } else {
            PremiumSubscriptionUiState()
        }
    }

    private fun handlePurchases(purchases: List<PremiumPurchaseRecord>) {
        val currentSnapshot = store.getSnapshot()
        val activePurchase = purchases.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                purchase.productIds.contains(uiState.value.product?.productId ?: PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID)
        }
        val pendingPurchase = purchases.firstOrNull { purchase ->
            purchase.purchaseState == Purchase.PurchaseState.PENDING
        }

        val newStatus = when {
            activePurchase != null -> PremiumEntitlementStatus.ACTIVE
            pendingPurchase != null -> PremiumEntitlementStatus.PENDING
            currentSnapshot?.status == PremiumEntitlementStatus.ACTIVE -> PremiumEntitlementStatus.EXPIRED
            currentSnapshot?.status == PremiumEntitlementStatus.PENDING -> PremiumEntitlementStatus.EXPIRED
            else -> PremiumEntitlementStatus.FREE
        }

        val product = uiState.value.product
        val purchaseForSnapshot = activePurchase ?: pendingPurchase
        val snapshot = PremiumEntitlementSnapshot(
            status = newStatus,
            productId = product?.productId ?: currentSnapshot?.productId,
            purchaseToken = purchaseForSnapshot?.purchaseToken,
            lastUpdatedAtMillis = System.currentTimeMillis(),
            lastRefreshAtMillis = System.currentTimeMillis(),
            productTitle = product?.title ?: currentSnapshot?.productTitle,
            formattedPrice = product?.formattedPrice ?: currentSnapshot?.formattedPrice,
            isAcknowledged = purchaseForSnapshot?.isAcknowledged ?: currentSnapshot?.isAcknowledged ?: false
        )
        store.setSnapshot(snapshot)

        _uiState.update { current ->
            current.copy(
                status = newStatus,
                hasCachedPurchase = activePurchase != null || pendingPurchase != null,
                isLoadingProducts = false,
                isPurchasing = false,
                isRestoring = false,
                lastSyncAtMillis = snapshot.lastRefreshAtMillis,
                errorType = null,
                entitlementSnapshot = snapshot,
                product = product ?: current.product
            )
        }

        if (activePurchase != null && !activePurchase.isAcknowledged) {
            scope.launch {
                billingGateway.acknowledgePurchase(activePurchase.purchaseToken)
            }
        }
    }

    private fun PremiumEntitlementSnapshot.toProductInfo(): PremiumProductInfo? {
        val productId = productId ?: return null
        val title = productTitle ?: return null
        val price = formattedPrice ?: return null
        return PremiumProductInfo(
            productId = productId,
            title = title,
            formattedPrice = price,
            description = null,
            offerToken = null
        )
    }
}
