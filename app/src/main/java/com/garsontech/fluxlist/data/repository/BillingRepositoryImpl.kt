package com.garsontech.fluxlist.data.repository

import android.app.Activity
import android.util.Log
import com.android.billingclient.api.AcknowledgePurchaseParams
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.BillingClientStateListener
import com.android.billingclient.api.BillingFlowParams
import com.android.billingclient.api.BillingResult
import com.android.billingclient.api.ProductDetails
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.QueryProductDetailsParams
import com.android.billingclient.api.QueryPurchasesParams
import com.garsontech.fluxlist.domain.model.ProTier
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import java.util.concurrent.atomic.AtomicInteger
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.coroutines.resume

@Singleton
class BillingRepositoryImpl @Inject constructor(
    private val billingClient: BillingClient,
    private val _purchaseEvent: MutableSharedFlow<Boolean>
) {
    private val _isPro = MutableStateFlow(false)
    val isPro: StateFlow<Boolean> = _isPro.asStateFlow()

    private val _products = MutableStateFlow<Map<ProTier, ProductDetails>>(emptyMap())
    val products: StateFlow<Map<ProTier, ProductDetails>> = _products.asStateFlow()

    val purchaseEvent: SharedFlow<Boolean> = _purchaseEvent.asSharedFlow()

    fun onPurchaseSuccess() {
        _isPro.value = true
    }

    suspend fun startConnection() = suspendCancellableCoroutine { cont ->
        billingClient.startConnection(object : BillingClientStateListener {
            override fun onBillingSetupFinished(result: BillingResult) {
                if (result.responseCode == BillingClient.BillingResponseCode.OK) {
                    cont.resume(true)
                } else {
                    cont.resume(false)
                }
            }
            override fun onBillingServiceDisconnected() {}
        })
    }

    suspend fun queryProducts() {
        val subProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(ProTier.MONTHLY.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build(),
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(ProTier.YEARLY.productId)
                .setProductType(BillingClient.ProductType.SUBS)
                .build()
        )
        val inappProducts = listOf(
            QueryProductDetailsParams.Product.newBuilder()
                .setProductId(ProTier.LIFETIME.productId)
                .setProductType(BillingClient.ProductType.INAPP)
                .build()
        )

        val subParams = QueryProductDetailsParams.newBuilder().setProductList(subProducts).build()
        val inappParams = QueryProductDetailsParams.newBuilder().setProductList(inappProducts).build()

        billingClient.queryProductDetailsAsync(subParams) { _, details ->
            val updated = _products.value.toMutableMap()
            details.forEach { detail ->
                ProTier.entries.find { it.productId == detail.productId }?.let { tier ->
                    updated[tier] = detail
                }
            }
            _products.value = updated
        }

        billingClient.queryProductDetailsAsync(inappParams) { _, details ->
            val updated = _products.value.toMutableMap()
            details.forEach { detail ->
                ProTier.entries.find { it.productId == detail.productId }?.let { tier ->
                    updated[tier] = detail
                }
            }
            _products.value = updated
        }
    }

    fun launchPurchaseFlow(activity: Activity, productDetails: ProductDetails, tier: ProTier) {
        val offerToken = if (tier == ProTier.LIFETIME) null
        else productDetails.subscriptionOfferDetails?.firstOrNull()?.offerToken

        val productDetailsParamsList = listOf(
            BillingFlowParams.ProductDetailsParams.newBuilder()
                .setProductDetails(productDetails)
                .apply { offerToken?.let { setOfferToken(it) } }
                .build()
        )

        val billingFlowParams = BillingFlowParams.newBuilder()
            .setProductDetailsParamsList(productDetailsParamsList)
            .build()

        billingClient.launchBillingFlow(activity, billingFlowParams)
    }

    suspend fun checkPurchases() = suspendCancellableCoroutine { cont ->
        val allPurchases = java.util.Collections.synchronizedList(mutableListOf<Purchase>())
        val completedQueries = AtomicInteger(0)

        val subParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.SUBS)
            .build()
        val inappParams = QueryPurchasesParams.newBuilder()
            .setProductType(BillingClient.ProductType.INAPP)
            .build()

        fun onQueryComplete() {
            if (completedQueries.incrementAndGet() == 2) {
                val proPurchases = allPurchases.filter { purchase ->
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    ProTier.entries.any { tier -> purchase.products.contains(tier.productId) }
                }
                _isPro.value = proPurchases.isNotEmpty()
                for (purchase in proPurchases) {
                    acknowledgePurchase(purchase)
                }
                cont.resume(Unit)
            }
        }

        billingClient.queryPurchasesAsync(subParams) { _, purchases ->
            allPurchases.addAll(purchases)
            onQueryComplete()
        }

        billingClient.queryPurchasesAsync(inappParams) { _, purchases ->
            allPurchases.addAll(purchases)
            onQueryComplete()
        }
    }

    fun acknowledgePurchase(purchase: Purchase) {
        if (purchase.isAcknowledged) return
        val params = AcknowledgePurchaseParams.newBuilder()
            .setPurchaseToken(purchase.purchaseToken)
            .build()
        billingClient.acknowledgePurchase(params) { result ->
            if (result.responseCode != BillingClient.BillingResponseCode.OK) {
                Log.e("BillingRepository", "Failed to acknowledge purchase: ${result.debugMessage}")
            }
        }
    }
}
