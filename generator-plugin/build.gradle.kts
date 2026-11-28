import org.jetbrains.intellij.platform.gradle.IntelliJPlatformType
import org.jetbrains.intellij.platform.gradle.models.ProductRelease
import java.io.File
import java.time.Duration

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
    testImplementation("junit:junit:4.13.2")
    intellijPlatform {
        androidStudio("2024.2.2.13") // Android Studio Ladybug Feature Drop (JBR 21 base)
        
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
        sourceCompatibility = "21"
        targetCompatibility = "21"
    }
    withType<org.jetbrains.kotlin.gradle.tasks.KotlinCompile> {
        compilerOptions {
            jvmTarget.set(org.jetbrains.kotlin.gradle.dsl.JvmTarget.JVM_21)
        }
    }
    test {
        useJUnit()
        timeout.set(Duration.ofMinutes(30))
    }
    runIde {
        val rawSdkPath = System.getenv("ANDROID_HOME")
            ?: System.getenv("ANDROID_SDK_ROOT")
            ?: "C:/Users/${System.getProperty("user.name")}/AppData/Local/Android/Sdk"
        val normalizedSdkPath = File(rawSdkPath).absolutePath

        systemProperty("disable.android.first.run", "true")
        systemProperty("android.sdk.path", normalizedSdkPath)
        systemProperty("android.home", normalizedSdkPath)
        
        environment("ANDROID_HOME", normalizedSdkPath)
        environment("ANDROID_SDK_ROOT", normalizedSdkPath)
    }
}
