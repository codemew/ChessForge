package com.chessforge.opponent

import com.chessforge.analysis.Phase
import kotlin.math.abs
import kotlin.math.ln
import kotlin.math.sqrt

/** A [Choice] in numbers: the cues of every legal move, and which of them was played. */
internal class Lesson(val cues: Array<DoubleArray>, val phase: Phase, val chosen: Int) {
    constructor(choice: Choice) : this(Cue.of(choice), Phase.of(choice.position), choice.chosen)
}

/**
 * Finds the rating at which these moves are the likeliest. What strong and weak players go by differs, so the moves
 * themselves say how strong somebody is.
 */
internal fun ratingOf(lessons: List<Lesson>): Int {
    fun doubt(rating: Int): Double {
        val weights = Phase.entries.associateWith { Usual.weights(rating, it) }
        val off = (rating - MIDDLE) / DEVIATION
        return lessons.sumOf { -ln(chances(it.cues, weights.getValue(it.phase))[it.chosen]) } + off * off / 2
    }
    val rough = (Usual.RATINGS step ROUGH).minBy(::doubt)
    return ((rough - ROUGH / 2)..(rough + ROUGH / 2) step FINE).minBy(::doubt)
}

/**
 * How much more or less every cue counts for this player than is usual at their [rating]. Few moves are weak evidence,
 * so without much to go by the result stays close to what is usual.
 */
internal fun leanings(lessons: List<Lesson>, rating: Int): DoubleArray {
    val usual = Phase.entries.associateWith { Usual.weights(rating, it) }
    return likeliest(lessons.map { Evidence(it, usual.getValue(it.phase), ALWAYS) }, Usual.spread).first
}

private val ALWAYS = doubleArrayOf(1.0)

/**
 * One decision to learn from. What the cues count for in it is [known], plus every group of what is to be found out,
 * multiplied by its factor.
 */
internal class Evidence(val lesson: Lesson, val known: DoubleArray, val factors: DoubleArray)

/**
 * The numbers that make all decisions together the likeliest, where each is expected to be about 0, give or take the root
 * of its [spread]. This has a single maximum. Newton's method gets there in a few steps, as long as none of them goes too
 * far: one that makes things worse is taken back by half.
 *
 * @return the numbers, and how uncertain each still is, as a variance.
 */
internal fun likeliest(evidence: List<Evidence>, spread: DoubleArray): Pair<DoubleArray, DoubleArray> {
    val size = spread.size
    val parts = evidence.chunked(PART)
    fun at(numbers: DoubleArray): Slope {
        val slope = Slope(size)
        for (part in parts.parallelStream().map { part -> Slope(size).also { slope -> for (each in part) slope.add(each, numbers) } }.toArray()) slope.add(part as Slope)
        for (k in 0 until size) {
            slope.height -= numbers[k] * numbers[k] / spread[k] / 2
            slope.rise[k] -= numbers[k] / spread[k]
            slope.bend[k][k] += 1 / spread[k]
        }
        return slope
    }

    var found = DoubleArray(size)
    var slope = at(found)
    var root = rootOf(slope.bend)
    var step = root.solve(slope.rise)
    repeat(STEPS) {
        val next = DoubleArray(size) { found[it] + step[it] }
        val there = at(next)
        if (there.height < slope.height) {
            for (k in 0 until size) step[k] /= 2.0
        } else {
            found = next
            slope = there
            root = rootOf(slope.bend)
            step = root.solve(slope.rise)
        }
        if (step.all { abs(it) < ENOUGH }) return found to uncertainty(root)
    }
    return found to uncertainty(root)
}

/** The likelihood, how it changes with every number, and how that changes in turn. Only the lower half of [bend] is filled in. */
private class Slope(private val size: Int) {
    var height = 0.0
    val rise = DoubleArray(size)
    val bend = Array(size) { DoubleArray(it + 1) }

    fun add(other: Slope) {
        height += other.height
        for (row in 0 until size) {
            rise[row] += other.rise[row]
            for (column in 0..row) bend[row][column] += other.bend[row][column]
        }
    }

    fun add(evidence: Evidence, found: DoubleArray) {
        val factors = evidence.factors
        val cues = evidence.lesson.cues
        val width = evidence.known.size
        val weights = DoubleArray(width) { k -> var sum = evidence.known[k]; for (group in factors.indices) sum += factors[group] * found[group * width + k]; sum }
        val chances = chances(cues, weights)
        height += ln(chances[evidence.lesson.chosen].coerceAtLeast(IMPOSSIBLE))
        val mean = DoubleArray(width)
        val spread = Array(width) { DoubleArray(it + 1) }
        // Most cues of most moves are 0, and those that are add nothing.
        val present = IntArray(width)
        for (index in cues.indices) {
            val row = cues[index]
            var count = 0
            for (k in 0 until width) if (row[k] != 0.0) present[count++] = k
            for (i in 0 until count) {
                val part = chances[index] * row[present[i]]
                mean[present[i]] += part
                for (j in 0..i) spread[present[i]][present[j]] += part * row[present[j]]
            }
        }
        for (a in 0 until width) for (b in 0..a) spread[a][b] -= mean[a] * mean[b]
        val chosen = cues[evidence.lesson.chosen]
        for (one in factors.indices) {
            if (factors[one] == 0.0) continue
            for (k in 0 until width) rise[one * width + k] += factors[one] * (chosen[k] - mean[k])
            for (other in 0..one) {
                val factor = factors[one] * factors[other]
                if (factor == 0.0) continue
                for (a in 0 until width) {
                    val row = bend[one * width + a]
                    for (b in 0 until if (one == other) a + 1 else width) row[other * width + b] += factor * if (b <= a) spread[a][b] else spread[b][a]
                }
            }
        }
    }
}

/** The lower triangle that, multiplied by its mirror image, makes this symmetric [matrix]. */
private fun rootOf(matrix: Array<DoubleArray>): Array<DoubleArray> {
    val root = Array(matrix.size) { DoubleArray(it + 1) }
    for (row in matrix.indices) for (column in 0..row) {
        var rest = matrix[row][column]
        for (k in 0 until column) rest -= root[row][k] * root[column][k]
        root[row][column] = if (row == column) sqrt(rest) else rest / root[column][column]
    }
    return root
}

private fun Array<DoubleArray>.solve(right: DoubleArray): DoubleArray {
    val result = right.copyOf()
    for (row in indices) {
        for (k in 0 until row) result[row] -= this[row][k] * result[k]
        result[row] /= this[row][row]
    }
    for (row in indices.reversed()) {
        for (k in row + 1 until size) result[row] -= this[k][row] * result[k]
        result[row] /= this[row][row]
    }
    return result
}

private fun uncertainty(root: Array<DoubleArray>) = DoubleArray(root.size) { k -> root.solve(DoubleArray(root.size) { if (it == k) 1.0 else 0.0 })[k] }

/** Before a single move is known, a player is rated about [MIDDLE], give or take [DEVIATION]. */
private const val MIDDLE = 1_500.0
private const val DEVIATION = 350.0
private const val ROUGH = 100
private const val FINE = 25

private const val PART = 100
private const val STEPS = 30
private const val ENOUGH = 1e-3

/** Keeps the logarithm finite. */
private const val IMPOSSIBLE = 1e-300
