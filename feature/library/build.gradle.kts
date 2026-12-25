plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.library"
}

dependencies {
    api(projects.core.data)
    implementation(projects.ui.design)
    implementation(projects.ui.board)
    // Shares the wording for players and results with the game screen.
    implementation(projects.feature.play)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
