package com.msrahman.notificationtestapp.data.model

import com.google.gson.annotations.SerializedName

data class PrayerDay(
    @SerializedName("date")
    val date: String,

    @SerializedName("Fajr")
    val fajr: String,

    @SerializedName("Dhuhr")
    val dhuhr: String,

    @SerializedName("Asr")
    val asr: String,

    @SerializedName("Maghrib")
    val maghrib: String,

    @SerializedName("Isha")
    val isha: String
) {
    /**
     * Returns a map of prayer names to their times
     */
    fun getPrayers(): Map<String, String> {
        return mapOf(
            "Fajr" to fajr,
            "Dhuhr" to dhuhr,
            "Asr" to asr,
            "Maghrib" to maghrib,
            "Isha" to isha
        )
    }
}