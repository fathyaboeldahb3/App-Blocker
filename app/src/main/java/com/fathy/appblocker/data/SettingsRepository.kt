package com.fathy.appblocker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    private val focusSessionEndKey = longPreferencesKey("focus_session_end_timestamp")

    val isDarkModeEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[darkModeKey] ?: false }

    val isOnboardingCompleted: Flow<Boolean> =
        context.dataStore.data.map { it[onboardingCompletedKey] ?: false }

    val focusSessionEndTimestamp: Flow<Long> =
        context.dataStore.data.map { it[focusSessionEndKey] ?: 0L }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[onboardingCompletedKey] = completed }
    }

    suspend fun setFocusSessionEnd(timestamp: Long) {
        context.dataStore.edit { it[focusSessionEndKey] = timestamp }
    }
}
