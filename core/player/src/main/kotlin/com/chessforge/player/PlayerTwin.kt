package com.chessforge.player

import com.chessforge.analysis.Phase
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Game
import com.chessforge.opponent.Persona
import com.chessforge.opponent.Trait
import com.chessforge.opponent.Twin
import kotlin.math.roundToInt

/** Which taste a habit comes from. For [Measure.KING_IN_CENTRE] it is the lack of one. */
private val TASTES = mapOf(
    Measure.TRADES to (Trait.TRADE to 1.0),
    Measure.EARLY_QUEEN to (Trait.EARLY_QUEEN to 1.0),
    Measure.EDGE_PAWNS to (Trait.EDGE_PAWN to 1.0),
    Measure.KING_SHIELD to (Trait.KING_SHIELD to 1.0),
    Measure.HASTY_CHECK to (Trait.CHECK to 1.0),
    Measure.KING_IN_CENTRE to (Trait.CASTLING to -1.0),
)

/** Rating points between two levels, roughly. */
private const val STEP = 250

/** How much of a player's openings is remembered. */
private const val OPENING_PLIES = 20

/**
 * An opponent who plays like the player: their openings, the habits that set them apart, and their strong and weak phases.
 * Null while the games say too little about them.
 *
 * @param games the player's side and the game, for all games against the computer.
 */
fun PlayerModel.twin(games: List<Pair<Side, Game>>): Twin? {
    if (!isMeaningful) return null
    val tastes = TASTES.mapNotNull { (measure, taste) ->
        val leaning = leaning(measure)
        if (leaning == 0.0) null else taste.first to leaning * taste.second
    }.toMap()
    return Twin(Persona(tastes), offsets(), memory(games))
}

/** Better or worse than usual in the opening and the endgame, in levels. */
private fun PlayerModel.offsets(): Map<Phase, Int> {
    val usual = overall.estimate ?: return emptyMap()
    return mapOf(Measure.OPENING to Phase.OPENING, Measure.TACTICS to Phase.MIDDLEGAME, Measure.ENDGAME to Phase.ENDGAME).mapNotNull { (measure, phase) ->
        val skill = skills.firstOrNull { it.measure == measure }?.estimate ?: return@mapNotNull null
        // A vague estimate lies close to the average of all players, so only part of the difference is believed.
        val difference = (skill.rating - usual.rating) * (1 - (skill.deviation / 450).coerceAtMost(1.0))
        phase to (difference / STEP).roundToInt().coerceIn(-2, 2)
    }.toMap()
}

private fun memory(games: List<Pair<Side, Game>>) = games
    .filter { (_, game) -> game.start == Position.START }
    .flatMap { (side, game) -> game.plies.take(OPENING_PLIES).filter { it.before.sideToMove == side } }
    .groupBy({ it.before.repetitionKey }, { it.move })
