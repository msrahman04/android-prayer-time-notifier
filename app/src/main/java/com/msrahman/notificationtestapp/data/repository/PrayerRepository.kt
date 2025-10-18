package com.msrahman.notificationtestapp.data.repository

import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.msrahman.notificationtestapp.R
import com.msrahman.notificationtestapp.data.model.PrayerDay
import java.io.InputStreamReader

class PrayerRepository(private val context: Context) {

    fun loadPrayerTimes(): List<PrayerDay> {
        return try {
            val inputStream = context.resources.openRawResource(R.raw.pray)
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<PrayerDay>>() {}.type
            val prayerDays: List<PrayerDay> = Gson().fromJson(reader, type)
            reader.close()
            prayerDays
        } catch (e: Exception) {
            e.printStackTrace()
            emptyList()
        }
    }
}