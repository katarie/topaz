package com.dualframe.pro.data.repository

import com.dualframe.pro.data.preferences.UserPreferencesDataStore
import com.dualframe.pro.domain.model.UserPreferences
import com.dualframe.pro.domain.repository.SettingsRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepositoryImpl @Inject constructor(
    private val dataStore: UserPreferencesDataStore,
) : SettingsRepository {

    override fun getUserPreferences(): Flow<UserPreferences> = dataStore.preferences

    override suspend fun updatePreferences(preferences: UserPreferences) =
        dataStore.update(preferences)

    override suspend fun setProUnlocked(unlocked: Boolean) =
        dataStore.setProUnlocked(unlocked)

    override suspend fun setOnboardingDone(done: Boolean) =
        dataStore.setOnboardingDone(done)

    override suspend fun resetToDefaults() = dataStore.reset()
}
