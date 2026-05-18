package com.runtracker.navigation

sealed class Screen(val route: String) {
    object Login : Screen("login")
    object Register : Screen("register")
    object Dashboard : Screen("dashboard")
    object RunTracker : Screen("run_tracker")
    object Profile : Screen("profile")
    object RunDetail : Screen("run_detail/{runId}") {
        fun createRoute(runId: String) = "run_detail/$runId"
    }
}
