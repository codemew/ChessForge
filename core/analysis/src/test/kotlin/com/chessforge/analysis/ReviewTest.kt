package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Square
import com.chessforge.engine.EngineSettings
import com.chessforge.engine.ProcessLauncher
import com.chessforge.engine.Score
import com.chessforge.engine.UciEngine
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlinx.coroutines.runBlocking
import org.junit.AfterClass
import org.junit.Test

internal fun game(san: String, start: Position = Position.START): Game = san.split(' ').filter { it.isNotEmpty() }
    .fold(Game.new(start)) { game, text -> game.play(checkNotNull(San.parse(game.position, text)) { "$text in ${game.position}" }) }

/** Judges well-known mistakes with the same Stockfish the app ships. */
class ReviewTest {

    companion object {
        private val engine = UciEngine(ProcessLauncher(System.getProperty("chessforge.stockfish")!!), EngineSettings(ignoresTime = true))
        private val analyst = Analyst(engine)

        @AfterClass
        @JvmStatic
        fun stop() = runBlocking { engine.release() }
    }

    /** Real time, because the engine is real. */
    private fun runTest(test: suspend () -> Unit) = runBlocking { test() }

    private fun lastMove(san: String, start: Position = Position.START) = runBlocking {
        val game = game(san, start)
        analyst.review(game, game.plies.size, Effort.REVIEW)
    }

    @Test
    fun `allowing scholar's mate`() {
        val review = lastMove("e4 e5 Bc4 Nc6 Qh5 Nf6")
        assertThat(review.quality).isEqualTo(Quality.BLUNDER)
        assertThat(review.cause).isEqualTo(Cause.ALLOWED_MATE)
        assertThat(review.reply.moves.first().uci).isEqualTo("h5f7")
    }

    @Test
    fun `missing a mate`() {
        val review = lastMove("e4 e5 Bc4 Nc6 Qh5 Nf6 Nc3")
        assertThat(review.cause).isEqualTo(Cause.MISSED_MATE)
        assertThat(review.better.endsInMate).isTrue()
    }

    @Test
    fun `any checkmate is as good as the engine's`() {
        // Both rooks and the queen can mate; whichever the engine lists first, none is a mistake.
        val start = Fen.parse("6k1/5ppp/8/8/8/8/5PPP/RRQ3K1 w - - 0 1")
        for (mate in listOf("Ra8#", "Rb8#", "Qc8#")) {
            val review = lastMove(mate, start)
            assertWithMessage(mate).that(review.quality).isEqualTo(Quality.BEST)
            assertThat(review.playedScore).isEqualTo(Score.Mate(1))
            assertThat(review.cause).isNull()
        }
    }

    @Test
    fun `putting the queen where a knight can take her`() {
        val review = lastMove("e4 e5 Nf3 Nc6 Nc3 Qg5")
        assertThat(review.quality).isEqualTo(Quality.BLUNDER)
        assertThat(review.cause).isEqualTo(Cause.LEFT_LOOSE)
        assertThat(review.played.haul.what).isEqualTo(Haul.What.Piece(PieceType.QUEEN))
        assertThat(review.reply.ideas.first()).isEqualTo(Idea.LoosePiece(0, Square.parse("g5"), PieceType.QUEEN, undefended = true))
    }

    @Test
    fun `not seeing that a piece is attacked`() {
        val review = lastMove("e4 e5 Nf3 Nc6 Bb5 a6 Ba4 b5 h3")
        assertThat(review.quality).isEqualTo(Quality.BLUNDER)
        assertThat(review.cause).isEqualTo(Cause.OVERLOOKED_THREAT)
        assertThat(review.played.haul.points).isLessThan(0)
    }

    @Test
    fun `overlooking a fork that wins a rook`() {
        val start = Fen.parse("r3k3/ppp2ppp/8/3N4/8/8/PPP2PPP/4K2R w q - 0 1")
        val review = lastMove("a3", start)
        assertThat(review.cause).isEqualTo(Cause.MISSED_TACTIC)
        // The knight wins the rook and is caught in the corner afterwards.
        assertThat(review.better.haul.points).isAtLeast(2)
        assertThat(review.better.ideas.first()).isInstanceOf(Idea.Fork::class.java)
    }

    @Test
    fun `sound opening moves draw no comment`() {
        val game = game("e4 e5 Nf3 Nc6 Bb5 a6 Ba4 Nf6 O-O Be7")
        for (ply in 1..game.plies.size) {
            val review = runBlocking { analyst.review(game, ply, Effort.REVIEW) }
            assertWithMessage("${game.plies[ply - 1].san}, cost ${review.cost}").that(review.quality).isAtMost(Quality.GOOD)
            assertThat(review.cause).isNull()
        }
    }

    @Test
    fun `a trade is not called a win`() = runTest {
        // Black has just taken on f3. Taking back is best, and wins nothing.
        val advice = analyst.advise(game("e4 e5 Nf3 d6 Bc4 Bg4 h3 Bxf3"))
        assertThat(advice.best.move.uci).isEqualTo("d1f3")
        assertThat(advice.line.haul).isEqualTo(Haul.NOTHING)
        assertThat(advice.question).isEqualTo(Question.TAKE_BACK)
        assertThat(advice.facts).contains(MoveFact.TakesBack(PieceType.BISHOP, Square.parse("f3")))
    }

    @Test
    fun `a threat of mate is pointed out without the answer`() = runTest {
        val advice = analyst.advise(game("e4 e5 Qh5 Nc6 Bc4"))
        assertThat(advice.threat?.mateIn).isEqualTo(1)
        assertThat(advice.question).isEqualTo(Question.KING_IN_DANGER)
        assertThat(advice.squares).containsExactly(Square.parse("e8"))
    }

    @Test
    fun `the question fits the kind of move that is best`() = runTest {
        val centre = analyst.advise(game("e4 f6"))
        assertThat(centre.best.move.uci).isEqualTo("d2d4")
        assertThat(centre.question).isEqualTo(Question.CENTRE)
        val moves = "d4 d5 c4 c6 Nf3 Nf6 Nc3 e6 e3 Nbd7 Bd3 dxc4 Bxc4 b5 Bd3 a6 e4 c5 e5 cxd4 Nxb5".split(' ')
        for (ply in 0..moves.size step 2) {
            val advice = analyst.advise(if (ply == 0) Game.new() else game(moves.take(ply).joinToString(" ")))
            val mover = advice.position.pieceAt(advice.best.move.from)!!.type
            if (advice.question == Question.WORST_PIECE) assertWithMessage("after $ply moves").that(mover).isNotEqualTo(PieceType.PAWN)
            if (advice.question == Question.PAWNS) assertWithMessage("after $ply moves").that(mover).isEqualTo(PieceType.PAWN)
        }
    }

    @Test
    fun `alternatives are measured against the best move`() = runTest {
        val advice = analyst.advise(game("e4 e5 Nf3 Nc6"))
        assertThat(advice.alternatives).isNotEmpty()
        assertThat(advice.alternatives.map { it.cost }).isInOrder()
        assertThat(advice.candidates).isInOrder()
    }
}
