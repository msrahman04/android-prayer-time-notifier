package com.msrahman.notificationtestapp.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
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
import com.msrahman.notificationtestapp.notification.AlarmHelper
import com.msrahman.notificationtestapp.notification.PrayerNotificationManager
import com.msrahman.notificationtestapp.notification.PrayerAlarmManager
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
    var notificationCount by remember { mutableIntStateOf(0) }
    var alarmCount by remember { mutableIntStateOf(0) }
    var hasError by remember { mutableStateOf(false) }
    var showAlarmSettings by remember { mutableStateOf(false) }

    // Show alarm settings screen if requested
    if (showAlarmSettings) {
        AlarmSettingsScreen(
            onBackPressed = {
                showAlarmSettings = false
                // Refresh counts when coming back
                refreshCounts(
                    context = context,
                    scope = scope,
                    onResult = { notifCount, alarmCnt ->
                        notificationCount = notifCount
                        alarmCount = alarmCnt
                    }
                )
            }
        )
        return
    }

    // Permission launcher for Android 13+
    val permissionLauncher = rememberLauncherForActivityResult(
        ActivityResultContracts.RequestPermission()
    ) { isGranted ->
        if (isGranted) {
            scheduleAll(
                context = context,
                scope = scope,
                onStart = {
                    isScheduling = true
                    statusMessage = "Scheduling prayer reminders..."
                    hasError = false
                },
                onSuccess = { notifCount, alarmCnt ->
                    isScheduling = false
                    notificationCount = notifCount
                    alarmCount = alarmCnt
                    statusMessage = "All prayer reminders scheduled successfully!"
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
            scheduleAll(
                context = context,
                scope = scope,
                onStart = {
                    isScheduling = true
                    statusMessage = "Initializing..."
                    hasError = false
                },
                onSuccess = { notifCount, alarmCnt ->
                    isScheduling = false
                    notificationCount = notifCount
                    alarmCount = alarmCnt
                    statusMessage = "All prayer reminders scheduled successfully!"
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

            // Scheduled counts (notifications + alarms)
            if ((notificationCount > 0 || alarmCount > 0) && !hasError) {
                Spacer(modifier = Modifier.height(16.dp))
                Card(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer
                    )
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(16.dp),
                        horizontalArrangement = Arrangement.SpaceEvenly
                    ) {
                        // Notifications count
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Notifications,
                                contentDescription = "Notifications",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Notifications",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "$notificationCount",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }

                        // Divider
                        Divider(
                            modifier = Modifier
                                .height(60.dp)
                                .width(1.dp),
                            color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.3f)
                        )

                        // Alarms count
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = Icons.Default.Alarm,
                                contentDescription = "Alarms",
                                tint = MaterialTheme.colorScheme.error,
                                modifier = Modifier.size(24.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = "Alarms",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                            Text(
                                text = "$alarmCount",
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }

            // Add this button after the "Cancel All Reminders" OutlinedButton

            Spacer(modifier = Modifier.height(24.dp))

// Test Alarm Button (for debugging)
            Button(
                onClick = {
                    // Test the alarm immediately
                    AlarmHelper.showAlarm(context, "Fajr", 9999)
                    statusMessage = "🔊 Test alarm triggered! Check if sound is playing..."
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(56.dp),
                shape = RoundedCornerShape(12.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.tertiary
                )
            ) {
                Icon(
                    imageVector = Icons.Default.VolumeUp,
                    contentDescription = null,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text("🔊 TEST ALARM NOW", fontSize = 16.sp)
            }

            Spacer(modifier = Modifier.height(32.dp))

            // Action buttons
            if (!isScheduling) {
                // Alarm Settings Button (New!)
                Button(
                    onClick = { showAlarmSettings = true },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(56.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.error
                    )
                ) {
                    Icon(
                        imageVector = Icons.Default.Alarm,
                        contentDescription = null,
                        modifier = Modifier.size(24.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Alarm Settings", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Reschedule button
                Button(
                    onClick = {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            permissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                        } else {
                            scheduleAll(
                                context = context,
                                scope = scope,
                                onStart = {
                                    isScheduling = true
                                    statusMessage = "Rescheduling..."
                                    hasError = false
                                },
                                onSuccess = { notifCount, alarmCnt ->
                                    isScheduling = false
                                    notificationCount = notifCount
                                    alarmCount = alarmCnt
                                    statusMessage = "All prayer reminders rescheduled successfully!"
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
                    Text("Reschedule All", fontSize = 16.sp)
                }

                Spacer(modifier = Modifier.height(12.dp))

                // Cancel button
                OutlinedButton(
                    onClick = {
                        scope.launch {
                            withContext(Dispatchers.IO) {
                                val notificationManager = PrayerNotificationManager(context)
                                val alarmManager = PrayerAlarmManager(context)
                                notificationManager.cancelAllNotifications()
                                alarmManager.cancelAllAlarms()
                            }
                            withContext(Dispatchers.Main) {
                                notificationCount = 0
                                alarmCount = 0
                                statusMessage = "All reminders cancelled"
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
                    Text("Cancel All Reminders", fontSize = 16.sp)
                }
            }
        }
    }
}

private fun scheduleAll(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    onStart: () -> Unit,
    onSuccess: (Int, Int) -> Unit,
    onError: (Exception) -> Unit
) {
    onStart()

    scope.launch {
        val result = withContext(Dispatchers.IO) {
            try {
                val notificationManager = PrayerNotificationManager(context)
                val alarmManager = PrayerAlarmManager(context)

                val notifResult = notificationManager.schedulePrayerNotifications()
                val alarmResult = alarmManager.scheduleAlarms()

                val notifCount = notifResult.getOrDefault(0)
                val alarmCnt = alarmResult.getOrDefault(0)

                Result.success(Pair(notifCount, alarmCnt))
            } catch (e: Exception) {
                Result.failure(e)
            }
        }

        withContext(Dispatchers.Main) {
            result.fold(
                onSuccess = { (notifCount, alarmCnt) -> onSuccess(notifCount, alarmCnt) },
                onFailure = { error -> onError(error as Exception) }
            )
        }
    }
}

private fun refreshCounts(
    context: android.content.Context,
    scope: kotlinx.coroutines.CoroutineScope,
    onResult: (Int, Int) -> Unit
) {
    scope.launch {
        val result = withContext(Dispatchers.IO) {
            try {
                val notificationManager = PrayerNotificationManager(context)
                val alarmManager = PrayerAlarmManager(context)

                val notifResult = notificationManager.schedulePrayerNotifications()
                val alarmResult = alarmManager.scheduleAlarms()

                val notifCount = notifResult.getOrDefault(0)
                val alarmCnt = alarmResult.getOrDefault(0)

                Pair(notifCount, alarmCnt)
            } catch (e: Exception) {
                Pair(0, 0)
            }
        }

        withContext(Dispatchers.Main) {
            onResult(result.first, result.second)
        }
    }
}