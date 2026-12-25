plugins {
    id("chessforge.android.library")
    id("com.google.devtools.ksp")
    id("androidx.room")
}

room {
    schemaDirectory("$projectDir/schemas")
}

dependencies {
    "implementation"(catalog.lib("androidx-room-runtime"))
    "implementation"(catalog.lib("androidx-room-ktx"))
    "ksp"(catalog.lib("androidx-room-compiler"))
}
