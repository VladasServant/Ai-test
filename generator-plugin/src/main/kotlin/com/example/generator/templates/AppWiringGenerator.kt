package com.example.generator.templates

import com.example.generator.ArchitecturePreset

fun generateAppBuildGradle(
    packageName: String, 
    includeAuthFeature: Boolean, 
    architecturePreset: ArchitecturePreset = ArchitecturePreset.CleanArchitecture
) = """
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
${if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) """
    ${if (includeAuthFeature) """implementation(project(":feature:auth:impl"))
    implementation(project(":feature:auth:api"))""" else ""}
    implementation(project(":feature:home:impl"))
    implementation(project(":feature:home:api"))
""" else """
    ${if (includeAuthFeature) "implementation(project(\":feature:auth\"))" else ""}
    implementation(project(":feature:home"))
"""}
    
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
import $packageName.core.designsystem.theme.AppTheme
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContent {
            AppTheme {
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

fun generateAppNavigation(
    packageName: String, 
    includeAuthFeature: Boolean, 
    architecturePreset: ArchitecturePreset = ArchitecturePreset.CleanArchitecture
) = """
package $packageName

import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import $packageName.feature.home.${if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) "api." else ""}HomeRoute
import $packageName.feature.home.${if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) "impl." else ""}homeScreen
${if (includeAuthFeature) """import $packageName.feature.auth.${if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) "impl." else ""}authScreen
import $packageName.feature.auth.${if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) "impl." else ""}navigateToAuth""" else ""}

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

fun generateAppManifest(appName: String, packageName: String) = """<?xml version="1.0" encoding="utf-8"?>
<manifest xmlns:android="http://schemas.android.com/apk/res/android">

    <application
        android:name=".BaseApplication"
        android:allowBackup="true"
        android:icon="@mipmap/ic_launcher"
        android:label="$appName"
        android:roundIcon="@mipmap/ic_launcher_round"
        android:supportsRtl="true"
        android:theme="@style/Theme.App">
        <activity
            android:name=".MainActivity"
            android:exported="true">
            <intent-filter>
                <action android:name="android.intent.action.MAIN" />

                <category android:name="android.intent.category.LAUNCHER" />
            </intent-filter>
        </activity>
    </application>

</manifest>
"""

fun generateThemesXml() = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <style name="Theme.App" parent="android:Theme.Material.Light.NoActionBar" />
</resources>
"""

fun generateStringsXml(appName: String) = """<?xml version="1.0" encoding="utf-8"?>
<resources>
    <string name="app_name">$appName</string>
</resources>
"""
