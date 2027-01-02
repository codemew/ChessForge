pluginManagement {
    includeBuild("build-logic")
    repositories {
        google()
        mavenCentral()
        gradlePluginPortal()
    }
}

dependencyResolutionManagement {
    repositoriesMode = RepositoriesMode.FAIL_ON_PROJECT_REPOS
    repositories {
        google()
        mavenCentral()
    }
}

rootProject.name = "ChessForge"

enableFeaturePreview("TYPESAFE_PROJECT_ACCESSORS")

include(":core:chess")
include(":core:engine")
include(":core:game")
include(":core:knowledge")
include(":core:analysis")
include(":core:opponent")
include(":core:player")
include(":core:vision")
include(":core:data")
include(":engine:native")
include(":engine:stockfish")
include(":ui:sound")
include(":ui:design")
include(":ui:board")
include(":ui:coach")
include(":ui:study")
include(":ui:testing")
include(":feature:play")
include(":feature:learn")
include(":feature:train")
include(":feature:lab")
include(":feature:library")
include(":feature:progress")
include(":feature:remind")
include(":feature:settings")
include(":feature:sync")
include(":feature:update")
include(":app")
include(":benchmark")
