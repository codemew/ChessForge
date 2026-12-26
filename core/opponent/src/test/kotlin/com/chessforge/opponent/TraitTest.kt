package com.chessforge.opponent

import com.chessforge.chess.Fen
import com.chessforge.chess.San
import com.chessforge.game.Style
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

class TraitTest {

    private fun traits(fen: String, san: String): Map<Trait, Double> {
        val position = Fen.parse(fen)
        return Scene(position).traits(checkNotNull(San.parse(position, san)) { "$san is not possible" })
    }

    @Test
    fun `trades, gifts and prizes are told apart`() {
        val open = "r1bqkbnr/ppp2ppp/2n5/3pp3/3PP3/2N2N2/PPP2PPP/R1BQKB1R w KQkq - 0 5"
        assertThat(traits("4k3/8/3q4/8/8/3Q4/8/3RK3 w - - 0 1", "Qxd6")[Trait.GRAB]).isEqualTo(1.0)
        assertThat(traits("3rk3/8/3q4/8/8/3Q4/8/4K3 w - - 0 1", "Qxd6")[Trait.TRADE]).isEqualTo(1.0)
        assertThat(traits("3rk3/8/3q4/8/8/3Q4/8/4K3 w - - 0 1", "Kf2")[Trait.TENSION]).isEqualTo(1.0)
        // The knight on e5 can simply be taken.
        assertThat(traits(open, "Nxe5")).doesNotContainKey(Trait.SACRIFICE)
        assertThat(traits("r1bqkb1r/ppp2ppp/2n5/3np1N1/2B5/8/PPPP1PPP/RNBQK2R w KQkq - 0 6", "Nxf7")[Trait.SACRIFICE]).isGreaterThan(0.5)
    }

    @Test
    fun `an attack on the king is seen in pieces and pawns`() {
        val castled = "r1bq1rk1/ppp2ppp/2np1n2/2b1p3/2B1P3/2NP1N1P/PPPQ1PP1/R1B2RK1 w - - 0 8"
        assertThat(traits(castled, "Qg5")[Trait.ASSAULT]).isGreaterThan(0.2)
        assertThat(traits("r1bq1rk1/ppp2ppp/2np1n2/2b1p3/4P3/2NPB3/PPPQ1PPP/2KR1BNR w - - 0 8", "g4")[Trait.STORM]).isEqualTo(1.0)
        assertThat(traits("r1bq1rk1/ppp2ppp/2np1n2/2b1p3/4P3/2NPB3/PPPQ1PPP/2KR1BNR w - - 0 8", "a4")).doesNotContainKey(Trait.STORM)
    }

    @Test
    fun `castling is safe, and a pawn before the king is a shield`() {
        val position = "r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/3P1N2/PPP2PPP/RNBQK2R w KQkq - 0 5"
        assertThat(traits(position, "O-O")).containsAtLeast(Trait.CASTLING, 1.0, Trait.SAFETY, 1.0)
        assertThat(traits("r1bq1rk1/pppp1ppp/2n2n2/2b1p3/2B1P3/3P1N2/PPP2PPP/RNBQ1RK1 w - - 0 6", "g4")).containsKey(Trait.KING_SHIELD)
    }

    @Test
    fun `threats, and threats against threats`() {
        // Black’s bishop is attacked, and the knight takes the attacker.
        val position = "r1bqk1nr/pppp1ppp/2n5/2b1p3/1P2P3/3P1N2/P1P2PPP/RNBQKB1R b KQkq - 0 4"
        assertThat(traits(position, "Nxb4")).containsKey(Trait.GRAB)
        assertThat(traits("r3k3/8/8/8/3n4/8/3R4/4K3 b - - 0 1", "Ra1+")).containsAtLeast(Trait.CHECK, 1.0, Trait.COUNTER, 1.0)
        assertThat(traits("4k3/8/8/8/8/2N5/8/1r2K3 w - - 0 1", "Kd2")).doesNotContainKey(Trait.THREAT)
    }

    @Test
    fun `only what is asked for is worked out`() {
        val position = Fen.parse("r1bqk2r/pppp1ppp/2n2n2/2b1p3/2B1P3/3P1N2/PPP2PPP/RNBQK2R w KQkq - 0 5")
        for (move in position.legalMoves) {
            val all = Scene(position).traits(move)
            for (trait in Trait.entries) assertWithMessage("$move $trait").that(Scene(position, setOf(trait)).traits(move)[trait]).isEqualTo(all[trait])
        }
    }

    @Test
    fun `every style but the Twin has a taste of its own`() {
        for (style in Style.all) assertWithMessage("$style").that(Persona.of(style)).isNotNull()
        assertThat(Persona.of(Style.TWIN)).isNull()
        assertThat(Persona.of(Style.UNIVERSAL)!!.isNeutral).isTrue()
        assertThat(Persona.of(Style.ATTACKER)!!.appeal(mapOf(Trait.STORM to 1.0))).isGreaterThan(0.5)
        assertThat(Persona.of(Style.ATTACKER)!!.appeal(mapOf(Trait.TRADE to 1.0))).isLessThan(-0.5)
    }
}
