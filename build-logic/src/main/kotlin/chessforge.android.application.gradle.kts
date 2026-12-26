import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.application")
    id("org.jetbrains.kotlin.plugin.compose")
    id("org.jetbrains.kotlin.plugin.serialization")
    id("androidx.baselineprofile")
}

android {
    compileSdk {
        version = release(catalog.int("compileSdk")) { minorApiLevel = catalog.int("compileSdkMinor") }
    }
    defaultConfig {
        minSdk = catalog.int("minSdk")
        targetSdk = catalog.int("targetSdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    buildFeatures { compose = true }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    testOptions.unitTests {
        isIncludeAndroidResources = true
        all {
            it.maxHeapSize = "3g"
            // Drawing whole screens takes long, and each process needs much memory.
            it.maxParallelForks = (Runtime.getRuntime().availableProcessors() / 2).coerceIn(1, 3)
        }
    }
    lint {
        warningsAsErrors = true
        checkDependencies = true
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        allWarningsAsErrors = true
    }
}

dependencies {
    val bom = platform(catalog.lib("compose-bom"))
    "implementation"(bom)
    "implementation"(catalog.lib("compose-ui"))
    "implementation"(catalog.lib("compose-foundation"))
    "implementation"(catalog.lib("compose-material3"))

    "testImplementation"(bom)
    "testImplementation"(catalog.lib("junit4"))
    "testImplementation"(catalog.lib("truth"))
    "testImplementation"(catalog.lib("robolectric"))
    "testImplementation"(catalog.lib("androidx-test-core"))
    "testImplementation"(catalog.lib("androidx-test-junit"))
    "testImplementation"(catalog.lib("compose-ui-test-junit4"))
    "androidTestImplementation"(bom)
    "androidTestImplementation"(catalog.lib("truth"))
    "androidTestImplementation"(catalog.lib("androidx-test-junit"))
    "androidTestImplementation"(catalog.lib("androidx-test-runner"))
    "androidTestImplementation"(catalog.lib("compose-ui-test-junit4"))
    "debugImplementation"(catalog.lib("compose-ui-test-manifest"))
}
