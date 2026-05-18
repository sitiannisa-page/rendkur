package com.runtracker.ui.screens.tracker

import android.content.Context
import android.content.Intent
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.google.android.gms.maps.model.LatLng
import com.google.gson.Gson
import com.runtracker.data.model.LocationPoint
import com.runtracker.data.model.RunSession
import com.runtracker.data.model.TrackingState
import com.runtracker.data.repository.RunRepository
import com.runtracker.service.LocationTrackingService
import dagger.hilt.android.lifecycle.HiltViewModel
import io.appwrite.ID
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject
import kotlin.math.*

@HiltViewModel
class TrackingViewModel @Inject constructor(
    private val runRepository: RunRepository
) : ViewModel() {

    private val _trackingState = MutableStateFlow(TrackingState())
    val trackingState: StateFlow<TrackingState> = _trackingState

    private val _saveResult = MutableStateFlow<SaveResult>(SaveResult.Idle)
    val saveResult: StateFlow<SaveResult> = _saveResult

    private var timerJob: Job? = null
    private val gson = Gson()

    // Observasi lokasi dari Service
    init {
        viewModelScope.launch {
            LocationTrackingService.locationFlow.collect { point ->
                if (point != null && _trackingState.value.isTracking && !_trackingState.value.isPaused) {
                    onNewLocation(point)
                }
            }
        }
    }

    fun startTracking(context: Context) {
        _trackingState.update { it.copy(isTracking = true, isPaused = false) }
        startTimer()
        // Start foreground service
        val intent = Intent(context, LocationTrackingService::class.java).apply {
            action = LocationTrackingService.ACTION_START
        }
        context.startForegroundService(intent)
    }

    fun pauseTracking() {
        _trackingState.update { it.copy(isPaused = true) }
        timerJob?.cancel()
    }

    fun resumeTracking() {
        _trackingState.update { it.copy(isPaused = false) }
        startTimer()
    }

    fun stopTracking(context: Context) {
        timerJob?.cancel()
        _trackingState.update { it.copy(isTracking = false, isPaused = false) }
        // Stop service
        val intent = Intent(context, LocationTrackingService::class.java).apply {
            action = LocationTrackingService.ACTION_STOP
        }
        context.startService(intent)
    }

    fun saveRun(userId: String) {
        val state = _trackingState.value
        if (state.distanceMeters < 100) { // Minimal 100 meter
            _saveResult.value = SaveResult.Error("Jarak terlalu pendek untuk disimpan")
            return
        }

        viewModelScope.launch {
            _saveResult.value = SaveResult.Loading

            val routeJson = gson.toJson(
                state.routePoints.map { mapOf("lat" to it.latitude, "lng" to it.longitude) }
            )

            val session = RunSession(
                id = ID.unique(),
                userId = userId,
                title = generateRunTitle(),
                startTime = System.currentTimeMillis() - (state.durationSeconds * 1000),
                endTime = System.currentTimeMillis(),
                durationSeconds = state.durationSeconds,
                distanceMeters = state.distanceMeters,
                avgPaceMinPerKm = state.currentPaceMinPerKm,
                avgSpeedKmh = state.currentSpeedKmh,
                calories = state.calories,
                routePoints = routeJson
            )

            runRepository.saveRun(session).fold(
                onSuccess = {
                    _saveResult.value = SaveResult.Success
                    resetTracking()
                },
                onFailure = { e ->
                    _saveResult.value = SaveResult.Error(e.message ?: "Gagal menyimpan")
                }
            )
        }
    }

    fun resetTracking() {
        _trackingState.value = TrackingState()
        _saveResult.value = SaveResult.Idle
    }

    private fun onNewLocation(point: LocationPoint) {
        val current = _trackingState.value
        val newPoints = current.routePoints + point

        // Hitung jarak tambahan dari titik sebelumnya
        val addedDistance = if (current.routePoints.isNotEmpty()) {
            calculateDistance(current.routePoints.last(), point)
        } else 0.0

        val newDistance = current.distanceMeters + addedDistance
        val speedKmh = point.speedMs * 3.6
        val paceMinPerKm = if (speedKmh > 0.5) 60.0 / speedKmh else current.currentPaceMinPerKm

        // Estimasi kalori: ~60 kalori per km (rata-rata)
        val calories = (newDistance / 1000 * 60).toInt()

        _trackingState.update {
            it.copy(
                currentLocation = point,
                routePoints = newPoints,
                distanceMeters = newDistance,
                currentSpeedKmh = speedKmh,
                currentPaceMinPerKm = paceMinPerKm,
                calories = calories
            )
        }
    }

    private fun startTimer() {
        timerJob = viewModelScope.launch {
            while (true) {
                delay(1000)
                _trackingState.update { it.copy(durationSeconds = it.durationSeconds + 1) }
            }
        }
    }

    // Haversine formula untuk menghitung jarak antara dua koordinat GPS
    private fun calculateDistance(from: LocationPoint, to: LocationPoint): Double {
        val r = 6371000.0 // Radius bumi dalam meter
        val dLat = Math.toRadians(to.latitude - from.latitude)
        val dLon = Math.toRadians(to.longitude - from.longitude)
        val a = sin(dLat / 2).pow(2) +
                cos(Math.toRadians(from.latitude)) *
                cos(Math.toRadians(to.latitude)) *
                sin(dLon / 2).pow(2)
        return r * 2 * atan2(sqrt(a), sqrt(1 - a))
    }

    private fun generateRunTitle(): String {
        val hour = java.util.Calendar.getInstance().get(java.util.Calendar.HOUR_OF_DAY)
        return when (hour) {
            in 5..11 -> "Lari Pagi"
            in 12..16 -> "Lari Siang"
            in 17..20 -> "Lari Sore"
            else -> "Lari Malam"
        }
    }
}

sealed class SaveResult {
    object Idle : SaveResult()
    object Loading : SaveResult()
    object Success : SaveResult()
    data class Error(val message: String) : SaveResult()
}
