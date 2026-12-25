plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.board"
    testOptions.unitTests.all { it.systemProperty("robolectric.graphicsMode", "NATIVE") }
}

dependencies {
    api(projects.core.chess)
    implementation(projects.ui.design)
}
