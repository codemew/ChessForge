plugins {
    id("chessforge.android.room")
}

android {
    namespace = "com.chessforge.data"
}

dependencies {
    api(projects.core.game)
    api(projects.core.analysis)
    implementation(libs.androidx.datastore.preferences)
    implementation(libs.kotlinx.coroutines.android)

    testImplementation(libs.robolectric)
    testImplementation(libs.androidx.test.core)
    testImplementation(libs.androidx.test.junit)
    testImplementation(libs.kotlinx.coroutines.test)
}
