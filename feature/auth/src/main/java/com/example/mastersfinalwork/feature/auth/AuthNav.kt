package com.example.mastersfinalwork.feature.auth

import androidx.navigation.NavController
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavOptions
import androidx.navigation.compose.composable
import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute

fun NavController.navigateToAuth(navOptions: NavOptions? = null) {
    this.navigate(AuthRoute, navOptions)
}

fun NavGraphBuilder.authScreen(
    onNavigateBack: () -> Unit
) {
    composable<AuthRoute> {
        AuthRoute(onNavigateBack = onNavigateBack)
    }
}
