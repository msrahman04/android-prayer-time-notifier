package com.msrahman.notificationtestapp.data.model

import com.google.gson.annotations.SerializedName

data class PrayerTimesByMonthResponse(
    @SerializedName("code")
    val code: Int,

    @SerializedName("status")
    val status: String,

    @SerializedName("data")
    val data: PrayerMonthData
)

data class PrayerMonthData(
    @SerializedName("timings")
    val timings: List<PrayerDayModel>
)


