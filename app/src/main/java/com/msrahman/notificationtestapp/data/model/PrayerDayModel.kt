package com.msrahman.notificationtestapp.data.model

import com.google.gson.annotations.SerializedName

data class PrayerDayModel(
    @SerializedName("Fajr")
    val fajr: String,

    @SerializedName("Sunrise")
    val sunrise: String,

    @SerializedName("Dhuhr")
    val dhuhr: String,

    @SerializedName("Asr")
    val asr: String,

    @SerializedName("Sunset")
    val sunset: String,

    @SerializedName("Maghrib")
    val maghrib: String,

    @SerializedName("Isha")
    val isha: String,

    @SerializedName("Imsak")
    val imsak: String,

    @SerializedName("Midnight")
    val midnight: String,

    @SerializedName("Firstthird")
    val firstThird: String,

    @SerializedName("Lastthird")
    val lastThird: String,

    @SerializedName("date")
    val date: String,

    @SerializedName("namazEndTime")
    val namazEndTime: NamazEndTime
)

data class NamazEndTime(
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
)