package com.chessforge.data

import android.content.Context
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.EndReason
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameResult
import com.chessforge.game.Seating
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.game.runOut
import com.chessforge.player.Experience
import com.chessforge.player.ReminderMode
import com.chessforge.player.ReminderTime
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class PersistenceTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val computer = GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.EVERYTHING)
    private val local = GameMode.TwoPlayers("Ann", "Ben", Seating.FACE_TO_FACE)

    private fun played(vararg moves: String, start: String = Fen.START) =
        moves.foldIndexed(Game.new(Fen.parse(start))) { index, game, uci ->
            game.play(Move.parseUci(uci), if (index % 2 == 0) index * 1_000L else null)
        }

    private fun TestScope.repository(database: ChessForgeDatabase = memory()) = Storage(database, backgroundScope).games
    private fun memory() = Room.inMemoryDatabaseBuilder(context, ChessForgeDatabase::class.java).build()

    @Test
    fun `games survive a round trip, including moves taken back and declared results`() = runTest {
        val repository = repository()
        val records = listOf(
            GameRecord("a", computer, played("e2e4", "e7e5", "g1f3").undo(), 10, 20),
            GameRecord("b", local, played("e2e4").resign(Side.BLACK), 30, 40),
            GameRecord("c", local, played("f2f3", "e7e5", "g2g4", "d8h4"), 50, 60),
            GameRecord("d", computer, played("e1g1", start = "4k3/8/8/8/8/8/8/4K2R w K - 0 1"), 70, 80),
            GameRecord("e", computer.copy(lesson = "scotch"), Game.new(), 90, 90),
            GameRecord("i", GameMode.Imported("Ann", "Ben", Side.BLACK), played("e2e4").let { it.resign(Side.BLACK) }, 92, 92),
            GameRecord("j", GameMode.Imported("Ann", "Ben", side = null), played("e2e4").resign(Side.WHITE), 93, 93),
            GameRecord("s", computer.copy(style = Style.TRAPPER, opening = "evans"), Game.new(), 95, 95),
            GameRecord("f", local.copy(timeControl = TimeControl(15, 10)), played("e2e4", "e7e5"), 100, 110, turnMillis = 4_200),
            GameRecord("h", computer.copy(takebacksAllowed = false, coaching = Coaching.OFF, timeControl = TimeControl(3, 2)), played("e2e4", "e7e5"), 115, 116, turnMillis = 900),
            GameRecord("g", local.copy(timeControl = TimeControl(5)), played("e2e4").runOut(Side.BLACK), 120, 130),
        )
        records.forEach(repository::save)
        records.forEach { assertThat(repository.load(it.id)).isEqualTo(it) }
        assertThat(repository.loadAll()).isEqualTo(records)
        assertThat(repository.load("missing")).isNull()
    }

    @Test
    fun `summaries list the latest game first without replaying it`() = runTest {
        val repository = repository()
        val mate = played("f2f3", "e7e5", "g2g4", "d8h4")
        repository.save(GameRecord("old", computer, Game.new(), 0, 1))
        repository.save(GameRecord("new", local, mate, 0, 2))
        repository.loadAll()

        val summaries = repository.summaries.first()
        assertThat(summaries.map { it.id }).containsExactly("new", "old").inOrder()
        assertThat(summaries.first())
            .isEqualTo(GameSummary("new", local, mate.position, 4, GameResult(Side.BLACK, EndReason.CHECKMATE), 2))
    }

    @Test
    fun `the last of several quick saves wins and deleting removes the game`() = runTest {
        val repository = repository()
        val games = generateSequence(Game.new()) { it.play(it.position.legalMoves.first()) }.take(30).toList()
        games.forEachIndexed { index, game -> repository.save(GameRecord("a", local, game, 0, index.toLong())) }
        assertThat(repository.load("a")!!.game).isEqualTo(games.last())
        repository.delete("a")
        assertThat(repository.load("a")).isNull()
    }

    @Test
    fun `a corrupted game fails to load without blocking the others`() = runTest {
        val database = memory()
        val repository = repository(database)
        repository.save(GameRecord("good", local, played("e2e4"), 0, 0))
        repository.load("good")
        val good = database.games().find("good")!!
        database.games().upsert(good.copy(id = "bad", moves = "e2e5"))

        assertThat(runCatching { repository.load("bad") }.isFailure).isTrue()
        assertThat(repository.load("good")).isNotNull()
    }

    @Test
    fun `games are still there after the database is reopened`() = runTest {
        val file = folder.newFile("games.db").path
        fun open() = Room.databaseBuilder(context, ChessForgeDatabase::class.java, file).build()
        val record = GameRecord("a", computer, played("e2e4", "c7c5"), 0, 0)
        open().let { database ->
            repository(database).run { save(record); load("a") }
            database.close()
        }
        assertThat(repository(open()).load("a")).isEqualTo(record)
    }

    @Test
    fun `how the player's games began is read without the rest of them`() = runTest {
        val repository = repository()
        val mate = played("f2f3", "e7e5", "g2g4", "d8h4")
        listOf(
            GameRecord("lost", computer, played("e2e4", "e7e5", "g1f3", "b8c6").resign(Side.BLACK), 1, 1),
            GameRecord("won", computer, mate, 2, 2),
            GameRecord("other side", computer.copy(humanSide = Side.WHITE), mate, 3, 3),
            GameRecord("going on", computer, played("d2d4"), 4, 4),
            GameRecord("two people", local, mate, 5, 5),
            GameRecord("other start", computer, played("e1g1", start = "4k3/8/8/8/8/8/8/4K2R w K - 0 1").resign(Side.BLACK), 6, 6),
        ).forEach(repository::save)
        val begun = repository.beginnings(Side.BLACK, plies = 3)
        assertThat(begun.map { it.moves.joinToString(" ") }).containsExactly("e2e4 e7e5 g1f3", "f2f3 e7e5 g2g4")
        // The result is that of the whole game, even if the mate is no longer in it.
        assertThat(begun.map { it.result?.winner }).containsExactly(Side.WHITE, Side.BLACK)
        assertThat(repository.beginnings(Side.BLACK, plies = 30).map { it.moves.size }).containsExactly(4, 4)
    }

    @Test
    fun `results count from the player's side, oldest first`() {
        val computer = GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_4, takebacksAllowed = false)
        fun summary(at: Long, mode: GameMode, result: GameResult?) = GameSummary("$at", mode, Game.new().start, 9, result, at)
        val games = listOf(
            summary(4, computer, null),
            summary(3, computer, GameResult(null, EndReason.AGREEMENT)),
            summary(2, computer, GameResult(Side.WHITE, EndReason.CHECKMATE)),
            summary(1, computer, GameResult(Side.BLACK, EndReason.RESIGNATION)),
            summary(0, GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED), GameResult(Side.WHITE, EndReason.CHECKMATE)),
        )
        assertThat(games.played().map { it.score }).containsExactly(1.0, 0.0, 0.5).inOrder()
        assertThat(games.played().map { it.level }.distinct()).containsExactly(ComputerLevel.LEVEL_4)
    }

    @Test
    fun `settings persist and unknown values fall back to defaults`() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.root.resolve("s.preferences_pb") }
        val repository = SettingsRepository(store)
        assertThat(repository.settings.first()).isEqualTo(Settings())

        val changed = Settings(
            themeMode = ThemeMode.DARK,
            appColors = AppColors.PLUM,
            tiltedBoard = false,
            boardAngle = 63,
            boardColors = BoardColors.CUSTOM,
            customLightSquare = 1,
            customDarkSquare = 2,
            pieceStyle = PieceStyle.SOFT,
            carvedStyle = CarvedStyle.JADE,
            notation = Notation.FIGURINES,
            showCoordinates = false,
            showLegalMoves = false,
            animateMoves = false,
            captures = CaptureAnimation.DUEL,
            hapticFeedback = false,
            sounds = SoundMode.GAME,
            hootsVoice = HootStyle.TINY,
            talkingPace = TalkingPace.QUICK,
            textScale = 1.3f,
            coachDetail = CoachDetail.EXPERT,
            coaching = Coaching.HINTS,
            experience = Experience.SOMETIMES,
            dailyMinutes = 45,
            reminders = ReminderMode.DAILY,
            reminderTime = ReminderTime.EVENING,
            hasAnsweredReminders = true,
            updates = UpdateMode.TELL,
            updatesOnMobileData = true,
        )
        repository.update { changed }
        assertThat(repository.settings.first()).isEqualTo(changed)
        // Also an answer that has been given can be taken back.
        repository.update { Settings() }
        assertThat(repository.settings.first()).isEqualTo(Settings())
        repository.update { changed }

        store.edit { it[stringPreferencesKey("piece_style")] = "REMOVED_STYLE" }
        assertThat(repository.settings.first().pieceStyle).isEqualTo(Settings().pieceStyle)
    }

    /** Until 0.10.0 he only hooted, or not even that. */
    @Test
    fun `whoever wanted no sound from Hoot does not get words from him, and everybody else does`() = runTest {
        val store = PreferenceDataStoreFactory.create(scope = backgroundScope) { folder.root.resolve("old.preferences_pb") }
        val repository = SettingsRepository(store)
        for ((wasHeard, style) in listOf(false to HootStyle.SILENT, true to Settings().hootsVoice)) {
            store.edit { it.clear(); it[booleanPreferencesKey("hoots_voice")] = wasHeard }
            assertThat(repository.settings.first().hootsVoice).isEqualTo(style)
            // Any other change keeps that.
            repository.update { it.copy(showCoordinates = false) }
            assertThat(repository.settings.first().hootsVoice).isEqualTo(style)
        }
        repository.update { it.copy(hootsVoice = HootStyle.HOOTS) }
        assertThat(repository.settings.first().hootsVoice).isEqualTo(HootStyle.HOOTS)
        // A backup from then says it in the old way.
        repository.restore("yes/no hoots_voice false")
        assertThat(repository.settings.first().hootsVoice).isEqualTo(HootStyle.SILENT)
    }
}
