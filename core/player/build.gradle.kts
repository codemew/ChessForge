plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.analysis)
    api(projects.core.opponent)

    testImplementation(libs.kotlinx.coroutines.test)
}

val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.test {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}

tasks.register<JavaExec>("baseline") {
    group = "verification"
    description = "Measures rated games to learn what is usual at each strength; see Measuring in the test sources"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.player.MeasuringKt"
    maxHeapSize = "3g"
    inputs.files(hostEngine)
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
    args(listOf("step", "games", "reviews").map { providers.gradleProperty(it).getOrElse("") })
}
