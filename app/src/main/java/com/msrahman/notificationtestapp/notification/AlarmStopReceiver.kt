package com.msrahman.notificationtestapp.notification

import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.util.Log

class AlarmStopReceiver : BroadcastReceiver() {

    companion object {
        private const val TAG = "AlarmStopReceiver"
    }

    override fun onReceive(context: Context, intent: Intent) {
        Log.d(TAG, "Stop alarm action received")

        // Stop the alarm service
        AlarmSoundService.stopAlarm(context)
    }
}