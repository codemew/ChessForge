plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.coach"
}

dependencies {
    api(projects.core.analysis)
    api(projects.ui.board)
    api(projects.ui.design)

    testImplementation(libs.androidx.test.core)
}
