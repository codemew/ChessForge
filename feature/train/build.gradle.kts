plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.train"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.data)
    // Training runs on the same pages as a lesson.
    api(projects.feature.learn)
    implementation(projects.ui.design)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(projects.ui.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}
