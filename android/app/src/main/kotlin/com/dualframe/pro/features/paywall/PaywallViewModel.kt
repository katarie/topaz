package com.dualframe.pro.features.paywall

import android.app.Activity
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualframe.pro.core.billing.BillingManager
import com.dualframe.pro.domain.repository.SettingsRepository
import com.dualframe.pro.domain.usecase.VerifyProStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class PaywallUiState {
    object Idle : PaywallUiState()
    object Loading : PaywallUiState()
    data class Success(val message: String) : PaywallUiState()
    data class Error(val message: String) : PaywallUiState()
}

@HiltViewModel
class PaywallViewModel @Inject constructor(
    private val billingManager: BillingManager,
    private val settingsRepository: SettingsRepository,
    verifyProStatusUseCase: VerifyProStatusUseCase,
) : ViewModel() {

    val isPro: StateFlow<Boolean> = verifyProStatusUseCase()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    private val _uiState = MutableStateFlow<PaywallUiState>(PaywallUiState.Idle)
    val uiState: StateFlow<PaywallUiState> = _uiState.asStateFlow()

    fun purchase(activity: Activity) {
        viewModelScope.launch {
            _uiState.value = PaywallUiState.Loading
            val result = billingManager.launchPurchase(activity)
            if (result.isFailure) {
                _uiState.value = PaywallUiState.Error(result.exceptionOrNull()?.message ?: "Purchase failed")
            }
        }
    }

    fun restorePurchases() {
        viewModelScope.launch {
            _uiState.value = PaywallUiState.Loading
            val result = billingManager.restorePurchases()
            _uiState.value = when {
                result.isSuccess && result.getOrDefault(false) -> {
                    settingsRepository.setProUnlocked(true)
                    PaywallUiState.Success("Purchase restored successfully!")
                }
                result.isSuccess -> PaywallUiState.Error("No previous purchase found.")
                else -> PaywallUiState.Error(result.exceptionOrNull()?.message ?: "Restore failed")
            }
        }
    }

    fun clearState() {
        _uiState.value = PaywallUiState.Idle
    }
}
