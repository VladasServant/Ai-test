plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "com.example.mastersfinalwork.core.data"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))
    implementation(project(":core:network"))
    implementation(project(":core:database"))
}
