package com.chessforge.app

import android.app.Application
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.chessforge.data.UpdateMode
import com.chessforge.engine.ChessEngine
import com.chessforge.stockfish.BundledStockfish
import com.chessforge.update.UpdateJob
import com.chessforge.update.Updater
import com.chessforge.update.UpdaterOwner
import kotlin.random.Random
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

open class ChessForgeApplication : Application(), UpdaterOwner {

    lateinit var container: AppContainer
        private set

    override val updater: Updater? get() = container.updater

    override fun onCreate() {
        super.onCreate()
        container = AppContainer(this, createEngine(), createUpdates(), createRandom())
        // After an update, stored games may have to be read anew.
        container.reviews.refresh()
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                updater?.onReturn()
            }

            override fun onResume(owner: LifecycleOwner) {
                updater?.onFront()
            }

            // The engine holds well over 100 MB. It starts again by itself when next needed.
            override fun onStop(owner: LifecycleOwner) {
                container.scope.launch { container.engine.release() }
                updater?.onLeave()
            }
        })
        updater?.let(::keepUpToDate)
    }

    private fun keepUpToDate(updater: Updater) {
        updater.start()
        container.scope.launch {
            container.settings.settings.map { it.updates to it.updatesOnMobileData }.distinctUntilChanged().collect { (mode, onMobileData) ->
                // Telling needs next to no data.
                UpdateJob.checkDaily(this@ChessForgeApplication, mode != UpdateMode.OFF, onMobileData || mode == UpdateMode.TELL)
            }
        }
    }

    protected open fun createEngine(): ChessEngine = BundledStockfish.create(this)

    protected open fun createUpdates(): Updates? = Updates.fromGitHub(this)

    /** What decides where an opponent has a choice. */
    protected open fun createRandom(): Random = Random.Default
}
