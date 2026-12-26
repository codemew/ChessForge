package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import kotlin.math.abs

/**
 * A game that begins where something is lurking: the move that looks natural falls for it, and there are good ones as well.
 * The computer knows how to punish the mistake by heart, whatever its level, because that is what the game is for.
 *
 * @property theme of [Problems], or [OPENING] for a well-known trap, which begins with the first move of the game.
 * @property slip the place in [line] of the move that falls for it.
 * @property line what happens if the player does.
 */
data class Ambush(val id: String, val theme: String, val line: List<Move>, val slip: Int = 0) {

    /** As the opening of a game, where it is kept. */
    fun asOpening(): String = "$PREFIX$id:$theme:$slip:" + line.joinToString(" ") { it.uci }

    /** Whether the player has fallen for it in a game with these [moves]. */
    fun hasSprung(moves: List<Move>): Boolean = moves.size > slip && moves.take(slip + 1) == line.take(slip + 1)

    /** Whether the player has just gone another way at the place that matters. */
    fun isAvoided(moves: List<Move>): Boolean = moves.size > slip && moves.take(slip) == line.take(slip) && moves[slip] != line[slip]

    companion object {
        const val OPENING = "opening"
        private const val PREFIX = "ambush:"

        /** Reads what [asOpening] has written; null for any other opening. */
        fun of(opening: String?): Ambush? {
            val fields = opening?.takeIf { it.startsWith(PREFIX) }?.removePrefix(PREFIX)?.split(':', limit = 4)?.takeIf { it.size == 4 } ?: return null
            return Ambush(fields[0], fields[1], fields[3].split(' ').map { Move.parseUciOrNull(it) ?: return null }, fields[2].toIntOrNull() ?: return null)
        }

        /** A well-known opening trap as a game: the computer sets it, and the player has the side that may fall for it. */
        fun of(trap: Trap): Ambush = Ambush(trap.id, OPENING, trap.moves, trap.slip)
    }
}

/** Positions for ambushes, from the collection of Lichess: before the mistake that made a puzzle out of them. */
class Ambushes internal constructor(lines: List<String>) {

    class Entry internal constructor(line: String) {
        private val fields = line.split('\t')
        val id: String = fields[0]
        val rating: Int = fields[1].toInt()
        val theme: String = fields[4]
        val position: Position get() = Fen.parse(fields[2])
        val side: Side get() = position.sideToMove
        val ambush: Ambush get() = Ambush(id, theme, fields[3].split(' ').map(Move::parseUci))
    }

    val entries: List<Entry> = lines.filter { it.isNotEmpty() }.map(::Entry)
    val themes: List<String> get() = THEMES

    /** One about [theme] that the player has not seen, or not for the longest time, near [rating]. */
    fun choose(theme: String, rating: Int, seenAt: Map<String, Long>): Entry =
        entries.filter { it.theme == theme }.minWith(compareBy({ seenAt[taskOf(it.id)] ?: 0L }, { abs(it.rating - rating) }))

    companion object {
        /** From what is seen most easily to what is hardest to see coming. */
        private val THEMES = listOf(
            "fork", "pin", "skewer", "discoveredAttack", "capturingDefender", "backRankMate", "deflection", "attraction", "trappedPiece", "intermezzo", "sacrifice", "mateIn2",
            "interference", "clearance",
        )

        /** What an ambush is called among the tasks the player has tried, and what all about one theme have in common. */
        fun taskOf(id: String) = "ambush:$id"
        fun topicOf(theme: String) = "ambush:$theme"

        /** Takes a moment on a slow phone, so call this off the main thread. */
        fun load(): Ambushes = Ambushes(checkNotNull(Ambushes::class.java.getResourceAsStream("/knowledge/ambushes.tsv")).bufferedReader().readLines())
    }
}
