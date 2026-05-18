package com.runtracker.data.model

import androidx.room.Entity
import androidx.room.PrimaryKey

// ==================== USER MODEL ====================
data class User(
    val id: String = "",
    val name: String = "",
    val email: String = "",
    val profilePhotoUrl: String? = null,
    val totalRuns: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalDurationMinutes: Long = 0L
)

// ==================== RUN SESSION MODEL ====================
@Entity(tableName = "run_sessions")
data class RunSession(
    @PrimaryKey val id: String,
    val userId: String,
    val title: String = "Lari Pagi",
    val startTime: Long,           // Unix timestamp millis
    val endTime: Long?,
    val durationSeconds: Long,     // Total durasi
    val distanceMeters: Double,    // Total jarak dalam meter
    val avgPaceMinPerKm: Double,   // Menit per km rata-rata
    val avgSpeedKmh: Double,       // Km/h rata-rata
    val calories: Int,             // Estimasi kalori
    val routePoints: String = "",  // JSON string dari List<LatLng>
    val isSynced: Boolean = false  // Sudah disync ke Appwrite?
)

// ==================== LOCATION POINT ====================
data class LocationPoint(
    val latitude: Double,
    val longitude: Double,
    val timestamp: Long,
    val speedMs: Float = 0f
)

// ==================== TRACKING STATE ====================
data class TrackingState(
    val isTracking: Boolean = false,
    val isPaused: Boolean = false,
    val currentLocation: LocationPoint? = null,
    val routePoints: List<LocationPoint> = emptyList(),
    val distanceMeters: Double = 0.0,
    val durationSeconds: Long = 0L,
    val currentSpeedKmh: Double = 0.0,
    val currentPaceMinPerKm: Double = 0.0,
    val calories: Int = 0
)

// ==================== AUTH STATE ====================
sealed class AuthState {
    object Loading : AuthState()
    data class Authenticated(val user: User) : AuthState()
    object Unauthenticated : AuthState()
    data class Error(val message: String) : AuthState()
}

// ==================== RUN STATS ====================
data class RunStats(
    val totalRuns: Int = 0,
    val totalDistanceKm: Double = 0.0,
    val totalDurationMinutes: Long = 0L,
    val avgPaceMinPerKm: Double = 0.0,
    val longestRunKm: Double = 0.0,
    val thisWeekDistanceKm: Double = 0.0
)
