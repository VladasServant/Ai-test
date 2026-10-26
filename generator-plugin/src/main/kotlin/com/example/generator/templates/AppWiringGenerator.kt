package com.example.generator.templates

fun generateAppBuildGradle(packageName: String, includeAuthFeature: Boolean) = """
plugins {
    id("mastersfinalwork.android.application")
    id("mastersfinalwork.android.compose")
    id("mastersfinalwork.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "$packageName"

    defaultConfig {
        applicationId = "$packageName"
        versionCode = 1
        versionName = "1.0"
    }

    buildTypes {
        release {
            isMinifyEnabled = false
            proguardFiles(
                getDefaultProguardFile("proguard-android-optimize.txt"),
                "proguard-rules.pro"
            )
        }
    }
}

dependencies {
    ${if (includeAuthFeature) "implementation(project(\":feature:auth\"))" else ""}
    implementation(project(":feature:home"))
    
    implementation(project(":core:common"))
    implementation(project(":core:designsystem"))
    implementation(project(":core:data"))

    implementation(libs.androidx.core.ktx)
    implementation(libs.androidx.lifecycle.runtime.ktx)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.navigation.compose)
}
"""

fun generateBaseApplication(packageName: String) = """
package $packageName

import android.app.Application
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class BaseApplication : Application()
"""

fun generateMainActivity(packageName: String, appName: String) = """
package $packageName

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import androidx.navigation.compose.rememberNavController
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            MaterialTheme {
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    val navController = rememberNavController()
                    AppNavigation(navController = navController)
                }
            }
        }
    }
}
"""

fun generateAppNavigation(packageName: String, includeAuthFeature: Boolean) = """
package $packageName

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import $packageName.feature.home.HomeRoute
import $packageName.feature.home.homeScreen
${if (includeAuthFeature) """import $packageName.feature.auth.authScreen
import $packageName.feature.auth.navigateToAuth""" else ""}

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
            ${if (includeAuthFeature) "onNavigateToAuth = { navController.navigateToAuth() }" else "onNavigateToAuth = {}"}
        )
        ${if (includeAuthFeature) """authScreen(
            onNavigateBack = { navController.popBackStack() }
        )""" else ""}
    }
}
"""
