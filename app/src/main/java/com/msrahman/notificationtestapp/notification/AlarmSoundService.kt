package com.msrahman.notificationtestapp.notification

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.Service
import android.content.Context
import android.content.Intent
import android.media.AudioAttributes
import android.media.AudioManager
import android.media.Ringtone
import android.media.RingtoneManager
import android.os.Build
import android.os.IBinder
import android.os.VibrationEffect
import android.os.Vibrator
import android.util.Log
import androidx.core.app.NotificationCompat
import com.msrahman.notificationtestapp.MainActivity
import com.msrahman.notificationtestapp.R

class AlarmSoundService : Service() {

    private var ringtone: Ringtone? = null
    private var vibrator: Vibrator? = null
    private var audioManager: AudioManager? = null

    companion object {
        private const val TAG = "AlarmSoundService"
        private const val NOTIFICATION_ID = 9999
        private const val CHANNEL_ID = "alarm_sound_channel"
        const val EXTRA_PRAYER_NAME = "prayer_name"
        const val ACTION_STOP_ALARM = "com.msrahman.notificationtestapp.STOP_ALARM"

        fun startAlarm(context: Context, prayerName: String) {
            val intent = Intent(context, AlarmSoundService::class.java).apply {
                putExtra(EXTRA_PRAYER_NAME, prayerName)
            }
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                context.startForegroundService(intent)
            } else {
                context.startService(intent)
            }
            Log.d(TAG, "Starting alarm service for: $prayerName")
        }

        fun stopAlarm(context: Context) {
            val intent = Intent(context, AlarmSoundService::class.java).apply {
                action = ACTION_STOP_ALARM
            }
            context.startService(intent)
            Log.d(TAG, "Stopping alarm service")
        }
    }

    override fun onCreate() {
        super.onCreate()
        Log.d(TAG, "Service created")
        createNotificationChannel()
        vibrator = getSystemService(Context.VIBRATOR_SERVICE) as Vibrator
        audioManager = getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    override fun onStartCommand(intent: Intent?, flags: Int, startId: Int): Int {
        Log.d(TAG, "onStartCommand called with action: ${intent?.action}")

        if (intent?.action == ACTION_STOP_ALARM) {
            Log.d(TAG, "Stop action received")
            stopAlarmSound()
            stopSelf()
            return START_NOT_STICKY
        }

        val prayerName = intent?.getStringExtra(EXTRA_PRAYER_NAME) ?: "Prayer"
        Log.d(TAG, "Starting alarm for: $prayerName")

        // Start foreground service with notification
        val notification = createNotification(prayerName)
        startForeground(NOTIFICATION_ID, notification)

        // Start playing alarm sound
        startAlarmSound()

        return START_STICKY
    }

    private fun createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                "Alarm Sound Service",
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = "Keeps alarm sound playing"
                setSound(null, null) // No sound from notification itself
                enableVibration(false) // We handle vibration manually
            }

            val notificationManager = getSystemService(NotificationManager::class.java)
            notificationManager.createNotificationChannel(channel)
            Log.d(TAG, "Notification channel created")
        }
    }

    private fun createNotification(prayerName: String): Notification {
        // Intent to open the app
        val openAppIntent = Intent(this, MainActivity::class.java).apply {
            flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
        }
        val openAppPendingIntent = PendingIntent.getActivity(
            this,
            0,
            openAppIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        // Intent to stop the alarm
        val stopIntent = Intent(this, AlarmStopReceiver::class.java)
        val stopPendingIntent = PendingIntent.getBroadcast(
            this,
            0,
            stopIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        return NotificationCompat.Builder(this, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_launcher_foreground)
            .setContentTitle("⏰ $prayerName Prayer Alarm")
            .setContentText("Alarm is ringing... Tap STOP ALARM to dismiss")
            .setStyle(NotificationCompat.BigTextStyle()
                .bigText("⏰ $prayerName Prayer Time!\n\nAlarm is ringing. Press STOP ALARM button to dismiss."))
            .setPriority(NotificationCompat.PRIORITY_MAX)
            .setCategory(NotificationCompat.CATEGORY_ALARM)
            .setOngoing(true)
            .setAutoCancel(false)
            .setContentIntent(openAppPendingIntent)
            .addAction(
                android.R.drawable.ic_delete,
                "STOP ALARM",
                stopPendingIntent
            )
            .setFullScreenIntent(openAppPendingIntent, true)
            .build()
    }

    private fun startAlarmSound() {
        try {
            Log.d(TAG, "Starting alarm sound...")

            // Set audio stream to maximum volume
            val maxVolume = audioManager?.getStreamMaxVolume(AudioManager.STREAM_ALARM) ?: 0
            audioManager?.setStreamVolume(AudioManager.STREAM_ALARM, maxVolume, 0)
            Log.d(TAG, "Set volume to maximum: $maxVolume")

            // Get alarm sound URI - try multiple sources
            var alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_ALARM)
            if (alarmUri == null) {
                Log.w(TAG, "No alarm URI found, trying ringtone")
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_RINGTONE)
            }
            if (alarmUri == null) {
                Log.w(TAG, "No ringtone URI found, trying notification")
                alarmUri = RingtoneManager.getDefaultUri(RingtoneManager.TYPE_NOTIFICATION)
            }

            if (alarmUri == null) {
                Log.e(TAG, "No sound URI available!")
                return
            }

            Log.d(TAG, "Using sound URI: $alarmUri")

            // Create and configure ringtone
            ringtone = RingtoneManager.getRingtone(applicationContext, alarmUri)

            if (ringtone == null) {
                Log.e(TAG, "Failed to create Ringtone object!")
                return
            }

            // Configure ringtone for Android P+
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
                ringtone?.isLooping = true
                ringtone?.volume = 1.0f
                Log.d(TAG, "Set looping and volume for Android P+")
            }

            // Set audio attributes for alarm (Lollipop+)
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.LOLLIPOP) {
                val audioAttributes = AudioAttributes.Builder()
                    .setUsage(AudioAttributes.USAGE_ALARM)
                    .setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setFlags(AudioAttributes.FLAG_AUDIBILITY_ENFORCED)
                    .build()

                ringtone?.audioAttributes = audioAttributes
                Log.d(TAG, "Set audio attributes for alarm")
            }

            // Play the ringtone
            if (ringtone?.isPlaying == false) {
                ringtone?.play()
                Log.d(TAG, "✅ Ringtone.play() called successfully!")

                // Verify it's actually playing
                if (ringtone?.isPlaying == true) {
                    Log.d(TAG, "✅ Ringtone IS PLAYING!")
                } else {
                    Log.e(TAG, "❌ Ringtone is NOT playing after play() call!")
                }
            } else {
                Log.w(TAG, "Ringtone was already playing")
            }

            // Start vibration
            startVibration()

        } catch (e: Exception) {
            Log.e(TAG, "❌ Error starting alarm sound: ${e.message}", e)
            e.printStackTrace()
        }
    }

    private fun startVibration() {
        try {
            val pattern = longArrayOf(0, 1000, 500, 1000, 500, 1000)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                val effect = VibrationEffect.createWaveform(pattern, 0) // 0 = repeat
                vibrator?.vibrate(effect)
                Log.d(TAG, "✅ Vibration started (Android O+)")
            } else {
                @Suppress("DEPRECATION")
                vibrator?.vibrate(pattern, 0) // 0 = repeat
                Log.d(TAG, "✅ Vibration started (Legacy)")
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error starting vibration: ${e.message}", e)
        }
    }

    private fun stopAlarmSound() {
        try {
            Log.d(TAG, "Stopping alarm sound...")

            if (ringtone?.isPlaying == true) {
                ringtone?.stop()
                Log.d(TAG, "✅ Ringtone stopped")
            } else {
                Log.w(TAG, "Ringtone was not playing")
            }

            vibrator?.cancel()
            Log.d(TAG, "✅ Vibration cancelled")

        } catch (e: Exception) {
            Log.e(TAG, "Error stopping alarm sound: ${e.message}", e)
        }
    }

    override fun onDestroy() {
        super.onDestroy()
        Log.d(TAG, "Service destroyed")
        stopAlarmSound()
    }

    override fun onBind(intent: Intent?): IBinder? = null
}
