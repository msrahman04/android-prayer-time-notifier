package com.msrahman.notificationtestapp.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.msrahman.notificationtestapp.data.model.PrayerDay
import com.msrahman.notificationtestapp.data.repository.PrayerRepository
import java.text.SimpleDateFormat
import java.util.*

class PrayerNotificationManager(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val repository = PrayerRepository(context)
    private var notificationId = 1000

    companion object {
        private const val TAG = "PrayerNotificationMgr"
    }

    fun schedulePrayerNotifications(): Result<Int> {
        return try {
            // Create notification channel
            NotificationHelper.createNotificationChannel(context)

            // Cancel existing alarms
            cancelAllNotifications()

            // Reset notification ID
            notificationId = 1000

            // Load prayer times from JSON
            val prayerDays = repository.loadPrayerTimes()

            if (prayerDays.isEmpty()) {
                return Result.failure(Exception("No prayer times found in JSON"))
            }

            var scheduledCount = 0

            // Schedule notifications for each day
            for (prayerDay in prayerDays) {
                val prayers = prayerDay.getPrayers()

                for ((prayerName, prayerTime) in prayers) {
                    val dateTime = parseDateTime(prayerDay.date, prayerTime)

                    // Only schedule future notifications
                    if (dateTime.after(Date())) {
                        scheduleNotification(prayerName, dateTime, notificationId)
                        scheduledCount++
                        notificationId++
                    }
                }
            }

            Log.d(TAG, "Successfully scheduled $scheduledCount notifications for ${prayerDays.size} days")
            Result.success(scheduledCount)

        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling notifications", e)
            Result.failure(e)
        }
    }

    private fun scheduleNotification(prayerName: String, dateTime: Date, id: Int) {
        val intent = Intent(context, PrayerAlarmReceiver::class.java).apply {
            putExtra(PrayerAlarmReceiver.EXTRA_PRAYER_NAME, prayerName)
            putExtra(PrayerAlarmReceiver.EXTRA_NOTIFICATION_ID, id)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val triggerTime = dateTime.time

        // Schedule exact alarm
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setExactAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        } else {
            alarmManager.setExact(
                AlarmManager.RTC_WAKEUP,
                triggerTime,
                pendingIntent
            )
        }

        Log.d(TAG, "Scheduled $prayerName for ${SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(dateTime)}")
    }

    fun cancelAllNotifications() {
        // Cancel all alarms from 1000 to 2000 (max possible)
        for (i in 1000..2000) {
            val intent = Intent(context, PrayerAlarmReceiver::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                i,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        Log.d(TAG, "All notifications cancelled")
    }

    private fun parseDateTime(date: String, time: String): Date {
        val dateTimeString = "$date $time"
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return format.parse(dateTimeString) ?: Date()
    }
}