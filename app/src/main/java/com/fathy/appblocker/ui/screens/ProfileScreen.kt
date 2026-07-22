package com.fathy.appblocker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Star
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    usageDaysCount: Int,
    isDarkModeEnabled: Boolean,
    isPremium: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onPremiumChanged: (Boolean) -> Unit,
    onBack: () -> Unit
) {
    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Profile") },
                navigationIcon = {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                    }
                }
            )
        }
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .padding(16.dp)
                .fillMaxWidth()
        ) {
            Card(Modifier.fillMaxWidth()) {
                Column(
                    Modifier
                        .padding(20.dp)
                        .fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        "$usageDaysCount",
                        style = MaterialTheme.typography.displayMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        if (usageDaysCount == 1) "day using App Blocker" else "days using App Blocker",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(Modifier.height(24.dp))

            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.weight(1f)) {
                    Text("Dark mode", fontWeight = FontWeight.Medium)
                    Text(
                        "Switch the app's appearance to a dark theme.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Switch(checked = isDarkModeEnabled, onCheckedChange = onDarkModeChanged)
            }

            Spacer(Modifier.weight(1f)) // Push the activation section to the bottom

            Text(
                "License & Activation", 
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.primary,
                modifier = Modifier.padding(bottom = 8.dp)
            )

            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(
                    containerColor = if (isPremium) MaterialTheme.colorScheme.primaryContainer 
                                     else MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                var showCheckout by remember { mutableStateOf(false) }

                Column(Modifier.padding(16.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            Icons.Default.Star,
                            contentDescription = null,
                            tint = if (isPremium) Color(0xFFFFD700) else LocalContentColor.current,
                            modifier = Modifier.size(32.dp)
                        )
                        Spacer(Modifier.width(16.dp))
                        Column(Modifier.weight(1f)) {
                            Text(
                                if (isPremium) "Premium Member 👑" else "Free Version 💎",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                if (isPremium) "Unlimited access activated." else "Unlock all professional features.",
                                style = MaterialTheme.typography.bodySmall
                            )
                        }
                    }
                    
                    if (!isPremium) {
                        Spacer(Modifier.height(16.dp))
                        Button(
                            onClick = { showCheckout = true },
                            modifier = Modifier.fillMaxWidth(),
                            shape = MaterialTheme.shapes.medium
                        ) {
                            Text("Activate Premium")
                        }
                    } else {
                        Spacer(Modifier.height(12.dp))
                        OutlinedButton(
                            onClick = { onPremiumChanged(false) },
                            modifier = Modifier.fillMaxWidth(),
                            border = null
                        ) {
                            Text("Deactivate License", color = MaterialTheme.colorScheme.error)
                        }
                    }
                }

                if (showCheckout) {
                    PremiumCheckoutDialog(
                        onDismiss = { showCheckout = false },
                        onConfirm = {
                            onPremiumChanged(true)
                            showCheckout = false
                        }
                    )
                }
            }
        }
    }
}

@Composable
private fun PremiumCheckoutDialog(
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                Icon(Icons.Default.Star, null, tint = Color(0xFFFFD700), modifier = Modifier.size(48.dp))
                Spacer(Modifier.height(8.dp))
                Text("App Blocker Premium", textAlign = TextAlign.Center)
            }
        },
        text = {
            Column {
                Text("💎 Unlimited app limits (Beyond 3)", style = MaterialTheme.typography.bodyMedium)
                Text("⏳ Custom focus session durations", style = MaterialTheme.typography.bodyMedium)
                Text("📈 Advanced usage statistics", style = MaterialTheme.typography.bodyMedium)
                Spacer(Modifier.height(16.dp))
                HorizontalDivider()
                Spacer(Modifier.height(16.dp))
                Text(
                    "Price: $4.99 / Lifetime", 
                    fontWeight = FontWeight.Bold, 
                    modifier = Modifier.fillMaxWidth(),
                    textAlign = TextAlign.Center
                )
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Pay with Google Play")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss, modifier = Modifier.fillMaxWidth()) {
                Text("Cancel")
            }
        }
    )
}
