package com.example.generator.templates

import com.example.generator.NetworkLibrary

fun generateCoreBuildGradle(moduleName: String, packageName: String) = """
${if (moduleName == "domain") """
plugins {
    alias(libs.plugins.kotlin.jvm)
}

dependencies {
    implementation(libs.coroutines.core)
}
""" else if (moduleName == "common") """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.coroutines.android)
}
""" else if (moduleName == "designsystem") """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.compose")
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    // UI components and theming
}
""" else """
plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "$packageName.core.$moduleName"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    ${if (moduleName == "data") "\n    implementation(project(\":core:network\"))\n    implementation(project(\":core:database\"))" else ""}
}
"""}
"""

fun generateFeatureBuildGradle(featureName: String, packageName: String) = """
plugins {
    id("mastersfinalwork.android.feature")
}

android {
    namespace = "$packageName.feature.$featureName"
}

dependencies {
    // Feature specific dependencies
}
"""

fun generateResultClass(packageName: String) = """
package $packageName.core.common

import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart

sealed interface Result<out T> {
    data class Success<T>(val data: T) : Result<T>
    data class Error(val exception: Throwable) : Result<Nothing>
    data object Loading : Result<Nothing>
}

fun <T> Flow<T>.asResult(): Flow<Result<T>> {
    return this
        .map<T, Result<T>> { Result.Success(it) }
        .onStart { emit(Result.Loading) }
        .catch { emit(Result.Error(it)) }
}
"""
