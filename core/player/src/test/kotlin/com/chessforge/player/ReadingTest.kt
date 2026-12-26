package com.chessforge.player

import com.chessforge.analysis.Capture
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.chessforge.game.Game
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ReadingTest {

    /** `30 e2e4 e7e5`: centipawns or `#2` for a mate, then the moves. */
    private fun line(text: String): EngineLine {
        val words = text.split(' ')
        val score = if (words[0][0] == '#') Score.Mate(words[0].drop(1).toInt()) else Score.Centipawns(words[0].toInt())
        return EngineLine(score, 12, words.drop(1).map(Move::parseUci))
    }

    /** One decision: the engine's two best lines, what was played, and the reply to it from the other side. */
    private fun read(fen: String, played: String, best: String, second: String, reply: String, seconds: Long? = null, previous: Capture? = null): Map<Measure, Boolean> {
        val position = Fen.parse(fen)
        val move = Move.parseUci(played)
        val before = Evaluated.of(position, listOf(line(best), line(second)))
        val after = Evaluated.of(position.play(move), listOf(line(reply)))
        val decision = Decision(MoveReview.of(41, move, before, after, previous), seconds?.times(1_000))
        return readGame(listOf(decision)).associate { it.measure to it.happened }
    }

    // White can take a rook that nothing protects.
    private val looseRook = "3r2k1/pp3ppp/8/8/8/8/PP3PPP/3Q2K1 w - - 0 25"

    @Test
    fun `a win with a single move is a tactic, found or missed`() {
        val missed = read(looseRook, "h2h3", "700 d1d8", "0 h2h3", "0 d8d1")
        assertThat(missed[Measure.TACTICS]).isTrue()
        val found = read(looseRook, "d1d8", "#1 d1d8", "0 h2h3", "0 d8d1")
        assertThat(found[Measure.TACTICS]).isFalse()
    }

    @Test
    fun `it is no tactic when several moves win, or when it only takes back`() {
        assertThat(read(looseRook, "h2h3", "700 d1d8", "690 h2h3", "0 d8d1")).doesNotContainKey(Measure.TACTICS)
        val rook = Capture(Square.parse("d8"), PieceType.ROOK)
        assertThat(read(looseRook, "h2h3", "200 d1d8", "-300 h2h3", "300 d8d1", previous = rook)).doesNotContainKey(Measure.TACTICS)
    }

    // The black pawn on e5 attacks the knight on d4.
    private val attackedKnight = "r2q1rk1/ppp2ppp/2n5/4p3/3N4/8/PPP2PPP/R2Q1RK1 w - - 0 12"

    @Test
    fun `losing what was already attacked is a matter of defence`() {
        val overlooked = read(attackedKnight, "h2h3", "20 d4c6 b7c6", "10 d4f3 d8d1", "320 e5d4 d1d4")
        assertThat(overlooked[Measure.DEFENCE]).isTrue()
        assertThat(overlooked).doesNotContainKey(Measure.FORESIGHT)
        assertThat(read(attackedKnight, "d4f3", "20 d4f3 d8d1", "10 d4c6 b7c6", "-20 d8d1 f1d1")[Measure.DEFENCE]).isFalse()
    }

    @Test
    fun `giving something away of one's own accord is a matter of foresight`() {
        // The knight on f6 guards g4.
        val quiet = "r2q1rk1/ppp2ppp/3p1n2/4p3/8/2NP4/PPP2PPP/R2Q1RK1 w - - 0 12"
        val gift = read(quiet, "d1g4", "20 a1b1 a8b8", "15 h2h3 h7h6", "900 f6g4 h2h3")
        assertThat(gift[Measure.FORESIGHT]).isTrue()
        assertThat(gift).doesNotContainKey(Measure.DEFENCE)
        assertThat(read(quiet, "d1f3", "20 a1b1 a8b8", "15 h2h3 h7h6", "-15 a8b8 h2h3")[Measure.FORESIGHT]).isFalse()
    }

    @Test
    fun `nothing is asked of a player who has no choice or has already lost`() {
        // In check from the rook, and the king has a single way out.
        val oneMove = "7k/8/8/8/8/8/5PP1/r5K1 w - - 0 30"
        assertThat(read(oneMove, "g1h2", "20 g1h2", "20 g1h2", "-20 a1a2 h2g1")).isEmpty()
        val lost = read(attackedKnight, "h2h3", "-900 d4c6 b7c6", "-900 d4f3 d8d1", "950 e5d4 d1d4")
        assertThat(lost).isEmpty()
    }

    @Test
    fun `an even trade counts as taken or declined`() {
        val offered = "3r2k1/pp3ppp/8/8/8/8/PP3PPP/3R2K1 w - - 0 25"
        assertThat(read(offered, "g1f1", "0 g1f1 g8f8", "0 h2h3 d8d1", "0 d8d1")).doesNotContainKey(Measure.TRADES)
        val protectedRook = "3rr1k1/pp3ppp/8/8/8/8/PP3PPP/3RR1K1 w - - 0 25"
        assertThat(read(protectedRook, "d1d8", "0 d1d8 e8d8", "0 h2h3 h7h6", "0 e8d8 h2h3")[Measure.TRADES]).isTrue()
        assertThat(read(protectedRook, "h2h3", "0 h2h3 h7h6", "0 d1d8 e8d8", "0 h7h6 a2a3")[Measure.TRADES]).isFalse()
    }

    @Test
    fun `only quick moves are asked about haste`() {
        val quick = read(attackedKnight, "h2h3", "20 d4c6 b7c6", "10 d4f3 d8d1", "320 e5d4 d1d4", seconds = 2)
        assertThat(quick[Measure.QUICK_MISTAKE]).isTrue()
        for (seconds in listOf(20L, null)) {
            assertThat(read(attackedKnight, "h2h3", "20 d4c6 b7c6", "10 d4f3 d8d1", "320 e5d4 d1d4", seconds)).doesNotContainKey(Measure.QUICK_MISTAKE)
        }
    }

    @Test
    fun `pawns in front of a castled king are watched while the queens are on`() {
        val castled = "r2q1rk1/ppp1bppp/2np1n2/4p3/4P3/2NP1N2/PPP1BPPP/R2Q1RK1 w - - 0 12"
        assertThat(read(castled, "g2g4", "20 a1b1 a8b8", "15 h2h3 h7h6", "40 h7h6 h2h3")[Measure.KING_SHIELD]).isTrue()
        assertThat(read(castled, "a1b1", "20 a1b1 a8b8", "15 h2h3 h7h6", "-20 a8b8 h2h3")[Measure.KING_SHIELD]).isFalse()
        val noQueens = "r4rk1/ppp1bppp/2np1n2/4p3/4P3/2NP1N2/PPP1BPPP/R4RK1 w - - 0 12"
        assertThat(read(noQueens, "g2g4", "20 a1b1 a8b8", "15 h2h3 h7h6", "40 h7h6 h2h3")).doesNotContainKey(Measure.KING_SHIELD)
    }

    // --- Whole games ---

    /** Every move is best, except those in [costs], which lose that many centipawns for the side that makes them. */
    private fun observe(moves: String, side: Side, costs: Map<Int, Int> = emptyMap(), start: Int = 0): Map<Measure, List<Boolean>> {
        val game = moves.split(' ').fold(Game.new()) { game, san -> game.play(checkNotNull(San.parse(game.position, san)) { san }) }
        var white = start
        val evaluations = (0..game.plies.size).map { ply ->
            costs[ply]?.let { white += if (game.positionAt(ply).sideToMove == Side.WHITE) it else -it }
            val position = game.positionAt(ply)
            val played = game.plies.getOrNull(ply)?.move
            val legal = position.legalMoves.let { all -> if (ply + 1 in costs || played == null) all.filter { it != played } else listOf(played) + (all - played) }
            val score = Score.Centipawns(if (position.sideToMove == Side.WHITE) white else -white)
            Evaluated.of(position, legal.take(2).map { EngineLine(score, 12, listOf(it)) })
        }
        val own = GameReview(game, evaluations).moves.filter { it.position.sideToMove == side }.map { Decision(it, null) }
        return readGame(own).groupBy({ it.measure }, { it.happened })
    }

    private val scandinavian = "e4 d5 exd5 Qxd5 Nc3 Qa5 d4 Nf6 Nf3 Bf5 Bc4 e6 O-O c6 Bd2 Bb4 a3 O-O"

    @Test
    fun `an early queen is noticed, but not one that only takes back`() {
        val early = "e4 e5 Qh5 Nc6 Bc4 g6 Qf3 Nf6 Ne2 Bg7 d3 d6 Nbc3 O-O Bg5 h6"
        assertThat(observe(early, Side.WHITE)[Measure.EARLY_QUEEN]).containsExactly(true)
        assertThat(observe(early, Side.BLACK)[Measure.EARLY_QUEEN]).containsExactly(false)
        // Black takes back on d5, but then the queen moves again before the pieces are out.
        assertThat(observe(scandinavian, Side.BLACK)[Measure.EARLY_QUEEN]).containsExactly(true)
        assertThat(observe(scandinavian, Side.WHITE)[Measure.EARLY_QUEEN]).containsExactly(false)
        assertThat(observe("e4 e5 Qh5 Nc6", Side.WHITE)).doesNotContainKey(Measure.EARLY_QUEEN)
    }

    @Test
    fun `not castling in twelve moves is noticed`() {
        val slow = "$scandinavian Re1 Nbd7 h3 h6 b4 Qc7"
        assertThat(observe(slow, Side.WHITE)[Measure.KING_IN_CENTRE]).containsExactly(false)
        val never = "e4 e5 Nf3 Nc6 Bc4 Bc5 d3 d6 c3 Nf6 Nbd2 a6 a4 Ba7 h3 h6 Nf1 O-O Ng3 Re8 Qe2 Be6 Bb3 d5"
        assertThat(observe(never, Side.WHITE)[Measure.KING_IN_CENTRE]).containsExactly(true)
        assertThat(observe(never, Side.BLACK)[Measure.KING_IN_CENTRE]).containsExactly(false)
    }

    @Test
    fun `a mistake straight after a mistake is noticed`() {
        val both = observe(scandinavian, Side.WHITE, mapOf(9 to 150, 11 to 200))
        assertThat(both[Measure.SECOND_MISTAKE]).containsExactly(true, false)
        assertThat(observe(scandinavian, Side.WHITE, mapOf(9 to 150))[Measure.SECOND_MISTAKE]).containsExactly(false)
        assertThat(observe(scandinavian, Side.WHITE)).doesNotContainKey(Measure.SECOND_MISTAKE)
    }

    @Test
    fun `a winning position is kept or lost`() {
        assertThat(observe(scandinavian, Side.WHITE, start = 500)[Measure.LETS_WIN_SLIP]).containsExactly(false)
        assertThat(observe(scandinavian, Side.WHITE, mapOf(9 to 600), start = 500)[Measure.LETS_WIN_SLIP]).containsExactly(true)
        assertThat(observe(scandinavian, Side.WHITE)).doesNotContainKey(Measure.LETS_WIN_SLIP)
    }
}
