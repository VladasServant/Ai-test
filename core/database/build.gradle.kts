plugins {
    id("mastersfinalwork.android.library")
    id("mastersfinalwork.android.hilt")
}

android {
    namespace = "com.example.mastersfinalwork.core.database"
}

dependencies {
    implementation(project(":core:common"))
    implementation(project(":core:domain"))

    implementation(libs.room.runtime)
    implementation(libs.room.ktx)
    ksp(libs.room.compiler)
}
