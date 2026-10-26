package com.example.generator

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.android.tools.idea.wizard.template.impl.activities.common.generateManifest
import com.example.generator.templates.*
import java.io.File

fun RecipeExecutor.cleanArchitectureRecipe(
    moduleData: ModuleTemplateData,
    appName: String,
    packageName: String,
    includeAuthFeature: Boolean,
    networkLibrary: NetworkLibrary
) {
    val (projectData, srcOut, resOut, manifestOut) = moduleData
    val projectRoot = projectData.rootDir

    // 1. Generate version catalog (gradle/libs.versions.toml)
    val libsToml = File(projectRoot, "gradle/libs.versions.toml")
    save(generateLibsVersionsToml(networkLibrary), libsToml)

    // 2. Generate root build.gradle.kts and settings.gradle.kts
    val rootBuild = File(projectRoot, "build.gradle.kts")
    save(generateRootBuild(), rootBuild)
    val rootSettings = File(projectRoot, "settings.gradle.kts")
    save(generateRootSettings(appName, includeAuthFeature), rootSettings)
    
    // 3. Generate Build-Logic modules
    createBuildLogic(projectRoot)

    // 4. Generate Core Modules
    createCoreModules(projectRoot, packageName, networkLibrary)

    // 5. Generate Feature Modules
    createFeatureModules(projectRoot, packageName, includeAuthFeature)

    // 6. Setup the Main App module
    setupAppModule(moduleData, projectRoot, packageName, appName, srcOut, manifestOut, includeAuthFeature)
}

private fun RecipeExecutor.createBuildLogic(projectRoot: File) {
    val buildLogicRoot = File(projectRoot, "build-logic")
    save(generateBuildLogicSettings(), File(buildLogicRoot, "settings.gradle.kts"))
    save(generateBuildLogicBuild(), File(buildLogicRoot, "convention/build.gradle.kts"))
    
    val srcRoot = File(buildLogicRoot, "convention/src/main/kotlin")
    save(generateProjectExtensions(), File(srcRoot, "ProjectExtensions.kt"))
    save(generateAndroidApplicationConventionPlugin(), File(srcRoot, "AndroidApplicationConventionPlugin.kt"))
    save(generateAndroidLibraryConventionPlugin(), File(srcRoot, "AndroidLibraryConventionPlugin.kt"))
    save(generateAndroidComposeConventionPlugin(), File(srcRoot, "AndroidComposeConventionPlugin.kt"))
    save(generateAndroidFeatureConventionPlugin(), File(srcRoot, "AndroidFeatureConventionPlugin.kt"))
    save(generateAndroidHiltConventionPlugin(), File(srcRoot, "AndroidHiltConventionPlugin.kt"))
}

private fun RecipeExecutor.createCoreModules(projectRoot: File, packageName: String, networkLibrary: NetworkLibrary) {
    listOf("common", "data", "database", "designsystem", "domain", "network").forEach { module ->
        val dir = File(projectRoot, "core/$module")
        createDirectory(dir)
        save(generateCoreBuildGradle(module, packageName), File(dir, "build.gradle.kts"))
    }

    val packagePath = packageName.replace('.', '/')
    val commonResultFile = File(projectRoot, "core/common/src/main/java/$packagePath/core/common/Result.kt")
    save(generateResultClass(packageName), commonResultFile)
}

private fun RecipeExecutor.createFeatureModules(projectRoot: File, packageName: String, includeAuthFeature: Boolean) {
    val homeDir = File(projectRoot, "feature/home")
    createDirectory(homeDir)
    save(generateFeatureBuildGradle("home", packageName), File(homeDir, "build.gradle.kts"))
    
    if (includeAuthFeature) {
        val authDir = File(projectRoot, "feature/auth")
        createDirectory(authDir)
        save(generateFeatureBuildGradle("auth", packageName), File(authDir, "build.gradle.kts"))
    }
}

private fun RecipeExecutor.setupAppModule(
    moduleData: ModuleTemplateData,
    projectRoot: File, 
    packageName: String, 
    appName: String, 
    srcOut: File, 
    manifestOut: File,
    includeAuthFeature: Boolean
) {
    val appDir = File(projectRoot, "app")
    save(generateAppBuildGradle(packageName, includeAuthFeature), File(appDir, "build.gradle.kts"))
    
    save(generateBaseApplication(packageName), File(srcOut, "BaseApplication.kt"))
    save(generateMainActivity(packageName, appName), File(srcOut, "MainActivity.kt"))
    save(generateAppNavigation(packageName, includeAuthFeature), File(srcOut, "AppNavigation.kt"))
    
    // Create base manifest with application class
    generateManifest(
        moduleData = moduleData,
        activityClass = "MainActivity",
        packageName = packageName,
        isLauncher = true,
        hasNoActionBar = true,
        generateActivityTitle = false
    )
}
