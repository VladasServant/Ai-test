package com.example.mastersfinalwork.feature.home

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object HomeRoute

fun NavController.navigateToHome(navOptions: NavOptions? = null) {
    this.navigate(HomeRoute, navOptions)
}

fun NavGraphBuilder.homeScreen(
    onNavigateToAuth: () -> Unit
) {
    composable<HomeRoute> {
        HomeRoute(onNavigateToAuth = onNavigateToAuth)
    }
}
