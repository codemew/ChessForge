plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.chess)
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
}

// Integration tests run against the same vendored Stockfish the app ships, compiled for this machine.
val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.test {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}
