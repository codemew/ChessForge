plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.settings"
}

dependencies {
    api(projects.core.data)
    api(projects.ui.board)
    implementation(projects.ui.design)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
