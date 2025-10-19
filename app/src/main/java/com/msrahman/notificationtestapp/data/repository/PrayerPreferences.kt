package com.msrahman.notificationtestapp.data.repository

import android.content.Context
import android.content.SharedPreferences

class PrayerPreferences(context: Context) {

    private val prefs: SharedPreferences = context.getSharedPreferences(
        PREFS_NAME,
        Context.MODE_PRIVATE
    )

    companion object {
        private const val PREFS_NAME = "prayer_settings_prefs"

        // Global notification toggle
        private const val KEY_NOTIFICATIONS_ENABLED = "notifications_enabled"

        // Individual alarm keys
        private const val KEY_FAJR_ALARM = "fajr_alarm_enabled"
        private const val KEY_DHUHR_ALARM = "dhuhr_alarm_enabled"
        private const val KEY_ASR_ALARM = "asr_alarm_enabled"
        private const val KEY_MAGHRIB_ALARM = "maghrib_alarm_enabled"
        private const val KEY_ISHA_ALARM = "isha_alarm_enabled"
    }

    // ========== NOTIFICATION METHODS (GLOBAL) ==========

    fun areNotificationsEnabled(): Boolean {
        return prefs.getBoolean(KEY_NOTIFICATIONS_ENABLED, true) // Default: ON
    }

    fun setNotificationsEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_NOTIFICATIONS_ENABLED, enabled).apply()
    }

    // ========== ALARM METHODS (INDIVIDUAL) ==========

    fun isAlarmEnabled(prayerName: String): Boolean {
        return when (prayerName.lowercase()) {
            "fajr" -> prefs.getBoolean(KEY_FAJR_ALARM, false) // Default: OFF
            "dhuhr" -> prefs.getBoolean(KEY_DHUHR_ALARM, false)
            "asr" -> prefs.getBoolean(KEY_ASR_ALARM, false)
            "maghrib" -> prefs.getBoolean(KEY_MAGHRIB_ALARM, false)
            "isha" -> prefs.getBoolean(KEY_ISHA_ALARM, false)
            else -> false
        }
    }

    fun setAlarmEnabled(prayerName: String, enabled: Boolean) {
        val key = when (prayerName.lowercase()) {
            "fajr" -> KEY_FAJR_ALARM
            "dhuhr" -> KEY_DHUHR_ALARM
            "asr" -> KEY_ASR_ALARM
            "maghrib" -> KEY_MAGHRIB_ALARM
            "isha" -> KEY_ISHA_ALARM
            else -> return
        }
        prefs.edit().putBoolean(key, enabled).apply()
    }

    // ========== BULK OPERATIONS ==========

    fun enableAllAlarms() {
        prefs.edit().apply {
            putBoolean(KEY_FAJR_ALARM, true)
            putBoolean(KEY_DHUHR_ALARM, true)
            putBoolean(KEY_ASR_ALARM, true)
            putBoolean(KEY_MAGHRIB_ALARM, true)
            putBoolean(KEY_ISHA_ALARM, true)
            apply()
        }
    }

    fun disableAllAlarms() {
        prefs.edit().apply {
            putBoolean(KEY_FAJR_ALARM, false)
            putBoolean(KEY_DHUHR_ALARM, false)
            putBoolean(KEY_ASR_ALARM, false)
            putBoolean(KEY_MAGHRIB_ALARM, false)
            putBoolean(KEY_ISHA_ALARM, false)
            apply()
        }
    }

    // Get alarm states for all prayers
    fun getAllAlarmStates(): Map<String, Boolean> {
        return mapOf(
            "Fajr" to isAlarmEnabled("Fajr"),
            "Dhuhr" to isAlarmEnabled("Dhuhr"),
            "Asr" to isAlarmEnabled("Asr"),
            "Maghrib" to isAlarmEnabled("Maghrib"),
            "Isha" to isAlarmEnabled("Isha")
        )
    }
}