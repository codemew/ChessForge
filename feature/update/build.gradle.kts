plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.update"
}

dependencies {
    api(projects.core.data)
    implementation(projects.ui.design)
    implementation(libs.androidx.core)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
