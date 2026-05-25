package com.dualframe.pro.domain.repository

import com.dualframe.pro.domain.model.UserPreferences
import kotlinx.coroutines.flow.Flow

interface SettingsRepository {
    fun getUserPreferences(): Flow<UserPreferences>
    suspend fun updatePreferences(preferences: UserPreferences)
    suspend fun setProUnlocked(unlocked: Boolean)
    suspend fun setOnboardingDone(done: Boolean)
    suspend fun resetToDefaults()
}
