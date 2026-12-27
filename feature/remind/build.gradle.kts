plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.remind"
}

dependencies {
    api(projects.core.data)
    implementation(projects.core.player)
    implementation(projects.ui.design)
    implementation(libs.androidx.core)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.kotlinx.coroutines.test)
}
