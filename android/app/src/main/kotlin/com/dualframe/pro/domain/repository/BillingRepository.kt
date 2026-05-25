package com.dualframe.pro.domain.repository

import kotlinx.coroutines.flow.Flow

interface BillingRepository {
    val isPurchased: Flow<Boolean>
    suspend fun queryPurchases()
    suspend fun launchPurchaseFlow(activityRef: Any): Result<Unit>
    suspend fun restorePurchases(): Result<Boolean>
}
