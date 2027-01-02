plugins {
    id("chessforge.jvm.library")
}

dependencies {
    api(projects.core.chess)
    implementation(libs.kotlinx.coroutines.core)

    testImplementation(libs.kotlinx.coroutines.test)
}

tasks.register<JavaExec>("photoScore") {
    group = "verification"
    description = "Measures how well photos are read: -Pphotos=<table, see PhotoScore.kt> [-Pshow=show]"
    classpath = sourceSets.test.get().runtimeClasspath
    mainClass = "com.chessforge.vision.PhotoScoreKt"
    args(listOf("photos", "show").map { providers.gradleProperty(it).getOrElse("") })
}
