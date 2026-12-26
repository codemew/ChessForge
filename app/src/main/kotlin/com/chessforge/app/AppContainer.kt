package com.chessforge.app

import android.content.Context
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Teacher
import com.chessforge.data.SettingsRepository
import com.chessforge.data.Storage
import com.chessforge.engine.ChessEngine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.StockfishOpponent
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Traps
import com.chessforge.play.GameStarter
import com.chessforge.update.Updater
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The objects that live as long as the app. Small enough to wire by hand. */
class AppContainer(context: Context, val engine: ChessEngine, updates: Updates? = null) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val clock: () -> Long = System::currentTimeMillis
    private val storage = Storage(context, scope, clock)
    val games = storage.games
    val reviews = storage.reviews
    val practice = storage.practice
    val teaching = storage.teaching
    val study = storage.study
    val settings = SettingsRepository(context)
    val starter = GameStarter(games, clock)
    val opponent: ComputerOpponent = StockfishOpponent(engine)
    val analyst = Analyst(engine)

    private val language = Locale.getDefault().language
    private val openings by lazy { Openings.load(language) }
    private val traps by lazy { Traps.load(language) }

    private val lessons = scope.async(start = CoroutineStart.LAZY) { Academy.load(language) }

    /** The curriculum. Read once, when it is first wanted. */
    suspend fun academy(): Academy = lessons.await()

    /** Null where the app does not update itself. */
    val updater: Updater? = updates?.updater(context, settings.settings, scope, clock)

    /** Knows what the player has already heard in other games. */
    suspend fun teacherFor(record: GameRecord): Teacher? {
        val mode = record.mode as? GameMode.VersusComputer ?: return null
        val memory = teaching.memoryFor(record.id)
        return withContext(Dispatchers.Default) { Teacher(openings, traps, mode.humanSide, mode.level, memory) }
    }

    fun setCoaching(coaching: Coaching) {
        scope.launch { settings.update { it.copy(coaching = coaching) } }
    }

    /** From the board on a table to the flat one, or back. Kept for the next game too. */
    fun changeView() {
        scope.launch { settings.update { it.copy(tiltedBoard = !it.tiltedBoard) } }
    }
}
