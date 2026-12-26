package com.chessforge.player

import kotlin.math.exp
import kotlin.math.ln

/**
 * How often a [Measure] happens to people of a given strength, on the scale of Lichess ratings for games of ten
 * minutes and more.
 *
 * @property middle the log-odds at a rating of 1500.
 * @property slope how the log-odds change with every 400 points.
 * @property clumping how much more the counts of single players vary than chance alone would explain, because
 *   people differ and mistakes come in groups. 1 means not at all.
 */
data class Norm(val middle: Double, val slope: Double, val clumping: Double) {
    fun rate(rating: Double): Double = 1 / (1 + exp(-(middle + slope * (rating - 1500) / 400)))

    /** How well [count] fits somebody of this [rating], as the logarithm of a likelihood. */
    fun fit(count: Count, rating: Double): Double {
        val rate = rate(rating)
        return (count.hits * ln(rate) + (count.occasions - count.hits) * ln(1 - rate)) / clumping
    }
}
