plugins {
    `kotlin-dsl`
}

// Every Gradle plugin is loaded here, in one class loader, so that they can see each other.
dependencies {
    implementation(libs.gradle.android)
    implementation(libs.gradle.kotlin)
    implementation(libs.gradle.compose)
    implementation(libs.gradle.serialization)
    implementation(libs.gradle.ksp)
    implementation(libs.gradle.room)
    implementation(libs.gradle.baselineprofile)
}
