package com.chessforge.player

import kotlin.math.pow
import kotlin.math.roundToInt

/** How sure the player was of a move, before being told whether it was right. */
enum class Confidence { GUESSING, FAIRLY, CERTAIN }

/** What training is about, as it is stored with every [Try]. */
object Topic {
    const val PUZZLES = "training:puzzles"
    const val THINKING = "training:thinking"
    const val CALCULATION = "training:calculation"

    /** Replies of the other side that were foreseen or not; kept apart from the moves themselves. */
    const val PREDICTION = "training:prediction"

    /** Where a piece can go on a board that is not shown. */
    const val SQUARES = "training:squares"

    /** Following moves that are only told. */
    const val FOLLOWING = "training:following"

    /** Solving something while the pieces on the board stay where they were. */
    const val STILL = "training:still"

    /** Setting up a position from words. */
    const val PLACING = "training:placing"

    /** Solving something on an empty board. */
    const val BLINDFOLD = "training:blindfold"
}

/**
 * The rating at which the player solves half of the puzzles, worked out like a rating in games: every puzzle is an
 * opponent. Only the first try at a puzzle counts, since the second time it is no longer unknown.
 *
 * @param ratingOf how hard a task is, or null if nobody knows.
 * @param start where to begin, for example how strong the player is in games.
 */
fun puzzleStrength(tries: List<Try>, ratingOf: (String) -> Int?, start: Int?): Int {
    val seen = mutableSetOf<String>()
    var strength = (start ?: BEGIN).toDouble()
    var count = 0
    for (each in tries) {
        val rating = ratingOf(each.task) ?: continue
        if (!seen.add(each.task)) continue
        val expected = 1 / (1 + 10.0.pow((rating - strength) / 400))
        val score = when (each.outcome) {
            Outcome.ALONE -> 1.0
            Outcome.WITH_HELP -> 0.3
            Outcome.SHOWN -> 0.0
        }
        // Big steps at first, to get near quickly, and then small ones.
        val step = if (count < 10) 150 else if (count < 30) 70 else 25
        strength = (strength + step * (score - expected)).coerceIn(LOWEST, HIGHEST)
        count++
    }
    return strength.roundToInt()
}

private const val BEGIN = 800
private const val LOWEST = 400.0
private const val HIGHEST = 2600.0

/** Solved about two times out of three: hard enough to learn from, and easy enough to go on. */
fun puzzleTarget(strength: Int): Int = strength - 120

/**
 * How far a training that grows step by step has come: up after three things done alone, down after two that were not.
 *
 * @return 0 at the beginning.
 */
fun trainingLevel(tries: List<Try>, topic: String, highest: Int): Int {
    var level = 0
    var run = 0
    for (each in tries) {
        if (each.topic != topic) continue
        run = if (each.outcome == Outcome.ALONE) maxOf(run, 0) + 1 else minOf(run, 0) - 1
        if (run == 3 || run == -2) {
            level = (level + if (run > 0) 1 else -1).coerceIn(0, highest)
            run = 0
        }
    }
    return level
}

/** How often each degree of confidence was justified. Whoever is certain should nearly always be right. */
fun calibration(tries: List<Try>): Map<Confidence, Count> = tries.filter { it.confidence != null }
    .groupBy { it.confidence!! }
    .mapValues { (_, all) -> Count(all.size, all.count { it.outcome == Outcome.ALONE }) }

/** What the player's own judgement is like. */
enum class Judgement { OVERCONFIDENT, HESITANT, SOUND }

/** Null until there are enough answers to say. */
fun judgement(tries: List<Try>): Judgement? {
    val counts = calibration(tries)
    val certain = counts[Confidence.CERTAIN] ?: Count.NONE
    val unsure = counts[Confidence.GUESSING] ?: Count.NONE
    return when {
        certain.occasions >= ENOUGH && certain.share < 0.7 -> Judgement.OVERCONFIDENT
        unsure.occasions >= ENOUGH && unsure.share > 0.6 -> Judgement.HESITANT
        certain.occasions + unsure.occasions >= 2 * ENOUGH -> Judgement.SOUND
        else -> null
    }
}

private const val ENOUGH = 10

/** The share of a kind of task that was done alone, over the latest [last]. Null for too few to say. */
fun accuracy(tries: List<Try>, last: Int = 30, isMeant: (Try) -> Boolean): Count? =
    tries.filter(isMeant).takeLast(last).let { all -> Count(all.size, all.count { it.outcome == Outcome.ALONE }) }.takeIf { it.occasions >= 5 }
