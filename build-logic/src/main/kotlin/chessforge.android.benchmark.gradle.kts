import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/** A module that drives the finished app on a device, from outside. */
plugins {
    id("com.android.test")
    id("androidx.baselineprofile")
}

android {
    compileSdk {
        version = release(catalog.int("compileSdk")) { minorApiLevel = catalog.int("compileSdkMinor") }
    }
    defaultConfig {
        // The tools need Android 9.
        minSdk = 28
        targetSdk = catalog.int("targetSdk")
        testInstrumentationRunner = "androidx.test.runner.AndroidJUnitRunner"
    }
    compileOptions {
        sourceCompatibility = JavaVersion.VERSION_17
        targetCompatibility = JavaVersion.VERSION_17
    }
    lint {
        warningsAsErrors = true
        disable += setOf("GradleDependency", "NewerVersionAvailable", "AndroidGradlePluginVersion")
    }
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        allWarningsAsErrors = true
    }
}

baselineProfile { useConnectedDevices = true }
