package com.chessforge.player

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import kotlin.math.pow
import kotlin.random.Random
import org.junit.Test

class TrainingTest {

    private fun attempt(task: String, outcome: Outcome = Outcome.ALONE, topic: String = Topic.PUZZLES, confidence: Confidence? = null) = Try(task, topic, 0, outcome, 1_000, confidence)

    /** Somebody whose strength is known solves puzzles near their level. */
    @Test
    fun `the strength found by puzzles is that of the player`() {
        for (real in listOf(700, 1_300, 1_900)) {
            val random = Random(real)
            val tries = mutableListOf<Try>()
            val ratings = mutableMapOf<String, Int>()
            repeat(80) {
                val rating = puzzleTarget(puzzleStrength(tries, ratings::get, null)) + random.nextInt(-150, 150)
                ratings["$it"] = rating
                val solves = random.nextDouble() < 1 / (1 + 10.0.pow((rating - real) / 400.0))
                tries += attempt("$it", if (solves) Outcome.ALONE else Outcome.SHOWN)
            }
            assertWithMessage("$real").that(puzzleStrength(tries, ratings::get, null)).isIn(com.google.common.collect.Range.closed(real - 220, real + 220))
        }
    }

    @Test
    fun `only the first try at a puzzle counts, and tasks without a rating do not`() {
        val ratings = mapOf("a" to 1_000)
        val once = puzzleStrength(listOf(attempt("a", Outcome.SHOWN)), ratings::get, 900)
        assertThat(once).isLessThan(900)
        assertThat(puzzleStrength(listOf(attempt("a", Outcome.SHOWN), attempt("a"), attempt("b")), ratings::get, 900)).isEqualTo(once)
        assertThat(puzzleStrength(emptyList(), ratings::get, 1_500)).isEqualTo(1_500)
    }

    @Test
    fun `a training grows with success and gives way after two failures`() {
        fun level(outcomes: String) = trainingLevel(outcomes.map { attempt("x", if (it == '+') Outcome.ALONE else Outcome.WITH_HELP, Topic.STILL) }, Topic.STILL, 3)
        assertThat(level("++")).isEqualTo(0)
        assertThat(level("+++")).isEqualTo(1)
        assertThat(level("++-+")).isEqualTo(0)
        assertThat(level("++++++")).isEqualTo(2)
        assertThat(level("++++++--")).isEqualTo(1)
        assertThat(level("--")).isEqualTo(0)
        assertThat(level("+".repeat(30))).isEqualTo(3)
        assertThat(trainingLevel(listOf(attempt("a"), attempt("a"), attempt("a")), Topic.STILL, 3)).isEqualTo(0)
    }

    @Test
    fun `judgement is only judged with enough to go on`() {
        fun tries(confidence: Confidence, right: Int, wrong: Int) =
            List(right) { attempt("r$it", confidence = confidence) } + List(wrong) { attempt("w$it", Outcome.WITH_HELP, confidence = confidence) }
        assertThat(judgement(tries(Confidence.CERTAIN, 3, 5))).isNull()
        assertThat(judgement(tries(Confidence.CERTAIN, 6, 6))).isEqualTo(Judgement.OVERCONFIDENT)
        assertThat(judgement(tries(Confidence.CERTAIN, 12, 1) + tries(Confidence.GUESSING, 9, 2))).isEqualTo(Judgement.HESITANT)
        assertThat(judgement(tries(Confidence.CERTAIN, 14, 1) + tries(Confidence.GUESSING, 2, 9))).isEqualTo(Judgement.SOUND)
        assertThat(calibration(tries(Confidence.FAIRLY, 2, 1))).containsExactly(Confidence.FAIRLY, Count(3, 2))
    }
}
