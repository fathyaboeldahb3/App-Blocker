package com.fathy.appblocker.ui.viewmodel

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.fathy.appblocker.AppBlockerApplication
import com.fathy.appblocker.data.model.BlockedApp
import com.fathy.appblocker.utils.InstalledApp
import com.fathy.appblocker.utils.InstalledAppsHelper
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class HomeViewModel(application: Application) : AndroidViewModel(application) {

    private val app = (application as AppBlockerApplication)
    private val repository = app.repository
    private val settingsRepository = app.settingsRepository

    private val _blockedApps = MutableStateFlow<List<BlockedApp>>(emptyList())
    val blockedApps: StateFlow<List<BlockedApp>> = _blockedApps.asStateFlow()

    private val _installedApps = MutableStateFlow<List<InstalledApp>>(emptyList())
    val installedApps: StateFlow<List<InstalledApp>> = _installedApps.asStateFlow()

    val usageDaysCount: StateFlow<Int> = repository.observeUsageDaysCount()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val isDarkModeEnabled: StateFlow<Boolean> = settingsRepository.isDarkModeEnabled
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isOnboardingCompleted: StateFlow<Boolean?> = settingsRepository.isOnboardingCompleted
        .map<Boolean, Boolean?> { it }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)

    val focusSessionEnd: StateFlow<Long> = settingsRepository.focusSessionEndTimestamp
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0L)

    val isPremium: StateFlow<Boolean> = settingsRepository.isPremium
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val isWhitelistMode: StateFlow<Boolean> = settingsRepository.isWhitelistMode
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val currentStreak: StateFlow<Int> = settingsRepository.currentStreak
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), 0)

    val focusSelectedPackages: StateFlow<Set<String>> = settingsRepository.focusSelectedPackages
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptySet())
        
    val isStrictSession: StateFlow<Boolean> = settingsRepository.isStrictSession
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), false)

    val todayUsageStats = repository.observeUsageStatsToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), null)
        
    val appUsageRecords = repository.observeAppUsageToday()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val userName: StateFlow<String> = settingsRepository.userName
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    val userBirthDate: StateFlow<String> = settingsRepository.userBirthDate
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), "")

    init {
        viewModelScope.launch {
            repository.observeAll().collect { _blockedApps.value = it }
        }
        _installedApps.value = InstalledAppsHelper.getLaunchableApps(application)
    }

    /** [isLocked] = true means this limit can only be edited/deleted once per day. */
    fun saveLimit(packageName: String, label: String, minutes: Int, isLocked: Boolean, resetDaily: Boolean = true) {
        val existing = _blockedApps.value.find { it.packageName == packageName }
        
        // Security Fix: Prevent bypass of locked apps via "Add" flow
        if (existing != null && !existing.isEditableToday) {
            // Log or potentially notify UI via a side-effect (omitted for brevity, 
            // but the UI should ideally show a toast via MainActivity)
            return
        }

        if (!isPremium.value && _blockedApps.value.size >= 3 && existing == null) {
            // Free limit reached
            return
        }
        viewModelScope.launch {
            repository.addOrUpdateApp(packageName, label, minutes, isLocked, resetDaily)
        }
    }

    fun removeLimit(app: BlockedApp) {
        if (!app.isEditableToday) return // locked today; UI should already prevent this
        viewModelScope.launch { repository.removeApp(app.packageName) }
    }

    fun setEnabled(app: BlockedApp, enabled: Boolean) {
        if (!app.isEditableToday) return // locked today; UI should already prevent this
        viewModelScope.launch { repository.setEnabled(app.packageName, enabled) }
    }

    fun setDarkMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setDarkModeEnabled(enabled) }
    }

    fun setPremium(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setPremium(enabled) }
    }

    fun updateProfile(name: String, dob: String) {
        viewModelScope.launch { settingsRepository.setUserProfile(name, dob) }
    }

    fun completeOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(true) }
    }

    fun startFocusSession(minutes: Int, isStrict: Boolean = false) {
        viewModelScope.launch {
            val clampedMinutes = if (isPremium.value) minutes else minutes.coerceAtMost(120)
            val end = System.currentTimeMillis() + (clampedMinutes * 60_000L)
            settingsRepository.setFocusSessionEnd(end)
            settingsRepository.setStrictSession(isStrict)
        }
    }

    fun toggleFocusAppSelection(packageName: String) {
        val current = focusSelectedPackages.value.toMutableSet()
        if (current.contains(packageName)) {
            current.remove(packageName)
        } else {
            if (current.size < 3 || isPremium.value) {
                current.add(packageName)
            }
        }
        viewModelScope.launch {
            settingsRepository.setFocusSelectedPackages(current)
        }
    }

    fun setWhitelistMode(enabled: Boolean) {
        viewModelScope.launch { settingsRepository.setWhitelistMode(enabled) }
    }

    fun stopFocusSession() {
        viewModelScope.launch {
            settingsRepository.setFocusSessionEnd(0L)
        }
    }

    fun resetOnboarding() {
        viewModelScope.launch { settingsRepository.setOnboardingCompleted(false) }
    }
}
