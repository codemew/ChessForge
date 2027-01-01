package com.chessforge.app

import android.app.Application
import android.content.Context
import android.content.res.Configuration
import androidx.lifecycle.DefaultLifecycleObserver
import androidx.lifecycle.LifecycleOwner
import androidx.lifecycle.ProcessLifecycleOwner
import com.chessforge.data.UpdateMode
import com.chessforge.engine.ChessEngine
import com.chessforge.remind.ReminderOwner
import com.chessforge.remind.Reminders
import com.chessforge.stockfish.BundledStockfish
import com.chessforge.update.UpdateJob
import com.chessforge.update.Updater
import com.chessforge.update.UpdaterOwner
import kotlin.random.Random
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

open class ChessForgeApplication : Application(), UpdaterOwner, ReminderOwner {

    lateinit var container: AppContainer
        private set

    override val updater: Updater? get() = container.updater
    override val reminders: Reminders get() = container.reminders

    override fun attachBaseContext(base: Context) = super.attachBaseContext(Languages.wanted()?.let(base::createConfigurationContext) ?: base)

    override fun onConfigurationChanged(newConfig: Configuration) {
        super.onConfigurationChanged(newConfig)
        Languages.apply(this)
    }

    override fun onCreate() {
        super.onCreate()
        Languages.tell(this)
        container = AppContainer(this, createEngine(), createUpdates(), createRandom())
        // After an update, stored games may have to be read anew.
        container.reviews.refresh()
        ProcessLifecycleOwner.get().lifecycle.addObserver(object : DefaultLifecycleObserver {
            override fun onStart(owner: LifecycleOwner) {
                container.engine.wake()
                container.sounds.prepare()
                reminders.onOpen()
                updater?.onReturn()
            }

            override fun onResume(owner: LifecycleOwner) {
                updater?.onFront()
            }

            // The engine holds well over 100 MB. It starts again by itself when next needed.
            override fun onStop(owner: LifecycleOwner) {
                container.scope.launch { container.engine.rest() }
                container.scope.launch { reminders.onLeave() }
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
