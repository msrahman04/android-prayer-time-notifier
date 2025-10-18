package com.msrahman.notificationtestapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.msrahman.notificationtestapp.notification.PrayerNotificationManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PrayerSchedulerScreen() {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()

    var isScheduling by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var scheduledCount by remember { mutableIntStateOf(0) }
    var hasError by remember { mutableStateOf(false) }

    // Permission launcher for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scheduleNotifications(
                context = context,
                scope = scope,
                onStart = {
                    isScheduling = true
                    statusMessage = "Scheduling prayer notifications..."
                    hasError = false
                },
                onSuccess = { count ->
                    isScheduling = false
                    scheduledCount = count
                    statusMessage = "All prayer notifications scheduled successfully!"
                },
                onError = { error ->
                    isScheduling = false
                    hasError = true
                    statusMessage = "Error: ${error.message}"
                }
            )
        } else {
            statusMessage = "Permission denied. Cannot schedule notifications."
            hasError = true
        }
    }

    // Schedule notifications on first launch
    LaunchedEffect(Unit) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
        } else {
            scheduleNotifications(
                context = context,
                scope = scope,
                onStart = {
                    isScheduling = true
                    statusMessage = "Initializing..."
                    hasError = false
                },
                onSuccess = { count ->
                    isScheduling = false
                    scheduledCount = count
                    statusMessage = "All prayer notifications scheduled successfully!"
                },
                onError = { error ->
                    isScheduling = false
                    hasError = true
                    statusMessage = "Error: ${error.message}"
                }
            )
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prayer Notifications") },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            // Icon
            Icon(
                imageVector = Icons.Default.Notifications,
                contentDescription = "Notifications",
                modifier = Modifier.size(100.dp),
                tint = MaterialTheme.colorScheme.primary
            )

            Spacer(modifier = Modifier.height(32.dp))

            // Loading indicator
            if (isScheduling) {
                CircularProgressIndicator(
                    modifier = Modifier.size(48.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
            }

            // Status card
            Card(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(12.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (hasError)
                        MaterialTheme.colorScheme.errorContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = statusMessage,
                        style = MaterialTheme.typography.bodyLarge,
                        textAlign = TextAlign.Center,
                        fontWeight = FontWeight.Medium
                    )
                }
            }

            // Scheduled count
            if (scheduledCount > 0 && !hasError) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Scheduled Notifications",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "$scheduledCount",
                            style = MaterialTheme.typography.headlineLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action buttons
            if (!isScheduling) {
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            scheduleNotifications(
                                context = context,
                                scope = scope,
                                onStart = {
                                    isScheduling = true
                                    statusMessage = "Rescheduling notifications..."
                                    hasError = false
                                },
                                onSuccess = { count ->
                                    isScheduling = false
                                    scheduledCount = count
                                    statusMessage = "All prayer notifications rescheduled successfully!"
                                },
                                onError = { error ->
                                    isScheduling = false
                                    hasError = true
                                    statusMessage = "Error: ${error.message}"
                                }
                            )
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Refresh,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Reschedule Notifications", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                OutlinedButton(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val manager = PrayerNotificationManager(context)
                                manager.cancelAllNotifications()
                            }
                            withContext(Dispatchers.Main) {
                                scheduledCount = 0
                                statusMessage = "All notifications cancelled"
                                hasError = false
                            }
                        }
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.outlinedButtonColors(
                        contentColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Cancel,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Cancel All Notifications", fontSize = 16.sp)
                }
            }
        }
    }
}

private fun scheduleNotifications(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    onStart: () -> Unit,
    onSuccess: (Int) -> Unit,
    onError: (Exception) -> Unit
) {
    onStart()

    scope.launch {
        val result = withContext(Dispatchers.IO) {
            val manager = PrayerNotificationManager(context)
            manager.schedulePrayerNotifications()
        }

        withContext(Dispatchers.Main) {
            result.fold(
                onSuccess = { count -> onSuccess(count) },
                onFailure = { error -> onError(error as Exception) }
            )
        }
    }
}