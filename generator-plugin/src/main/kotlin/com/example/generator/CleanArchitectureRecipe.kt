package com.example.generator

import com.android.tools.idea.wizard.template.ModuleTemplateData
import com.android.tools.idea.wizard.template.RecipeExecutor
import com.example.generator.templates.*
import com.intellij.openapi.application.ApplicationManager
import com.intellij.openapi.fileEditor.FileDocumentManager
import com.intellij.openapi.vfs.LocalFileSystem
import com.intellij.openapi.vfs.VfsUtil
import java.io.File

fun RecipeExecutor.forceSave(source: String, to: File) {
    if (this.javaClass.simpleName.contains("FindReferences")) return

    val app = ApplicationManager.getApplication()
    if (app == null) {
        to.parentFile?.mkdirs()
        to.writeText(source)
        return
    }

    app.runWriteAction {
        to.parentFile?.mkdirs()
        val lfs = LocalFileSystem.getInstance()
        var virtualFile = lfs.refreshAndFindFileByIoFile(to)

        if (virtualFile == null) {
            to.writeText(source)
            virtualFile = lfs.refreshAndFindFileByIoFile(to)
        } else {
            val documentManager = FileDocumentManager.getInstance()
            val cachedDocument = documentManager.getCachedDocument(virtualFile)
            if (cachedDocument != null) {
                cachedDocument.setText(source)
                documentManager.saveDocument(cachedDocument)
            } else {
                VfsUtil.saveText(virtualFile, source)
            }
        }
        virtualFile?.refresh(false, false)
    }
}

fun RecipeExecutor.cleanArchitectureRecipe(
    moduleData: ModuleTemplateData,
    appName: String,
    packageName: String,
    architecturePreset: ArchitecturePreset,
    presentationPattern: PresentationPattern,
    stateHolderType: StateHolderType,
    uiStateStyle: UiStateStyle,
    mviStyle: MviStyle,
    sideEffectStrategy: SideEffectStrategy,
    storageType: StorageType,
    includeAuthFeature: Boolean,
    networkLibrary: NetworkLibrary
) {
    val (projectData, srcOut, resOut, manifestOut) = moduleData
    val projectRoot = projectData.rootDir

    // 1. Generate version catalog (gradle/libs.versions.toml)
    val libsToml = File(projectRoot, "gradle/libs.versions.toml")
    forceSave(generateLibsVersionsToml(networkLibrary), libsToml)

    // 2. Generate root build.gradle.kts, settings.gradle.kts, gradle.properties and wrapper properties
    val rootBuild = File(projectRoot, "build.gradle.kts")
    forceSave(generateRootBuild(), rootBuild)
    val rootSettings = File(projectRoot, "settings.gradle.kts")
    forceSave(generateRootSettings(appName, includeAuthFeature, architecturePreset), rootSettings)

    val gradleProps = File(projectRoot, "gradle.properties")
    forceSave(generateGradleProperties(), gradleProps)

    val wrapperProps = File(projectRoot, "gradle/wrapper/gradle-wrapper.properties")
    forceSave(generateGradleWrapperProperties(), wrapperProps)
    
    // 3. Generate Build-Logic modules
    createBuildLogic(projectRoot, architecturePreset)

    // 4. Generate Core Modules
    createCoreModules(projectRoot, packageName, networkLibrary, architecturePreset, storageType, includeAuthFeature)

    // 5. Generate Feature Modules
    createFeatureModules(projectRoot, packageName, includeAuthFeature, architecturePreset, presentationPattern, stateHolderType, uiStateStyle, mviStyle, sideEffectStrategy)

    // 6. Setup the Main App module
    setupAppModule(moduleData, projectRoot, packageName, appName, srcOut, resOut, manifestOut, includeAuthFeature, architecturePreset)
}

fun RecipeExecutor.featureModuleRecipe(
    moduleData: ModuleTemplateData,
    featureName: String,
    packageName: String,
    presentationPattern: PresentationPattern,
    stateHolderType: StateHolderType,
    uiStateStyle: UiStateStyle,
    mviStyle: MviStyle,
    sideEffectStrategy: SideEffectStrategy,
    architecturePreset: ArchitecturePreset
) {
    val (projectData, srcOut, resOut, manifestOut) = moduleData
    val projectRoot = projectData.rootDir
    val cleanFeatureName = featureName.lowercase()
    val packagePath = packageName.replace('.', '/')

    if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) {
        // Create :feature:$cleanFeatureName:api
        val apiDir = File(projectRoot, "feature/$cleanFeatureName/api")
        createDirectory(apiDir)
        forceSave(generateFeatureBuildGradle("$cleanFeatureName.api", packageName), File(apiDir, "build.gradle.kts"))
        forceSave(generateHomeRouteClass(packageName), File(apiDir, "src/main/java/$packagePath/feature/$cleanFeatureName/api/${featureName.capitalize()}Route.kt"))

        // Create :feature:$cleanFeatureName:impl
        val implDir = File(projectRoot, "feature/$cleanFeatureName/impl")
        createDirectory(implDir)
        forceSave(generateFeatureBuildGradle("$cleanFeatureName.impl", packageName), File(implDir, "build.gradle.kts"))
        forceSave(generateHomeNav(packageName, isApiImplSplit = true), File(implDir, "src/main/java/$packagePath/feature/$cleanFeatureName/impl/${featureName.capitalize()}Nav.kt"))
        forceSave(generateHomeScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(implDir, "src/main/java/$packagePath/feature/$cleanFeatureName/impl/${featureName.capitalize()}Screen.kt"))
        forceSave(generateHomeViewModel(packageName, architecturePreset, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(implDir, "src/main/java/$packagePath/feature/$cleanFeatureName/impl/${featureName.capitalize()}ViewModel.kt"))
    } else {
        // Create :feature:$cleanFeatureName
        val featureDir = File(projectRoot, "feature/$cleanFeatureName")
        createDirectory(featureDir)
        forceSave(generateFeatureBuildGradle(cleanFeatureName, packageName), File(featureDir, "build.gradle.kts"))
        forceSave(generateHomeNav(packageName), File(featureDir, "src/main/java/$packagePath/feature/$cleanFeatureName/${featureName.capitalize()}Nav.kt"))
        forceSave(generateHomeScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy), File(featureDir, "src/main/java/$packagePath/feature/$cleanFeatureName/${featureName.capitalize()}Screen.kt"))
        forceSave(generateHomeViewModel(packageName, architecturePreset, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy), File(featureDir, "src/main/java/$packagePath/feature/$cleanFeatureName/${featureName.capitalize()}ViewModel.kt"))
    }
}

private fun RecipeExecutor.createBuildLogic(projectRoot: File, architecturePreset: ArchitecturePreset) {
    val buildLogicRoot = File(projectRoot, "build-logic")
    forceSave(generateBuildLogicSettings(), File(buildLogicRoot, "settings.gradle.kts"))
    forceSave(generateBuildLogicBuild(), File(buildLogicRoot, "convention/build.gradle.kts"))
    
    val srcRoot = File(buildLogicRoot, "convention/src/main/kotlin")
    forceSave(generateProjectExtensions(), File(srcRoot, "ProjectExtensions.kt"))
    forceSave(generateAndroidApplicationConventionPlugin(), File(srcRoot, "AndroidApplicationConventionPlugin.kt"))
    forceSave(generateAndroidLibraryConventionPlugin(), File(srcRoot, "AndroidLibraryConventionPlugin.kt"))
    forceSave(generateAndroidComposeConventionPlugin(), File(srcRoot, "AndroidComposeConventionPlugin.kt"))
    forceSave(generateAndroidFeatureConventionPlugin(architecturePreset), File(srcRoot, "AndroidFeatureConventionPlugin.kt"))
    forceSave(generateAndroidHiltConventionPlugin(), File(srcRoot, "AndroidHiltConventionPlugin.kt"))
}

private fun RecipeExecutor.createCoreModules(
    projectRoot: File, 
    packageName: String, 
    networkLibrary: NetworkLibrary,
    architecturePreset: ArchitecturePreset,
    storageType: StorageType,
    includeAuthFeature: Boolean
) {
    val packagePath = packageName.replace('.', '/')
    val coreModules = if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) {
        listOf("common", "data", "designsystem", "network")
    } else {
        listOf("common", "data", "designsystem", "domain", "network")
    }

    coreModules.forEach { module ->
        val dir = File(projectRoot, "core/$module")
        createDirectory(dir)
        forceSave(generateCoreBuildGradle(module, packageName, networkLibrary, architecturePreset, storageType), File(dir, "build.gradle.kts"))
    }

    // :core:common
    forceSave(generateResultClass(packageName), File(projectRoot, "core/common/src/main/java/$packagePath/core/common/Result.kt"))

    // :core:designsystem
    forceSave(generateDesignSystemType(packageName), File(projectRoot, "core/designsystem/src/main/java/$packagePath/core/designsystem/theme/Type.kt"))
    forceSave(generateDesignSystemTheme(packageName), File(projectRoot, "core/designsystem/src/main/java/$packagePath/core/designsystem/theme/Theme.kt"))

    // Domain models and repositories
    val domainPackage = if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "$packageName.core.data" else "$packageName.core.domain"
    val domainOutDir = if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "core/data" else "core/domain"

    forceSave(generateUserSession(packageName, domainPackage), File(projectRoot, "$domainOutDir/src/main/java/$packagePath/${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "core/data" else "core/domain"}/UserSession.kt"))
    forceSave(generateCounterRepository(packageName, domainPackage), File(projectRoot, "$domainOutDir/src/main/java/$packagePath/${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "core/data" else "core/domain"}/CounterRepository.kt"))
    if (includeAuthFeature) {
        forceSave(generateAuthRepository(packageName, domainPackage), File(projectRoot, "$domainOutDir/src/main/java/$packagePath/${if (architecturePreset == ArchitecturePreset.GoogleModernArchitecture) "core/data" else "core/domain"}/AuthRepository.kt"))
    }

    if (architecturePreset != ArchitecturePreset.GoogleModernArchitecture) {
        // :core:domain UseCases
        forceSave(generateGetCounterUseCase(packageName), File(projectRoot, "core/domain/src/main/java/$packagePath/core/domain/GetCounterUseCase.kt"))
        forceSave(generateIncrementCounterUseCase(packageName), File(projectRoot, "core/domain/src/main/java/$packagePath/core/domain/IncrementCounterUseCase.kt"))
        forceSave(generateResetCounterUseCase(packageName), File(projectRoot, "core/domain/src/main/java/$packagePath/core/domain/ResetCounterUseCase.kt"))
        if (includeAuthFeature) {
            forceSave(generateLoginUseCase(packageName), File(projectRoot, "core/domain/src/main/java/$packagePath/core/domain/LoginUseCase.kt"))
        }
    }

    // :core:network
    forceSave(generateAuthResponseDto(packageName), File(projectRoot, "core/network/src/main/java/$packagePath/core/network/AuthResponseDto.kt"))
    forceSave(generateAuthApiService(packageName, networkLibrary), File(projectRoot, "core/network/src/main/java/$packagePath/core/network/AuthApiService.kt"))
    forceSave(generateNetworkModule(packageName, networkLibrary), File(projectRoot, "core/network/src/main/java/$packagePath/core/network/NetworkModule.kt"))

    // :core:data
    if (storageType == StorageType.PreferencesDataStore) {
        forceSave(generateDataStoreModule(packageName), File(projectRoot, "core/data/src/main/java/$packagePath/core/data/DataStoreModule.kt"))
    }
    forceSave(generateCounterRepositoryImpl(packageName, domainPackage, storageType), File(projectRoot, "core/data/src/main/java/$packagePath/core/data/CounterRepositoryImpl.kt"))
    if (includeAuthFeature) {
        forceSave(generateAuthRepositoryImpl(packageName, networkLibrary, domainPackage, storageType), File(projectRoot, "core/data/src/main/java/$packagePath/core/data/AuthRepositoryImpl.kt"))
    }
    forceSave(generateDataModule(packageName, domainPackage, includeAuthFeature), File(projectRoot, "core/data/src/main/java/$packagePath/core/data/DataModule.kt"))
}

private fun RecipeExecutor.createFeatureModules(
    projectRoot: File, 
    packageName: String, 
    includeAuthFeature: Boolean,
    architecturePreset: ArchitecturePreset,
    presentationPattern: PresentationPattern,
    stateHolderType: StateHolderType,
    uiStateStyle: UiStateStyle,
    mviStyle: MviStyle,
    sideEffectStrategy: SideEffectStrategy
) {
    val packagePath = packageName.replace('.', '/')

    if (architecturePreset == ArchitecturePreset.FeatureApiImplMultiModule) {
        // :feature:home:api & :feature:home:impl
        val homeApiDir = File(projectRoot, "feature/home/api")
        createDirectory(homeApiDir)
        forceSave(generateFeatureBuildGradle("home.api", packageName), File(homeApiDir, "build.gradle.kts"))
        forceSave(generateHomeRouteClass(packageName), File(homeApiDir, "src/main/java/$packagePath/feature/home/api/HomeRoute.kt"))

        val homeImplDir = File(projectRoot, "feature/home/impl")
        createDirectory(homeImplDir)
        forceSave(generateFeatureBuildGradle("home.impl", packageName), File(homeImplDir, "build.gradle.kts"))
        forceSave(generateHomeNav(packageName, isApiImplSplit = true), File(homeImplDir, "src/main/java/$packagePath/feature/home/impl/HomeNav.kt"))
        forceSave(generateHomeScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(homeImplDir, "src/main/java/$packagePath/feature/home/impl/HomeScreen.kt"))
        forceSave(generateHomeViewModel(packageName, architecturePreset, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(homeImplDir, "src/main/java/$packagePath/feature/home/impl/HomeViewModel.kt"))

        if (includeAuthFeature) {
            val authApiDir = File(projectRoot, "feature/auth/api")
            createDirectory(authApiDir)
            forceSave(generateFeatureBuildGradle("auth.api", packageName), File(authApiDir, "build.gradle.kts"))
            forceSave(generateAuthRouteClass(packageName), File(authApiDir, "src/main/java/$packagePath/feature/auth/api/AuthRoute.kt"))

            val authImplDir = File(projectRoot, "feature/auth/impl")
            createDirectory(authImplDir)
            forceSave(generateFeatureBuildGradle("auth.impl", packageName), File(authImplDir, "build.gradle.kts"))
            forceSave(generateAuthNav(packageName, isApiImplSplit = true), File(authImplDir, "src/main/java/$packagePath/feature/auth/impl/AuthNav.kt"))
            forceSave(generateAuthScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(authImplDir, "src/main/java/$packagePath/feature/auth/impl/AuthScreen.kt"))
            forceSave(generateAuthViewModel(packageName, architecturePreset, stateHolderType, uiStateStyle, sideEffectStrategy, isApiImplSplit = true), File(authImplDir, "src/main/java/$packagePath/feature/auth/impl/AuthViewModel.kt"))
        }
    } else {
        // :feature:home
        val homeDir = File(projectRoot, "feature/home")
        createDirectory(homeDir)
        forceSave(generateFeatureBuildGradle("home", packageName), File(homeDir, "build.gradle.kts"))
        forceSave(generateHomeNav(packageName), File(homeDir, "src/main/java/$packagePath/feature/home/HomeNav.kt"))
        forceSave(generateHomeScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy), File(homeDir, "src/main/java/$packagePath/feature/home/HomeScreen.kt"))
        forceSave(generateHomeViewModel(packageName, architecturePreset, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy), File(homeDir, "src/main/java/$packagePath/feature/home/HomeViewModel.kt"))

        // :feature:auth
        if (includeAuthFeature) {
            val authDir = File(projectRoot, "feature/auth")
            createDirectory(authDir)
            forceSave(generateFeatureBuildGradle("auth", packageName), File(authDir, "build.gradle.kts"))
            forceSave(generateAuthNav(packageName), File(authDir, "src/main/java/$packagePath/feature/auth/AuthNav.kt"))
            forceSave(generateAuthScreen(packageName, presentationPattern, stateHolderType, uiStateStyle, sideEffectStrategy), File(authDir, "src/main/java/$packagePath/feature/auth/AuthScreen.kt"))
            forceSave(generateAuthViewModel(packageName, architecturePreset, stateHolderType, uiStateStyle, sideEffectStrategy), File(authDir, "src/main/java/$packagePath/feature/auth/AuthViewModel.kt"))
        }
    }
}

private fun RecipeExecutor.setupAppModule(
    moduleData: ModuleTemplateData,
    projectRoot: File, 
    packageName: String, 
    appName: String, 
    srcOut: File, 
    resOut: File,
    manifestOut: File,
    includeAuthFeature: Boolean,
    architecturePreset: ArchitecturePreset
) {
    // Delete any default theme generated by Studio wizard
    val defaultThemeDir = File(srcOut, "ui/theme")
    if (defaultThemeDir.exists()) {
        defaultThemeDir.deleteRecursively()
    }

    // Clean up default XML theme files generated by Android Studio wizard
    val valuesDir = File(resOut, "values")
    forceSave(generateThemesXml(), File(valuesDir, "themes.xml"))
    forceSave(generateStringsXml(appName), File(valuesDir, "strings.xml"))

    val valuesNightDir = File(resOut, "values-night")
    if (valuesNightDir.exists()) {
        valuesNightDir.deleteRecursively()
    }

    val appDir = File(projectRoot, "app")
    forceSave(generateAppBuildGradle(packageName, includeAuthFeature, architecturePreset), File(appDir, "build.gradle.kts"))
    
    forceSave(generateBaseApplication(packageName), File(srcOut, "BaseApplication.kt"))
    forceSave(generateMainActivity(packageName, appName), File(srcOut, "MainActivity.kt"))
    forceSave(generateAppNavigation(packageName, includeAuthFeature, architecturePreset), File(srcOut, "AppNavigation.kt"))
    
    // Create base manifest
    forceSave(generateAppManifest(appName, packageName), File(manifestOut, "AndroidManifest.xml"))
}

private fun String.capitalize(): String =
    this.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() }
