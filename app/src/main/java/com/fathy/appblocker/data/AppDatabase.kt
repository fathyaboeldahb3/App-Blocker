package com.fathy.appblocker.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import com.fathy.appblocker.data.model.AppUsageRecord
import com.fathy.appblocker.data.model.BlockedApp
import com.fathy.appblocker.data.model.UsageDay

@Database(
    entities = [BlockedApp::class, UsageDay::class, AppUsageRecord::class],
    version = 4,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {

    abstract fun blockedAppDao(): BlockedAppDao
    abstract fun usageDayDao(): UsageDayDao
    abstract fun appUsageDao(): AppUsageDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "app_blocker.db"
                )
                    // Schema changed (added lock fields + usage_days table).
                    // This is an early-stage personal app, so we accept
                    // wiping local data on upgrade instead of writing a migration.
                    .fallbackToDestructiveMigration()
                    .build().also { INSTANCE = it }
            }
        }
    }
}
