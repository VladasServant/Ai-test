package com.example.mastersfinalwork

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import com.example.mastersfinalwork.feature.auth.authScreen
import com.example.mastersfinalwork.feature.auth.navigateToAuth
import com.example.mastersfinalwork.feature.home.HomeRoute
import com.example.mastersfinalwork.feature.home.homeScreen

@Composable
fun AppNavigation(
    navController: NavHostController,
    modifier: Modifier = Modifier
) {
    NavHost(
        navController = navController,
        startDestination = HomeRoute,
        modifier = modifier
    ) {
        homeScreen(
            onNavigateToAuth = { navController.navigateToAuth() }
        )
        authScreen(
            onNavigateBack = { navController.popBackStack() }
        )
    }
}
