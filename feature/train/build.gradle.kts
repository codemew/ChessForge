plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.train"
}

dependencies {
    api(projects.core.data)
    // Training runs on the same pages as a lesson.
    api(projects.feature.learn)
    implementation(projects.ui.design)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
}
