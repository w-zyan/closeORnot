package com.example.jideguan.ui

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController

object JideguanDestinations {
    const val HOME = "home"
    const val SETTINGS = "settings"
    const val HISTORY = "history"
}

@Composable
fun JideguanNavHost() {
    val navController = rememberNavController()
    NavHost(
        navController = navController,
        startDestination = JideguanDestinations.HOME,
    ) {
        composable(JideguanDestinations.HOME) {
            HomeScreen(navController = navController)
        }
        composable(JideguanDestinations.SETTINGS) {
            SettingsScreen(navController = navController)
        }
        composable(JideguanDestinations.HISTORY) {
            HistoryScreen(navController = navController)
        }
    }
}
