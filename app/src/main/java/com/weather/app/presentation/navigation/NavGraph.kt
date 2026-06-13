package com.weather.app.presentation.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.weather.app.presentation.details.DetailsScreen
import com.weather.app.presentation.home.HomeScreen
import com.weather.app.presentation.search.SearchScreen
import com.weather.app.presentation.skycycle.SkyCycleScreen

@Composable
fun WeatherNavGraph(navController: NavHostController = rememberNavController()) {
    NavHost(navController = navController, startDestination = Screen.Home.route) {
        composable(Screen.Home.route) {
            HomeScreen(
                onNavigateToSearch = { navController.navigate(Screen.Search.route) },
                onNavigateToDetails = { navController.navigate(Screen.Details.route) },
                onNavigateToSkyCycle = { navController.navigate(Screen.SkyCycle.route) }
            )
        }
        composable(Screen.Details.route) {
            DetailsScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.Search.route) {
            SearchScreen(
                navController = navController,
                onNavigateBack = { navController.popBackStack() }
            )
        }
        composable(Screen.SkyCycle.route) {
            SkyCycleScreen(onNavigateBack = { navController.popBackStack() })
        }
    }
}
