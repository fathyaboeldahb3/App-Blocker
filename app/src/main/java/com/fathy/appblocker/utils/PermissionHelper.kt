package com.fathy.appblocker.utils

import android.content.Context
import android.provider.Settings
import com.fathy.appblocker.service.UsageMonitorService

object PermissionHelper {

    fun isUsageAccessGranted(context: Context): Boolean =
        UsageMonitorService.isUsageAccessGranted(context)

    fun canDrawOverlays(context: Context): Boolean =
        Settings.canDrawOverlays(context)
}
