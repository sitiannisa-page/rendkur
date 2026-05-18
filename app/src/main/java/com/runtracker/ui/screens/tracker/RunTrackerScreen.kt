package com.runtracker.ui.screens.tracker

import android.Manifest
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import com.google.accompanist.permissions.*
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.*
import com.runtracker.ui.screens.auth.AuthViewModel

@OptIn(ExperimentalPermissionsApi::class)
@Composable
fun RunTrackerScreen(
    onRunSaved: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    viewModel: TrackingViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val trackingState by viewModel.trackingState.collectAsState()
    val saveResult by viewModel.saveResult.collectAsState()
    val authState by authViewModel.authState.collectAsState()

    // Permission GPS
    val locationPermissions = rememberMultiplePermissionsState(
        permissions = listOf(
            Manifest.permission.ACCESS_FINE_LOCATION,
            Manifest.permission.ACCESS_COARSE_LOCATION
        )
    )

    // State Google Maps
    val defaultLatLng = LatLng(-1.0, 116.0) // Pusat Indonesia
    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(defaultLatLng, 15f)
    }

    // Ikuti posisi user saat tracking
    LaunchedEffect(trackingState.currentLocation) {
        trackingState.currentLocation?.let { loc ->
            val latLng = LatLng(loc.latitude, loc.longitude)
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(latLng, 17f)
            )
        }
    }

    // Handle save result
    LaunchedEffect(saveResult) {
        if (saveResult is SaveResult.Success) {
            onRunSaved()
        }
    }

    var showStopDialog by remember { mutableStateOf(false) }

    // Dialog konfirmasi stop
    if (showStopDialog) {
        AlertDialog(
            onDismissRequest = { showStopDialog = false },
            containerColor = Color(0xFF16213E),
            title = { Text("Selesai Lari?", color = Color.White) },
            text = {
                Text(
                    "Simpan hasil larimu sebesar %.2f km?".format(trackingState.distanceMeters / 1000),
                    color = Color.White.copy(0.7f)
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showStopDialog = false
                        viewModel.stopTracking(context)
                        val userId = (authState as? com.runtracker.data.model.AuthState.Authenticated)?.user?.id ?: ""
                        viewModel.saveRun(userId)
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560))
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showStopDialog = false }) {
                    Text("Lanjutkan", color = Color.White)
                }
            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        // ===== GOOGLE MAPS =====
        if (locationPermissions.allPermissionsGranted) {
            GoogleMap(
                modifier = Modifier.fillMaxSize(),
                cameraPositionState = cameraPositionState,
                properties = MapProperties(
                    isMyLocationEnabled = true,
                    mapType = MapType.NORMAL
                ),
                uiSettings = MapUiSettings(
                    zoomControlsEnabled = false,
                    myLocationButtonEnabled = false
                )
            ) {
                // Gambar rute yang sudah dilalui
                if (trackingState.routePoints.size >= 2) {
                    Polyline(
                        points = trackingState.routePoints.map {
                            LatLng(it.latitude, it.longitude)
                        },
                        color = Color(0xFFE94560),
                        width = 12f
                    )
                }
            }
        } else {
            // UI minta permission
            Box(
                modifier = Modifier.fillMaxSize().background(Color(0xFF1A1A2E)),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.padding(32.dp)) {
                    Icon(Icons.Default.LocationOff, null, tint = Color(0xFFE94560), modifier = Modifier.size(72.dp))
                    Spacer(Modifier.height(16.dp))
                    Text("Izin Lokasi Diperlukan", color = Color.White, fontSize = 20.sp, fontWeight = FontWeight.Bold)
                    Text(
                        "Aplikasi butuh akses GPS untuk melacak rutemu saat lari.",
                        color = Color.White.copy(0.6f),
                        modifier = Modifier.padding(top = 8.dp)
                    )
                    Spacer(Modifier.height(24.dp))
                    Button(
                        onClick = { locationPermissions.launchMultiplePermissionRequest() },
                        colors = ButtonDefaults.buttonColors(containerColor = Color(0xFFE94560))
                    ) {
                        Text("Izinkan Akses GPS")
                    }
                }
            }
        }

        // ===== STATS OVERLAY (atas) =====
        AnimatedVisibility(
            visible = trackingState.isTracking,
            modifier = Modifier.align(Alignment.TopCenter).padding(top = 24.dp)
        ) {
            Card(
                colors = CardDefaults.cardColors(containerColor = Color(0xCC1A1A2E)),
                shape = RoundedCornerShape(20.dp),
                modifier = Modifier.padding(horizontal = 16.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 24.dp, vertical = 16.dp),
                    horizontalArrangement = Arrangement.spacedBy(32.dp)
                ) {
                    LiveStat(
                        value = "%.2f".format(trackingState.distanceMeters / 1000),
                        unit = "km",
                        label = "Jarak"
                    )
                    LiveStat(
                        value = formatDuration(trackingState.durationSeconds),
                        unit = "",
                        label = "Waktu"
                    )
                    LiveStat(
                        value = if (trackingState.currentPaceMinPerKm > 0 && trackingState.currentPaceMinPerKm < 30)
                            "%.1f".format(trackingState.currentPaceMinPerKm) else "--",
                        unit = "'/km",
                        label = "Pace"
                    )
                    LiveStat(
                        value = "${trackingState.calories}",
                        unit = "kal",
                        label = "Kalori"
                    )
                }
            }
        }

        // ===== KONTROL TOMBOL (bawah) =====
        Column(
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .fillMaxWidth()
                .background(Color(0xEE1A1A2E))
                .padding(32.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            if (!trackingState.isTracking) {
                // Tombol Mulai
                Button(
                    onClick = { viewModel.startTracking(context) },
                    enabled = locationPermissions.allPermissionsGranted,
                    modifier = Modifier.size(80.dp).clip(CircleShape),
                    colors = ButtonDefaults.buttonColors(containerColor = Color(0xFF4CAF50)),
                    shape = CircleShape,
                    contentPadding = PaddingValues(0.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, "Mulai", tint = Color.White, modifier = Modifier.size(40.dp))
                }
                Spacer(Modifier.height(8.dp))
                Text("Mulai Lari", color = Color.White, fontSize = 14.sp)
            } else {
                // Tombol Pause & Stop
                Row(horizontalArrangement = Arrangement.spacedBy(32.dp), verticalAlignment = Alignment.CenterVertically) {
                    // Tombol Stop
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = { showStopDialog = true },
                            modifier = Modifier.size(60.dp).clip(CircleShape).background(Color(0xFFE94560))
                        ) {
                            Icon(Icons.Default.Stop, "Stop", tint = Color.White, modifier = Modifier.size(30.dp))
                        }
                        Text("Stop", color = Color.White.copy(0.7f), fontSize = 12.sp)
                    }

                    // Tombol Pause/Resume
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconButton(
                            onClick = {
                                if (trackingState.isPaused) viewModel.resumeTracking()
                                else viewModel.pauseTracking()
                            },
                            modifier = Modifier.size(72.dp).clip(CircleShape).background(Color(0xFF16213E))
                        ) {
                            Icon(
                                if (trackingState.isPaused) Icons.Default.PlayArrow else Icons.Default.Pause,
                                null,
                                tint = Color(0xFFFFBE0B),
                                modifier = Modifier.size(36.dp)
                            )
                        }
                        Text(
                            if (trackingState.isPaused) "Lanjut" else "Jeda",
                            color = Color.White.copy(0.7f),
                            fontSize = 12.sp
                        )
                    }
                }
            }

            // Saving indicator
            if (saveResult is SaveResult.Loading) {
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    CircularProgressIndicator(color = Color(0xFFE94560), modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(8.dp))
                    Text("Menyimpan...", color = Color.White.copy(0.7f))
                }
            }
        }
    }
}

@Composable
fun LiveStat(value: String, unit: String, label: String) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Row(verticalAlignment = Alignment.Bottom) {
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            if (unit.isNotBlank()) {
                Text(unit, fontSize = 12.sp, color = Color(0xFFE94560), modifier = Modifier.padding(bottom = 3.dp, start = 2.dp))
            }
        }
        Text(label, fontSize = 11.sp, color = Color.White.copy(0.5f))
    }
}

private fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%02d:%02d".format(m, s)
}
