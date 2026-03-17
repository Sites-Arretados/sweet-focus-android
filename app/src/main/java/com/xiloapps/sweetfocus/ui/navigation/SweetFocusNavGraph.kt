package com.xiloapps.sweetfocus.ui.navigation

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HISTORY
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.HOME
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.LOGIN
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SETTINGS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SHARE
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SPLASH
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.STATISTICS
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.SUMMARY
import com.xiloapps.sweetfocus.ui.navigation.SweetFocusDestinations.TIMER
import com.xiloapps.sweetfocus.ui.screens.home.HomeScreen

@Composable
fun SweetFocusNavGraph() {
    val navController = rememberNavController()
    
    NavHost(
        navController = navController,
        startDestination = HOME
    ) {
        composable(HOME) {
            HomeScreen()
        }
        composable(TIMER) {
            PlaceholderScreen(name = "Timer Screen")
        }
        composable(SUMMARY) {
            PlaceholderScreen(name = "Summary Screen")
        }
        composable(HISTORY) {
            PlaceholderScreen(name = "History Screen")
        }
        composable(STATISTICS) {
            PlaceholderScreen(name = "Statistics Screen")
        }
        composable(SETTINGS) {
            PlaceholderScreen(name = "Settings Screen")
        }
        composable(SHARE) {
            PlaceholderScreen(name = "Share Screen")
        }
        composable(LOGIN) {
            PlaceholderScreen(name = "Login Screen")
        }
        composable(SPLASH) {
            PlaceholderScreen(name = "Splash Screen")
        }
    }
}

@Composable
private fun PlaceholderScreen(name: String) {
    Box(
        modifier = Modifier.fillMaxSize(),
        contentAlignment = Alignment.Center
    ) {
        Text(text = name)
    }
}
