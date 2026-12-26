plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.chess)

    testImplementation(projects.core.engine)
    testImplementation(libs.kotlinx.coroutines.test)
}

val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.test {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}

tasks.register<JavaExec>("openingNames") {
    group = "verification"
    description = "Rebuilds the table of opening names from a checkout of lichess-org/chess-openings: -Popenings=<folder>"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.knowledge.BuildOpeningNamesKt"
    args(providers.gradleProperty("openings").getOrElse(""), layout.projectDirectory.file("src/main/resources/knowledge/names.tsv").asFile.path)
}
