import org.jetbrains.kotlin.gradle.dsl.JvmTarget

plugins {
    id("com.android.library")
}

android {
    compileSdk {
        version = release(catalog.int("compileSdk")) { minorApiLevel = catalog.int("compileSdkMinor") }
    }
    defaultConfig {
        minSdk = catalog.int("minSdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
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
        // Version bumps are a deliberate change, not a build failure.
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
    "testImplementation"(catalog.lib("junit4"))
    "testImplementation"(catalog.lib("truth"))
}
