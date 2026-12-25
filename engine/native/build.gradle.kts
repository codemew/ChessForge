import java.net.URI
import java.security.MessageDigest

/**
 * Owns the vendored Stockfish sources: fetches the network they embed and compiles the engine for this
 * machine so that JVM tests can use it. The Android build lives in :engine:stockfish.
 */
plugins {
    base
}

/** Downloads Stockfish's evaluation network. The file name is the start of its SHA-256 digest. */
@CacheableTask
abstract class FetchNetwork : DefaultTask() {
    @get:Input abstract val sha256: Property<String>
    @get:Input abstract val sources: ListProperty<String>
    @get:OutputDirectory abstract val outputDirectory: DirectoryProperty

    @TaskAction
    fun fetch() {
        val name = "nn-${sha256.get().take(12)}.nnue"
        val directory = outputDirectory.get().asFile
        directory.listFiles()?.filter { it.name != name }?.forEach { it.delete() }
        val target = directory.resolve(name)
        val failures = mutableListOf<String>()
        for (source in sources.get()) {
            try {
                val connection = URI("$source/$name").toURL().openConnection()
                connection.connectTimeout = 30_000
                connection.readTimeout = 60_000
                val digest = MessageDigest.getInstance("SHA-256")
                connection.getInputStream().use { input ->
                    target.outputStream().use { output ->
                        val buffer = ByteArray(1 shl 16)
                        while (true) {
                            val count = input.read(buffer)
                            if (count < 0) break
                            digest.update(buffer, 0, count)
                            output.write(buffer, 0, count)
                        }
                    }
                }
                val actual = digest.digest().joinToString("") { "%02x".format(it) }
                if (actual == sha256.get()) return
                failures += "$source: checksum mismatch ($actual)"
            } catch (e: java.io.IOException) {
                failures += "$source: $e"
            }
        }
        target.delete()
        throw GradleException("Could not fetch $name:\n" + failures.joinToString("\n"))
    }
}

/** Compiles the engine for the machine running Gradle. Needs CMake and a C++17 compiler on the PATH. */
abstract class BuildHostEngine @Inject constructor(private val exec: ExecOperations) : DefaultTask() {
    @get:InputFiles @get:PathSensitive(PathSensitivity.RELATIVE) abstract val sources: ConfigurableFileCollection
    @get:InputDirectory @get:PathSensitive(PathSensitivity.RELATIVE) abstract val network: DirectoryProperty
    @get:Internal abstract val projectDirectory: DirectoryProperty
    @get:Internal abstract val buildDirectory: DirectoryProperty
    @get:OutputFile abstract val executable: RegularFileProperty

    @TaskAction
    fun build() {
        val build = buildDirectory.get().asFile.path
        exec.exec {
            commandLine(
                "cmake", "-S", projectDirectory.get().asFile.path, "-B", build,
                "-DCMAKE_BUILD_TYPE=Release", "-DNETWORK_DIR=${network.get().asFile.path}",
            )
        }
        exec.exec { commandLine("cmake", "--build", build, "--config", "Release", "--parallel") }
    }
}

val networkDirectory = layout.buildDirectory.dir("network")

val fetchNetwork = tasks.register<FetchNetwork>("fetchNetwork") {
    description = "Downloads and verifies the NNUE network embedded in Stockfish."
    // Must match EvalFileDefaultName in stockfish/src/evaluate.h.
    sha256 = "1a298aa575a085434d29027978dc36867fe9c5bcea9376654b7a8eba1e52dfc2"
    sources = listOf(
        "https://tests.stockfishchess.org/api/nn",
        "https://data.stockfishchess.org/nn",
    )
    outputDirectory = networkDirectory
}

val buildHostEngine = tasks.register<BuildHostEngine>("buildHostEngine") {
    description = "Compiles the vendored Stockfish for this machine."
    dependsOn(fetchNetwork)
    sources.from("CMakeLists.txt", fileTree("stockfish/src"))
    network = networkDirectory
    projectDirectory = layout.projectDirectory
    buildDirectory = layout.buildDirectory.dir("host")
    executable = layout.buildDirectory.file("host/stockfish")
}

configurations.consumable("network")
configurations.consumable("hostEngine")

artifacts {
    add("network", networkDirectory) { builtBy(fetchNetwork) }
    add("hostEngine", buildHostEngine)
}
