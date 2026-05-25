package com.dualframe.pro.domain.usecase

import com.dualframe.pro.domain.repository.BillingRepository
import com.dualframe.pro.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject

class VerifyProStatusUseCase @Inject constructor(
    private val billingRepository: BillingRepository,
    private val settingsRepository: SettingsRepository,
) {
    operator fun invoke(): Flow<Boolean> = combine(
        billingRepository.isPurchased,
        settingsRepository.getUserPreferences()
    ) { isPurchased, prefs ->
        isPurchased || prefs.isProUnlocked
    }
}
