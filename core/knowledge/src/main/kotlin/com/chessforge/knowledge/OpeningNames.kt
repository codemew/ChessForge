package com.chessforge.knowledge

import com.chessforge.chess.Move
import com.chessforge.chess.Position

/** An opening as the books list it. */
data class NamedOpening(val eco: String, val name: String, val moves: List<Move>) {
    /** "Italian Game" for "Italian Game: Two Knights Defence, Fritz Variation". */
    val family: String get() = name.substringBefore(':')

    /** What the name adds to that of [before], for somebody who knows already where they are. Null if it adds nothing. */
    fun after(before: NamedOpening?): String? = when {
        before == null || before.family != family -> name
        name.startsWith(before.name) -> name.removePrefix(before.name).trimStart(':', ',', ' ').ifEmpty { null }
        else -> name.substringAfter(": ", "").ifEmpty { null }
    }
}

/**
 * Some 3,900 named opening positions. A position is recognised however it came about, so transpositions
 * are named correctly.
 */
class OpeningNames internal constructor(rows: Sequence<String>) {

    private val byPosition = HashMap<Long, NamedOpening>(8192)

    init {
        for (row in rows) {
            val (eco, name, moves, key) = row.split('\t')
            byPosition[key.toULong(16).toLong()] = NamedOpening(eco, name, moves.split(' ').map(Move::parseUci))
        }
    }

    val all: Collection<NamedOpening> get() = byPosition.values

    /** The name of exactly this position. */
    fun at(position: Position): NamedOpening? = byPosition[positionKey(position)]

    companion object {
        /** Read once and kept: it takes a moment on a slow phone, so call this off the main thread. */
        val instance: OpeningNames by lazy {
            checkNotNull(OpeningNames::class.java.getResourceAsStream("/knowledge/names.tsv")) { "The opening names are missing" }
                .bufferedReader().useLines(::OpeningNames)
        }
    }
}

/** 64 bits (FNV-1a) of everything that makes two positions the same by the rules of repetition. */
internal fun positionKey(position: Position): Long {
    var hash = -0x340d631b7bdddcdbL
    for (char in position.repetitionKey) hash = (hash xor char.code.toLong()) * 0x100000001b3L
    return hash
}
