package com.msrahman.notificationtestapp.notification

import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import android.util.Log
import com.msrahman.notificationtestapp.data.model.PrayerDay
import com.msrahman.notificationtestapp.data.repository.PrayerRepository
import com.msrahman.notificationtestapp.data.repository.PrayerPreferences
import java.text.SimpleDateFormat
import java.util.*

class PrayerAlarmManager(private val context: Context) {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
    private val repository = PrayerRepository(context)
    private val preferences = PrayerPreferences(context)
    private var alarmId = 2000

    companion object {
        private const val TAG = "PrayerAlarmManager"
    }

    fun scheduleAlarms(): Result<Int> {
        return try {
            // Create alarm channel
            AlarmHelper.createAlarmChannel(context)

            // Cancel existing alarms
            cancelAllAlarms()

            // Reset ID
            alarmId = 2000

            // Load prayer times
            val prayerDays = repository.loadPrayerTimes()

            if (prayerDays.isEmpty()) {
                return Result.failure(Exception("No prayer times found in JSON"))
            }

            var alarmCount = 0

            // Schedule alarms for each day
            for (prayerDay in prayerDays) {
                val prayers = prayerDay.getPrayers()

                for ((prayerName, prayerTime) in prayers) {
                    // Only schedule if alarm is enabled for this prayer
                    if (preferences.isAlarmEnabled(prayerName)) {
                        val dateTime = parseDateTime(prayerDay.date, prayerTime)

                        // Only schedule future alarms
                        if (dateTime.after(Date())) {
                            scheduleAlarm(prayerName, dateTime, alarmId)
                            alarmCount++
                            alarmId++
                        }
                    }
                }
            }

            Log.d(TAG, "Successfully scheduled $alarmCount prayer alarms")
            Result.success(alarmCount)

        } catch (e: Exception) {
            Log.e(TAG, "Error scheduling alarms", e)
            Result.failure(e)
        }
    }

    private fun scheduleAlarm(prayerName: String, dateTime: Date, id: Int) {
        val intent = Intent(context, PrayerAlarmReceiver2::class.java).apply {
            putExtra(PrayerAlarmReceiver2.EXTRA_PRAYER_NAME, prayerName)
            putExtra(PrayerAlarmReceiver2.EXTRA_NOTIFICATION_ID, id)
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

        Log.d(TAG, "Scheduled alarm for $prayerName at ${formatDate(dateTime)}")
    }

    fun cancelAllAlarms() {
        // Cancel alarms from 2000 to 2999
        for (i in 2000..2999) {
            val intent = Intent(context, PrayerAlarmReceiver2::class.java)
            val pendingIntent = PendingIntent.getBroadcast(
                context,
                i,
                intent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )
            alarmManager.cancel(pendingIntent)
            pendingIntent.cancel()
        }

        Log.d(TAG, "All alarms cancelled")
    }

    fun updateAlarmForPrayer(prayerName: String, enabled: Boolean): Result<Int> {
        preferences.setAlarmEnabled(prayerName, enabled)
        Log.d(TAG, "Alarm for $prayerName set to: $enabled")

        // Reschedule all alarms
        return scheduleAlarms()
    }

    fun getPreferences(): PrayerPreferences = preferences

    private fun parseDateTime(date: String, time: String): Date {
        val dateTimeString = "$date $time"
        val format = SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault())
        return format.parse(dateTimeString) ?: Date()
    }

    private fun formatDate(date: Date): String {
        return SimpleDateFormat("yyyy-MM-dd HH:mm", Locale.getDefault()).format(date)
    }
}