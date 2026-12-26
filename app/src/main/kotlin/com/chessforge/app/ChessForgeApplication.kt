package com.chessforge.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.chessforge.engine.ChessEngine
import com.chessforge.stockfish.BundledStockfish
import kotlinx.coroutines.launch

open class ChessForgeApplication : Application() {

    lateinit var container: AppContainer
        private set

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, createEngine())
        // After an update, stored games may have to be read anew.
        container.reviews.refresh()
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            // The engine holds well over 100 MB. It starts again by itself when next needed.
            override fun onStop(owner: LifecycleOwner) {
                container.scope.launch { container.engine.release() }
            }
        })
    }

    protected open fun createEngine(): ChessEngine = BundledStockfish.create(this)
}
