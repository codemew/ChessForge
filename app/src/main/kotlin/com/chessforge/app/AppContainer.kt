package com.chessforge.app

import android.content.Context
import com.chessforge.analysis.Analyst
import com.chessforge.data.SettingsRepository
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.StockfishOpponent
import com.chessforge.play.GameStarter
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob

/** The objects that live as long as the app. Small enough to wire by hand. */
class AppContainer(context: Context, val engine: ChessEngine) {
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
}
