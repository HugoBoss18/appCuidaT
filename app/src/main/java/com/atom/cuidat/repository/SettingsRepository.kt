package com.atom.cuidat.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    private val onboardingVistoKey = booleanPreferencesKey("onboarding_visto")

    // Lee si el usuario ya vio el onboarding
    val onboardingVisto: Flow<Boolean> = dataStore.data.map { preferences ->
        preferences[onboardingVistoKey] ?: false
    }

    // Guarda que ya se vio el onboarding
    suspend fun marcarOnboardingVisto() {
        dataStore.edit { preferences ->
            preferences[onboardingVistoKey] = true
        }
    }
}
