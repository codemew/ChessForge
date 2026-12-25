package com.chessforge.analysis

import com.google.common.truth.Truth.assertThat
import org.junit.Test

class PlayerProfileTest {

    private fun move(game: Int, ply: Int, cause: Cause? = null, phase: Phase = Phase.MIDDLEGAME, help: Int = 0) =
        ReviewedMove("g$game", ply, if (cause == null) Quality.GOOD else Quality.MISTAKE, cause, phase, if (cause == null) 0.01 else 0.2, help)

    @Test
    fun `too few moves say nothing`() {
        val profile = PlayerProfile((1..12).map { move(1, it) })
        assertThat(profile.isMeaningful).isFalse()
        assertThat(profile.movesStillNeeded).isEqualTo(18)
        assertThat(profile.phases).isEmpty()
        assertThat(profile.weakestPhase).isNull()
    }

    @Test
    fun `a planted weakness is found`() {
        val moves = (1..4).flatMap { game ->
            (1..20).map { move(game, it, phase = Phase.OPENING) } +
                (21..40).map { move(game, it, Cause.OVERLOOKED_THREAT.takeIf { _ -> it % 5 == 0 }, Phase.ENDGAME) }
        }
        val profile = PlayerProfile(moves)
        assertThat(profile.games).isEqualTo(4)
        assertThat(profile.habits.first()).isEqualTo(PlayerProfile.Habit(Cause.OVERLOOKED_THREAT, 16, 4))
        assertThat(profile.weakestPhase?.phase).isEqualTo(Phase.ENDGAME)
        assertThat(profile.soundShare).isWithin(1e-9).of(0.9)
    }

    @Test
    fun `one bad game is not a habit`() {
        val moves = (1..40).map { move(1, it, Cause.LEFT_LOOSE) } + (1..40).map { move(2, it) }
        assertThat(PlayerProfile(moves).habits).isEmpty()
    }

    @Test
    fun `moves made with help are counted apart`() {
        val profile = PlayerProfile((1..30).map { move(1, it) } + (31..40).map { move(1, it, Cause.MISSED_TACTIC, help = 2) })
        assertThat(profile.helpedMoves).isEqualTo(10)
        assertThat(profile.soundShare).isEqualTo(1.0)
    }
}
