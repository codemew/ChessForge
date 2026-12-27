plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.sound"
}

dependencies {
    implementation(libs.androidx.core)
    implementation(libs.kotlinx.coroutines.android)
}
