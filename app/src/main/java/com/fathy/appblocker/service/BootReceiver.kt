package com.fathy.appblocker.service

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import androidx.core.content.ContextCompat
import com.fathy.appblocker.utils.PermissionHelper

class BootReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        if (intent.action != Intent.ACTION_BOOT_COMPLETED) return
        if (!UsageMonitorService.isUsageAccessGranted(context)) return
        if (!PermissionHelper.canDrawOverlays(context)) return

        ContextCompat.startForegroundService(context, Intent(context, UsageMonitorService::class.java))
    }
}
