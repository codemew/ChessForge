import org.jetbrains.kotlin.gradle.dsl.JvmTarget

/** Platform-free Kotlin: no Android imports can leak in here. */
plugins {
    id("org.jetbrains.kotlin.jvm")
}

java {
    sourceCompatibility = JavaVersion.VERSION_17
    targetCompatibility = JavaVersion.VERSION_17
}

kotlin {
    compilerOptions {
        jvmTarget = JvmTarget.JVM_17
        allWarningsAsErrors = true
    }
}

dependencies {
    "testImplementation"(catalog.lib("junit4"))
    "testImplementation"(catalog.lib("truth"))
}

tasks.withType<Test>().configureEach {
    testLogging { exceptionFormat = org.gradle.api.tasks.testing.logging.TestExceptionFormat.FULL }
}
