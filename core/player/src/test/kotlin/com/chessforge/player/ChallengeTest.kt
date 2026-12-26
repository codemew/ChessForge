package com.chessforge.player

import com.chessforge.analysis.Cause
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Style
import com.chessforge.player.Challenge.Reason
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class ChallengeTest {

    private val level = ComputerLevel.LEVEL_3
    private fun won(style: Style, level: ComputerLevel = this.level) = Played(level, 1.0, style)
    private fun lost(style: Style, level: ComputerLevel = this.level) = Played(level, 0.0, style)

    @Test
    fun `begins with somebody plain and easy`() {
        assertThat(nextChallenge(emptyList(), Cause.ALLOWED_TACTIC)).isEqualTo(Challenge(ComputerLevel.LEVEL_2, Style.UNIVERSAL, Reason.NEXT))
    }

    @Test
    fun `goes on to a style that has not been beaten`() {
        assertThat(nextChallenge(listOf(lost(Style.UNIVERSAL), won(Style.UNIVERSAL)), null)).isEqualTo(Challenge(level, Style.MATERIALIST, Reason.NEXT))
        // Beaten at a higher level counts too, at a lower one it does not.
        val games = listOf(won(Style.UNIVERSAL, ComputerLevel.LEVEL_4), won(Style.MATERIALIST, ComputerLevel.LEVEL_1), lost(Style.ATTACKER))
        assertThat(nextChallenge(games, null).style).isEqualTo(Style.MATERIALIST)
    }

    @Test
    fun `asks for what the player finds hard, but not before a first success`() {
        assertThat(nextChallenge(listOf(lost(Style.UNIVERSAL)), Cause.ENDGAME_CHOICE).style).isEqualTo(Style.UNIVERSAL)
        assertThat(nextChallenge(listOf(lost(Style.ATTACKER), won(Style.UNIVERSAL)), Cause.ENDGAME_CHOICE)).isEqualTo(Challenge(level, Style.ENDGAME, Reason.WEAKNESS))
    }

    @Test
    fun `leaves a style alone that keeps winning`() {
        val games = listOf(won(Style.UNIVERSAL), lost(Style.MATERIALIST), won(Style.ENDGAME), lost(Style.MATERIALIST))
        assertThat(nextChallenge(games, null).style).isEqualTo(Style.ATTACKER)
        assertThat(nextChallenge(games, Cause.LEFT_LOOSE).style).isEqualTo(Style.ATTACKER)
    }

    @Test
    fun `whoever has beaten them all moves up`() {
        val games = Style.all.flatMap { listOf(won(it), lost(it)) }
        assertThat(nextChallenge(games, Cause.LEFT_LOOSE)).isEqualTo(Challenge(ComputerLevel.LEVEL_4, Style.UNIVERSAL, Reason.STRONGER))
        val best = Style.all.flatMap { listOf(won(it, ComputerLevel.LEVEL_10), lost(it, ComputerLevel.LEVEL_10)) }
        assertThat(nextChallenge(best, null).level).isEqualTo(ComputerLevel.LEVEL_10)
    }

    @Test
    fun `games against the Twin say nothing about the levels`() {
        val others = listOf(won(Style.UNIVERSAL), lost(Style.MATERIALIST))
        val twin = List(6) { won(Style.TWIN, ComputerLevel.LEVEL_8) }
        assertThat(nextChallenge(others + twin, null)).isEqualTo(nextChallenge(others, null))
    }
}
