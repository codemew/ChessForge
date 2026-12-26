package com.chessforge.progress

import com.chessforge.analysis.Cause
import com.chessforge.player.Attempt
import com.chessforge.player.Count
import com.chessforge.player.Exercise
import com.chessforge.player.Mastery
import com.chessforge.player.Outcome
import com.chessforge.player.Progress
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class MistakesTest {

    private fun mistake(game: String, position: String, at: Long, cause: Cause? = Cause.LEFT_LOOSE, progress: Progress? = null) = Exercise(game, 9, cause, 0.2, position, at, progress)

    @Test
    fun `the same position from two games is one mistake, made twice`() {
        val entries = MistakesViewModel.entries(
            listOf(mistake("a", "p", 1, progress = Progress(4, 0)), mistake("b", "p", 5), mistake("c", "q", 3), mistake("d", "r", 9, cause = null)),
            listOf(Attempt("a", 9, 2, Outcome.SHOWN), Attempt("a", 9, 3, Outcome.ALONE), Attempt("b", 9, 6, Outcome.ALONE), Attempt("x", 9, 6, Outcome.ALONE)),
        )
        // The latest first, and nothing that was not a mistake.
        assertThat(entries.map { it.exercise.gameId }).containsExactly("b", "c").inOrder()
        val (twice, once) = entries
        assertThat(twice.exercise.times).isEqualTo(2)
        assertThat(twice.exercise.mastery).isEqualTo(Mastery.RELIABLE)
        assertThat(twice.tries).isEqualTo(Count(3, 2))
        assertThat(once.exercise.mastery).isEqualTo(Mastery.NEW)
        assertThat(once.tries).isEqualTo(Count.NONE)
    }
}
