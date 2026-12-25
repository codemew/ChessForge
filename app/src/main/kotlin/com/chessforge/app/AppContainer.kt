package com.chessforge.app

import android.content.Context
import com.chessforge.data.GameRepository
import com.chessforge.data.SettingsRepository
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
    val games = GameRepository(context, scope)
    val settings = SettingsRepository(context)
    val starter = GameStarter(games, clock)
    val opponent: ComputerOpponent = StockfishOpponent(engine)
}
