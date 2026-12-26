package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Teacher
import com.chessforge.data.SettingsRepository
import com.chessforge.data.Storage
import com.chessforge.data.played
import com.chessforge.engine.ChessEngine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.StockfishOpponent
import com.chessforge.game.Style
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.Ambushes
import com.chessforge.knowledge.Endgame
import com.chessforge.knowledge.JournalTheme
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Repertoire
import com.chessforge.knowledge.Traps
import com.chessforge.opponent.Library
import com.chessforge.opponent.StyledCharacter
import com.chessforge.opponent.Twin
import com.chessforge.play.GameStarter
import com.chessforge.player.Count
import com.chessforge.player.NextLesson
import com.chessforge.player.Outcome
import com.chessforge.player.newLesson
import com.chessforge.player.nextChallenge
import com.chessforge.player.puzzleStrength
import com.chessforge.player.twin
import com.chessforge.train.AmbushUi
import com.chessforge.update.Updater
import java.util.Locale
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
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
    val notebook = storage.notebook
    val journal = storage.journal
    val settings = SettingsRepository(context)
    val backups = storage.backups(context, settings)
    val starter = GameStarter(games, clock)
    private val power = context.getSystemService(PowerManager::class.java)
    val analyst = Analyst(engine) { power.isPowerSaveMode || Build.VERSION.SDK_INT >= 29 && power.currentThermalStatus >= PowerManager.THERMAL_STATUS_SEVERE }

    /** A game or a file that another app has sent, until it has been read. */
    val received = MutableStateFlow<Intent?>(null)

    private val language = Locale.getDefault().language
    private val openings by lazy { Openings.load(language) }
    private val traps by lazy { Traps.load(language) }

    private val lessons = scope.async(start = CoroutineStart.LAZY) { Academy.load(language) }

    private val library = scope.async(start = CoroutineStart.LAZY) { Library(Repertoire.load(), openings, traps) }

    /** The openings that can be asked for. */
    suspend fun openings(): List<OpeningGuide> = withContext(Dispatchers.Default) { openings.guides }

    /** What people keep writing about in their journals. */
    fun journalThemes(): List<JournalTheme> = JournalTheme.all(language)

    private val ambushes by lazy { Ambushes.load() }

    /** The kinds of ambushes there are, with how the player has fared in each. */
    val ambushRecords: Flow<List<AmbushUi>> = study.tries.map { tries ->
        val byTopic = tries.groupBy { it.topic }
        (listOf(Ambush.OPENING) + ambushes.themes).map { theme ->
            val own = byTopic[Ambushes.topicOf(theme)].orEmpty()
            AmbushUi(theme, Count(own.size, own.count { it.outcome == Outcome.ALONE }))
        }
    }.flowOn(Dispatchers.Default)

    /** Starts a game with something lurking that the player has not met, or not for the longest time. Returns its id. */
    suspend fun startAmbush(theme: String): String = withContext(Dispatchers.Default) {
        val seen = study.seenAt()
        val level = nextChallenge(games.summaries.first().played(), reviews.player.first().focus).level
        val coaching = settings.settings.first().coaching
        if (theme == Ambush.OPENING) {
            val trap = traps.all.shuffled().minBy { seen[Ambushes.taskOf(it.id)] ?: 0L }
            return@withContext starter.start(GameMode.VersusComputer(trap.by.opposite, level, takebacksAllowed = true, coaching, style = Style.TRAPPER, opening = Ambush.of(trap).asOpening()))
        }
        val strength = puzzleStrength(study.tries.first(), academy().problems::ratingOf, reviews.player.first().strength)
        val entry = ambushes.choose(theme, strength, seen)
        starter.start(GameMode.VersusComputer(entry.side, level, takebacksAllowed = true, coaching, style = Style.HUNTER, opening = entry.ambush.asOpening()), entry.position)
    }

    /** Keeps how the player has fared in an ambush. */
    fun noteAmbush(ambush: Ambush, hasFallen: Boolean, millis: Long) =
        study.note(Ambushes.taskOf(ambush.id), Ambushes.topicOf(ambush.theme), if (hasFallen) Outcome.SHOWN else Outcome.ALONE, millis)

    /** To be played out against the engine. */
    val endgames: List<Endgame> by lazy { Endgame.all(language) }

    /** What can be said about openings. */
    suspend fun openingBooks(): Pair<Openings, Traps> = withContext(Dispatchers.Default) { openings to traps }

    /** An opponent for one game. What the Twin knows about the player is read when it is first asked, and then stays the same. */
    fun newOpponent(): ComputerOpponent {
        val twin = scope.async(start = CoroutineStart.LAZY) { twin() }
        return StockfishOpponent(engine, character = StyledCharacter(engine, library::await, twin::await))
    }

    private suspend fun twin(): Twin? {
        val played = games.loadAll().mapNotNull { record -> record.mode.ownSide?.let { it to record.game } }
        return reviews.player.first().twin(played)
    }

    /** A lesson that helps against this kind of mistake and that the player has not learned yet, if there is one. */
    suspend fun lessonFor(cause: Cause): NextLesson? = newLesson(academy(), study.lessons.first(), cause, reviews.player.first().strength)

    /** The curriculum. Read once, when it is first wanted. */
    suspend fun academy(): Academy = lessons.await()

    /** Null where the app does not update itself. */
    val updater: Updater? = updates?.updater(context, settings.settings, scope, clock)

    /** Knows what the player has already heard in other games. */
    suspend fun teacherFor(record: GameRecord): Teacher? {
        val mode = record.mode as? GameMode.VersusComputer ?: return null
        val memory = teaching.memoryFor(record.id)
        return withContext(Dispatchers.Default) { Teacher(openings, traps, mode.humanSide, mode.level, memory, offers = mode.opening == null) }
    }

    fun setCoaching(coaching: Coaching) {
        scope.launch { settings.update { it.copy(coaching = coaching) } }
    }

    /** From the board on a table to the flat one, or back. Kept for the next game too. */
    fun changeView() {
        scope.launch { settings.update { it.copy(tiltedBoard = !it.tiltedBoard) } }
    }
}
