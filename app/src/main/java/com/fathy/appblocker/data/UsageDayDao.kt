package com.fathy.appblocker.data

import androidx.room.*
import com.fathy.appblocker.data.model.UsageDay
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDayDao {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertIfAbsent(day: UsageDay)

    @Query("SELECT COUNT(*) FROM usage_days")
    fun observeCount(): Flow<Int>

    @Query("SELECT * FROM usage_days WHERE epochDay = :epochDay")
    suspend fun get(epochDay: Long): UsageDay?

    @Query("SELECT * FROM usage_days WHERE epochDay = :epochDay")
    fun observeByDay(epochDay: Long): Flow<UsageDay?>
}
