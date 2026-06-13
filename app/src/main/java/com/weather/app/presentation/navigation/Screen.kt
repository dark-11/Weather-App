package com.weather.app.presentation.navigation

sealed class Screen(val route: String) {
    object Home : Screen("home")
    object Details : Screen("details")
    object Search : Screen("search")
    object SkyCycle : Screen("sky_cycle")
    object Settings : Screen("settings")
}
