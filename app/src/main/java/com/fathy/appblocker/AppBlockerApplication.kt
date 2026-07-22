package com.fathy.appblocker

import android.app.Application
import com.fathy.appblocker.data.AppBlockerRepository
import com.fathy.appblocker.data.AppDatabase
import com.fathy.appblocker.data.SettingsRepository

class AppBlockerApplication : Application() {

    val repository: AppBlockerRepository by lazy {
        val db = AppDatabase.getInstance(this)
        AppBlockerRepository(db.blockedAppDao(), db.usageDayDao(), db.appUsageDao())
    }

    val settingsRepository: SettingsRepository by lazy {
        SettingsRepository(this)
    }
}
