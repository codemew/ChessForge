package com.chessforge.player

import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerLevel.LEVEL_1
import com.chessforge.game.ComputerLevel.LEVEL_10
import com.chessforge.game.ComputerLevel.LEVEL_2
import com.chessforge.game.ComputerLevel.LEVEL_3
import com.chessforge.game.ComputerLevel.LEVEL_4
import com.chessforge.game.ComputerLevel.LEVEL_5
import com.chessforge.game.ComputerLevel.LEVEL_7
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.abs
import kotlin.math.pow
import kotlin.random.Random
import org.junit.Test

class LevelTest {

    private fun played(vararg scores: Double, level: ComputerLevel = LEVEL_3) = scores.map { Played(level, it) }

    @Test
    fun `the level follows the results`() {
        assertThat(suggestLevel(emptyList())).isEqualTo(LEVEL_2)
        assertThat(suggestLevel(emptyList(), LEVEL_5)).isEqualTo(LEVEL_5)
        // Won and lost before: only a clear result over three games moves the level.
        val before = played(0.0, 1.0, level = LEVEL_2)
        assertThat(suggestLevel(before + played(1.0, 1.0))).isEqualTo(LEVEL_3)
        assertThat(suggestLevel(before + played(1.0, 1.0, 1.0))).isEqualTo(LEVEL_4)
        assertThat(suggestLevel(before + played(0.0, 0.0, 0.0))).isEqualTo(LEVEL_2)
        assertThat(suggestLevel(played(0.0, 0.0, 1.0, 0.5, 1.0, 0.0))).isEqualTo(LEVEL_3)
        assertThat(suggestLevel(played(1.0, 1.0, 1.0) + played(0.0, level = LEVEL_4))).isEqualTo(LEVEL_4)
    }

    @Test
    fun `whoever only wins, or only loses, is soon somewhere else`() {
        assertThat(suggestLevel(played(1.0, level = LEVEL_2))).isEqualTo(LEVEL_3)
        assertThat(suggestLevel(played(1.0, level = LEVEL_2) + played(1.0))).isEqualTo(LEVEL_5)
        assertThat(suggestLevel(played(1.0, level = LEVEL_2) + played(1.0) + played(1.0, level = LEVEL_5))).isEqualTo(LEVEL_7)
        assertThat(suggestLevel(played(0.0, level = LEVEL_5))).isEqualTo(LEVEL_4)
        assertThat(suggestLevel(played(0.0, level = LEVEL_5) + played(0.0, level = LEVEL_4))).isEqualTo(LEVEL_2)
        assertThat(suggestLevel(played(0.0, 0.0, 0.0, level = LEVEL_1))).isEqualTo(LEVEL_1)
        assertThat(suggestLevel(played(1.0, 1.0, 1.0, level = LEVEL_10))).isEqualTo(LEVEL_10)
    }

    @Test
    fun `what games show counts more than what somebody says`() {
        assertThat(Experience.entries.map { startLevel(it, null) }).isInStrictOrder()
        assertThat(startLevel(null, null)).isEqualTo(LEVEL_2)
        for (said in Experience.entries) assertThat(startLevel(said, 1_450)).isEqualTo(LEVEL_5)
        assertThat((600..2_600 step 50).map { startLevel(null, it) }).isInOrder()
    }

    /** The first levels as far apart as they were when they played each other, the others as Stockfish rates them. */
    private val ratings = listOf(84, 336, 588, 1_037, 1_400, 1_650, 1_900, 2_200, 2_600, 3_200)

    /** In how many games, on average, somebody of this strength meets an opponent within one level of the fitting one. */
    private fun gamesUntilEven(rating: Int, start: ComputerLevel): Double {
        val random = Random(1)
        fun chance(level: Int) = 1 / (1 + 10.0.pow((ratings[level] - rating) / 400.0))
        val fitting = ratings.indices.minBy { abs(chance(it) - 0.55) }
        return List(500) {
            val games = mutableListOf<Played>()
            generateSequence { suggestLevel(games, start) }.take(40)
                .onEach { level -> games += Played(level, random.nextDouble().let { if (it < chance(level.ordinal) - 0.04) 1.0 else if (it < chance(level.ordinal) + 0.04) 0.5 else 0.0 }) }
                .indexOfFirst { abs(it.ordinal - fitting) <= 1 }.let { if (it < 0) 40 else it }
        }.average()
    }

    @Test
    fun `strong players need not beat everybody first`() {
        // With one step after three games these took 6, 9 and 15 games.
        for ((rating, most) in listOf(1_400 to 3.0, 1_700 to 4.0, 2_300 to 6.0)) assertWithMessage("$rating").that(gamesUntilEven(rating, LEVEL_2)).isLessThan(most)
        // Whoever says so finds somebody at once.
        assertThat(gamesUntilEven(1_700, startLevel(Experience.OFTEN, null))).isLessThan(0.5)
        assertThat(gamesUntilEven(100, startLevel(Experience.NEW, null))).isLessThan(0.5)
    }
}
