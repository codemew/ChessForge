plugins {
    id("chessforge.android.library")
    id("org.jetbrains.kotlin.plugin.compose")
}

android {
    buildFeatures { compose = true }
}

dependencies {
    val bom = platform(catalog.lib("compose-bom"))
    "implementation"(bom)
    "implementation"(catalog.lib("compose-ui"))
    "implementation"(catalog.lib("compose-foundation"))
    "implementation"(catalog.lib("compose-material3"))
    "implementation"(catalog.lib("compose-ui-tooling-preview"))
    "debugImplementation"(catalog.lib("compose-ui-tooling"))

    "testImplementation"(bom)
    "testImplementation"(catalog.lib("compose-ui-test-junit4"))
    "testImplementation"(catalog.lib("robolectric"))
    "testImplementation"(catalog.lib("androidx-test-core"))
    "testImplementation"(catalog.lib("androidx-test-junit"))
    "debugImplementation"(catalog.lib("compose-ui-test-manifest"))
}
