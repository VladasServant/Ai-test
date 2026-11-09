package com.example.mastersfinalwork.feature.auth

import androidx.navigation3.runtime.EntryProviderScope
import androidx.navigation3.runtime.NavKey
import kotlinx.serialization.Serializable

@Serializable
data object AuthRoute : NavKey

fun EntryProviderScope<NavKey>.authScreen(
    onNavigateBack: () -> Unit
) {
    entry<AuthRoute> {
        AuthRouteScreen(onNavigateBack = onNavigateBack)
    }
}
