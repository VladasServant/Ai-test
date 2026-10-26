plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "com.example.mastersfinalwork.core.common"
}

dependencies {
    implementation(project(":core:domain"))
    implementation(libs.coroutines.android)
}
