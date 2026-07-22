package com.fathy.appblocker.data.model

import androidx.room.Entity

@Entity(tableName = "app_usage_records", primaryKeys = ["packageName", "epochDay"])
data class AppUsageRecord(
    val packageName: String,
    val epochDay: Long,
    val usedMillis: Long = 0L
)
