package com.chessforge.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
import androidx.datastore.preferences.core.PreferenceDataStoreFactory
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.chessforge.game.Style
import com.chessforge.player.Attempt
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import com.chessforge.player.Try
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.File
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith

@RunWith(AndroidJUnit4::class)
class ReviewStorageTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.MISTAKES)

    private val database = Room.inMemoryDatabaseBuilder(context, ChessForgeDatabase::class.java).build()

    private fun TestScope.storage() = Storage(database, backgroundScope)

    private fun game(vararg moves: String) = moves.fold(Game.new()) { game, uci -> game.play(Move.parseUci(uci)) }
    private val foolsMate = game("f2f3", "e7e5", "g2g4", "d8h4")

    /** A made-up review in which every score is worse than the last, for White. */
    private fun review(game: Game) = GameReview(
        game,
        (0..game.plies.size).map { ply ->
            val position = game.positionAt(ply)
            val score = Score.Centipawns(if (ply % 2 == 0) -ply * 100 else ply * 100)
            Evaluated.of(position, position.legalMoves.take(2).map { EngineLine(score, 12, listOf(it)) })
        },
    )

    @Test
    fun `a review comes back as it was`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        val review = review(foolsMate)
        storage.games.save(record)
        assertThat(storage.reviews.load(record)).isNull()
        storage.reviews.save(record, review)

        val loaded = checkNotNull(storage.reviews.load(record))
        assertThat(loaded.evaluations.map { it.lines }).isEqualTo(review.evaluations.map { it.lines })
        assertThat(loaded.evaluations.last().score).isEqualTo(Score.Mate(0))
        assertThat(loaded.moves.map { it.quality }).isEqualTo(review.moves.map { it.quality })
    }

    @Test
    fun `mates and long lines survive as text`() {
        val moves = foolsMate.moves
        val lines = listOf(EngineLine(Score.Mate(-3), 20, moves), EngineLine(Score.Centipawns(-45), 9, listOf(moves.first())))
        assertThat(decodeLines(encodeLines(lines))).isEqualTo(lines)
        assertThat(decodeLines("")).isEmpty()
        val long = EngineLine(Score.Centipawns(0), 30, List(40) { moves.first() })
        assertThat(decodeLines(encodeLines(listOf(long))).single().moves).hasSize(18)
    }

    @Test
    fun `a review ends when the game goes on`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        storage.reviews.save(record, review(foolsMate))
        assertThat(storage.reviews.load(record)).isNotNull()
        assertThat(storage.reviews.unreviewed.first()).isEmpty()
        assertThat(storage.reviews.moves.first()).hasSize(2)

        val changed = record.copy(game = game("f2f3", "e7e5", "e2e4").resign(Side.WHITE))
        storage.games.save(changed)
        assertThat(storage.reviews.load(changed)).isNull()
        assertThat(storage.reviews.unreviewed.first()).containsExactly("a")
        assertThat(storage.reviews.moves.first()).isEmpty()
    }

    @Test
    fun `only finished games against the computer wait for a review`() = runTest {
        val storage = storage()
        storage.games.save(GameRecord("done", mode, foolsMate, 0, 0))
        storage.games.save(GameRecord("going on", mode, game("e2e4", "e7e5"), 0, 0))
        storage.games.save(GameRecord("friends", GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED), foolsMate, 0, 0))
        storage.games.save(GameRecord("given up", mode, Game.new().resign(Side.WHITE), 0, 0))
        storage.games.load("done")
        assertThat(storage.reviews.unreviewed.first()).containsExactly("done")
    }

    @Test
    fun `a two-player game cannot be given a review`() = runTest {
        val storage = storage()
        val friends = GameRecord("friends", GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED), foolsMate, 0, 0)
        assertThrows(IllegalArgumentException::class.java) { storage.reviews.save(friends, review(foolsMate)) }
    }

    /** Move 3 was first tried as h2h4, a blunder; the coach spoke up and g2g4 was played instead. */
    private val tried =
        MoveReview.of(3, Move.parseUci("h2h4"), review(foolsMate).evaluations[2], worse(game("f2f3", "e7e5", "h2h4")), null)

    @Test
    fun `the mistake the coach stopped counts, not the move played instead`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        val review = review(foolsMate)
        assertThat(tried.quality).isEqualTo(Quality.BLUNDER)
        storage.reviews.noteWarning("a", tried)
        storage.reviews.noteHint("a", 1, 2)
        storage.reviews.noteHint("a", 1, 1)
        storage.reviews.noteHint("a", 3, 3)
        storage.reviews.save(record, review)
        storage.reviews.load(record)

        val moves = storage.reviews.moves.first().associateBy { it.ply }
        assertThat(moves.keys).containsExactly(1, 3)
        assertThat(moves.getValue(1).help).isEqualTo(2)
        assertThat(moves.getValue(3).quality).isEqualTo(Quality.BLUNDER)
        assertThat(moves.getValue(3).cause).isEqualTo(Cause.OPENING_CHOICE)
        // The hint came after the mistake.
        assertThat(moves.getValue(3).help).isEqualTo(0)
        assertThat(checkNotNull(storage.reviews.example("a", 3)).review.move).isEqualTo(tried.move)
        assertThat(storage.reviews.examples(Cause.OPENING_CHOICE, 5).map { it.review.ply }).containsExactly(3)
    }

    @Test
    fun `a warning on a line that was abandoned does not count`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        val before = Evaluated.of(game("e2e4", "e7e5").position, review(foolsMate).evaluations[2].lines.map { it.copy(moves = listOf(Move.parseUci("g1f3"))) })
        storage.reviews.noteWarning("a", MoveReview.of(3, Move.parseUci("h2h4"), before, worse(game("e2e4", "e7e5", "h2h4")), null))
        storage.reviews.save(record, review(foolsMate))
        assertThat(checkNotNull(storage.reviews.example("a", 3)).review.move).isEqualTo(Move.parseUci("g2g4"))
    }

    @Test
    fun `what was counted reaches the player model, without the moves that had help`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        storage.reviews.save(record, review(foolsMate))
        storage.reviews.load(record)
        val alone = storage.reviews.player.first()
        assertThat(alone.games).isEqualTo(1)
        assertThat(alone.decisions).isEqualTo(2)
        assertThat(alone.overall.count.occasions).isGreaterThan(0)
        assertThat(alone.isMeaningful).isFalse()

        storage.reviews.noteHint("a", 1, 1)
        storage.reviews.load(record)
        val helped = storage.reviews.player.first()
        assertThat(helped.decisions).isEqualTo(1)
        assertThat(helped.helpedMoves).isEqualTo(1)
        assertThat(helped.overall.count.occasions).isLessThan(alone.overall.count.occasions)
    }

    @Test
    fun `a mistake becomes an exercise that comes back, until the player model is erased`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 7, 7)
        storage.games.save(record)
        storage.reviews.noteWarning("a", tried)
        storage.reviews.save(record, review(foolsMate))
        storage.reviews.load(record)
        val exercise = storage.practice.exercises.first().single()
        assertThat(exercise.progress).isNull()
        assertThat(exercise.playedAtMillis).isEqualTo(7)

        storage.practice.note(exercise, Outcome.ALONE, 1_000)
        storage.reviews.load(record)
        assertThat(storage.practice.exercises.first().single().progress).isEqualTo(Progress.after(null, Outcome.ALONE, 1_000))
        assertThat(storage.practice.attempts.first()).containsExactly(Attempt("a", exercise.ply, 1_000, Outcome.ALONE))

        storage.reviews.forgetPlayer()
        assertThat(storage.reviews.load(record)).isNull()
        assertThat(storage.practice.exercises.first()).isEmpty()
        assertThat(storage.practice.attempts.first()).isEmpty()
        assertThat(storage.reviews.unreviewed.first()).containsExactly("a")
        assertThat(storage.games.load("a")).isNotNull()
    }

    @Test
    fun `counting everything again gives the same result`() = runTest {
        val storage = storage()
        for (id in listOf("a", "b")) {
            val record = GameRecord(id, mode, foolsMate, 0, 0)
            storage.games.save(record)
            storage.reviews.noteWarning("b", tried)
            storage.reviews.noteHint("a", 1, 1)
            storage.reviews.save(record, review(foolsMate))
        }
        storage.games.loadAll()
        val moves = storage.reviews.moves.first()
        val counts = storage.reviews.player.first().run { skills.map { it.count } + overall.count }
        assertThat(moves).isNotEmpty()
        assertThat(counts.sumOf { it.occasions }).isGreaterThan(0)

        database.openHelper.writableDatabase.run {
            execSQL("DELETE FROM findings")
            execSQL("DELETE FROM observations")
            execSQL("UPDATE reviews SET read_as = 0")
        }
        storage.reviews.refresh()
        storage.games.loadAll()
        assertThat(storage.reviews.moves.first()).isEqualTo(moves)
        assertThat(storage.reviews.player.first().run { skills.map { it.count } + overall.count }).isEqualTo(counts)
    }

    private fun worse(game: Game) =
        Evaluated.of(game.position, listOf(EngineLine(Score.Centipawns(900), 10, listOf(game.position.legalMoves.first()))))

    @Test
    fun `deleting a game deletes everything known about it, and notes on a missing game do no harm`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        storage.reviews.noteHint("a", 1, 1)
        storage.reviews.save(record, review(foolsMate))
        storage.games.delete("a")
        storage.reviews.noteHint("a", 1, 1)
        assertThat(storage.reviews.load(record)).isNull()
        assertThat(storage.reviews.moves.first()).isEmpty()
        assertThat(storage.games.saveFailed.first()).isFalse()
    }

    /** Builds an earlier version's database from its exported schema and lets [fill] put something in it. */
    private fun earlier(version: Int, fill: SQLiteDatabase.() -> Unit): File {
        val file = folder.newFile("games$version.db")
        val schema = JSONObject(File("schemas/com.chessforge.data.ChessForgeDatabase/$version.json").readText()).getJSONObject("database")
        SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
            val entities = schema.getJSONArray("entities").objects()
            for (entity in entities) {
                for (sql in listOf(entity) + entity.optJSONArray("indices").orEmpty().objects()) {
                    old.execSQL(sql.getString("createSql").replace("\${TABLE_NAME}", entity.getString("tableName")))
                }
            }
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
            old.fill()
            old.version = version
        }
        return file
    }

    private fun JSONArray?.orEmpty() = this ?: JSONArray()
    private fun JSONArray.objects() = (0 until length()).map(::getJSONObject)

    private fun TestScope.open(file: File) = Storage(
        ChessForgeDatabase.configure(Room.databaseBuilder(context, ChessForgeDatabase::class.java, file.path)),
        backgroundScope,
    )

    private val games = "INSERT INTO games (id,human_side,level,takebacks_allowed,white_name,black_name,seating,start_fen,moves,think_times,undone," +
        "winner,end_reason,started_at,updated_at,current_fen,ply_count,is_over"

    @Test
    fun `whoever comes from any earlier version keeps everything, and can share it with a new device`() = runTest {
        val fen = Game.new().start.fen
        for (version in 1..11) {
            val file = earlier(version) {
                execSQL("$games) VALUES ('old','BLACK','LEVEL_3',1,NULL,NULL,NULL,'$fen','e2e4 e7e5','- -','',NULL,NULL,1,2,'$fen',2,0)")
                fun has(table: String) = rawQuery("SELECT 1 FROM sqlite_master WHERE name = ?", arrayOf(table)).use { it.count > 0 }
                if (has("journal")) execSQL("INSERT INTO journal (id,kind,text,game_id,ply,position,written_at) VALUES ('j','PLAN','Castle',NULL,NULL,NULL,5)")
                if (has("notes")) execSQL("INSERT INTO notes (id,name,pgn,game_id,updated_at) VALUES ('n','Idea','1. e4 *',NULL,5)")
            }
            val settings = SettingsRepository(PreferenceDataStoreFactory.create(scope = backgroundScope) { File(file.path + ".preferences_pb") })
            val upgraded = open(file)
            val saved = ByteArrayOutputStream().also { upgraded.backups(context, settings).save(it) }.toByteArray()
            val new = open(File(file.path + "-new"))
            val backups = new.backups(context, SettingsRepository(PreferenceDataStoreFactory.create(scope = backgroundScope) { File(file.path + "-new.preferences_pb") }))
            backups.open(ByteArrayInputStream(saved)).use { it.merge() }
            assertWithMessage("from version $version").that(new.games.load("old")!!.game.moves).hasSize(2)
            assertWithMessage("from version $version").that(backups.fingerprint()).isEqualTo(upgraded.backups(context, settings).fingerprint())
            assertWithMessage("from version $version").that(new.journal.entries.first().size).isEqualTo(upgraded.journal.entries.first().size)
        }
    }

    @Test
    fun `games from before the coach are kept`() = runTest {
        val fen = Game.new().start.fen
        val file = earlier(1) {
            for ((id, mode) in listOf("computer" to "'BLACK','LEVEL_3',1,NULL,NULL,NULL", "friends" to "NULL,NULL,NULL,'Ann','Ben','FIXED'")) {
                execSQL("$games) VALUES ('$id',$mode,'$fen','e2e4 e7e5','- -','',NULL,NULL,1,2,'$fen',2,0)")
            }
        }
        val storage = open(file)
        assertThat(storage.games.load("computer")!!.mode)
            .isEqualTo(GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.OFF))
        assertThat(storage.games.load("friends")!!.mode).isEqualTo(GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED))
        assertThat(storage.games.load("friends")!!.game.moves).hasSize(2)
        assertThat(storage.reviews.moves.first()).isEmpty()
    }

    @Test
    fun `reviews from before the player model are read again, but not where a stopped move was forgotten`() = runTest {
        val fen = Game.new().start.fen
        val moves = foolsMate.moves.joinToString(" ")
        val evaluations = review(foolsMate).evaluations.joinToString("\n") { encodeLines(it.lines) }
        val file = earlier(2) {
            execSQL("$games,coaching) VALUES ('a','WHITE','LEVEL_3',1,NULL,NULL,NULL,'$fen','$moves','- - - -','','BLACK','CHECKMATE',1,2,'$fen',4,1,'MISTAKES')")
            execSQL("INSERT INTO reviews VALUES ('a',?,?)", arrayOf(moves, evaluations))
            execSQL("INSERT INTO hints VALUES ('a',1,2)")
            execSQL("INSERT INTO findings VALUES ('a',1,'GOOD',NULL,'OPENING',0.01,0),('a',3,'BLUNDER','LEFT_LOOSE','OPENING',0.4,1)")
        }
        val storage = open(file)
        assertThat(storage.reviews.moves.first()).isEmpty()
        storage.reviews.refresh()
        val record = checkNotNull(storage.games.load("a"))
        assertThat(checkNotNull(storage.reviews.load(record)).isComplete).isTrue()
        val move = storage.reviews.moves.first().single()
        assertThat(move.ply).isEqualTo(1)
        assertThat(move.help).isEqualTo(2)
    }

    @Test
    fun `games from before the clocks are kept and have none`() = runTest {
        val fen = Game.new().start.fen
        val file = earlier(3) {
            execSQL("$games,coaching) VALUES ('friends',NULL,NULL,NULL,'Ann','Ben','FIXED','$fen','e2e4 e7e5','- 3000','',NULL,NULL,1,2,'$fen',2,0,NULL)")
            execSQL("$games,coaching) VALUES ('computer','WHITE','LEVEL_3',1,NULL,NULL,NULL,'$fen','e2e4','-','',NULL,NULL,1,2,'$fen',1,0,'HINTS')")
        }
        val storage = open(file)
        val friends = checkNotNull(storage.games.load("friends"))
        assertThat(friends.mode).isEqualTo(GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED, timeControl = null))
        assertThat(friends.turnMillis).isEqualTo(0)
        assertThat(friends.game.moves).hasSize(2)
        assertThat(storage.games.load("computer")!!.mode)
            .isEqualTo(GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.HINTS))
    }

    @Test
    fun `games from before openings were taught are kept and teach none`() = runTest {
        val fen = Game.new().start.fen
        val file = earlier(4) {
            execSQL("$games,coaching) VALUES ('a','WHITE','LEVEL_3',1,NULL,NULL,NULL,'$fen','e2e4','-','',NULL,NULL,1,2,'$fen',1,0,'EVERYTHING')")
        }
        val storage = open(file)
        assertThat(storage.games.load("a")!!.mode)
            .isEqualTo(GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.EVERYTHING, lesson = null))
        assertThat(storage.teaching.memoryFor("a").times("opening:scotch")).isEqualTo(0)
    }

    @Test
    fun `what the coach has said before the academy opened is kept`() = runTest {
        val storage = open(earlier(5) { execSQL("INSERT INTO topics VALUES ('trap:legal',2,100)") })
        assertThat(storage.teaching.memoryFor("a").times("trap:legal")).isEqualTo(2)
        assertThat(storage.study.lessons.first()).isEmpty()
        assertThat(storage.study.seenAt()).isEmpty()
    }

    @Test
    fun `tries from before anybody was asked how sure they were are kept, and the notebook is empty`() = runTest {
        val storage = open(earlier(7) { execSQL("INSERT INTO tries (task,topic,at,outcome,millis) VALUES ('forks:1','forks',100,'ALONE',5)") })
        assertThat(storage.study.tries.first().single()).isEqualTo(Try("forks:1", "forks", 100, Outcome.ALONE, 5, confidence = null))
        assertThat(storage.notebook.notes.first()).isEmpty()
        assertThat(storage.notebook.repertoire.first()).isEmpty()
    }

    @Test
    fun `a repertoire from before the journal is kept`() = runTest {
        val storage = open(earlier(9) { execSQL("INSERT INTO repertoire VALUES ('WHITE','e2e4 e7e5','Open Game',100)") })
        assertThat(storage.notebook.repertoire.first().single().name).isEqualTo("Open Game")
        assertThat(storage.journal.entries.first()).isEmpty()
        assertThat(storage.journal.ratings.first()).isEmpty()
    }

    @Test
    fun `games from before the Twin learned from them are kept, and wait to be looked through`() = runTest {
        val fen = Game.new().start.fen
        val moves = "e2e4 e7e5 g1f3 b8c6 f1c4 f8c5 c2c3 g8f6 d2d3 d7d6"
        val storage = open(earlier(10) {
            execSQL("$games,coaching,lesson,style,opening) VALUES ('a','WHITE','LEVEL_3',1,NULL,NULL,NULL,'$fen','$moves','${"- ".repeat(10).trim()}','','BLACK','RESIGNATION',1,2,'$fen',10,1,'OFF',NULL,'UNIVERSAL',NULL)")
        })
        assertThat(storage.games.load("a")!!.game.moves).hasSize(10)
        assertThat(storage.twin.state.first()).isEqualTo(TwinState(games = 0, moves = 0, waiting = 1))
    }

    @Test
    fun `games from before there were styles are played without one`() = runTest {
        val fen = Game.new().start.fen
        val file = earlier(6) {
            execSQL("$games,coaching,lesson) VALUES ('a','BLACK','LEVEL_5',1,NULL,NULL,NULL,'$fen','e2e4','-','',NULL,NULL,1,2,'$fen',1,0,'LIVELY','scotch')")
        }
        assertThat(open(file).games.load("a")!!.mode)
            .isEqualTo(GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_5, takebacksAllowed = true, Coaching.LIVELY, "scotch", Style.UNIVERSAL, opening = null))
    }
}
