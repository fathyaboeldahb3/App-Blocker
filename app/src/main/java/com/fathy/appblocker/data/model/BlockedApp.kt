package com.fathy.appblocker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey
import java.time.LocalDate
import java.time.ZoneId

/**
 * Represents one app that the user chose to limit.
 *
 * dailyLimitMinutes  -> how many minutes per day the user is allowed (e.g. 120 for TikTok)
 * usedMillisToday    -> how much time has been consumed today, in milliseconds
 * lastResetEpochDay  -> the epoch day this usage counter belongs to. If "today" !=
 *                       lastResetEpochDay, it's a new day and the counter is treated
 *                       as 0 without needing a scheduled alarm.
 * isEnabled          -> whether blocking is active for this app right now
 * isLocked           -> "commitment mode". If true, this limit (its minutes, its
 *                       enabled state, and the app itself) can only be changed or
 *                       deleted once per day, at the first opportunity after a new
 *                       day starts. This is what makes the timer meaningful instead
 *                       of something the user can just delete the moment it's inconvenient.
 * lastEditEpochDay   -> the epoch day this limit was last created/edited on. Combined
 *                       with isLocked, this is what enforces the "only editable at the
 *                       start of a new day" rule (see isEditableToday below).
 */
@Entity(tableName = "blocked_apps")
data class BlockedApp(
    @PrimaryKey val packageName: String,
    val appLabel: String,
    val dailyLimitMinutes: Int,
    val usedMillisToday: Long = 0L,
    val lastResetEpochDay: Long = 0L,
    val isEnabled: Boolean = true,
    val isLocked: Boolean = true,
    val lastEditEpochDay: Long = 0L,
    val resetDaily: Boolean = true
) {
    val dailyLimitMillis: Long
        get() = dailyLimitMinutes * 60_000L

    val remainingMillis: Long
        get() = (dailyLimitMillis - usedMillisToday).coerceAtLeast(0L)

    val isLimitReached: Boolean
        get() = usedMillisToday >= dailyLimitMillis

    /**
     * True if the user is currently allowed to edit or delete this limit.
     * Free-mode (isLocked = false) apps are always editable. 
     * Accumulative-mode (resetDaily = false) apps are also always editable.
     * Locked apps are only editable if they haven't already been edited today.
     */
    val isEditableToday: Boolean
        get() = !resetDaily || !isLocked || lastEditEpochDay != LocalDate.now(ZoneId.systemDefault()).toEpochDay()
}
