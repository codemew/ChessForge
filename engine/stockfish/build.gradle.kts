plugins {
    id("chessforge.android.library")
}

val network = configurations.create("network") { isCanBeConsumed = false }

android {
    namespace = "com.chessforge.stockfish"
    ndkVersion = libs.versions.ndk.get()

    defaultConfig {
        // 64-bit only: every device Google Play still certifies for Android 8+ tablets and phones, plus
        // emulators and ChromeOS. Each ABI adds about 95 MB, so more would mostly add download size.
        ndk { abiFilters += listOf("arm64-v8a", "x86_64") }
        externalNativeBuild.cmake {
            targets += "stockfish"
            arguments += listOf(
                "-DNETWORK_DIR=${project(":engine:native").layout.buildDirectory.dir("network").get().asFile.path}",
                "-DANDROID_STL=c++_static",
            )
        }
    }

    externalNativeBuild.cmake {
        path = file("../native/CMakeLists.txt")
        version = libs.versions.cmake.get()
    }
}

dependencies {
    api(projects.core.engine)
    network(project(":engine:native", configuration = "network"))
}

tasks.configureEach {
    if (name.startsWith("configureCMake") || name.startsWith("buildCMake")) inputs.files(network)
}
