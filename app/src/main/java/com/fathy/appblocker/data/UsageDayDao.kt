package com.fathy.appblocker.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import com.fathy.appblocker.data.model.UsageDay
import kotlinx.coroutines.flow.Flow

@Dao
interface UsageDayDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun insertIfAbsent(day: UsageDay)

    @Query("SELECT COUNT(*) FROM usage_days")
    fun observeCount(): Flow<Int>
}
