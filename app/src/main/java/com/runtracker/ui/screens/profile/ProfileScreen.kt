package com.runtracker.ui.screens.profile

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import coil.compose.AsyncImage
import com.runtracker.data.model.AuthState
import com.runtracker.data.model.User
import com.runtracker.data.repository.AuthRepository
import com.runtracker.ui.screens.auth.AuthViewModel
import com.runtracker.ui.screens.dashboard.RunStats
import com.runtracker.ui.screens.dashboard.StatCard
import javax.inject.Inject

@Composable
fun ProfileScreen(
    onLogout: () -> Unit,
    authViewModel: AuthViewModel = hiltViewModel(),
    profileViewModel: ProfileViewModel = hiltViewModel()
) {
    val context = LocalContext.current
    val authState by authViewModel.authState.collectAsState()
    val profileState by profileViewModel.profileState.collectAsState()

    val user = (authState as? AuthState.Authenticated)?.user

    val accent = Color(0xFFE94560)
    val darkBg = Color(0xFF1A1A2E)
    val cardBg = Color(0xFF16213E)

    // Picker foto dari galeri
    val imagePicker = rememberLauncherForActivityResult(
        ActivityResultContracts.GetContent()
    ) { uri: Uri? ->
        uri?.let { profileViewModel.uploadPhoto(it, context) }
    }

    var showEditNameDialog by remember { mutableStateOf(false) }
    var newName by remember { mutableStateOf(user?.name ?: "") }
    var showLogoutDialog by remember { mutableStateOf(false) }

    // Dialog Edit Nama
    if (showEditNameDialog) {
        AlertDialog(
            onDismissRequest = { showEditNameDialog = false },
            containerColor = cardBg,
            title = { Text("Ubah Nama", color = Color.White) },
            text = {
                OutlinedTextField(
                    value = newName,
                    onValueChange = { newName = it },
                    label = { Text("Nama baru", color = Color.White.copy(0.7f)) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedTextColor = Color.White,
                        unfocusedTextColor = Color.White,
                        focusedBorderColor = accent,
                        unfocusedBorderColor = Color.White.copy(0.3f)
                    ),
                    singleLine = true
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        profileViewModel.updateName(newName)
                        showEditNameDialog = false
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) { Text("Simpan") }
            },
            dismissButton = {
                TextButton(onClick = { showEditNameDialog = false }) {
                    Text("Batal", color = Color.White)
                }
            }
        )
    }

    // Dialog Konfirmasi Logout
    if (showLogoutDialog) {
        AlertDialog(
            onDismissRequest = { showLogoutDialog = false },
            containerColor = cardBg,
            title = { Text("Keluar?", color = Color.White) },
            text = { Text("Kamu yakin ingin keluar dari akun?", color = Color.White.copy(0.7f)) },
            confirmButton = {
                Button(
                    onClick = {
                        showLogoutDialog = false
                        authViewModel.logout()
                        onLogout()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = accent)
                ) { Text("Keluar") }
            },
            dismissButton = {
                TextButton(onClick = { showLogoutDialog = false }) {
                    Text("Batal", color = Color.White)
                }
            }
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(darkBg)
            .verticalScroll(rememberScrollState())
    ) {
        // ===== HEADER =====
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .background(Brush.verticalGradient(listOf(Color(0xFF0F3460), Color(0xFF16213E))))
                .padding(24.dp)
        ) {
            Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                // Foto Profil
                Box(contentAlignment = Alignment.BottomEnd) {
                    Box(
                        modifier = Modifier
                            .size(100.dp)
                            .clip(CircleShape)
                            .border(3.dp, accent, CircleShape)
                            .clickable { imagePicker.launch("image/*") },
                        contentAlignment = Alignment.Center
                    ) {
                        if (user?.profilePhotoUrl != null || profileState.uploadedPhotoUrl != null) {
                            AsyncImage(
                                model = profileState.uploadedPhotoUrl ?: user?.profilePhotoUrl,
                                contentDescription = "Foto profil",
                                modifier = Modifier.fillMaxSize().clip(CircleShape),
                                contentScale = ContentScale.Crop
                            )
                        } else {
                            Box(
                                modifier = Modifier.fillMaxSize().background(accent.copy(0.3f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Text(
                                    user?.name?.firstOrNull()?.uppercase() ?: "R",
                                    color = Color.White,
                                    fontSize = 36.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }
                        }

                        if (profileState.isUploading) {
                            Box(
                                modifier = Modifier.fillMaxSize().background(Color.Black.copy(0.5f)),
                                contentAlignment = Alignment.Center
                            ) {
                                CircularProgressIndicator(color = Color.White, modifier = Modifier.size(30.dp))
                            }
                        }
                    }

                    // Icon kamera kecil
                    Box(
                        modifier = Modifier
                            .size(30.dp)
                            .clip(CircleShape)
                            .background(accent),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(Icons.Default.CameraAlt, null, tint = Color.White, modifier = Modifier.size(16.dp))
                    }
                }

                Spacer(Modifier.height(12.dp))

                // Nama
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        profileState.updatedName ?: user?.name ?: "Runner",
                        fontSize = 22.sp,
                        fontWeight = FontWeight.ExtraBold,
                        color = Color.White
                    )
                    Spacer(Modifier.width(8.dp))
                    IconButton(
                        onClick = {
                            newName = profileState.updatedName ?: user?.name ?: ""
                            showEditNameDialog = true
                        },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(Icons.Default.Edit, null, tint = accent, modifier = Modifier.size(16.dp))
                    }
                }
                Text(user?.email ?: "", fontSize = 14.sp, color = Color.White.copy(0.5f))
            }
        }

        Spacer(Modifier.height(24.dp))

        // ===== STATISTIK TOTAL =====
        Text(
            "Statistik Total",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(12.dp))
        Row(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            StatCard(Modifier.weight(1f), Icons.Default.Route, "%.1f".format(profileState.stats.totalDistanceKm), "km", "Total", accent, cardBg)
            StatCard(Modifier.weight(1f), Icons.Default.EmojiEvents, "${profileState.stats.totalRuns}", "lari", "Sesi", Color(0xFFFFBE0B), cardBg)
            StatCard(Modifier.weight(1f), Icons.Default.LocalFireDepartment, "${profileState.stats.totalRuns * 60}", "kal", "Kalori", Color(0xFF4ECDC4), cardBg)
        }

        Spacer(Modifier.height(28.dp))

        // ===== MENU PROFILE =====
        Text(
            "Akun",
            fontSize = 16.sp,
            fontWeight = FontWeight.SemiBold,
            color = Color.White,
            modifier = Modifier.padding(horizontal = 24.dp)
        )
        Spacer(Modifier.height(12.dp))

        Card(
            colors = CardDefaults.cardColors(containerColor = cardBg),
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(16.dp)
        ) {
            Column {
                ProfileMenuItem(Icons.Default.Person, "Edit Profil", accent) { showEditNameDialog = true }
                Divider(color = Color.White.copy(0.05f))
                ProfileMenuItem(Icons.Default.Notifications, "Notifikasi", accent) {}
                Divider(color = Color.White.copy(0.05f))
                ProfileMenuItem(Icons.Default.Info, "Tentang Aplikasi", accent) {}
                Divider(color = Color.White.copy(0.05f))
                ProfileMenuItem(Icons.Default.Logout, "Keluar", Color(0xFFE94560)) {
                    showLogoutDialog = true
                }
            }
        }

        Spacer(Modifier.height(100.dp))
    }
}

@Composable
fun ProfileMenuItem(icon: androidx.compose.ui.graphics.vector.ImageVector, label: String, iconColor: Color, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 16.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = iconColor, modifier = Modifier.size(22.dp))
        Spacer(Modifier.width(16.dp))
        Text(label, color = Color.White, fontSize = 15.sp, modifier = Modifier.weight(1f))
        Icon(Icons.Default.ChevronRight, null, tint = Color.White.copy(0.3f), modifier = Modifier.size(18.dp))
    }
}
