package com.xiloapps.sweetfocus.data.premium

import android.app.Activity
import android.content.Context
import android.content.Intent
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.Purchase
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.TestCoroutineScheduler
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.ExperimentalCoroutinesApi
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

@OptIn(ExperimentalCoroutinesApi::class)
class PremiumSubscriptionCoordinatorTest {

    @Test
    fun `refresh with active purchase updates entitlement and persists snapshot`() = runTest {
        val activePurchase = PremiumPurchaseRecord(
            productIds = listOf(PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID),
            purchaseToken = "token-1",
            purchaseState = Purchase.PurchaseState.PURCHASED,
            isAcknowledged = false,
            purchaseTimeMillis = 123L
        )
        val gateway = FakePremiumBillingGateway(
            productResult = PremiumBillingResult.Success(
                PremiumProductInfo(
                    productId = PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID,
                    title = "Sweet Focus Premium",
                    formattedPrice = "$4.99",
                    description = "Premium tools",
                    offerToken = "offer-token"
                )
            ),
            purchasesResult = PremiumBillingResult.Success(listOf(activePurchase))
        )
        val store = InMemoryPremiumSubscriptionStore()
        val coordinator = createCoordinator(gateway, store, testScheduler)

        advanceUntilIdle()

        assertEquals(PremiumEntitlementStatus.ACTIVE, coordinator.uiState.value.status)
        assertTrue(coordinator.uiState.value.hasCachedPurchase)
        assertEquals(PremiumEntitlementStatus.ACTIVE, store.storedSnapshot?.status)
        assertTrue(coordinator.canAccess(PremiumFeature.ADVANCED_ANALYTICS))

        coordinator.close()
    }

    @Test
    fun `restore purchases updates entitlement from billing state`() = runTest {
        val activePurchase = PremiumPurchaseRecord(
            productIds = listOf(PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID),
            purchaseToken = "token-2",
            purchaseState = Purchase.PurchaseState.PURCHASED,
            isAcknowledged = true,
            purchaseTimeMillis = 456L
        )
        val gateway = FakePremiumBillingGateway(
            productResult = PremiumBillingResult.Success(
                PremiumProductInfo(
                    productId = PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID,
                    title = "Sweet Focus Premium",
                    formattedPrice = "$4.99",
                    description = "Premium tools",
                    offerToken = "offer-token"
                )
            ),
            purchasesResult = PremiumBillingResult.Success(emptyList()),
            restoreResult = PremiumBillingResult.Success(listOf(activePurchase))
        )
        val coordinator = createCoordinator(gateway, InMemoryPremiumSubscriptionStore(), testScheduler)

        advanceUntilIdle()
        coordinator.restorePurchases()
        advanceUntilIdle()

        assertEquals(1, gateway.restoreCount)
        assertEquals(PremiumEntitlementStatus.ACTIVE, coordinator.uiState.value.status)

        coordinator.close()
    }

    @Test
    fun `canceled purchase leaves entitlement unchanged and surfaces calm error`() = runTest {
        val gateway = FakePremiumBillingGateway()
        val coordinator = createCoordinator(gateway, InMemoryPremiumSubscriptionStore(), testScheduler)

        advanceUntilIdle()
        gateway.emitPurchaseUpdate(
            PremiumPurchaseUpdate(
                responseCode = BillingClient.BillingResponseCode.USER_CANCELED,
                purchases = emptyList()
            )
        )
        advanceUntilIdle()

        assertEquals(PremiumBillingErrorType.PURCHASE_CANCELED, coordinator.uiState.value.errorType)
        assertEquals(PremiumEntitlementStatus.FREE, coordinator.uiState.value.status)

        coordinator.close()
    }

    @Test
    fun `paywall opens and dismisses through controller boundary`() = runTest {
        val coordinator = createCoordinator(FakePremiumBillingGateway(), InMemoryPremiumSubscriptionStore(), testScheduler)

        advanceUntilIdle()
        coordinator.requestUpgrade(PremiumPaywallEntryPoint.SETTINGS_CARD)
        assertEquals(PremiumPaywallEntryPoint.SETTINGS_CARD, coordinator.uiState.value.paywall?.entryPoint)

        coordinator.dismissPaywall()
        assertFalse(coordinator.uiState.value.paywall != null)

        coordinator.close()
    }

    @Test
    fun `restore purchases clears paywall after premium is restored`() = runTest {
        val activePurchase = PremiumPurchaseRecord(
            productIds = listOf(PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID),
            purchaseToken = "token-restore",
            purchaseState = Purchase.PurchaseState.PURCHASED,
            isAcknowledged = true,
            purchaseTimeMillis = 789L
        )
        val gateway = FakePremiumBillingGateway(
            restoreResult = PremiumBillingResult.Success(listOf(activePurchase))
        )
        val coordinator = createCoordinator(gateway, InMemoryPremiumSubscriptionStore(), testScheduler)

        advanceUntilIdle()
        coordinator.requestUpgrade(PremiumPaywallEntryPoint.FEATURE_PROMPT)
        assertEquals(PremiumPaywallEntryPoint.FEATURE_PROMPT, coordinator.uiState.value.paywall?.entryPoint)

        coordinator.restorePurchases()
        advanceUntilIdle()

        assertEquals(PremiumEntitlementStatus.ACTIVE, coordinator.uiState.value.status)
        assertFalse(coordinator.uiState.value.paywall != null)

        coordinator.close()
    }

    private fun createCoordinator(
        gateway: FakePremiumBillingGateway,
        store: InMemoryPremiumSubscriptionStore,
        scheduler: TestCoroutineScheduler
    ): PremiumSubscriptionCoordinator {
        val dispatcher = UnconfinedTestDispatcher(scheduler)
        return PremiumSubscriptionCoordinator(
            billingGateway = gateway,
            store = store,
            scope = CoroutineScope(SupervisorJob() + dispatcher)
        )
    }

    private class InMemoryPremiumSubscriptionStore : PremiumSubscriptionStore {
        var storedSnapshot: PremiumEntitlementSnapshot? = null

        override fun getSnapshot(): PremiumEntitlementSnapshot? = storedSnapshot

        override fun setSnapshot(snapshot: PremiumEntitlementSnapshot) {
            this.storedSnapshot = snapshot
        }

        override fun clearSnapshot() {
            storedSnapshot = null
        }
    }

    private class FakePremiumBillingGateway(
        private var productResult: PremiumBillingResult<PremiumProductInfo> = PremiumBillingResult.Success(
            PremiumProductInfo(
                productId = PremiumBillingGateway.DEFAULT_PREMIUM_PRODUCT_ID,
                title = "Sweet Focus Premium",
                formattedPrice = "$4.99",
                description = "Premium tools",
                offerToken = "offer-token"
            )
        ),
        private var purchasesResult: PremiumBillingResult<List<PremiumPurchaseRecord>> = PremiumBillingResult.Success(emptyList()),
        private var restoreResult: PremiumBillingResult<List<PremiumPurchaseRecord>> = PremiumBillingResult.Success(emptyList()),
        private var launchResult: PremiumBillingResult<Unit> = PremiumBillingResult.Success(Unit)
    ) : PremiumBillingGateway {
        private val _purchaseUpdates = MutableSharedFlow<PremiumPurchaseUpdate>(extraBufferCapacity = 4)
        override val purchaseUpdates: Flow<PremiumPurchaseUpdate> = _purchaseUpdates.asSharedFlow()

        var connectCount = 0
        var loadProductCount = 0
        var queryPurchasesCount = 0
        var acknowledgeCount = 0
        var restoreCount = 0

        override suspend fun connect(): PremiumBillingResult<Unit> {
            connectCount += 1
            return PremiumBillingResult.Success(Unit)
        }

        override suspend fun loadProduct(productId: String): PremiumBillingResult<PremiumProductInfo> {
            loadProductCount += 1
            return productResult
        }

        override suspend fun queryPurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>> {
            queryPurchasesCount += 1
            return purchasesResult
        }

        override suspend fun launchPurchase(
            activity: Activity,
            product: PremiumProductInfo,
            selectedOfferToken: String?
        ): PremiumBillingResult<Unit> {
            return launchResult
        }

        override suspend fun acknowledgePurchase(purchaseToken: String): PremiumBillingResult<Unit> {
            acknowledgeCount += 1
            return PremiumBillingResult.Success(Unit)
        }

        override suspend fun restorePurchases(): PremiumBillingResult<List<PremiumPurchaseRecord>> {
            restoreCount += 1
            return restoreResult
        }

        override fun manageSubscriptionIntent(context: Context, productId: String?): Intent {
            return Intent(Intent.ACTION_VIEW)
        }

        override fun close() = Unit

        fun emitPurchaseUpdate(update: PremiumPurchaseUpdate) {
            _purchaseUpdates.tryEmit(update)
        }
    }
}
