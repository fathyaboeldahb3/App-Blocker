package com.fathy.appblocker.ui.screens

import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fathy.appblocker.data.model.BlockedApp
import com.fathy.appblocker.utils.InstalledApp
import kotlinx.coroutines.delay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    blockedApps: List<BlockedApp>,
    installedApps: List<InstalledApp>,
    isUsageAccessEnabled: Boolean,
    isOverlayEnabled: Boolean,
    focusEnd: Long,
    isPremium: Boolean,
    isWhitelistMode: Boolean,
    focusSelectedPackages: Set<String>,
    onRequestUsageAccessPermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit,
    onOpenProfile: () -> Unit,
    onSaveLimit: (packageName: String, label: String, minutes: Int, isLocked: Boolean, resetDaily: Boolean) -> Unit,
    onRemoveLimit: (BlockedApp) -> Unit,
    onToggleEnabled: (BlockedApp, Boolean) -> Unit,
    onStartFocus: (Int) -> Unit,
    onStopFocus: () -> Unit,
    onToggleFocusSelection: (String) -> Unit,
    onToggleWhitelist: (Boolean) -> Unit
) {
    // null = sheet closed. Non-null "editingApp" inside = editing that app;
    // "editingApp = NEW_APP_MARKER" convention handled via separate flag below.
    var showAddSheet by remember { mutableStateOf(false) }
    var editingApp by remember { mutableStateOf<BlockedApp?>(null) }
    
    val isFocusing = focusEnd > System.currentTimeMillis()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("App Blocker") },
                actions = {
                    IconButton(onClick = onOpenProfile) {
                        Icon(Icons.Default.Person, contentDescription = "Profile")
                    }
                }
            )
        },
        floatingActionButton = {
            if (!isFocusing) {
                FloatingActionButton(onClick = {
                    editingApp = null
                    showAddSheet = true
                }) {
                    Icon(Icons.Default.Add, contentDescription = "Add app limit")
                }
            }
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
        ) {
            if (!isUsageAccessEnabled || !isOverlayEnabled) {
                PermissionWarningCard(
                    isUsageAccessEnabled = isUsageAccessEnabled,
                    isOverlayEnabled = isOverlayEnabled,
                    onRequestUsageAccessPermission = onRequestUsageAccessPermission,
                    onRequestOverlayPermission = onRequestOverlayPermission
                )
            }
            
            FocusModeCard(
                focusEnd = focusEnd,
                isPremium = isPremium,
                isWhitelistMode = isWhitelistMode,
                selectedPackages = focusSelectedPackages,
                installedApps = installedApps,
                onStart = onStartFocus,
                onStop = onStopFocus,
                onToggleSelection = onToggleFocusSelection,
                onNavigateToProfile = onOpenProfile,
                onToggleWhitelist = onToggleWhitelist
            )

            if (!isPremium && blockedApps.size >= 3) {
                Card(
                    modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.tertiaryContainer)
                ) {
                    Text(
                        "You reached the 3-app limit. Upgrade to Premium for more!",
                        modifier = Modifier.padding(16.dp),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            if (blockedApps.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text(
                        "No apps limited yet.\nTap + to add one (e.g. TikTok, 2 hours/day).",
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                LazyColumn(Modifier.padding(horizontal = 16.dp)) {
                    items(blockedApps, key = { it.packageName }) { app ->
                        BlockedAppRow(
                            app = app,
                            onEdit = {
                                if (!isFocusing) {
                                    editingApp = app
                                    showAddSheet = true
                                }
                            }
                        )
                        HorizontalDivider()
                    }
                }
            }
        }
    }

    if (showAddSheet) {
        AddAppLimitSheet(
            installedApps = installedApps,
            editingApp = editingApp,
            onDismiss = { showAddSheet = false },
            onConfirm = { pkg, label, minutes, locked, resetDaily ->
                onSaveLimit(pkg, label, minutes, locked, resetDaily)
                showAddSheet = false
            },
            onRemove = {
                editingApp?.let { onRemoveLimit(it) }
                showAddSheet = false
            },
            onToggle = { enabled ->
                editingApp?.let { onToggleEnabled(it, enabled) }
                showAddSheet = false
            }
        )
    }
}

@Composable
private fun FocusModeCard(
    focusEnd: Long,
    isPremium: Boolean,
    isWhitelistMode: Boolean,
    selectedPackages: Set<String>,
    installedApps: List<InstalledApp>,
    onStart: (Int) -> Unit,
    onStop: () -> Unit,
    onToggleSelection: (String) -> Unit,
    onNavigateToProfile: () -> Unit,
    onToggleWhitelist: (Boolean) -> Unit
) {
    val now = remember { mutableLongStateOf(System.currentTimeMillis()) }
    val context = LocalContext.current
    
    LaunchedEffect(Unit) {
        while (true) {
            delay(1000)
            now.longValue = System.currentTimeMillis()
        }
    }
    
    val isFocusing = focusEnd > now.longValue
    val remaining = (focusEnd - now.longValue).coerceAtLeast(0L) / 1000
    
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(
            containerColor = if (isFocusing) MaterialTheme.colorScheme.primaryContainer 
                             else MaterialTheme.colorScheme.secondaryContainer
        )
    ) {
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    if (isFocusing) Icons.Default.Lock else Icons.Default.Lock, 
                    contentDescription = null
                )
                Spacer(Modifier.width(8.dp))
                Text(
                    if (isFocusing) "Focus Mode Active" else "Ready to Focus?",
                    style = MaterialTheme.typography.titleMedium
                )
            }
            Spacer(Modifier.height(8.dp))
            if (isFocusing) {
                val mm = remaining / 60
                val ss = remaining % 60
                Text(
                    "Blocking ${selectedPackages.size} apps for ${String.format("%02d:%02d", mm, ss)}",
                    style = MaterialTheme.typography.bodyLarge
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    "Settings are locked to help you focus.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            } else {
                Text("Select apps to block immediately for deep work.")
                
                var showUpsell by remember { mutableStateOf(false) }

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth().padding(top = 8.dp)
                ) {
                    Column(Modifier.weight(1f)) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Whitelist Mode", style = MaterialTheme.typography.labelMedium)
                            if (!isPremium) {
                                Icon(Icons.Default.Lock, null, modifier = Modifier.size(12.dp).padding(start = 4.dp))
                            }
                        }
                        Text(
                            "Block EVERYTHING except selected apps.", 
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = isWhitelistMode, 
                        onCheckedChange = { 
                            if (isPremium) onToggleWhitelist(it) 
                            else showUpsell = true
                        }
                    )
                }

                Spacer(Modifier.height(12.dp))
                Text(
                    "Selected apps (${selectedPackages.size}${if (isPremium) "" else "/3"}):", 
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
                Row(
                    Modifier.padding(vertical = 4.dp).horizontalScroll(rememberScrollState()),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Show only explicitly selected packages for Focus Mode
                    selectedPackages.forEach { pkg ->
                        val installedApp = installedApps.find { it.packageName == pkg }
                        FilterChip(
                            selected = true,
                            onClick = { onToggleSelection(pkg) },
                            label = { Text(installedApp?.label ?: pkg.split(".").last()) },
                            leadingIcon = {
                                AsyncImage(
                                    model = installedApp?.icon ?: context.packageManager.getApplicationIcon(pkg),
                                    contentDescription = null,
                                    modifier = Modifier.size(18.dp).clip(CircleShape)
                                )
                            },
                            modifier = Modifier.padding(end = 4.dp)
                        )
                    }

                    // Add Button for picking ANY app
                    var showPicker by remember { mutableStateOf(false) }
                    AssistChip(
                        onClick = { showPicker = true },
                        enabled = selectedPackages.size < 3,
                        label = { Text("Add App") },
                        leadingIcon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(16.dp)) }
                    )

                    if (showPicker) {
                        AppPickerDialog(
                            installedApps = installedApps,
                            onDismiss = { showPicker = false },
                            onSelect = { pkg ->
                                if (!selectedPackages.contains(pkg)) {
                                    onToggleSelection(pkg)
                                }
                                showPicker = false
                            }
                        )
                    }
                }
                
                Spacer(Modifier.height(12.dp))
                Row {
                    listOf(30, 60, 120).forEach { mins ->
                        AssistChip(
                            onClick = { onStart(mins) },
                            label = { Text("${mins}m") },
                            modifier = Modifier.padding(end = 8.dp),
                            enabled = selectedPackages.isNotEmpty()
                        )
                    }
                    // Premium Custom Time
                    var showUpsell by remember { mutableStateOf(false) }
                    var showCustomDialog by remember { mutableStateOf(false) }

                    AssistChip(
                        onClick = { 
                            if (isPremium) {
                                showCustomDialog = true
                            } else {
                                showUpsell = true
                            }
                        },
                        enabled = selectedPackages.isNotEmpty() || !isPremium,
                        label = {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Custom")
                                if (!isPremium) {
                                    Spacer(Modifier.width(4.dp))
                                    Icon(Icons.Default.Lock, null, modifier = Modifier.size(12.dp))
                                }
                            }
                        }
                    )
                    
                    if (showUpsell) {
                        PremiumUpsellDialog(
                            onDismiss = { showUpsell = false },
                            onUpgrade = {
                                showUpsell = false
                                onNavigateToProfile()
                            }
                        )
                    }
                    
                    if (isPremium && showCustomDialog) {
                        var customMins by remember { mutableStateOf("") }
                        AlertDialog(
                            onDismissRequest = { showCustomDialog = false },
                            title = { Text("Custom Focus Duration") },
                            text = {
                                Column {
                                    Text("Max 120 minutes", style = MaterialTheme.typography.bodySmall)
                                    OutlinedTextField(
                                        value = customMins,
                                        onValueChange = { customMins = it.filter { c -> c.isDigit() } },
                                        label = { Text("Minutes") }
                                    )
                                }
                            },
                            confirmButton = {
                                TextButton(onClick = {
                                    val mins = customMins.toIntOrNull() ?: 0
                                    onStart(mins.coerceAtMost(120))
                                    showCustomDialog = false
                                }) { Text("Start") }
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun PremiumUpsellDialog(
    onDismiss: () -> Unit,
    onUpgrade: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700))
                Spacer(Modifier.width(8.dp))
                Text("Unlock Premium Features")
            }
        },
        text = {
            Column {
                Text("Upgrade to Premium to unlock full control:")
                Spacer(Modifier.height(8.dp))
                Text("• Set any custom focus duration")
                Text("• Block unlimited apps (Beyond 3)")
                Text("• Advanced usage statistics")
            }
        },
        confirmButton = {
            Button(onClick = onUpgrade) {
                Text("Go to Profile to Upgrade")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Maybe Later")
            }
        }
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AppPickerDialog(
    installedApps: List<InstalledApp>,
    onDismiss: () -> Unit,
    onSelect: (String) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    val filteredApps = remember(searchQuery, installedApps) {
        installedApps.filter { it.label.contains(searchQuery, ignoreCase = true) }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add App to Focus") },
        text = {
            Column {
                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = { searchQuery = it },
                    label = { Text("Search apps") },
                    modifier = Modifier.fillMaxWidth().padding(bottom = 8.dp),
                    singleLine = true
                )
                LazyColumn(Modifier.heightIn(max = 400.dp)) {
                    items(filteredApps) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            leadingContent = {
                                AsyncImage(
                                    model = app.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(32.dp)
                                )
                            },
                            modifier = Modifier.clickable { onSelect(app.packageName) }
                        )
                    }
                }
            }
        },
        confirmButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun PermissionWarningCard(
    isUsageAccessEnabled: Boolean,
    isOverlayEnabled: Boolean,
    onRequestUsageAccessPermission: () -> Unit,
    onRequestOverlayPermission: () -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.errorContainer)
    ) {
        Column(Modifier.padding(16.dp)) {
            Text(
                "Setup required",
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onErrorContainer
            )
            Spacer(Modifier.height(8.dp))
            if (!isUsageAccessEnabled) {
                Text("• Usage Access is off (needed to detect app opens).")
                TextButton(onClick = onRequestUsageAccessPermission) { Text("Enable now") }
            }
            if (!isOverlayEnabled) {
                Text("• \"Display over other apps\" is off (needed to show the lock screen).")
                TextButton(onClick = onRequestOverlayPermission) { Text("Enable now") }
            }
        }
    }
}

@Composable
private fun BlockedAppRow(
    app: BlockedApp,
    onEdit: () -> Unit
) {
    val editable = app.isEditableToday
    val context = LocalContext.current

    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onEdit) // Always clickable to see details/edit/delete
            .padding(vertical = 8.dp)
    ) {
        AsyncImage(
            model = context.packageManager.getApplicationIcon(app.packageName),
            contentDescription = null,
            modifier = Modifier
                .size(48.dp)
                .clip(CircleShape)
        )
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(app.appLabel, fontWeight = FontWeight.Medium)
                if (app.isLocked) {
                    Spacer(Modifier.width(6.dp))
                    Icon(
                        Icons.Default.Lock,
                        contentDescription = "Locked",
                        modifier = Modifier.size(14.dp),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            val usedSeconds = app.usedMillisToday / 1000
            val limitSeconds = app.dailyLimitMinutes * 60
            val usedFormatted = String.format("%02d:%02d", usedSeconds / 60, usedSeconds % 60)
            val limitFormatted = String.format("%02d:00", app.dailyLimitMinutes)

            Text(
                "$usedFormatted / $limitFormatted today",
                style = MaterialTheme.typography.bodySmall,
                color = if (app.isLimitReached) MaterialTheme.colorScheme.error
                else MaterialTheme.colorScheme.onSurfaceVariant
            )

            Spacer(Modifier.height(4.dp))
            LinearProgressIndicator(
                progress = (usedSeconds.toFloat() / limitSeconds).coerceIn(0f, 1f),
                modifier = Modifier.fillMaxWidth().height(4.dp).clip(CircleShape),
                color = if (app.isLimitReached) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )

            if (!editable) {
                Text(
                    "Locked until tomorrow",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error
                )
            }
        }
        // Admin controls removed from here
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun AddAppLimitSheet(
    installedApps: List<InstalledApp>,
    editingApp: BlockedApp?,
    onDismiss: () -> Unit,
    onConfirm: (packageName: String, label: String, minutes: Int, isLocked: Boolean, resetDaily: Boolean) -> Unit,
    onRemove: () -> Unit,
    onToggle: (Boolean) -> Unit
) {
    var selectedApp by remember {
        mutableStateOf(
            editingApp?.let { InstalledApp(it.packageName, it.appLabel, null) }
        )
    }
    var minutesText by remember { mutableStateOf(editingApp?.dailyLimitMinutes?.toString() ?: "120") }
    var isLocked by remember { mutableStateOf(editingApp?.isLocked ?: true) }
    var resetDaily by remember { mutableStateOf(editingApp?.resetDaily ?: true) }
    
    val isEditable = editingApp?.isEditableToday ?: true

    ModalBottomSheet(onDismissRequest = onDismiss) {
        Column(
            Modifier
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Text(
                if (editingApp == null) "Add a time limit" else "Edit time limit",
                style = MaterialTheme.typography.titleLarge
            )
            if (!isEditable) {
                Text(
                    "Locked until tomorrow",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.Bold
                )
            }
            Spacer(Modifier.height(12.dp))

            if (selectedApp == null) {
                Text("Choose an app:", style = MaterialTheme.typography.labelLarge)
                LazyColumn(Modifier.heightIn(max = 350.dp)) {
                    items(installedApps, key = { it.packageName }) { app ->
                        ListItem(
                            headlineContent = { Text(app.label) },
                            leadingContent = {
                                AsyncImage(
                                    model = app.icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                            },
                            modifier = Modifier.clickable { selectedApp = app }
                        )
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    AsyncImage(
                        model = selectedApp!!.icon,
                        contentDescription = null,
                        modifier = Modifier.size(48.dp)
                    )
                    Spacer(Modifier.width(12.dp))
                    Text("App: ${selectedApp!!.label}", style = MaterialTheme.typography.bodyLarge)
                }
                Spacer(Modifier.height(12.dp))
                OutlinedTextField(
                    value = minutesText,
                    onValueChange = { minutesText = it.filter { c -> c.isDigit() } },
                    label = { Text("Daily limit (minutes)") },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isEditable
                )
                Spacer(Modifier.height(16.dp))

                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Lock this limit", fontWeight = FontWeight.Medium)
                        Text(
                            "Can't be edited, disabled, or deleted until a new day starts. Recommended.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = isLocked, onCheckedChange = { isLocked = it }, enabled = isEditable)
                }

                Spacer(Modifier.height(12.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(Modifier.weight(1f)) {
                        Text("Reset daily", fontWeight = FontWeight.Medium)
                        Text(
                            "If off, time carries over and limit stays blocked until manually edited.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(checked = resetDaily, onCheckedChange = { resetDaily = it }, enabled = isEditable)
                }

                Spacer(Modifier.height(16.dp))
                Button(
                    onClick = {
                        val minutes = minutesText.toIntOrNull() ?: 0
                        if (minutes > 0) {
                            onConfirm(selectedApp!!.packageName, selectedApp!!.label, minutes, isLocked, resetDaily)
                        }
                    },
                    modifier = Modifier.fillMaxWidth(),
                    enabled = isEditable
                ) {
                    Text("Save limit")
                }

                if (editingApp != null && editingApp.isEditableToday) {
                    Spacer(Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text("Active", modifier = Modifier.weight(1f))
                        Switch(checked = editingApp.isEnabled, onCheckedChange = onToggle)
                    }
                    Spacer(Modifier.height(8.dp))
                    OutlinedButton(
                        onClick = onRemove,
                        modifier = Modifier.fillMaxWidth(),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error)
                    ) {
                        Icon(Icons.Default.Delete, contentDescription = null)
                        Spacer(Modifier.width(8.dp))
                        Text("Remove limit")
                    }
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}
