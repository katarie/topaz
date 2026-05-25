package com.dualframe.pro.features.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.dualframe.pro.domain.model.UserPreferences
import com.dualframe.pro.domain.repository.SettingsRepository
import com.dualframe.pro.domain.usecase.VerifyProStatusUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val settingsRepository: SettingsRepository,
    verifyProStatusUseCase: VerifyProStatusUseCase,
) : ViewModel() {

    val preferences: StateFlow<UserPreferences?> = settingsRepository.getUserPreferences()
        .stateIn(viewModelScope, SharingStarted.Eagerly, null)

    val isPro: StateFlow<Boolean> = verifyProStatusUseCase()
        .stateIn(viewModelScope, SharingStarted.Eagerly, false)

    fun updatePreferences(preferences: UserPreferences) {
        viewModelScope.launch {
            settingsRepository.updatePreferences(preferences)
        }
    }

    fun resetToDefaults() {
        viewModelScope.launch {
            settingsRepository.resetToDefaults()
        }
    }
}
