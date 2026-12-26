plugins {
    id("chessforge.android.compose")
}

android {
    namespace = "com.chessforge.play"
    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
    }
}

dependencies {
    api(projects.core.game)
    api(projects.core.data)
    implementation(projects.ui.design)
    implementation(projects.ui.board)
    implementation(projects.ui.coach)
    api(projects.ui.study)
    implementation(projects.feature.learn)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)

    testImplementation(projects.ui.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}
