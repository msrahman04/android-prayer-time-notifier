package com.msrahman.notificationtestapp.data.repository

import android.content.Context
import android.os.Build
import android.util.Log
import androidx.annotation.RequiresApi
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import com.msrahman.notificationtestapp.R
import com.msrahman.notificationtestapp.data.model.PrayerDay
import com.msrahman.notificationtestapp.data.model.PrayerDayModel
import com.msrahman.notificationtestapp.data.remote.ApiResult
import com.msrahman.notificationtestapp.data.remote.RetrofitClient
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.InputStreamReader
import java.text.SimpleDateFormat
import java.util.*

class PrayerRepository(private val context: Context) {

    private val apiService = RetrofitClient.prayerApiService
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    companion object {
        private const val TAG = "PrayerRepository"
    }

    /**
     * Load prayer times from local JSON file (fallback)
     */
    fun loadPrayerTimes(): List<PrayerDay> {
        return try {
            val inputStream = context.resources.openRawResource(R.raw.pray)
            val reader = InputStreamReader(inputStream)
            val type = object : TypeToken<List<PrayerDay>>() {}.type
            val prayerDays: List<PrayerDay> = Gson().fromJson(reader, type)
            reader.close()
            prayerDays
        } catch (e: Exception) {
            Log.e(TAG, "Error loading local prayer times", e)
            emptyList()
        }
    }

    /**
     * Fetch prayer times for a current month from API
     */
    suspend fun fetchPrayerTimesByMonth(
        latitude: Double? = null,
        longitude: Double? = null
    ): ApiResult<List<PrayerDayModel>> = withContext(Dispatchers.IO) {
        try {
            val calendar = Calendar.getInstance()
            val month = calendar.get(Calendar.MONTH) + 1 // Month is 0-based, so add 1
            val year = calendar.get(Calendar.YEAR)

            val response = apiService.getPrayerTimesByMonthQuery(
                latitude,
                longitude,
                month,
                year
            )

            if (response.isSuccessful) {
                val body = response.body()
                if (body != null) {
                    val prayerDays = body.data.timings ?: emptyList()
                    Log.d(TAG, "Fetched ${prayerDays.size} prayer times ")
                    ApiResult.Success(prayerDays)
                } else {
                    val errorMsg =  "Unknown error"
                    Log.e(TAG, "API returned error: $errorMsg")
                    ApiResult.Error(Exception(errorMsg))
                }
            } else {
                val errorMsg = "HTTP ${response.code()}: ${response.message()}"
                Log.e(TAG, errorMsg)
                ApiResult.Error(Exception(errorMsg))
            }
        } catch (e: Exception) {
            Log.e(TAG, "Error fetching prayer times", e)
            ApiResult.Error(e)
        }
    }


}