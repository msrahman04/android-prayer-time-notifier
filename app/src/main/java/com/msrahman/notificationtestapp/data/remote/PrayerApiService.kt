package com.msrahman.notificationtestapp.data.remote

import com.msrahman.notificationtestapp.data.model.PrayerTimesByMonthResponse
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.GET
import retrofit2.http.POST
import retrofit2.http.Query

interface PrayerApiService {

    /**
     * GET Month wise prayer time
     */
    @GET("get/prayertime/calender")
    suspend fun getPrayerTimesByMonthQuery(
        @Query("latitude") latitude: Double? = null,
        @Query("longitude") longitude: Double? = null,
        @Query("month") month: Int? = 1,
        @Query("year") year: Int? = 2025,
        @Query("method") method: Int? = 1,
        @Query("school") school: Int? = 1,
        @Query("organization") organization: Int? = 3,
    ): Response<PrayerTimesByMonthResponse>

}