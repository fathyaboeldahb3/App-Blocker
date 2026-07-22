package com.fathy.appblocker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

/**
 * One row per calendar day on which the app actually enforced a limit
 * (i.e. a tracked app was opened and monitored). Used to answer
 * "how many days have I used this app" in the Profile screen.
 */
@Entity(tableName = "usage_days")
data class UsageDay(
    @PrimaryKey val epochDay: Long,
    val blockedAttemptsCount: Int = 0,
    val estimatedMinutesSaved: Int = 0
)
