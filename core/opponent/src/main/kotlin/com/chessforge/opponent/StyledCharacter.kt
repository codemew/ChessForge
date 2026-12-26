package com.chessforge.opponent

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.game.Character
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Repertoire
import com.chessforge.knowledge.Traps
import kotlin.random.Random

/** What the computer has learned by heart. Takes a moment to load, so it is asked for only when a game needs it. */
class Library(val repertoire: Repertoire, val openings: Openings, val traps: Traps)

/** Gives every [Style] its openings and its taste in moves. */
class StyledCharacter(
    private val engine: ChessEngine,
    private val library: suspend () -> Library,
    /** The player's own way of playing; null while too little is known about it. */
    private val twin: suspend () -> Twin?,
    private val random: Random = Random.Default,
) : Character {

    private val bait = Bait(engine)

    override suspend fun remember(game: Game, mode: GameMode.VersusComputer): Move? {
        if (game.start != Position.START || game.plies.size >= MAX_BOOK) return null
        val library = library()
        heading(library, game, mode)?.let { return it }
        // Weak players do not know long lines.
        if (game.plies.size >= 2 + 2 * mode.level.number) return null
        val position = game.position
        if (mode.style == Style.TWIN) return twin()?.remember(position, random)
        return traps(library, game, mode)?.takeIf { random.nextBoolean() }
            ?: library.repertoire.movesAt(position, mode.style.key).randomOrNull(random)
            ?: library.repertoire.movesAt(position, Style.UNIVERSAL.key).randomOrNull(random)
    }

    /** The next move of the opening the player wants to see, as long as the game stays in it. */
    private fun heading(library: Library, game: Game, mode: GameMode.VersusComputer): Move? {
        val guide = mode.opening?.let(library.openings::find) ?: return null
        val index = (0..guide.moves.size - 1).firstOrNull { guide.positionAt(it).repetitionKey == game.position.repetitionKey }
        return index?.let { guide.moves[it] }
    }

    /** A move towards a well-known trap. */
    private fun traps(library: Library, game: Game, mode: GameMode.VersusComputer): Move? {
        if (mode.style != Style.TRAPPER) return null
        val moves = game.moves
        return library.traps.all
            .filter { it.by == game.sideToMove && moves.size < it.moves.size && it.moves.take(moves.size) == moves }
            .randomOrNull(random)?.moves?.get(moves.size)
    }

    override suspend fun levelIn(game: Game, mode: GameMode.VersusComputer): ComputerLevel =
        if (mode.style == Style.TWIN) twin()?.levelIn(game.position, mode.level) ?: mode.level else mode.level

    override suspend fun appeal(game: Game, mode: GameMode.VersusComputer, lines: List<EngineLine>): List<Double> {
        val persona = if (mode.style == Style.TWIN) twin()?.persona else Persona.of(mode.style)
        if (persona == null || persona.isNeutral) return lines.map { 0.0 }
        val scene = Scene(game.position, persona.traits)
        // Every bait takes a search of its own, so only the best few moves are looked at that closely.
        val tried = if (persona.setsTraps && mode.level >= ComputerLevel.LEVEL_2) lines.sortedByDescending { it.score }.take(BAITS) else emptyList()
        val baits = tried.associateWith { bait.after(game, it) }
        return lines.map { line -> persona.appeal(scene.traits(line.move) + baits[line]?.let { mapOf(Trait.BAIT to it) }.orEmpty()) }
    }

    private companion object {
        const val MAX_BOOK = 24
        const val BAITS = 6
    }
}

/** The style's name in the repertoire. */
internal val Style.key: String get() = name.lowercase()
