package com.atom.cuidat.repository

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.emptyPreferences
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class SettingsRepository @Inject constructor(
    private val dataStore: DataStore<Preferences>
) {
    val onboardingVisto: Flow<Boolean> = dataStore.data
        .catch { exception ->
            if (exception is IOException) {
                emit(emptyPreferences())
            } else {
                throw exception
            }
        }
        .map { preferences ->
            preferences[ONBOARDING_VISTO_KEY] ?: false
        }

    suspend fun marcarOnboardingVisto() {
        dataStore.edit { preferences ->
            preferences[ONBOARDING_VISTO_KEY] = true
        }
    }

    private companion object {
        val ONBOARDING_VISTO_KEY = booleanPreferencesKey("onboarding_visto")
    }
}
