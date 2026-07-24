package com.fathy.appblocker.service

import android.app.AppOpsManager
import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.Service
import android.app.usage.UsageEvents
import android.app.usage.UsageStatsManager
import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.IBinder
import android.os.Process
import android.os.SystemClock
import androidx.core.app.NotificationCompat
import com.fathy.appblocker.AppBlockerApplication
import com.fathy.appblocker.data.model.BlockedApp
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Replaces the old AccessibilityService approach. Uses UsageStatsManager
 * (permission: PACKAGE_USAGE_STATS) instead of an Accessibility Service to
 * find out which app is currently in the foreground.
 *
 * Why: on Android 13+, sideloaded apps (installed as a plain APK, not from
 * Play Store) that request BIND_ACCESSIBILITY_SERVICE get hit by "Restricted
 * Settings" — the user can't just tap to enable it from Settings, they need
 * an extra unlock step, and Play Protect is much more likely to flag/block
 * install entirely because Accessibility + SYSTEM_ALERT_WINDOW together is
 * the exact pattern stalkerware uses. Usage Access does not have this
 * restriction: Settings just opens a normal toggle screen.
 *
 * Trade-off: UsageStatsManager has no "event fired instantly" callback, so
 * this runs as a Foreground Service that polls every second. That needs a
 * persistent notification (Android requirement for any foreground service).
 */
class UsageMonitorService : Service() {

    private val appInstance by lazy { (application as AppBlockerApplication) }
    private val repository by lazy { appInstance.repository }
    private val settingsRepository by lazy { appInstance.settingsRepository }
    private val overlayManager by lazy { OverlayManager(this) }
    private val serviceScope = CoroutineScope(Dispatchers.Default + Job())

    private var loopJob: Job? = null

    // Tracking state
    private var currentForegroundPackage: String? = null
    private var trackedPackage: String? = null
    private var trackingActive = false
    private var sessionStartElapsed = 0L
    private var baseUsedMillis = 0L
    private var dailyLimitMillis = Long.MAX_VALUE
    private var lastRecordedUsageDay = -1L
    
    // Analytics tracking
    private var analyticsTrackedPackage: String? = null
    private var analyticsSessionStart = 0L

    companion object {
        private const val TICK_INTERVAL_MS = 500L
        private const val LOOKBACK_WINDOW_MS = 30_000L // Larger window for robustness
        private const val NOTIFICATION_CHANNEL_ID = "usage_monitor_channel"
        private const val NOTIFICATION_ID = 1001

        private val SYSTEM_PACKAGES = setOf("com.android.systemui", "android", "com.google.android.apps.nexuslauncher", "com.android.launcher3")

        fun isUsageAccessGranted(context: Context): Boolean {
            val appOps = context.getSystemService(Context.APP_OPS_SERVICE) as AppOpsManager
            val mode = if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q) {
                appOps.unsafeCheckOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
                )
            } else {
                @Suppress("DEPRECATION")
                appOps.checkOpNoThrow(
                    AppOpsManager.OPSTR_GET_USAGE_STATS, Process.myUid(), context.packageName
                )
            }
            return mode == AppOpsManager.MODE_ALLOWED
        }
    }

    override fun onBind(intent: Intent?): IBinder? = null

    override fun onCreate() {
        super.onCreate()
        startForeground(NOTIFICATION_ID, buildNotification())
        loopJob = serviceScope.launch { monitorLoop() }
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        return START_STICKY // ask the system to restart us if killed
    }

    private suspend fun monitorLoop() {
        val usm = getSystemService(Context.USAGE_STATS_SERVICE) as UsageStatsManager

        while (serviceScope.isActive) {
            delay(TICK_INTERVAL_MS)

            val foregroundPackage = getForegroundApp(usm)
            
            // Update current foreground package if a clear new event was found
            if (foregroundPackage != null) {
                currentForegroundPackage = foregroundPackage
            }

            val current = currentForegroundPackage
            
            if (current == null || current == packageName || current in SYSTEM_PACKAGES) {
                if (trackingActive) {
                    stopTracking()
                }
                // Fix: Flush analytics when entering system/ignored app
                if (analyticsTrackedPackage != null) {
                    flushAnalytics()
                    analyticsTrackedPackage = null
                }
                continue
            }

            if (current != trackedPackage) {
                handleAppSwitch(current)
            }

            // Always track general app usage for analytics
            if (current != analyticsTrackedPackage) {
                flushAnalytics()
                analyticsTrackedPackage = current
                analyticsSessionStart = SystemClock.elapsedRealtime()
            }

            if (trackingActive && current == trackedPackage) {
                tickUsage()
            }
        }
    }

    private suspend fun flushAnalytics() {
        val pkg = analyticsTrackedPackage ?: return
        val elapsed = SystemClock.elapsedRealtime() - analyticsSessionStart
        if (elapsed > 0) {
            repository.addAppUsage(pkg, elapsed)
        }
    }

    /** Finds the package of the most recent foreground event in the lookback window. */
    private fun getForegroundApp(usm: UsageStatsManager): String? {
        val now = System.currentTimeMillis()
        val events = usm.queryEvents(now - LOOKBACK_WINDOW_MS, now)
        var latestPackage: String? = null
        val event = UsageEvents.Event()
        var maxTime = 0L
        
        while (events.hasNextEvent()) {
            events.getNextEvent(event)
            if (event.eventType == UsageEvents.Event.MOVE_TO_FOREGROUND || 
                event.eventType == UsageEvents.Event.ACTIVITY_RESUMED) {
                if (event.timeStamp >= maxTime) {
                    maxTime = event.timeStamp
                    latestPackage = event.packageName
                }
            }
        }
        return latestPackage
    }

    private suspend fun stopTracking() {
        trackingActive = false
        trackedPackage = null
        withContext(Dispatchers.Main) { overlayManager.hide() }
    }

    private suspend fun handleAppSwitch(newPackage: String) {
        trackedPackage = newPackage
        trackingActive = false
        
        // DEBUG LOGGING
        android.util.Log.d("UsageMonitor", "Switch to: $newPackage")

        // Update Streak whenever any tracked activity happens
        settingsRepository.updateStreak()

        // Check Focus Session
        val focusEnd = settingsRepository.focusSessionEndTimestamp.first()
        if (System.currentTimeMillis() < focusEnd) {
            val selected = settingsRepository.focusSelectedPackages.first()
            val isWhitelist = settingsRepository.isWhitelistMode.first()
            
            // LOG Selection
            android.util.Log.d("UsageMonitor", "Focus Active. Whitelist: $isWhitelist. Selected: $selected")
            
            val shouldBlock = if (isWhitelist) {
                // BUG FIX: Ensure newPackage is fully trimmed and normalized
                val normalizedPkg = newPackage.trim()
                !selected.contains(normalizedPkg)
            } else {
                selected.contains(newPackage.trim())
            }

            if (shouldBlock) {
                android.util.Log.d("UsageMonitor", "BLOCKING: $newPackage")
                repository.recordBlockAttempt()
                val record = repository.getFreshRecord(newPackage)
                val label = record?.appLabel ?: getAppLabel(newPackage)
                showBlockOverlay(label)
                return
            }
        }

        val record = repository.getFreshRecord(newPackage) ?: return
        if (!record.isEnabled) return

        if (record.isLimitReached) {
            showBlockOverlay(record)
        } else {
            withContext(Dispatchers.Main) { overlayManager.hide() }
            baseUsedMillis = record.usedMillisToday
            dailyLimitMillis = record.dailyLimitMillis
            sessionStartElapsed = SystemClock.elapsedRealtime()
            trackingActive = true
        }
    }

    /**
     * Usage is computed from real elapsed time since the session started,
     * not by adding a fixed amount per tick — so it can never drift or
     * double-count even if a tick is delayed or this is called redundantly.
     */
    private suspend fun tickUsage() {
        val pkg = trackedPackage ?: return
        val elapsed = SystemClock.elapsedRealtime() - sessionStartElapsed
        val totalUsedToday = baseUsedMillis + elapsed
        repository.setUsageToday(pkg, totalUsedToday)

        val today = java.time.LocalDate.now().toEpochDay()
        if (today != lastRecordedUsageDay) {
            repository.recordUsageToday()
            lastRecordedUsageDay = today
        }

        if (totalUsedToday >= dailyLimitMillis) {
            trackingActive = false
            repository.recordBlockAttempt()
            val fresh = repository.getFreshRecord(pkg) ?: return
            showBlockOverlay(fresh)
        }
    }

    private suspend fun showBlockOverlay(app: BlockedApp) {
        showBlockOverlay(app.appLabel)
    }

    private suspend fun showBlockOverlay(label: String) {
        withContext(Dispatchers.Main) {
            overlayManager.show(label) {
                // No Accessibility Service anymore, so we can't call
                // performGlobalAction(HOME). Launch the Home screen via intent instead.
                val homeIntent = Intent(Intent.ACTION_MAIN).apply {
                    addCategory(Intent.CATEGORY_HOME)
                    addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
                }
                startActivity(homeIntent)
            }
        }
    }

    private fun getAppLabel(packageName: String): String {
        return try {
            val pm = packageManager
            val info = pm.getApplicationInfo(packageName, 0)
            pm.getApplicationLabel(info).toString()
        } catch (e: Exception) {
            packageName.split(".").last()
        }
    }

    private fun buildNotification(): Notification {
        val manager = getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                NOTIFICATION_CHANNEL_ID,
                "App time limits",
                NotificationManager.IMPORTANCE_MIN
            )
            manager.createNotificationChannel(channel)
        }

        return NotificationCompat.Builder(this, NOTIFICATION_CHANNEL_ID)
            .setContentTitle("App Blocker is active")
            .setContentText("Watching your daily app time limits.")
            .setSmallIcon(android.R.drawable.ic_lock_idle_alarm)
            .setOngoing(true)
            .build()
    }

    override fun onDestroy() {
        super.onDestroy()
        loopJob?.cancel()
        overlayManager.hide()
    }
}
