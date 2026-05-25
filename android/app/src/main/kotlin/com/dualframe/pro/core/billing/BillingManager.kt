package com.dualframe.pro.core.billing

import android.app.Activity
import android.content.Context
import com.android.billingclient.api.*
import com.dualframe.pro.domain.repository.SettingsRepository
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import timber.log.Timber
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BillingManager @Inject constructor(
    @ApplicationContext private val context: Context,
    private val settingsRepository: SettingsRepository,
) : PurchasesUpdatedListener {

    private val _isPurchased = MutableStateFlow(false)
    val isPurchased: StateFlow<Boolean> = _isPurchased.asStateFlow()

    private var billingClient: BillingClient = BillingClient.newBuilder(context)
        .setListener(this)
        .enablePendingPurchases()
        .build()

    companion object {
        const val PRO_PRODUCT_ID = "dualframe_pro_unlock"
    }

    fun connect(onConnected: () -> Unit = {}) {
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    Timber.d("Billing client connected")
                    onConnected()
                } else {
                    Timber.w("Billing setup failed: ${result.debugMessage}")
                }
            }

            override fun onBillingServiceDisconnected() {
                Timber.w("Billing service disconnected")
            }
        })
    }

    suspend fun queryPurchases() {
        if (!billingClient.isReady) {
            Timber.w("Billing client not ready for query")
            return
        }
        val params = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()
        val result = billingClient.queryPurchasesAsync(params)
        if (result.billingResult.responseCode == BillingClient.BillingResponseCode.OK) {
            processPurchases(result.purchasesList)
        }
    }

    suspend fun launchPurchase(activity: Activity): Result<Unit> {
        if (!billingClient.isReady) {
            return Result.failure(IllegalStateException("Billing client not connected"))
        }

        val productDetails = queryProductDetails() ?: return Result.failure(
            IllegalStateException("Product not found")
        )

        val productDetailsParams = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .build()
        )
        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParams)
            .build()

        val result = billingClient.launchBillingFlow(activity, billingFlowParams)
        return if (result.responseCode == BillingClient.BillingResponseCode.OK) {
            Result.success(Unit)
        } else {
            Result.failure(Exception("Launch billing flow failed: ${result.debugMessage}"))
        }
    }

    suspend fun restorePurchases(): Result<Boolean> {
        queryPurchases()
        return Result.success(_isPurchased.value)
    }

    override fun onPurchasesUpdated(result: BillingResult, purchases: List<Purchase>?) {
        if (result.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
            processPurchases(purchases)
        } else {
            Timber.w("Purchase update failed: ${result.debugMessage}")
        }
    }

    private fun processPurchases(purchases: List<Purchase>) {
        val proPurchase = purchases.find { purchase ->
            purchase.products.contains(PRO_PRODUCT_ID) &&
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED
        }
        val hasPro = proPurchase != null
        _isPurchased.value = hasPro
        Timber.d("Pro purchased: $hasPro")

        proPurchase?.let { acknowledgePurchase(it) }
    }

    private fun acknowledgePurchase(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            Timber.d("Acknowledge result: ${result.responseCode}")
        }
    }

    private suspend fun queryProductDetails(): ProductDetails? =
        suspendCancellableCoroutine { cont ->
            val params = QueryProductDetailsParams.newBuilder()
                .setProductList(
                    listOf(
                        QueryProductDetailsParams.Product.newBuilder()
                            .setProductId(PRO_PRODUCT_ID)
                            .setProductType(BillingClient.ProductType.INAPP)
                            .build()
                    )
                )
                .build()
            billingClient.queryProductDetailsAsync(params) { _, productDetailsList ->
                cont.resume(productDetailsList.firstOrNull())
            }
        }

    fun release() {
        billingClient.endConnection()
    }
}
