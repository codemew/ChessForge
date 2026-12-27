plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.design"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.ui.sound)
}
