package com.chessforge.player

import com.chessforge.analysis.Quality
import com.google.common.truth.Truth.assertThat
import org.junit.Test

class AdviceTest {

    private fun tries(confidence: Confidence, alone: Int, all: Int, topic: String = Topic.PUZZLES) =
        (1..all).map { Try("$confidence$it", topic, it.toLong(), if (it <= alone) Outcome.ALONE else Outcome.SHOWN, 1_000, confidence) }

    private fun player(own: Int, helped: Int): PlayerModel {
        val moves = (1..own + helped).map { JudgedMove("a", it, Quality.GOOD, null, 0.0, help = if (it <= helped) 1 else 0) }
        return PlayerModel(listOf(GameCounts("a", mapOf(Measure.OVERALL to Count(own, 0)))), moves)
    }

    private val nobody = player(0, 0)

    @Test
    fun `nothing is said without evidence`() {
        assertThat(advise(nobody, emptyList(), Count.NONE)).isEmpty()
        assertThat(advise(player(10, 9), tries(Confidence.CERTAIN, 2, 8), Count(8, 1))).isEmpty()
        // Everything is as it should be.
        assertThat(advise(player(60, 5), tries(Confidence.CERTAIN, 19, 20) + tries(Confidence.GUESSING, 5, 20), Count(20, 17))).isEmpty()
    }

    @Test
    fun `each piece of advice brings its numbers`() {
        assertThat(advise(nobody, emptyList(), Count(20, 8))).containsExactly(Advice.Revise(Count(20, 8)))
        assertThat(advise(player(40, 20), emptyList(), Count.NONE)).containsExactly(Advice.LessHelp(Count(60, 20)))
        assertThat(advise(nobody, tries(Confidence.CERTAIN, 6, 12), Count.NONE)).containsExactly(Advice.LookTwice(Count(12, 6)))
        assertThat(advise(nobody, tries(Confidence.GUESSING, 9, 12), Count.NONE)).containsExactly(Advice.TrustYourself(Count(12, 9)))
        val foreseen = (1..12).map { Try("p$it", Topic.PREDICTION, it.toLong(), if (it <= 4) Outcome.ALONE else Outcome.SHOWN, 0) }
        assertThat(advise(nobody, foreseen, Count.NONE)).containsExactly(Advice.LookAhead(Count(12, 4)))
    }
}
