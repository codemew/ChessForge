package com.chessforge.engine

import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.ReceiveChannel
import java.io.IOException
import kotlin.concurrent.thread

/** A line-based connection to a running engine. */
interface EngineTransport {
    /** Lines written by the engine. Closes when the engine exits. */
    val output: ReceiveChannel<String>

    /** @throws IOException if the engine is gone. */
    fun send(command: String)

    /** Ends the engine immediately. Safe to call repeatedly. */
    fun close()
}

fun interface EngineLauncher {
    /** Starts a new engine. Called on a background thread. */
    fun launch(): EngineTransport
}

/** Runs an engine as a child process, so an engine crash can never take the app down with it. */
class ProcessLauncher(private val executable: String) : EngineLauncher {

    override fun launch(): EngineTransport = ProcessTransport(ProcessBuilder(executable).redirectErrorStream(true).start())

    private class ProcessTransport(private val process: Process) : EngineTransport {
        private val lines = Channel<String>(Channel.UNLIMITED)
        private val writer = process.outputStream.bufferedWriter()

        override val output: ReceiveChannel<String> = lines

        init {
            thread(name = "engine-output", isDaemon = true) {
                try {
                    process.inputStream.bufferedReader().forEachLine { lines.trySend(it) }
                } catch (_: IOException) {
                    // The stream breaks when the process is destroyed; the channel close below reports it.
                } finally {
                    lines.close()
                }
            }
        }

        override fun send(command: String) {
            synchronized(writer) {
                writer.write(command)
                writer.write("\n")
                writer.flush()
            }
        }

        override fun close() {
            process.destroy()
        }
    }
}
