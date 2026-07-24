package com.fathy.appblocker.data

import android.content.Context
import androidx.datastore.preferences.core.*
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
    private val isWhitelistModeKey = booleanPreferencesKey("is_whitelist_mode")
    private val currentStreakKey = intPreferencesKey("current_streak")
    private val lastActiveEpochDayKey = longPreferencesKey("last_active_epoch_day")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userBirthDateKey = stringPreferencesKey("user_birth_date")
    private val isStrictSessionKey = booleanPreferencesKey("is_strict_session")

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

    val isWhitelistMode: Flow<Boolean> =
        context.dataStore.data.map { it[isWhitelistModeKey] ?: false }

    val currentStreak: Flow<Int> =
        context.dataStore.data.map { it[currentStreakKey] ?: 0 }

    val userName: Flow<String> =
        context.dataStore.data.map { it[userNameKey] ?: "" }

    val userBirthDate: Flow<String> =
        context.dataStore.data.map { it[userBirthDateKey] ?: "" }

    val isStrictSession: Flow<Boolean> =
        context.dataStore.data.map { it[isStrictSessionKey] ?: false }

    suspend fun setDarkModeEnabled(enabled: Boolean) {
        context.dataStore.edit { it[darkModeKey] = enabled }
    }

    suspend fun setOnboardingCompleted(completed: Boolean) {
        context.dataStore.edit { it[onboardingCompletedKey] = completed }
    }

    suspend fun setFocusSessionEnd(timestamp: Long) {
        context.dataStore.edit { it[focusSessionEndKey] = timestamp }
    }

    suspend fun setStrictSession(enabled: Boolean) {
        context.dataStore.edit { it[isStrictSessionKey] = enabled }
    }

    suspend fun setPremium(enabled: Boolean) {
        context.dataStore.edit { it[isPremiumKey] = enabled }
    }

    suspend fun setFocusSelectedPackages(packages: Set<String>) {
        context.dataStore.edit { it[focusSelectedPackagesKey] = packages }
    }

    suspend fun setUserProfile(name: String, dob: String) {
        context.dataStore.edit {
            it[userNameKey] = name
            it[userBirthDateKey] = dob
        }
    }

    suspend fun setWhitelistMode(enabled: Boolean) {
        context.dataStore.edit { it[isWhitelistModeKey] = enabled }
    }

    suspend fun updateStreak() {
        val today = java.time.LocalDate.now().toEpochDay()
        context.dataStore.edit { prefs ->
            val lastDay = prefs[lastActiveEpochDayKey] ?: 0L
            val currentStreak = prefs[currentStreakKey] ?: 0
            
            if (lastDay == today) return@edit // Already counted today
            
            if (lastDay == today - 1) {
                prefs[currentStreakKey] = currentStreak + 1
            } else {
                prefs[currentStreakKey] = 1
            }
            prefs[lastActiveEpochDayKey] = today
        }
    }
}
