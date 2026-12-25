package com.chessforge.stockfish

import android.content.Context
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineSettings
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.UciEngine
import java.io.File

/** The Stockfish executable packaged with the app. */
object BundledStockfish {

    /**
     * Creates an engine that starts on first use.
     *
     * Android 10 and later only allow running executables from the native library directory, which is why
     * the binary is packaged as `libstockfish.so` and extracted at install time.
     */
    fun create(context: Context): ChessEngine {
        val executable = File(context.applicationInfo.nativeLibraryDir, "libstockfish.so")
        val cores = Runtime.getRuntime().availableProcessors()
        return UciEngine(
            launcher = ProcessLauncher(executable.path),
            // Two threads at most: opponents need little strength, and heat and battery matter more.
            settings = EngineSettings(threads = if (cores >= 6) 2 else 1, hashMegabytes = 32),
        )
    }
}
