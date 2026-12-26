package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Square
import com.chessforge.engine.EngineLine
import com.chessforge.engine.Score
import com.google.common.truth.Truth.assertThat
import org.junit.Test

/** The lines are written by hand, so that it is clear what each move does and does not do. */
class GroundTest {

    private fun line(start: Position, san: String): List<Move> {
        var position = start
        return san.split(' ').map { text -> checkNotNull(San.parse(position, text)) { "$text in $position" }.also { position = position.play(it) } }
    }

    /** A quiet mistake: [played] and how it went on, instead of [better]. */
    private fun lapse(fen: String, played: String, better: String): Lapse? {
        val start = Fen.parse(fen)
        val moves = line(start, played)
        val before = Evaluated.of(start, listOf(EngineLine(Score.Centipawns(40), 10, line(start, better))))
        val after = Evaluated.of(start.play(moves.first()), listOf(EngineLine(Score.Centipawns(60), 10, moves.drop(1))))
        val review = MoveReview.of(9, moves.first(), before, after, null)
        assertThat(review.quality).isAtLeast(Quality.INACCURACY)
        return review.lapse
    }

    private fun Lapse.at(square: String) = Square.parse(square) in squares

    @Test
    fun `giving up castling`() {
        val found = lapse("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQK2R w KQkq - 0 6", "Kd2 d6 h3 h6", "O-O d6 h3 h6")
        assertThat(found?.ground).isEqualTo(Ground.CASTLING_LOST)
    }

    @Test
    fun `a pawn that leaves its king`() {
        val found = lapse("r1bq1rk1/ppp2ppp/2np1n2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w - - 0 7", "g4 h6 a3 a6", "Be3 h6 a3 a6")
        assertThat(found?.ground).isEqualTo(Ground.KING_SHIELD)
        assertThat(found!!.at("g4")).isTrue()
    }

    @Test
    fun `a pawn left without neighbours`() {
        val found = lapse("r1bq1rk1/pp2bppp/2n1pn2/2pp4/2PP4/2N1PN2/PP2BPPP/R1BQ1RK1 w - - 0 8", "Bd2 cxd4 exd4 dxc4 Bxc4 h6", "dxc5 Bxc5 cxd5 exd5 h3 h6")
        assertThat(found?.ground).isEqualTo(Ground.LONELY_PAWN)
        assertThat(found!!.at("d4")).isTrue()
    }

    @Test
    fun `a square given away for good`() {
        val found = lapse("r1bq1rk1/pppnbppp/3p1n2/4p3/4P3/2NP1N2/PPP1BPPP/R1BQ1RK1 b - - 0 8", "c5 a3 h6 h3 a6 b3", "h6 a3 a6 h3 b6 b3")
        assertThat(found?.ground).isEqualTo(Ground.WEAK_SQUARE)
        assertThat(found!!.at("d5")).isTrue()
    }

    @Test
    fun `time lost in the opening`() {
        val found = lapse("rnbqkb1r/pppp1ppp/5n2/4p3/4P3/3P4/PPP2PPP/RNBQKBNR w KQkq - 0 3", "a4 Nc6 h3 h6", "Nf3 Nc6 Nc3 h6")
        assertThat(found?.ground).isEqualTo(Ground.DEVELOPMENT)
        assertThat(found!!.at("b1")).isTrue()
    }

    @Test
    fun `nothing is made up where nothing can be seen`() {
        assertThat(lapse("r1bq1rk1/ppp2ppp/2np1n2/2b1p3/2B1P3/2NP1N2/PPP2PPP/R1BQ1RK1 w - - 0 7", "Bd2 a6 a3 h6", "Be3 a6 a3 h6")).isNull()
    }
}
