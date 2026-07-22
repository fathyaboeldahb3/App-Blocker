package com.fathy.appblocker.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.fathy.appblocker.data.model.AppUsageRecord

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AnalyticsScreen(
    records: List<AppUsageRecord>,
    onBack: () -> Unit
) {
    val context = LocalContext.current

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Usage Analytics") },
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
                .fillMaxSize()
        ) {
            if (records.isEmpty()) {
                Box(Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
                    Text("No usage data recorded for today yet.")
                }
            } else {
                Text(
                    "Most used apps today:",
                    modifier = Modifier.padding(16.dp),
                    style = MaterialTheme.typography.titleMedium
                )
                
                LazyColumn(Modifier.fillMaxSize()) {
                    items(records) { record ->
                        val label = rememberAppLabel(context, record.packageName)
                        val icon = rememberAppIcon(context, record.packageName)
                        
                        ListItem(
                            headlineContent = { Text(label) },
                            supportingContent = {
                                val minutes = record.usedMillis / 60_000
                                val seconds = (record.usedMillis % 60_000) / 1000
                                Text("${String.format("%02d:%02d", minutes, seconds)} total time")
                            },
                            leadingContent = {
                                AsyncImage(
                                    model = icon,
                                    contentDescription = null,
                                    modifier = Modifier.size(40.dp)
                                )
                            }
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun rememberAppLabel(context: android.content.Context, packageName: String): String {
    return try {
        val pm = context.packageManager
        val info = pm.getApplicationInfo(packageName, 0)
        pm.getApplicationLabel(info).toString()
    } catch (e: Exception) {
        packageName.split(".").last()
    }
}

@Composable
private fun rememberAppIcon(context: android.content.Context, packageName: String): android.graphics.drawable.Drawable? {
    return try {
        context.packageManager.getApplicationIcon(packageName)
    } catch (e: Exception) {
        null
    }
}
