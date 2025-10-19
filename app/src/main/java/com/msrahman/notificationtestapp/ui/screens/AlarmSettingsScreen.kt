package com.msrahman.notificationtestapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.msrahman.notificationtestapp.notification.PrayerNotificationManager
import com.msrahman.notificationtestapp.notification.PrayerAlarmManager
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

data class PrayerAlarmState(
    val name: String,
    val displayName: String,
    var alarmEnabled: Boolean
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AlarmSettingsScreen(
    onBackPressed: () -> Unit
) {
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val notificationManager = remember { PrayerNotificationManager(context) }
    val alarmManager = remember { PrayerAlarmManager(context) }
    val preferences = remember { alarmManager.getPreferences() }

    // Global notification toggle state
    var notificationsEnabled by remember {
        mutableStateOf(preferences.areNotificationsEnabled())
    }

    // Individual alarm states for each prayer
    var prayerAlarms by remember {
        mutableStateOf(listOf(
            PrayerAlarmState("Fajr", "Fajr - Dawn Prayer",
                preferences.isAlarmEnabled("Fajr")),
            PrayerAlarmState("Dhuhr", "Dhuhr - Noon Prayer",
                preferences.isAlarmEnabled("Dhuhr")),
            PrayerAlarmState("Asr", "Asr - Afternoon Prayer",
                preferences.isAlarmEnabled("Asr")),
            PrayerAlarmState("Maghrib", "Maghrib - Sunset Prayer",
                preferences.isAlarmEnabled("Maghrib")),
            PrayerAlarmState("Isha", "Isha - Night Prayer",
                preferences.isAlarmEnabled("Isha"))
        ))
    }

    var isUpdating by remember { mutableStateOf(false) }
    var statusMessage by remember { mutableStateOf("") }
    var scheduledCounts by remember { mutableStateOf(Pair(0, 0)) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Prayer Settings") },
                navigationIcon = {
                    IconButton(onClick = onBackPressed) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Back")
                    }
                },
                colors = TopAppBarDefaults.topAppBarColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    titleContentColor = Color.White,
                    navigationIconContentColor = Color.White
                )
            )
        }
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
        ) {
            // Header Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp),
                colors = CardDefaults.cardColors(
                    containerColor = MaterialTheme.colorScheme.primaryContainer
                )
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Default.Settings,
                            contentDescription = null,
                            modifier = Modifier.size(40.dp),
                            tint = MaterialTheme.colorScheme.primary
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "Prayer Reminders",
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "Configure notifications & alarms",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onPrimaryContainer.copy(alpha = 0.7f)
                            )
                        }
                    }

                    if (scheduledCounts.first > 0 || scheduledCounts.second > 0) {
                        Spacer(modifier = Modifier.height(12.dp))
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceEvenly
                        ) {
                            StatChip("📱 ${scheduledCounts.first} Notifications")
                            StatChip("⏰ ${scheduledCounts.second} Alarms")
                        }
                    }
                }
            }

            // Status Message
            if (statusMessage.isNotEmpty()) {
                Card(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 8.dp),
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.secondaryContainer
                    )
                ) {
                    Text(
                        text = statusMessage,
                        modifier = Modifier.padding(12.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }
            }

            // Global Notifications Toggle Card
            Card(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 8.dp),
                shape = RoundedCornerShape(12.dp),
                elevation = CardDefaults.cardElevation(defaultElevation = 4.dp),
                colors = CardDefaults.cardColors(
                    containerColor = if (notificationsEnabled)
                        MaterialTheme.colorScheme.primaryContainer
                    else
                        MaterialTheme.colorScheme.surfaceVariant
                )
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = if (notificationsEnabled)
                                Icons.Default.Notifications
                            else
                                Icons.Default.NotificationsOff,
                            contentDescription = null,
                            modifier = Modifier.size(32.dp),
                            tint = if (notificationsEnabled)
                                MaterialTheme.colorScheme.primary
                            else
                                MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Spacer(modifier = Modifier.width(16.dp))
                        Column {
                            Text(
                                text = "All Notifications",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                fontSize = 18.sp
                            )
                            Text(
                                text = if (notificationsEnabled)
                                    "Gentle reminders for all prayers"
                                else
                                    "Notifications disabled",
                                style = MaterialTheme.typography.bodyMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
                            )
                        }
                    }

                    Switch(
                        checked = notificationsEnabled,
                        onCheckedChange = { enabled ->
                            isUpdating = true
                            statusMessage = if (enabled)
                                "Enabling notifications..."
                            else
                                "Disabling notifications..."

                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    try {
                                        preferences.setNotificationsEnabled(enabled)
                                        val notifResult = notificationManager.schedulePrayerNotifications()
                                        val alarmResult = alarmManager.scheduleAlarms()

                                        Result.success(Pair(
                                            notifResult.getOrDefault(0),
                                            alarmResult.getOrDefault(0)
                                        ))
                                    } catch (e: Exception) {
                                        Result.failure(e)
                                    }
                                }

                                withContext(Dispatchers.Main) {
                                    result.fold(
                                        onSuccess = { counts ->
                                            notificationsEnabled = enabled
                                            scheduledCounts = counts
                                            statusMessage = if (enabled)
                                                "✓ Notifications enabled for all prayers"
                                            else
                                                "✓ Notifications disabled"
                                            isUpdating = false
                                        },
                                        onFailure = { error ->
                                            statusMessage = "Error: ${error.message}"
                                            isUpdating = false
                                        }
                                    )
                                }
                            }
                        },
                        enabled = !isUpdating
                    )
                }
            }

            // Divider with label
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp, vertical = 16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                HorizontalDivider(modifier = Modifier.weight(1f))
                Text(
                    text = "Individual Prayer Alarms",
                    modifier = Modifier.padding(horizontal = 12.dp),
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                )
                HorizontalDivider(modifier = Modifier.weight(1f))
            }

            // Prayer Alarms List
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f)
                    .padding(horizontal = 16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                items(prayerAlarms) { prayer ->
                    PrayerAlarmCard(
                        prayer = prayer,
                        isUpdating = isUpdating,
                        onAlarmToggle = { enabled ->
                            isUpdating = true
                            statusMessage = "Updating ${prayer.name} alarm..."

                            scope.launch {
                                val result = withContext(Dispatchers.IO) {
                                    try {
                                        val alarmResult = alarmManager.updateAlarmForPrayer(prayer.name, enabled)
                                        val notifResult = notificationManager.schedulePrayerNotifications()

                                        Result.success(Pair(
                                            notifResult.getOrDefault(0),
                                            alarmResult.getOrDefault(0)
                                        ))
                                    } catch (e: Exception) {
                                        Result.failure(e)
                                    }
                                }

                                withContext(Dispatchers.Main) {
                                    result.fold(
                                        onSuccess = { counts ->
                                            prayerAlarms = prayerAlarms.map {
                                                if (it.name == prayer.name)
                                                    it.copy(alarmEnabled = enabled)
                                                else
                                                    it
                                            }
                                            scheduledCounts = counts
                                            statusMessage = "✓ ${prayer.name} alarm ${if (enabled) "enabled" else "disabled"}"
                                            isUpdating = false
                                        },
                                        onFailure = { error ->
                                            statusMessage = "Error: ${error.message}"
                                            isUpdating = false
                                        }
                                    )
                                }
                            }
                        }
                    )
                }
            }

            // Quick Actions
            QuickActions(
                isUpdating = isUpdating,
                onEnableAllAlarms = {
                    isUpdating = true
                    statusMessage = "Enabling all alarms..."

                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            try {
                                preferences.enableAllAlarms()
                                val alarmResult = alarmManager.scheduleAlarms()
                                val notifResult = notificationManager.schedulePrayerNotifications()

                                Result.success(Pair(
                                    notifResult.getOrDefault(0),
                                    alarmResult.getOrDefault(0)
                                ))
                            } catch (e: Exception) {
                                Result.failure(e)
                            }
                        }

                        withContext(Dispatchers.Main) {
                            result.fold(
                                onSuccess = { counts ->
                                    prayerAlarms = prayerAlarms.map { it.copy(alarmEnabled = true) }
                                    scheduledCounts = counts
                                    statusMessage = "✓ All alarms enabled"
                                    isUpdating = false
                                },
                                onFailure = { error ->
                                    statusMessage = "Error: ${error.message}"
                                    isUpdating = false
                                }
                            )
                        }
                    }
                },
                onDisableAllAlarms = {
                    isUpdating = true
                    statusMessage = "Disabling all alarms..."

                    scope.launch {
                        val result = withContext(Dispatchers.IO) {
                            try {
                                preferences.disableAllAlarms()
                                val alarmResult = alarmManager.scheduleAlarms()
                                val notifResult = notificationManager.schedulePrayerNotifications()

                                Result.success(Pair(
                                    notifResult.getOrDefault(0),
                                    alarmResult.getOrDefault(0)
                                ))
                            } catch (e: Exception) {
                                Result.failure(e)
                            }
                        }

                        withContext(Dispatchers.Main) {
                            result.fold(
                                onSuccess = { counts ->
                                    prayerAlarms = prayerAlarms.map { it.copy(alarmEnabled = false) }
                                    scheduledCounts = counts
                                    statusMessage = "✓ All alarms disabled"
                                    isUpdating = false
                                },
                                onFailure = { error ->
                                    statusMessage = "Error: ${error.message}"
                                    isUpdating = false
                                }
                            )
                        }
                    }
                }
            )
        }
    }
}

@Composable
fun PrayerAlarmCard(
    prayer: PrayerAlarmState,
    isUpdating: Boolean,
    onAlarmToggle: (Boolean) -> Unit
) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.weight(1f)
            ) {
                Icon(
                    imageVector = Icons.Default.Alarm,
                    contentDescription = null,
                    tint = if (prayer.alarmEnabled)
                        MaterialTheme.colorScheme.error
                    else
                        MaterialTheme.colorScheme.onSurface.copy(alpha = 0.3f),
                    modifier = Modifier.size(28.dp)
                )
                Spacer(modifier = Modifier.width(12.dp))
                Column {
                    Text(
                        text = prayer.name,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        fontSize = 18.sp
                    )
                    Text(
                        text = prayer.displayName,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
                    )
                }
            }

            Switch(
                checked = prayer.alarmEnabled,
                onCheckedChange = onAlarmToggle,
                enabled = !isUpdating
            )
        }
    }
}

@Composable
fun StatChip(text: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        tonalElevation = 4.dp
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Medium
        )
    }
}

@Composable
fun QuickActions(
    isUpdating: Boolean,
    onEnableAllAlarms: () -> Unit,
    onDisableAllAlarms: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text(
            text = "Quick Actions",
            style = MaterialTheme.typography.titleSmall,
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurface.copy(alpha = 0.6f)
        )

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Button(
                onClick = onEnableAllAlarms,
                modifier = Modifier.weight(1f).height(48.dp),
                enabled = !isUpdating,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.AlarmOn, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Enable All Alarms", fontSize = 13.sp)
            }

            OutlinedButton(
                onClick = onDisableAllAlarms,
                modifier = Modifier.weight(1f).height(48.dp),
                enabled = !isUpdating,
                shape = RoundedCornerShape(8.dp),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Icon(Icons.Default.AlarmOff, null, Modifier.size(18.dp))
                Spacer(Modifier.width(6.dp))
                Text("Disable All Alarms", fontSize = 13.sp)
            }
        }
    }
}