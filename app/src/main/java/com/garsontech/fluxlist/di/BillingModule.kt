package com.garsontech.fluxlist.di

import android.content.Context
import com.android.billingclient.api.BillingClient
import com.android.billingclient.api.PendingPurchasesParams
import com.android.billingclient.api.Purchase
import com.android.billingclient.api.PurchasesUpdatedListener
import com.garsontech.fluxlist.data.repository.BillingRepositoryImpl
import com.garsontech.fluxlist.domain.model.ProTier
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.flow.MutableSharedFlow
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object BillingModule {

    @Provides
    @Singleton
    fun providePurchaseEventFlow(): MutableSharedFlow<Boolean> {
        return MutableSharedFlow(extraBufferCapacity = 1)
    }

    @Provides
    @Singleton
    fun providePurchasesUpdatedListener(
        purchaseEventFlow: MutableSharedFlow<Boolean>,
        billingRepository: dagger.Lazy<BillingRepositoryImpl>
    ): PurchasesUpdatedListener {
        return PurchasesUpdatedListener { billingResult, purchases ->
            if (billingResult.responseCode == BillingClient.BillingResponseCode.OK && purchases != null) {
                val proPurchases = purchases.filter { purchase ->
                    purchase.purchaseState == Purchase.PurchaseState.PURCHASED &&
                    ProTier.entries.any { tier -> purchase.products.contains(tier.productId) }
                }
                if (proPurchases.isNotEmpty()) {
                    for (purchase in proPurchases) {
                        billingRepository.get().acknowledgePurchase(purchase)
                    }
                    purchaseEventFlow.tryEmit(true)
                }
            }
        }
    }

    @Provides
    @Singleton
    fun provideBillingClient(
        @ApplicationContext context: Context,
        purchasesUpdatedListener: PurchasesUpdatedListener
    ): BillingClient {
        return BillingClient.newBuilder(context)
            .setListener(purchasesUpdatedListener)
            .enablePendingPurchases(
                PendingPurchasesParams.newBuilder()
                    .enableOneTimeProducts()
                    .enablePrepaidPlans()
                    .build()
            )
            .build()
    }
}
