package com.msrahman.notificationtestapp.ui.viewmodel


import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.msrahman.notificationtestapp.data.model.PrayerDay
import com.msrahman.notificationtestapp.data.remote.ApiResult
import com.msrahman.notificationtestapp.data.repository.PrayerRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

/**
 * UI State for Prayer Times
 */
sealed class PrayerUiState {
    object Idle : PrayerUiState()
    object Loading : PrayerUiState()
    data class Success(val prayerDays: List<PrayerDay>) : PrayerUiState()
    data class Error(val message: String) : PrayerUiState()
}

class PrayerViewModel(private val context: Context) : ViewModel() {

    private val repository = PrayerRepository(context)
    private val dateFormat = SimpleDateFormat("yyyy-MM-dd", Locale.getDefault())

    private val _uiState = MutableStateFlow<PrayerUiState>(PrayerUiState.Idle)
    val uiState: StateFlow<PrayerUiState> = _uiState.asStateFlow()

    private val _prayerDays = MutableStateFlow<List<PrayerDay>>(emptyList())
    val prayerDays: StateFlow<List<PrayerDay>> = _prayerDays.asStateFlow()

    /**
     * Fetch today's prayer times
     */
    fun fetchTodayPrayerTimes(latitude: Double? = null, longitude: Double? = null) {
        viewModelScope.launch {
            _uiState.value = PrayerUiState.Loading

            when (val result = repository.fetchTodayPrayerTimes(latitude, longitude)) {
                is ApiResult.Success -> {
                    _prayerDays.value = result.data
                    _uiState.value = PrayerUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = PrayerUiState.Error(
                        result.exception.message ?: "Unknown error occurred"
                    )
                }
                is ApiResult.Loading -> {
                    _uiState.value = PrayerUiState.Loading
                }
            }
        }
    }

    /**
     * Fetch prayer times for a specific date
     */
    fun fetchPrayerTimesByDate(
        date: String,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        viewModelScope.launch {
            _uiState.value = PrayerUiState.Loading

            when (val result = repository.fetchPrayerTimesByDate(date, latitude, longitude)) {
                is ApiResult.Success -> {
                    _prayerDays.value = result.data
                    _uiState.value = PrayerUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = PrayerUiState.Error(
                        result.exception.message ?: "Unknown error occurred"
                    )
                }
                is ApiResult.Loading -> {
                    _uiState.value = PrayerUiState.Loading
                }
            }
        }
    }

    /**
     * Fetch prayer times for next N days
     */
    fun fetchPrayerTimesForNextDays(
        days: Int = 30,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        viewModelScope.launch {
            _uiState.value = PrayerUiState.Loading

            when (val result = repository.fetchPrayerTimesForNextDays(days, latitude, longitude)) {
                is ApiResult.Success -> {
                    _prayerDays.value = result.data
                    _uiState.value = PrayerUiState.Success(result.data)
                }
                is ApiResult.Error -> {
                    _uiState.value = PrayerUiState.Error(
                        result.exception.message ?: "Unknown error occurred"
                    )
                }
                is ApiResult.Loading -> {
                    _uiState.value = PrayerUiState.Loading
                }
            }
        }
    }

    /**
     * Fetch and cache prayer times (with fallback to local)
     */
    fun fetchAndCachePrayerTimes(
        days: Int = 30,
        latitude: Double? = null,
        longitude: Double? = null
    ) {
        viewModelScope.launch {
            _uiState.value = PrayerUiState.Loading

            val prayerDays = repository.fetchAndCachePrayerTimes(days, latitude, longitude)

            if (prayerDays.isNotEmpty()) {
                _prayerDays.value = prayerDays
                _uiState.value = PrayerUiState.Success(prayerDays)
            } else {
                _uiState.value = PrayerUiState.Error("No prayer times available")
            }
        }
    }

    /**
     * Load local prayer times (fallback)
     */
    fun loadLocalPrayerTimes() {
        viewModelScope.launch {
            _uiState.value = PrayerUiState.Loading

            val prayerDays = repository.loadPrayerTimes()

            if (prayerDays.isNotEmpty()) {
                _prayerDays.value = prayerDays
                _uiState.value = PrayerUiState.Success(prayerDays)
            } else {
                _uiState.value = PrayerUiState.Error("No local prayer times available")
            }
        }
    }

    /**
     * Reset state
     */
    fun resetState() {
        _uiState.value = PrayerUiState.Idle
    }
}