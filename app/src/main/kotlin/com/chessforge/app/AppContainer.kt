package com.chessforge.app

import android.content.Context
import com.chessforge.analysis.Analyst
import com.chessforge.data.SettingsRepository
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.StockfishOpponent
import com.chessforge.play.GameStarter
import com.chessforge.update.Updater
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.launch

/** The objects that live as long as the app. Small enough to wire by hand. */
class AppContainer(context: Context, val engine: ChessEngine, updates: Updates? = null) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val clock: () -> Long = System::currentTimeMillis
    private val storage = Storage(context, scope)
    val games = storage.games
    val reviews = storage.reviews
    val practice = storage.practice
    val settings = SettingsRepository(context)
    val starter = GameStarter(games, clock)
    val opponent: ComputerOpponent = StockfishOpponent(engine)
    val analyst = Analyst(engine)

    /** Null where the app does not update itself. */
    val updater: Updater? = updates?.updater(context, settings.settings, scope, clock)

    /** From the board on a table to the flat one, or back. Kept for the next game too. */
    fun changeView() {
        scope.launch { settings.update { it.copy(tiltedBoard = !it.tiltedBoard) } }
    }
}
