package com.fathy.appblocker.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import java.util.Calendar

@Composable
fun OnboardingScreen(
    isUsageAccessEnabled: Boolean,
    isOverlayEnabled: Boolean,
    onRequestUsageAccess: () -> Unit,
    onRequestOverlay: () -> Unit,
    onSaveProfile: (String, String) -> Unit,
    onComplete: () -> Unit
) {
    var currentStep by remember { mutableIntStateOf(0) }
    var name by remember { mutableStateOf("") }
    var dob by remember { mutableStateOf("") }

    Surface(modifier = Modifier.fillMaxSize()) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            AnimatedContent(
                targetState = currentStep,
                transitionSpec = {
                    fadeIn() + slideInHorizontally { it } togetherWith fadeOut() + slideOutHorizontally { -it }
                },
                label = "OnboardingStep"
            ) { step ->
                when (step) {
                    0 -> ProfileSetupStep(
                        name = name,
                        dob = dob,
                        onNameChange = { name = it },
                        onDobChange = { dob = it },
                        onNext = { 
                            onSaveProfile(name, dob)
                            currentStep = 1 
                        }
                    )
                    1 -> OnboardingStep(
                        title = "Welcome to App Blocker",
                        description = "Hi $name! Take control of your digital life. Our \"Commitment Mode\" ensures you stick to your goals.",
                        icon = Icons.Default.Lock,
                        buttonText = "Next",
                        onButtonClick = { currentStep = 2 }
                    )
                    2 -> OnboardingStep(
                        title = "Usage Access",
                        description = "We need this permission to know which app you are using so we can track your time accurately.",
                        icon = Icons.Default.Info,
                        buttonText = if (isUsageAccessEnabled) "Permission Granted" else "Grant Permission",
                        buttonEnabled = !isUsageAccessEnabled,
                        onButtonClick = onRequestUsageAccess,
                        secondaryButtonText = if (isUsageAccessEnabled) "Next" else null,
                        onSecondaryButtonClick = { currentStep = 3 }
                    )
                    3 -> OnboardingStep(
                        title = "Overlay Permission",
                        description = "This allows us to show a lock screen when you reach your daily limit, helping you stay away from distractions.",
                        icon = Icons.Default.CheckCircle,
                        buttonText = if (isOverlayEnabled) "Permission Granted" else "Grant Permission",
                        buttonEnabled = !isOverlayEnabled,
                        onButtonClick = onRequestOverlay,
                        secondaryButtonText = if (isOverlayEnabled) "Finish Setup" else null,
                        onSecondaryButtonClick = onComplete
                    )
                }
            }
        }
    }
}

@Composable
private fun ProfileSetupStep(
    name: String,
    dob: String,
    onNameChange: (String) -> Unit,
    onDobChange: (String) -> Unit,
    onNext: () -> Unit
) {
    val context = LocalContext.current
    
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Icon(Icons.Default.Edit, null, modifier = Modifier.size(100.dp), tint = MaterialTheme.colorScheme.primary)
        Spacer(Modifier.height(32.dp))
        Text("Setup Your Profile", style = MaterialTheme.typography.headlineMedium, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(24.dp))
        
        OutlinedTextField(
            value = name,
            onValueChange = onNameChange,
            label = { Text("Full Name") },
            modifier = Modifier.fillMaxWidth(),
            singleLine = true
        )
        
        Spacer(Modifier.height(16.dp))
        
        OutlinedTextField(
            value = dob,
            onValueChange = { /* Read only */ },
            label = { Text("Birth Date") },
            modifier = Modifier.fillMaxWidth().clickable {
                val calendar = Calendar.getInstance()
                android.app.DatePickerDialog(
                    context,
                    { _, year, month, day -> onDobChange("$day/${month + 1}/$year") },
                    calendar.get(Calendar.YEAR),
                    calendar.get(Calendar.MONTH),
                    calendar.get(Calendar.DAY_OF_MONTH)
                ).show()
            },
            enabled = false,
            colors = OutlinedTextFieldDefaults.colors(
                disabledTextColor = MaterialTheme.colorScheme.onSurface,
                disabledBorderColor = MaterialTheme.colorScheme.outline,
                disabledLabelColor = MaterialTheme.colorScheme.onSurfaceVariant
            )
        )
        
        Spacer(Modifier.height(48.dp))
        
        Button(
            onClick = onNext,
            enabled = name.isNotBlank() && dob.isNotBlank(),
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Next")
        }
    }
}

@Composable
private fun OnboardingStep(
    title: String,
    description: String,
    icon: ImageVector,
    buttonText: String,
    buttonEnabled: Boolean = true,
    onButtonClick: () -> Unit,
    secondaryButtonText: String? = null,
    onSecondaryButtonClick: (() -> Unit)? = null
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier.fillMaxWidth()
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            modifier = Modifier.size(100.dp),
            tint = MaterialTheme.colorScheme.primary
        )
        Spacer(Modifier.height(32.dp))
        Text(
            text = title,
            style = MaterialTheme.typography.headlineMedium,
            fontWeight = FontWeight.Bold,
            textAlign = TextAlign.Center
        )
        Spacer(Modifier.height(16.dp))
        Text(
            text = description,
            style = MaterialTheme.typography.bodyLarge,
            textAlign = TextAlign.Center,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(48.dp))
        Button(
            onClick = onButtonClick,
            enabled = buttonEnabled,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text(buttonText)
        }
        if (secondaryButtonText != null && onSecondaryButtonClick != null) {
            Spacer(Modifier.height(12.dp))
            TextButton(
                onClick = onSecondaryButtonClick,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text(secondaryButtonText)
            }
        }
    }
}
