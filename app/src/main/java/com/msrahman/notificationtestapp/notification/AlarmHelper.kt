package com.msrahman.notificationtestapp.notification

import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.RingtoneManager
import android.os.Build
import androidx.core.app.NotificationCompat
import com.msrahman.notificationtestapp.MainActivity
import com.msrahman.notificationtestapp.R

object AlarmHelper {

    private const val TAG = "AlarmHelper"
    const val CHANNEL_ID = "prayer_alarms"
    const val CHANNEL_NAME = "Prayer Alarms"
    const val CHANNEL_DESCRIPTION = "Loud alarms for prayer times"

    fun createAlarmChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val alarmSound = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
                ?: RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)

            val audioAttributes = AudioAttributes.Builder()
                .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                .setUsage(AudioAttributes.USAGE_ALARM)
                .build()

            val importance = NotificationManager.IMPORTANCE_HIGH
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                importance
            ).apply {
                description = CHANNEL_DESCRIPTION
                enableVibration(true)
                vibrationPattern = longArrayOf(0, 1000, 500, 1000, 500, 1000)
                setSound(alarmSound, audioAttributes)
                setBypassDnd(true) // Allow alarm even in Do Not Disturb
            }

            val notificationManager = context.getSystemService(
                Context.NOTIFICATION_SERVICE
            ) as NotificationManager

            notificationManager.createNotificationChannel(channel)
        }
    }

    fun showAlarm(context: Context, prayerName: String, notificationId: Int) {
        android.util.Log.d("AlarmHelper", "showAlarm called for: $prayerName")

        // Start the alarm sound service (this will play ringtone continuously)
        AlarmSoundService.startAlarm(context, prayerName)

        // Also show a notification
        val notificationManager = context.getSystemService(
            Context.NOTIFICATION_SERVICE
        ) as NotificationManager

        // Intent to open the app
        val openAppIntent = Intent(context, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            context,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent to stop the alarm
        val stopIntent = Intent(context, AlarmStopReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            context,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val notification = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ ALARM: $prayerName Prayer Time!")
            .setContentText("Wake up! It's time for $prayerName prayer")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("⏰ ALARM: It's time for $prayerName prayer!\n\nPlease wake up and prepare for prayer."))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setAutoCancel(true)
            .setVibrate(longArrayOf(0, 1000, 500, 1000, 500, 1000))
            .setOnlyAlertOnce(false)
            .setContentIntent(openAppPendingIntent)
            .addAction(
                R.drawable.ic_launcher_foreground,
                "STOP ALARM",
                stopPendingIntent
            )
            .setFullScreenIntent(openAppPendingIntent, true)
            .build()

        notificationManager.notify(notificationId + 10000, notification)
    }
}