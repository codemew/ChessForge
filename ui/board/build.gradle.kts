plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.board"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.chess)
    implementation(projects.ui.design)
    implementation(libs.androidx.core)
}
