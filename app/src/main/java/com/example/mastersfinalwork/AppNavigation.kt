package com.example.mastersfinalwork

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation3.runtime.entryProvider
import androidx.navigation3.runtime.rememberNavBackStack
import androidx.navigation3.ui.NavDisplay
import com.example.mastersfinalwork.feature.auth.AuthRoute
import com.example.mastersfinalwork.feature.auth.authScreen
import com.example.mastersfinalwork.feature.home.HomeRoute
import com.example.mastersfinalwork.feature.home.homeScreen

@Composable
fun AppNavigation(
    modifier: Modifier = Modifier,
) {
    val backStack = rememberNavBackStack(HomeRoute)

    NavDisplay(
        backStack = backStack,
        modifier = modifier,
        onBack = { backStack.removeLastOrNull() },
        entryProvider = entryProvider {
            homeScreen(
                onNavigateToAuth = { backStack.add(AuthRoute) },
            )
            authScreen(
                onNavigateBack = { backStack.removeLastOrNull() },
            )
        },
    )
}
