package com.runtracker.ui.screens.dashboard

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.runtracker.data.model.RunSession
import java.text.SimpleDateFormat
import java.util.*
import kotlin.math.roundToInt

@Composable
fun DashboardScreen(
    onStartRun: () -> Unit,
    onOpenProfile: () -> Unit,
    viewModel: DashboardViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val darkBg = Color(0xFF1A1A2E)
    val cardBg = Color(0xFF16213E)
    val accent = Color(0xFFE94560)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg),
        contentPadding = PaddingValues(bottom = 100.dp)
    ) {
        // ===== HEADER =====
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(
                        Brush.verticalGradient(
                            listOf(Color(0xFF0F3460), Color(0xFF16213E))
                        )
                    )
                    .padding(24.dp)
            ) {
                Column {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Hai, ${uiState.user?.name?.split(" ")?.firstOrNull() ?: "Runner"}! 👋",
                                fontSize = 22.sp,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                            Text(
                                text = greeting(),
                                fontSize = 13.sp,
                                color = Color.White.copy(alpha = 0.6f)
                            )
                        }
                        // Avatar foto profil
                        IconButton(onClick = onOpenProfile) {
                            if (uiState.user?.profilePhotoUrl != null) {
                                AsyncImage(
                                    model = uiState.user?.profilePhotoUrl,
                                    contentDescription = "Foto profil",
                                    modifier = Modifier.size(44.dp).clip(CircleShape)
                                )
                            } else {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(CircleShape)
                                        .background(accent),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(
                                        text = uiState.user?.name?.firstOrNull()?.uppercase() ?: "R",
                                        color = Color.White,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 18.sp
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // ===== STATS WEEK =====
        item {
            Spacer(Modifier.height(16.dp))
            Text(
                text = "Minggu ini",
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
                color = Color.White,
                modifier = Modifier.padding(horizontal = 24.dp)
            )
            Spacer(Modifier.height(12.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 16.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Route,
                    value = "%.1f".format(uiState.stats.thisWeekDistanceKm),
                    unit = "km",
                    label = "Jarak",
                    accent = accent,
                    cardBg = cardBg
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.Timer,
                    value = "${uiState.stats.totalDurationMinutes}",
                    unit = "menit",
                    label = "Total",
                    accent = Color(0xFF4ECDC4),
                    cardBg = cardBg
                )
                StatCard(
                    modifier = Modifier.weight(1f),
                    icon = Icons.Default.FitnessCenter,
                    icon2 = null,
                    value = "${uiState.stats.totalRuns}",
                    unit = "lari",
                    label = "Sesi",
                    accent = Color(0xFFFFBE0B),
                    cardBg = cardBg
                )
            }
        }

        // ===== TOMBOL MULAI LARI =====
        item {
            Spacer(Modifier.height(24.dp))
            Box(modifier = Modifier.padding(horizontal = 24.dp)) {
                Button(
                    onClick = onStartRun,
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(60.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = accent),
                    shape = RoundedCornerShape(16.dp)
                ) {
                    Icon(Icons.Default.PlayArrow, null, tint = Color.White, modifier = Modifier.size(28.dp))
                    Spacer(Modifier.width(12.dp))
                    Text(
                        "Mulai Lari",
                        fontSize = 18.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                }
            }
        }

        // ===== HISTORY LARI =====
        item {
            Spacer(Modifier.height(28.dp))
            Row(
                modifier = Modifier.padding(horizontal = 24.dp).fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text("Riwayat Lari", fontSize = 16.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                Text("Lihat semua", fontSize = 13.sp, color = accent)
            }
            Spacer(Modifier.height(12.dp))
        }

        if (uiState.isLoading) {
            item {
                Box(Modifier.fillMaxWidth().padding(32.dp), contentAlignment = Alignment.Center) {
                    CircularProgressIndicator(color = accent)
                }
            }
        } else if (uiState.recentRuns.isEmpty()) {
            item {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(32.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(Icons.Default.DirectionsRun, null, tint = Color.White.copy(0.3f), modifier = Modifier.size(48.dp))
                        Spacer(Modifier.height(8.dp))
                        Text("Belum ada lari nih!", color = Color.White.copy(0.5f))
                        Text("Yuk mulai larimu sekarang", color = Color.White.copy(0.3f), fontSize = 13.sp)
                    }
                }
            }
        } else {
            items(uiState.recentRuns) { run ->
                RunHistoryCard(run = run, cardBg = cardBg, accent = accent)
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
fun StatCard(
    modifier: Modifier = Modifier,
    icon: ImageVector,
    icon2: ImageVector? = null,
    value: String,
    unit: String,
    label: String,
    accent: Color,
    cardBg: Color
) {
    Card(
        modifier = modifier,
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(icon, null, tint = accent, modifier = Modifier.size(24.dp))
            Spacer(Modifier.height(6.dp))
            Text(value, fontSize = 22.sp, fontWeight = FontWeight.ExtraBold, color = Color.White)
            Text(unit, fontSize = 11.sp, color = accent)
            Text(label, fontSize = 11.sp, color = Color.White.copy(0.5f))
        }
    }
}

@Composable
fun RunHistoryCard(run: RunSession, cardBg: Color, accent: Color) {
    val dateFormat = SimpleDateFormat("dd MMM yyyy, HH:mm", Locale("id"))
    val date = dateFormat.format(Date(run.startTime))
    val distanceKm = run.distanceMeters / 1000

    Card(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp),
        colors = CardDefaults.cardColors(containerColor = cardBg),
        shape = RoundedCornerShape(16.dp)
    ) {
        Row(
            modifier = Modifier.padding(16.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(48.dp)
                    .clip(CircleShape)
                    .background(accent.copy(alpha = 0.15f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Default.DirectionsRun, null, tint = accent, modifier = Modifier.size(26.dp))
            }
            Spacer(Modifier.width(14.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(run.title, fontWeight = FontWeight.Bold, color = Color.White, fontSize = 15.sp)
                Text(date, fontSize = 12.sp, color = Color.White.copy(0.5f))
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
                    RunStat("%.2f km".format(distanceKm), "Jarak")
                    RunStat(formatDuration(run.durationSeconds), "Durasi")
                    RunStat("%.1f'/km".format(run.avgPaceMinPerKm), "Pace")
                }
            }
        }
    }
}

@Composable
fun RunStat(value: String, label: String) {
    Column {
        Text(value, fontSize = 13.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
        Text(label, fontSize = 10.sp, color = Color.White.copy(0.4f))
    }
}

private fun formatDuration(seconds: Long): String {
    val h = seconds / 3600
    val m = (seconds % 3600) / 60
    val s = seconds % 60
    return if (h > 0) "%d:%02d:%02d".format(h, m, s) else "%d:%02d".format(m, s)
}

private fun greeting(): String {
    return when (Calendar.getInstance().get(Calendar.HOUR_OF_DAY)) {
        in 5..11 -> "Selamat pagi! Siap lari pagi? ☀️"
        in 12..16 -> "Selamat siang! Tetap semangat 💪"
        in 17..20 -> "Selamat sore! Waktu lari sore 🌅"
        else -> "Selamat malam! Istirahat yang cukup 🌙"
    }
}
