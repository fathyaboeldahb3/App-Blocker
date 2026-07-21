package com.fathy.appblocker.ui

import android.content.Intent
import android.net.Uri
import android.os.Bundle
import android.provider.Settings
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.viewModels
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.fathy.appblocker.service.UsageMonitorService
import com.fathy.appblocker.ui.screens.HomeScreen
import com.fathy.appblocker.ui.screens.OnboardingScreen
import com.fathy.appblocker.ui.screens.ProfileScreen
import com.fathy.appblocker.ui.viewmodel.HomeViewModel
import com.fathy.appblocker.utils.PermissionHelper

private sealed class Screen {
    data object Home : Screen()
    data object Profile : Screen()
}

class MainActivity : ComponentActivity() {

    private val viewModel: HomeViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            val isDarkMode by viewModel.isDarkModeEnabled.collectAsStateWithLifecycle()
            val onboardingCompleted by viewModel.isOnboardingCompleted.collectAsStateWithLifecycle()

            MaterialTheme(
                colorScheme = if (isDarkMode) darkColorScheme() else lightColorScheme()
            ) {
                Surface(modifier = Modifier.fillMaxSize()) {
                    var screen by remember { mutableStateOf<Screen>(Screen.Home) }

                    var usageAccessEnabled by remember {
                        mutableStateOf(PermissionHelper.isUsageAccessGranted(this))
                    }
                    var overlayEnabled by remember {
                        mutableStateOf(PermissionHelper.canDrawOverlays(this))
                    }

                    // Re-check permissions whenever the user comes back to this
                    // screen (e.g. after enabling something from Settings), and
                    // start the monitoring service once both are granted.
                    DisposableEffect(Unit) {
                        val observer = LifecycleEventObserver { _, event ->
                            if (event == Lifecycle.Event.ON_RESUME) {
                                usageAccessEnabled = PermissionHelper.isUsageAccessGranted(this@MainActivity)
                                overlayEnabled = PermissionHelper.canDrawOverlays(this@MainActivity)
                                if (usageAccessEnabled && overlayEnabled) {
                                    ContextCompat.startForegroundService(
                                        this@MainActivity,
                                        Intent(this@MainActivity, UsageMonitorService::class.java)
                                    )
                                }
                            }
                        }
                        lifecycle.addObserver(observer)
                        onDispose { lifecycle.removeObserver(observer) }
                    }

                    if (onboardingCompleted == null) {
                        // Loading state - maybe a splash or empty
                        Box(Modifier.fillMaxSize())
                    } else if (onboardingCompleted == false) {
                        OnboardingScreen(
                            isUsageAccessEnabled = usageAccessEnabled,
                            isOverlayEnabled = overlayEnabled,
                            onRequestUsageAccess = {
                                startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                            },
                            onRequestOverlay = {
                                startActivity(
                                    Intent(
                                        Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                        Uri.parse("package:$packageName")
                                    )
                                )
                            },
                            onComplete = viewModel::completeOnboarding
                        )
                    } else {
                        when (screen) {
                            is Screen.Home -> {
                                val blockedApps by viewModel.blockedApps.collectAsStateWithLifecycle()
                                val installedApps by viewModel.installedApps.collectAsStateWithLifecycle()
                                val focusEnd by viewModel.focusSessionEnd.collectAsStateWithLifecycle()

                                HomeScreen(
                                    blockedApps = blockedApps,
                                    installedApps = installedApps,
                                    isUsageAccessEnabled = usageAccessEnabled,
                                    isOverlayEnabled = overlayEnabled,
                                    focusEnd = focusEnd,
                                    onRequestUsageAccessPermission = {
                                        startActivity(Intent(Settings.ACTION_USAGE_ACCESS_SETTINGS))
                                    },
                                    onRequestOverlayPermission = {
                                        startActivity(
                                            Intent(
                                                Settings.ACTION_MANAGE_OVERLAY_PERMISSION,
                                                Uri.parse("package:$packageName")
                                            )
                                        )
                                    },
                                    onOpenProfile = { screen = Screen.Profile },
                                    onSaveLimit = viewModel::saveLimit,
                                    onRemoveLimit = viewModel::removeLimit,
                                    onToggleEnabled = viewModel::setEnabled,
                                    onStartFocus = viewModel::startFocusSession,
                                    onStopFocus = viewModel::stopFocusSession
                                )
                            }

                            is Screen.Profile -> {
                                val usageDaysCount by viewModel.usageDaysCount.collectAsStateWithLifecycle()
                                ProfileScreen(
                                    usageDaysCount = usageDaysCount,
                                    isDarkModeEnabled = isDarkMode,
                                    onDarkModeChanged = viewModel::setDarkMode,
                                    onBack = { screen = Screen.Home }
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}
