/** Drives the finished app on a real device: how fast it starts, how smoothly it moves, and which code it needs first. */
plugins {
    id("chessforge.android.benchmark")
}

android {
    namespace = "com.chessforge.benchmark"
    targetProjectPath = ":app"
}

dependencies {
    implementation(libs.androidx.test.junit)
    implementation(libs.androidx.test.uiautomator)
    implementation(libs.androidx.benchmark.macro)
}
