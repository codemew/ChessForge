plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.study"
}

dependencies {
    api(projects.ui.board)
    api(projects.ui.coach)
    api(projects.ui.design)
}
