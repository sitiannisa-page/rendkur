package com.runtracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.runtracker.data.model.AuthState
import com.runtracker.data.remote.AppwriteClient
import com.runtracker.navigation.Screen
import com.runtracker.ui.screens.auth.AuthViewModel
import com.runtracker.ui.screens.auth.LoginScreen
import com.runtracker.ui.screens.auth.RegisterScreen
import com.runtracker.ui.screens.dashboard.DashboardScreen
import com.runtracker.ui.screens.profile.ProfileScreen
import com.runtracker.ui.screens.tracker.RunTrackerScreen
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            RunTrackerApp()
        }
    }
}

data class BottomNavItem(val screen: Screen, val label: String, val icon: ImageVector)

val bottomNavItems = listOf(
    BottomNavItem(Screen.Dashboard, "Dashboard", Icons.Default.Home),
    BottomNavItem(Screen.RunTracker, "Lari", Icons.Default.DirectionsRun),
    BottomNavItem(Screen.Profile, "Profil", Icons.Default.Person)
)

@Composable
fun RunTrackerApp() {
    val navController = rememberNavController()
    val authViewModel: AuthViewModel = hiltViewModel()
    val authState by authViewModel.authState.collectAsState()
    val currentRoute = navController.currentBackStackEntryAsState().value?.destination?.route

    val isAuthScreen = currentRoute == Screen.Login.route || currentRoute == Screen.Register.route
    val showBottomBar = !isAuthScreen && authState is AuthState.Authenticated

    MaterialTheme(
        colorScheme = darkColorScheme(
            primary = Color(0xFFE94560),
            background = Color(0xFF1A1A2E),
            surface = Color(0xFF16213E)
        )
    ) {
        Scaffold(
            modifier = Modifier.fillMaxSize(),
            containerColor = Color(0xFF1A1A2E),
            bottomBar = {
                if (showBottomBar) {
                    NavigationBar(
                        containerColor = Color(0xFF0F3460),
                        contentColor = Color.White
                    ) {
                        bottomNavItems.forEach { item ->
                            NavigationBarItem(
                                icon = { Icon(item.icon, item.label) },
                                label = { Text(item.label) },
                                selected = currentRoute == item.screen.route,
                                onClick = {
                                    navController.navigate(item.screen.route) {
                                        popUpTo(navController.graph.findStartDestination().id) {
                                            saveState = true
                                        }
                                        launchSingleTop = true
                                        restoreState = true
                                    }
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = Color(0xFFE94560),
                                    selectedTextColor = Color(0xFFE94560),
                                    unselectedIconColor = Color.White.copy(0.5f),
                                    unselectedTextColor = Color.White.copy(0.5f),
                                    indicatorColor = Color(0xFFE94560).copy(0.15f)
                                )
                            )
                        }
                    }
                }
            }
        ) { paddingValues ->
            NavHost(
                navController = navController,
                startDestination = if (authState is AuthState.Authenticated)
                    Screen.Dashboard.route else Screen.Login.route,
                modifier = Modifier.padding(paddingValues)
            ) {
                composable(Screen.Login.route) {
                    LoginScreen(
                        onLoginSuccess = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToRegister = {
                            navController.navigate(Screen.Register.route)
                        },
                        viewModel = authViewModel
                    )
                }

                composable(Screen.Register.route) {
                    RegisterScreen(
                        onRegisterSuccess = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Login.route) { inclusive = true }
                            }
                        },
                        onNavigateToLogin = { navController.popBackStack() },
                        viewModel = authViewModel
                    )
                }

                composable(Screen.Dashboard.route) {
                    DashboardScreen(
                        onStartRun = { navController.navigate(Screen.RunTracker.route) },
                        onOpenProfile = { navController.navigate(Screen.Profile.route) }
                    )
                }

                composable(Screen.RunTracker.route) {
                    RunTrackerScreen(
                        onRunSaved = {
                            navController.navigate(Screen.Dashboard.route) {
                                popUpTo(Screen.Dashboard.route) { inclusive = true }
                            }
                        },
                        authViewModel = authViewModel
                    )
                }

                composable(Screen.Profile.route) {
                    ProfileScreen(
                        onLogout = {
                            navController.navigate(Screen.Login.route) {
                                popUpTo(0) { inclusive = true }
                            }
                        },
                        authViewModel = authViewModel
                    )
                }
            }
        }
    }
}
