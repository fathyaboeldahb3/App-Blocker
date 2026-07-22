package com.fathy.appblocker.data

import com.fathy.appblocker.data.model.AppUsageRecord
import com.fathy.appblocker.data.model.BlockedApp
import com.fathy.appblocker.data.model.UsageDay
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.ZoneId

class AppBlockerRepository(
    private val blockedAppDao: BlockedAppDao,
    private val usageDayDao: UsageDayDao,
    private val appUsageDao: AppUsageDao
) {

    fun observeAll(): Flow<List<BlockedApp>> = blockedAppDao.observeAll()

    fun observeUsageDaysCount(): Flow<Int> = usageDayDao.observeCount()
    
    fun observeAppUsageToday(): Flow<List<AppUsageRecord>> = appUsageDao.observeByDay(todayEpochDay())
    
    fun observeUsageStatsToday(): Flow<UsageDay?> = usageDayDao.observeByDay(todayEpochDay())

    /**
     * Creates a new limit, or edits an existing one. Always stamps
     * lastEditEpochDay = today, since calling this IS the edit event.
     * If isLocked is true, this immediately locks the limit again until
     * the next day (including right after creating it).
     */
    suspend fun addOrUpdateApp(
        packageName: String,
        appLabel: String,
        dailyLimitMinutes: Int,
        isLocked: Boolean,
        resetDaily: Boolean = true
    ) {
        val today = todayEpochDay()
        val existing = blockedAppDao.getByPackage(packageName)
        val app = existing?.copy(
            dailyLimitMinutes = dailyLimitMinutes,
            appLabel = appLabel,
            isLocked = isLocked,
            lastEditEpochDay = today,
            resetDaily = resetDaily
        ) ?: BlockedApp(
            packageName = packageName,
            appLabel = appLabel,
            dailyLimitMinutes = dailyLimitMinutes,
            isLocked = isLocked,
            lastResetEpochDay = today,
            lastEditEpochDay = today,
            resetDaily = resetDaily
        )
        blockedAppDao.upsert(app)
    }

    suspend fun removeApp(packageName: String) = blockedAppDao.deleteByPackage(packageName)

    suspend fun setEnabled(packageName: String, enabled: Boolean) {
        blockedAppDao.getByPackage(packageName)?.let {
            blockedAppDao.update(it.copy(isEnabled = enabled))
        }
    }

    /**
     * Called every time the monitoring service detects that [packageName] came
     * to the foreground. Handles the "logical" daily reset: if the stored usage
     * belongs to a previous day, it's zeroed out here instead of relying on a
     * scheduled alarm at midnight.
     */
    suspend fun getFreshRecord(packageName: String): BlockedApp? {
        val app = blockedAppDao.getByPackage(packageName) ?: return null
        val today = todayEpochDay()
        return if (app.resetDaily && app.lastResetEpochDay != today) {
            val reset = app.copy(usedMillisToday = 0L, lastResetEpochDay = today)
            blockedAppDao.update(reset)
            reset
        } else {
            app
        }
    }

    /**
     * Sets [packageName]'s usage-today counter to an ABSOLUTE value, computed by the
     * caller from real elapsed time, so it can never drift or double-count.
     */
    suspend fun setUsageToday(packageName: String, totalMillisToday: Long) {
        val app = getFreshRecord(packageName) ?: return
        blockedAppDao.update(app.copy(usedMillisToday = totalMillisToday))
    }

    /** Marks today as a day the app was actively used (for the Profile screen). */
    suspend fun recordUsageToday() {
        val today = todayEpochDay()
        if (usageDayDao.get(today) == null) {
            usageDayDao.insertIfAbsent(UsageDay(today))
        }
    }

    suspend fun recordBlockAttempt() {
        val today = todayEpochDay()
        val day = usageDayDao.get(today) ?: UsageDay(today)
        usageDayDao.insertIfAbsent(day.copy(blockedAttemptsCount = day.blockedAttemptsCount + 1, estimatedMinutesSaved = day.estimatedMinutesSaved + 5)) // Assume 5 mins saved per block
    }

    suspend fun addAppUsage(packageName: String, addMillis: Long) {
        val today = todayEpochDay()
        val existing = appUsageDao.get(packageName, today)
        val newTotal = (existing?.usedMillis ?: 0L) + addMillis
        appUsageDao.upsert(AppUsageRecord(packageName, today, newTotal))
    }

    private fun todayEpochDay(): Long =
        LocalDate.now(ZoneId.systemDefault()).toEpochDay()
}
