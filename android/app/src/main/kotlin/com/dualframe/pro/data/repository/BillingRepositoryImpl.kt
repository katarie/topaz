package com.dualframe.pro.data.repository

import android.app.Activity
import com.dualframe.pro.core.billing.BillingManager
import com.dualframe.pro.domain.repository.BillingRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class BillingRepositoryImpl @Inject constructor(
    private val billingManager: BillingManager,
) : BillingRepository {

    override val isPurchased: Flow<Boolean> = billingManager.isPurchased

    override suspend fun queryPurchases() = billingManager.queryPurchases()

    override suspend fun launchPurchaseFlow(activityRef: Any): Result<Unit> {
        val activity = activityRef as? Activity
            ?: return Result.failure(IllegalArgumentException("activityRef must be Activity"))
        return billingManager.launchPurchase(activity)
    }

    override suspend fun restorePurchases(): Result<Boolean> = billingManager.restorePurchases()
}
