package com.fathy.appblocker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.Help
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp

import com.fathy.appblocker.data.model.UsageDay

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ProfileScreen(
    userName: String,
    usageDaysCount: Int,
    currentStreak: Int,
    todayStats: UsageDay?,
    isDarkModeEnabled: Boolean,
    isPremium: Boolean,
    onDarkModeChanged: (Boolean) -> Unit,
    onPremiumChanged: (Boolean) -> Unit,
    onOpenAnalytics: () -> Unit,
    onResetOnboarding: () -> Unit,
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
            Card(
                modifier = Modifier.fillMaxWidth(),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer)
            ) {
                Row(
                    modifier = Modifier.padding(16.dp).fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(Icons.Default.Person, null, modifier = Modifier.size(48.dp), tint = MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(
                            if (userName.isNotBlank()) userName else "Guest User",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            "Productivity Master",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                        )
                    }
                }
            }

            Spacer(Modifier.height(16.dp))

            Card(Modifier.fillMaxWidth()) {
                Row(
                    Modifier
                        .padding(16.dp)
                        .fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(Modifier.weight(1f)) {
                        Text(
                            "$usageDaysCount",
                            style = MaterialTheme.typography.displayMedium,
                            fontWeight = FontWeight.Bold
                        )
                        Text(
                            if (usageDaysCount == 1) "day using app" else "days using app",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            "🔥 $currentStreak",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFF44336)
                        )
                        Text("Day Streak", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }

            Spacer(Modifier.height(16.dp))
            
            Row(Modifier.fillMaxWidth()) {
                Card(Modifier.weight(1f).height(100.dp)) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Avoided", style = MaterialTheme.typography.labelSmall)
                        Text("${todayStats?.blockedAttemptsCount ?: 0}", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("Distractions", style = MaterialTheme.typography.labelSmall)
                    }
                }
                Spacer(Modifier.width(8.dp))
                Card(Modifier.weight(1f).height(100.dp), colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.secondaryContainer)) {
                    Column(Modifier.padding(12.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                        Text("Saved", style = MaterialTheme.typography.labelSmall)
                        Text("${todayStats?.estimatedMinutesSaved ?: 0}m", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
                        Text("of your life", style = MaterialTheme.typography.labelSmall)
                    }
                }
            }
            
            Spacer(Modifier.height(16.dp))
            
            OutlinedButton(
                onClick = onOpenAnalytics,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.Default.Info, null)
                Spacer(Modifier.width(8.dp))
                Text("Detailed Usage Analytics")
            }
            
            Spacer(Modifier.height(8.dp))
            
            OutlinedButton(
                onClick = onResetOnboarding,
                modifier = Modifier.fillMaxWidth()
            ) {
                Icon(Icons.AutoMirrored.Filled.Help, null)
                Spacer(Modifier.width(8.dp))
                Text("Re-watch App Guide")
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
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Button(
                    onClick = onConfirm,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Pay with Google Play")
                }
                
                Spacer(Modifier.height(8.dp))

                // ADDED: Test button for local development
                OutlinedButton(
                    onClick = { 
                        // Directly trigger success for testing
                        onConfirm() 
                    },
                    modifier = Modifier.fillMaxWidth(),
                    border = null
                ) {
                    Text("Skip to Success (Debug Only)", style = MaterialTheme.typography.labelSmall)
                }

                Spacer(Modifier.height(8.dp))
                
                TextButton(
                    onClick = onDismiss,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text("Cancel")
                }
            }
        }
    )
}
