package com.fathy.appblocker.data

import android.content.Context
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringSetPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

private val Context.dataStore by preferencesDataStore(name = "settings")

class SettingsRepository(private val context: Context) {

    private val darkModeKey = booleanPreferencesKey("dark_mode_enabled")
    private val onboardingCompletedKey = booleanPreferencesKey("onboarding_completed")
    private val focusSessionEndKey = longPreferencesKey("focus_session_end_timestamp")
    private val isPremiumKey = booleanPreferencesKey("is_premium_user")
    private val focusSelectedPackagesKey = stringSetPreferencesKey("focus_selected_packages")

    val isDarkModeEnabled: Flow<Boolean> =
        context.dataStore.data.map { it[darkModeKey] ?: false }

    val isOnboardingCompleted: Flow<Boolean> =
        context.dataStore.data.map { it[onboardingCompletedKey] ?: false }

    val isPremium: Flow<Boolean> =
        context.dataStore.data.map { it[isPremiumKey] ?: false }

    val focusSessionEndTimestamp: Flow<Long> =
        context.dataStore.data.map { it[focusSessionEndKey] ?: 0L }

    val focusSelectedPackages: Flow<Set<String>> =
        context.dataStore.data.map { it[focusSelectedPackagesKey] ?: emptySet() }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[onboardingCompletedKey] = completed }
    }

    suspend fun setFocusSessionEnd(timestamp: Long) {
        context.dataStore.edit { it[focusSessionEndKey] = timestamp }
    }

    suspend fun setPremium(enabled: Boolean) {
        context.dataStore.edit { it[isPremiumKey] = enabled }
    }

    suspend fun setFocusSelectedPackages(packages: Set<String>) {
        context.dataStore.edit { it[focusSelectedPackagesKey] = packages }
    }
}
