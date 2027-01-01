plugins {
    id("chessforge.android.application")
}

/** The release workflow sets the version. Android only updates to a higher code, so the code follows the name. */
val appVersion = providers.gradleProperty("appVersion").getOrElse("0.1.0")

android {
    namespace = "com.chessforge.app"

    // Lets the Android Gradle plugin strip debug symbols from the engine.
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        applicationId = "com.chessforge.app"
        versionCode = appVersion.split(".").map(String::toInt).let { (major, minor, patch) -> major * 10_000 + minor * 100 + patch }
        versionName = appVersion
    }

    buildFeatures { buildConfig = true }

    buildTypes {
        release {
            isMinifyEnabled = true
            isShrinkResources = true
            proguardFiles(getDefaultProguardFile("proguard-android-optimize.txt"))
        }
    }

    testOptions.unitTests.all {
        it.systemProperty("robolectric.graphicsMode", "NATIVE")
        it.systemProperty("robolectric.pixelCopyRenderMode", "hardware")
        // Each test class drives the whole app, so let two run side by side.
        it.maxParallelForks = 2
    }

    // One APK per processor type, because each carries its own copy of Stockfish and its network.
    splits.abi {
        isEnable = true
        reset()
        include("arm64-v8a", "x86_64")
    }

    // The language is chosen in the app, so a store must not leave out the one that the device does not speak.
    bundle.language.enableSplit = false

    packaging {
        // Stockfish is a program, not a library. Android only runs programs from the directory it extracts
        // native libraries to, so extraction must stay on.
        jniLibs.useLegacyPackaging = true
    }
}

dependencies {
    implementation(projects.core.data)
    implementation(projects.engine.stockfish)
    implementation(projects.ui.design)
    implementation(projects.ui.board)
    implementation(projects.ui.coach)
    implementation(projects.feature.play)
    implementation(projects.feature.learn)
    implementation(projects.feature.train)
    implementation(projects.feature.lab)
    implementation(projects.feature.library)
    implementation(projects.feature.progress)
    implementation(projects.feature.remind)
    implementation(projects.feature.settings)
    implementation(projects.feature.sync)
    implementation(projects.feature.update)

    implementation(libs.androidx.core)
    implementation(libs.androidx.splashscreen)
    implementation(libs.androidx.activity.compose)
    implementation(libs.androidx.lifecycle.runtime.compose)
    implementation(libs.androidx.lifecycle.viewmodel.compose)
    implementation(libs.androidx.lifecycle.process)
    implementation(libs.androidx.navigation.compose)
    implementation(libs.androidx.window)
    // Hands the profile to Android when the app was not installed by a store.
    implementation(libs.androidx.profileinstaller)
    implementation(libs.kotlinx.coroutines.android)
    implementation(libs.kotlinx.serialization.json)

    baselineProfile(projects.benchmark)

    testImplementation(projects.core.engine)
    testImplementation(projects.ui.testing)
    testImplementation(libs.androidx.window.testing)
    testImplementation(libs.kotlinx.coroutines.test)
}

// The app's own tests play against the same vendored Stockfish, compiled for this machine.
val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.withType<Test>().configureEach {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}
