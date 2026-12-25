plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.coach"
}

dependencies {
    api(projects.core.analysis)
    api(projects.ui.board)

    testImplementation(libs.androidx.test.core)
}
