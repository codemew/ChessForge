plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.analysis)

    testImplementation(libs.kotlinx.coroutines.test)
}

val hostEngine = configurations.create("hostEngine") { isCanBeConsumed = false }
dependencies { hostEngine(project(":engine:native", configuration = "hostEngine")) }

tasks.test {
    inputs.files(hostEngine).withPropertyName("hostEngine")
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
}

tasks.register<JavaExec>("styleLadder") {
    group = "verification"
    description = "Plays every style against the universal one to measure strength and habits: -Pseconds=60 -Plevels=3,6,8 -Pstyles=attacker"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.opponent.StyleLadderKt"
    inputs.files(hostEngine)
    val engine = hostEngine.elements.map { it.single().asFile.path }
    jvmArgumentProviders.add { listOf("-Dchessforge.stockfish=${engine.get()}") }
    args(listOf("seconds", "levels", "styles").map { providers.gradleProperty(it).getOrElse("") })
}
