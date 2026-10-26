import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.models.ProductRelease

plugins {
    id("java")
    id("org.jetbrains.kotlin.jvm") version "2.1.10"
    id("org.jetbrains.intellij.platform") version "2.19.0"
}

group = "com.example.mastersfinalwork.generator"
version = "1.0-SNAPSHOT"

repositories {
    mavenCentral()

    intellijPlatform {
        defaultRepositories()
    }
}

dependencies {
    intellijPlatform {
        androidStudio("2024.1.1.11") // Targeting Android Studio Koala Feature Drop as a stable base. This will work in newer versions too.
        
        // We need these plugins to access Android Studio specific APIs like WizardTemplateProvider
        bundledPlugin("org.jetbrains.android")
        bundledPlugin("com.intellij.java")
    }
}

intellijPlatform {
    pluginConfiguration {
        name = "Masters Final Work Architecture Generator"
    }
}

kotlin {
    jvmToolchain(21)
}

tasks {
    withType<JavaCompile> {
        sourceCompatibility = "17"
        targetCompatibility = "17"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_17)
        }
    }
    runIde {
        val sdkPath = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: "C:/Users/${System.getProperty("user.name")}/AppData/Local/Android/Sdk"

        systemProperty("disable.android.first.run", "true")
        systemProperty("android.sdk.path", sdkPath)
        environment("ANDROID_HOME", sdkPath)
        environment("ANDROID_SDK_ROOT", sdkPath)
        environment.remove("ANDROID_PREFS_ROOT")
    }
}
