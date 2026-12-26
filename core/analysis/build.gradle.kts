plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.game)
    api(projects.core.knowledge)

    testImplementation(libs.kotlinx.coroutines.test)
}

val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.test {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}

tasks.register<JavaExec>("puzzleScore") {
    group = "verification"
    description = "Compares the tactic detectors with labelled puzzles: -Ppuzzles=<lichess_db_puzzle.csv> [-Pskip=n] [-Ptake=n]"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.analysis.PuzzleScoreKt"
    args(listOf("puzzles", "skip", "take", "show").map { providers.gradleProperty(it).getOrElse("") })
}
