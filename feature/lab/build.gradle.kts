plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.lab"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.data)
    api(projects.ui.study)
    // Shares the names of players and the pages of lessons.
    implementation(projects.feature.play)
    implementation(projects.feature.learn)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(projects.ui.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}
