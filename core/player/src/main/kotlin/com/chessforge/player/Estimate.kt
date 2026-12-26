package com.chessforge.player

import kotlin.math.roundToInt
import kotlin.math.exp
import kotlin.math.ln
import kotlin.math.pow
import kotlin.math.sqrt

/** Occasions for a measure and how often it happened. */
data class Count(val occasions: Int, val hits: Int) {
    val share: Double get() = if (occasions == 0) 0.0 else hits.toDouble() / occasions
    operator fun plus(other: Count) = Count(occasions + other.occasions, hits + other.hits)

    companion object {
        val NONE = Count(0, 0)
    }
}

/** Demonstrated competence, on the scale of Lichess ratings for games of ten minutes and more. */
enum class Level(val from: Int) {
    BEGINNER(0), DEVELOPING(1000), INTERMEDIATE(1400), ADVANCED(1800), EXPERT(2200);

    companion object {
        fun of(rating: Double): Level = entries.last { rating >= it.from }
    }
}

/**
 * How strong somebody plays, as a range rather than a number: with little to go on it is wide, and it narrows
 * as games come in. The true strength should lie between [low] and [high] four times out of five.
 */
data class Estimate(val rating: Double, val deviation: Double, val low: Double, val high: Double) {
    val levels: ClosedRange<Level> get() = Level.of(low)..Level.of(high)

    /** Whether the range has narrowed enough to be put into words. */
    val isTelling: Boolean get() = Level.of(high).ordinal - Level.of(low).ordinal <= 1

    /** The range to the nearest 50; anything finer would pretend to know more. */
    val shown: IntRange get() = (low / 50).roundToInt() * 50..(high / 50).roundToInt() * 50

    companion object {
        /** The scale ends here; people beyond it cannot be told apart by these measures. */
        const val LOWEST = 400.0
        const val HIGHEST = 2600.0
        private val grid = generateSequence(LOWEST) { it + 25 }.takeWhile { it <= HIGHEST }.toList()

        /** What is assumed about somebody whose games have not been seen. Deliberately vague. */
        private const val USUAL = 1300.0
        private const val SPREAD = 450.0

        /** Asks of every strength how well it explains what was counted. */
        fun of(count: Count, norm: Norm): Estimate {
            val logs = grid.map { rating ->
                val rate = norm.rate(rating)
                val fit = (count.hits * ln(rate) + (count.occasions - count.hits) * ln(1 - rate)) / norm.clumping
                fit - ((rating - USUAL) / SPREAD).pow(2) / 2
            }
            val top = logs.max()
            val weights = logs.map { exp(it - top) }
            val total = weights.sum()
            val cumulative = weights.runningReduce(Double::plus).map { it / total }
            fun quantile(share: Double) = grid[cumulative.indexOfFirst { it >= share }]
            val mean = grid.zip(weights).sumOf { (rating, weight) -> rating * weight } / total
            val variance = grid.zip(weights).sumOf { (rating, weight) -> (rating - mean).pow(2) * weight } / total
            return Estimate(mean, sqrt(variance), quantile(0.1), quantile(0.9))
        }
    }
}
