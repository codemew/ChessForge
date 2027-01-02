package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.os.Build
import android.os.PowerManager
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Memory
import com.chessforge.analysis.Teacher
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.data.HootStyle
import com.chessforge.data.Settings
import com.chessforge.data.SettingsRepository
import com.chessforge.data.SoundMode
import com.chessforge.data.Storage
import com.chessforge.data.TalkingPace
import com.chessforge.data.TwinState
import com.chessforge.data.played
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.RestingEngine
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.StockfishOpponent
import com.chessforge.game.Style
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.Ambushes
import com.chessforge.knowledge.AnswerBook
import com.chessforge.knowledge.Endgame
import com.chessforge.knowledge.JournalTheme
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.OpeningWords
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Repertoire
import com.chessforge.knowledge.Traps
import com.chessforge.knowledge.Variations
import com.chessforge.opponent.Library
import com.chessforge.opponent.StyledCharacter
import com.chessforge.play.GameStarter
import com.chessforge.play.Lore
import com.chessforge.play.label
import com.chessforge.player.Ability
import com.chessforge.player.Count
import com.chessforge.player.Curriculum
import com.chessforge.player.Experience
import com.chessforge.player.NextLesson
import com.chessforge.player.Outcome
import com.chessforge.player.OwnOpenings
import com.chessforge.player.daysInARow
import com.chessforge.player.dueLessons
import com.chessforge.player.lesson
import com.chessforge.player.lessonAbout
import com.chessforge.player.newLesson
import com.chessforge.player.nextChallenge
import com.chessforge.player.profile
import com.chessforge.player.puzzleStrength
import com.chessforge.player.queue
import com.chessforge.player.startLevel
import com.chessforge.player.startOfDay
import com.chessforge.remind.OnTheTable
import com.chessforge.remind.Reminders
import com.chessforge.sound.SoundPlayer
import com.chessforge.sound.Throat
import com.chessforge.sync.LocalSync
import com.chessforge.train.AmbushUi
import com.chessforge.update.Updater
import com.chessforge.vision.PhotoReader
import java.time.Instant
import java.time.LocalDateTime
import java.time.ZoneId
import kotlin.random.Random
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.CoroutineStart
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.async
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.flowOn
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.shareIn
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** The objects that live as long as the app. Small enough to wire by hand. */
class AppContainer(private val context: Context, bundled: ChessEngine, updates: Updates? = null, val random: Random = Random.Default) {
    val scope = CoroutineScope(SupervisorJob() + Dispatchers.Default)
    val engine = RestingEngine(bundled)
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
    val saving = PowerSaving(context, settings.settings, scope)

    /** How well the player says they play. */
    val experience: Flow<Experience?> = settings.settings.map { it.experience }.distinctUntilChanged()
    val backups = storage.backups(context, settings)

    /** The player's other devices. What comes from them may have been reviewed by an earlier version. */
    val sync = LocalSync(context, backups, scope, clock, saving.isOn::value) { reviews.refresh() }
    val starter = GameStarter(games, clock)
    private val power = context.getSystemService(PowerManager::class.java)
    val analyst = Analyst(engine) { saving.isOn.value || Build.VERSION.SDK_INT >= 29 && power.currentThermalStatus >= PowerManager.THERMAL_STATUS_SEVERE }

    /** A game or a file that another app has sent, until it has been read. */
    val received = MutableStateFlow<Intent?>(null)

    /** What the app knows about chess. */
    private val shelf = object {
        val openings by lazy { Openings.load() }
        val traps by lazy { Traps.load() }

        /** The famous ones, with a remark about each. */
        val variations by lazy { Variations.load() }
        val lessons = scope.async(start = CoroutineStart.LAZY) { Academy.load() }
        val library = scope.async(start = CoroutineStart.LAZY) { Library(Repertoire.load(), openings, traps) }
        val endgames by lazy { Endgame.all() }
        val answers by lazy { AnswerBook.load() }
        val photoReader by lazy { PhotoReader.load() }
    }

    val variations: Variations get() = shelf.variations

    /** What openings are called. */
    val openingWords: OpeningWords get() = OpeningWords.of("en")

    /** The openings that can be asked for. */
    suspend fun openings(): List<OpeningGuide> = withContext(Dispatchers.Default) { shelf.openings.guides }

    /** What people keep writing about in their journals. */
    fun journalThemes(): List<JournalTheme> = JournalTheme.all()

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
        val player = reviews.player.first()
        val known = settings.settings.first()
        val level = nextChallenge(games.summaries.first().played(), player.focus, startLevel(known.experience, player.strength)).level
        val coaching = known.coaching
        if (theme == Ambush.OPENING) {
            val trap = shelf.traps.all.shuffled().minBy { seen[Ambushes.taskOf(it.id)] ?: 0L }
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
    val endgames: List<Endgame> get() = shelf.endgames

    /** What can be said about openings. */
    suspend fun openingBooks(): Pair<Openings, Traps> = withContext(Dispatchers.Default) { shelf.run { openings to traps } }

    /** Every position in the openings with its good answers, and what can be said about them. */
    suspend fun answers(): Pair<AnswerBook, Openings> = withContext(Dispatchers.Default) { shelf.run { answers to openings } }

    /** What recognises pieces in a photo. */
    suspend fun photoReader(): PhotoReader = withContext(Dispatchers.Default) { shelf.photoReader }

    /** An opponent for one game. What the Twin knows about the player is read when it is first asked, and then stays the same. */
    fun newOpponent(): ComputerOpponent {
        val twin = scope.async(start = CoroutineStart.LAZY) { storage.twin.current() }
        return StockfishOpponent(engine, character = StyledCharacter(engine, { shelf.library.await() }, twin::await, random))
    }

    /** What the Twin knows. Whoever collects this also has it look through the games that it does not know yet. */
    val twin: Flow<TwinState> = channelFlow {
        if (saving.hasPlenty) launch { storage.twin.study(engine) }
        storage.twin.state.collect(::send)
    }.shareIn(scope, SharingStarted.WhileSubscribed(5_000), replay = 1)

    /**
     * A lesson that helps against this kind of mistake and that the player has not learned yet, if there is one. What the
     * mistake was careless about comes first, even if the lesson about it has been learned: then it is time to read it again.
     */
    suspend fun lessonFor(cause: Cause, ground: Ground?): NextLesson? = withContext(Dispatchers.Default) {
        val studied = study.lessons.first()
        val lesson = ground?.let { academy().find(it.lesson) }
        if (lesson != null) return@withContext if (studied[lesson.id]?.isLearned == true) NextLesson.Revise(lesson, others = 0) else NextLesson.Helps(lesson, cause)
        val player = reviews.player.first()
        newLesson(academy(), studied, cause, player.strength, profile(player, study.tries.first(), studied, Curriculum(academy())))
    }

    /** A famous game that shows what the player should learn next and has not been through yet. */
    suspend fun gameToStudy(): Lesson? = withContext(Dispatchers.Default) {
        val studied = study.lessons.first()
        val curriculum = Curriculum(academy())
        val behind = profile(reviews.player.first(), study.tries.first(), studied, curriculum).behind ?: return@withContext null
        curriculum.gamesFor(behind).firstOrNull { studied[it.id]?.isLearned != true }
    }

    /** The next lesson about one ability, or null if there is none left. */
    suspend fun lessonAbout(ability: Ability): NextLesson? = withContext(Dispatchers.Default) {
        val studied = study.lessons.first()
        val profile = profile(reviews.player.first(), study.tries.first(), studied, Curriculum(academy()))
        lessonAbout(ability, academy(), studied, profile)?.let { NextLesson.CatchUp(it, ability) }
    }

    /** The curriculum. Read once, when it is first wanted. */
    suspend fun academy(): Academy = shelf.lessons.await()

    val reminders = Reminders(context, settings, ::onTheTable, { playedAt() }, clock)

    // Silent until it is known what the player wants.
    private val heard = settings.settings.stateIn(scope, SharingStarted.Eagerly, Settings(sounds = SoundMode.OFF))

    val sounds = SoundPlayer(
        context,
        scope,
        random,
        speaks = { heard.value.run { sounds == SoundMode.ALL && hootsVoice } },
        throat = {
            if (!heard.value.hootTalks) null else when (heard.value.hootStyle) {
                HootStyle.EXCITED -> Throat.EXCITED
                HootStyle.HOOTING -> Throat.HOOTING
                HootStyle.TINY -> Throat.TINY
                HootStyle.WOBBLY -> Throat.WOBBLY
            }
        },
        pace = {
            when (heard.value.talkingPace) {
                TalkingPace.SLOW -> 0.85f
                TalkingPace.USUAL -> 1f
                TalkingPace.QUICK -> 1.2f
            }
        },
    ) { sound ->
        when (heard.value.sounds) {
            SoundMode.ALL -> true
            SoundMode.GAME -> sound.isOfTheGame
            SoundMode.OFF -> false
        }
    }

    /** What is waiting for the player, for a reminder to mention. */
    private suspend fun onTheTable(): OnTheTable = withContext(Dispatchers.Default) {
        val now = clock()
        val begun = games.summaries.first().firstOrNull { it.result == null && it.plyCount > 0 }?.mode as? GameMode.VersusComputer
        val waiting = queue(practice.exercises.first(), practice.attempts.first(), reviews.player.first().focus, now, startOfDay(now))
        val days = playedAt().mapTo(mutableSetOf()) { it.toLocalDate() }
        OnTheTable(begun?.let { context.getString(it.label) }, waiting.size, dueLessons(academy(), study.lessons.first(), now).size, days.maxOrNull()?.let { daysInARow(days, it) } ?: 0)
    }

    /** When the player has played, trained or practised. */
    private suspend fun playedAt(): List<LocalDateTime> =
        (games.summaries.first().filter { it.mode is GameMode.VersusComputer }.map { it.updatedAtMillis } + study.tries.first().map { it.atMillis } + practice.attempts.first().map { it.atMillis })
            .map { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), ZoneId.systemDefault()) }

    /** Null where the app does not update itself. */
    val updater: Updater? = updates?.updater(context, settings.settings, scope, clock)

    /** Knows what the player has already heard in other games. */
    suspend fun teacherFor(record: GameRecord): Teacher? {
        val mode = record.mode as? GameMode.VersusComputer ?: return null
        val memory = Past(teaching.memoryFor(record.id), record.id)
        // The Twin plays the player's own openings, so there is none to be taught.
        val offers = mode.opening == null && mode.style != Style.TWIN
        return withContext(Dispatchers.Default) { Teacher(shelf.openings, shelf.traps, mode.humanSide, mode.level, memory, offers) }
    }

    /** What there is to notice about the opening of a game. Null where nobody would say it, and in games that do not begin like others. */
    suspend fun loreFor(record: GameRecord): Lore? {
        val mode = record.mode as? GameMode.VersusComputer ?: return null
        if (!mode.takebacksAllowed || record.game.start != Position.START || record.game.isOver) return null
        return withContext(Dispatchers.Default) { Lore(shelf.openings::nameOf, shelf.variations, OwnOpenings(games.beginnings(mode.humanSide, OwnOpenings.PLIES).map { mode.humanSide to it })) }
    }

    /** Also remembers the positions in which the player went wrong in other games. */
    private inner class Past(memory: Memory, private val gameId: String) : Memory by memory {
        override suspend fun mistakeIn(position: Position): Pair<Move, Int>? {
            val same = practice.mistakesIn(position).filter { it.gameId != gameId }
            val last = same.maxByOrNull { it.playedAtMillis } ?: return null
            return reviews.example(last.gameId, last.ply)?.let { it.review.move to same.distinctBy { mistake -> mistake.gameId }.size }
        }
    }

    fun change(change: (Settings) -> Settings) {
        scope.launch { settings.update(change) }
    }

    fun setExperience(experience: Experience) = change { it.copy(experience = experience) }

    fun setCoaching(coaching: Coaching) {
        scope.launch { settings.update { it.copy(coaching = coaching) } }
    }

    /** From the board on a table to the flat one, or back. Kept for the next game too. */
    fun changeView() {
        scope.launch { settings.update { it.copy(tiltedBoard = !it.tiltedBoard) } }
    }
}
