plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.learn"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.data)
    api(projects.ui.study)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(projects.ui.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}
