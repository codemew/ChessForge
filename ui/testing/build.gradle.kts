plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.testing"
}

// Only ever used by the tests of other modules, so the tools for testing belong to its main code.
dependencies {
    api(projects.ui.study)
    api(platform(libs.compose.bom))
    api(libs.compose.ui.test.junit4)
    api(libs.robolectric)
    api(libs.androidx.test.core)
    api(libs.androidx.test.junit)
    api(libs.junit4)
    api(libs.truth)
}
