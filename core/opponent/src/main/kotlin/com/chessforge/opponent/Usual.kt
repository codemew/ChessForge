package com.chessforge.opponent

import com.chessforge.analysis.Phase
import kotlin.math.exp

/**
 * How people of a certain strength usually choose, learned from rated games on Lichess: how much each [Cue] counts for
 * them, and how far one person strays from another. Made by `TwinLab`; `docs/PLAYER_MODEL.md` says from what.
 */
internal object Usual {
    /** The ratings among those games. Beyond them nothing is known. */
    val RATINGS = 700..2_300

    private const val MIDDLE = 1_500.0
    private const val SCALE = 400.0

    /** For every cue: what it counts for a player rated 1500, what 400 points more change, what the opening and the endgame change, and how much people differ. */
    private val columns: Array<DoubleArray> by lazy {
        val rows = checkNotNull(Usual::class.java.getResourceAsStream("/twin/usual.tsv")).bufferedReader().readLines().filter { !it.startsWith('#') }
            .associate { row -> row.split('\t').let { it.first() to it.drop(1).map(String::toDouble) } }
        Array(COLUMNS) { column -> DoubleArray(Cue.entries.size) { rows.getValue(Cue.entries[it].name)[column] } }
    }

    /** How far people stray from the usual, as a variance. */
    val spread: DoubleArray by lazy { DoubleArray(Cue.entries.size) { columns[4][it] * columns[4][it] } }

    /** What each cue counts for the usual player of this rating in this phase of a game. */
    fun weights(rating: Int, phase: Phase): DoubleArray {
        val strength = (rating - MIDDLE) / SCALE
        val change = when (phase) {
            Phase.OPENING -> columns[2]
            Phase.MIDDLEGAME -> null
            Phase.ENDGAME -> columns[3]
        }
        return DoubleArray(Cue.entries.size) { columns[0][it] + strength * columns[1][it] + (change?.get(it) ?: 0.0) }
    }

    private const val COLUMNS = 5
}

/** The chances of moves with these [cues], for somebody for whom the cues count as much as the [weights] say. They add up to 1. */
internal fun chances(cues: Array<DoubleArray>, weights: DoubleArray): DoubleArray {
    val chances = DoubleArray(cues.size) { index -> cues[index].let { row -> var sum = 0.0; for (k in row.indices) sum += row[k] * weights[k]; sum } }
    val most = chances.max()
    for (index in chances.indices) chances[index] = exp(chances[index] - most)
    return chances.normalise()
}

internal fun DoubleArray.normalise(): DoubleArray {
    val sum = sum()
    for (index in indices) this[index] /= sum
    return this
}
