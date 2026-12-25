plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.chess)
    api(projects.core.engine)
    api(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
}

val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.register<JavaExec>("levelLadder") {
    group = "verification"
    description = "Measures whether each computer level beats the one below it. Takes about a minute."
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.game.LevelLadderKt"
    inputs.files(hostEngine)
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}
