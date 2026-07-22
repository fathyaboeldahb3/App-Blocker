package com.fathy.appblocker.data

import androidx.room.*
import com.fathy.appblocker.data.model.AppUsageRecord
import kotlinx.coroutines.flow.Flow

@Dao
interface AppUsageDao {
    @Query("SELECT * FROM app_usage_records WHERE epochDay = :epochDay ORDER BY usedMillis DESC")
    fun observeByDay(epochDay: Long): Flow<List<AppUsageRecord>>

    @Query("SELECT * FROM app_usage_records WHERE packageName = :packageName AND epochDay = :epochDay")
    suspend fun get(packageName: String, epochDay: Long): AppUsageRecord?

    @Upsert
    suspend fun upsert(record: AppUsageRecord)
}
