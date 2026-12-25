package com.chessforge.data

import android.content.Context
import android.database.sqlite.SQLiteDatabase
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
import com.google.common.truth.Truth.assertThat
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import org.json.JSONObject
import org.junit.Assert.assertThrows
import org.junit.Rule
import org.junit.Test
import org.junit.rules.TemporaryFolder
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class ReviewStorageTest {

    @get:Rule val folder = TemporaryFolder()

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val mode = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.MISTAKES)

    private fun TestScope.storage() =
        Storage(Room.inMemoryDatabaseBuilder(context, ChessForgeDatabase::class.java).build(), backgroundScope)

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

    @Test
    fun `the mistake the coach stopped counts, not the move played instead`() = runTest {
        val storage = storage()
        val record = GameRecord("a", mode, foolsMate, 0, 0)
        storage.games.save(record)
        val review = review(foolsMate)
        // Move 3 was first tried as h2h4, a blunder; the coach spoke up and g2g4 was played instead.
        val tried = MoveReview.of(3, Move.parseUci("h2h4"), review.evaluations[2], worse(game("f2f3", "e7e5", "h2h4")), null)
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

    /** Builds the first version's database from its exported schema, puts a game in it and opens it with today's code. */
    @Test
    fun `games from before the coach are kept`() = runTest {
        val file = folder.newFile("games.db")
        val schema = JSONObject(File("schemas/com.chessforge.data.ChessForgeDatabase/1.json").readText()).getJSONObject("database")
        SQLiteDatabase.openOrCreateDatabase(file, null).use { old ->
            val games = schema.getJSONArray("entities").getJSONObject(0)
            old.execSQL(games.getString("createSql").replace("\${TABLE_NAME}", "games"))
            val index = games.getJSONArray("indices").getJSONObject(0)
            old.execSQL(index.getString("createSql").replace("\${TABLE_NAME}", "games"))
            val setup = schema.getJSONArray("setupQueries")
            for (i in 0 until setup.length()) old.execSQL(setup.getString(i))
            val fen = Game.new().start.fen
            for ((id, side, name) in listOf(Triple("computer", "'BLACK','LEVEL_3',1", "NULL,NULL,NULL"), Triple("friends", "NULL,NULL,NULL", "'Ann','Ben','FIXED'"))) {
                old.execSQL(
                    "INSERT INTO games (id,human_side,level,takebacks_allowed,white_name,black_name,seating,start_fen,moves,think_times,undone," +
                        "winner,end_reason,started_at,updated_at,current_fen,ply_count,is_over) " +
                        "VALUES ('$id',$side,$name,'$fen','e2e4 e7e5','- -','',NULL,NULL,1,2,'$fen',2,0)",
                )
            }
            old.version = 1
        }

        val storage = Storage(Room.databaseBuilder(context, ChessForgeDatabase::class.java, file.path).build(), backgroundScope)
        assertThat(storage.games.load("computer")!!.mode)
            .isEqualTo(GameMode.VersusComputer(Side.BLACK, ComputerLevel.LEVEL_3, takebacksAllowed = true, Coaching.OFF))
        assertThat(storage.games.load("friends")!!.mode).isEqualTo(GameMode.TwoPlayers("Ann", "Ben", Seating.FIXED))
        assertThat(storage.games.load("friends")!!.game.moves).hasSize(2)
        assertThat(storage.reviews.moves.first()).isEmpty()
    }
}
