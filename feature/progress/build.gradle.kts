plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.progress"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.data)
    implementation(projects.ui.design)
    implementation(projects.ui.board)
    // Shares the names of mistakes and their remedies with the coach.
    implementation(projects.ui.coach)
    implementation(projects.feature.play)
    implementation(projects.feature.learn)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(projects.ui.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}
