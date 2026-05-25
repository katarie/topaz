package com.dualframe.pro.core.billing

import com.dualframe.pro.domain.repository.SettingsRepository
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class ProStatusManager @Inject constructor(
    private val billingManager: BillingManager,
    private val settingsRepository: SettingsRepository,
) {
    private val scope = CoroutineScope(SupervisorJob() + Dispatchers.IO)

    fun startTracking() {
        billingManager.isPurchased.onEach { isPurchased ->
            if (isPurchased) {
                settingsRepository.setProUnlocked(true)
            }
        }.launchIn(scope)
    }
}
