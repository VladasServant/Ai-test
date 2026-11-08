plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
    alias(libs.plugins.kotlin.serialization)
}

android {
    namespace = "com.example.mastersfinalwork.core.network"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.retrofit.core)
    implementation(libs.retrofit.kotlin.serialization)
    implementation(libs.okhttp.logging)
    implementation(libs.kotlinx.serialization.json)
}
