package com.chessforge.analysis

import com.chessforge.chess.Side
import com.chessforge.game.Game

/** What the engine found in a whole game, or in the first part of it while the rest is being worked out. */
class GameReview(val game: Game, val evaluations: List<Evaluated>) {

    /** One for each move judged so far. */
    val moves: List<MoveReview> = (1 until evaluations.size).map { ply ->
        MoveReview.of(ply, game.plies[ply - 1].move, evaluations[ply - 1], evaluations[ply], game.captureBefore(ply))
    }

    val isComplete: Boolean get() = evaluations.size == game.plies.size + 1

    /** The judgement of move number [ply], or null if it has not been reached. */
    fun of(ply: Int): MoveReview? = moves.getOrNull(ply - 1)

    /** Moves of [side] that changed the game, the costliest first. */
    fun turningPoints(side: Side): List<MoveReview> =
        moves.filter { it.position.sideToMove == side && it.quality >= Quality.MISTAKE }.sortedByDescending { it.cost }

    /** Decisions worth making once more: mistakes, and moves that were not easy to find. In a game of others, of both sides. */
    fun criticalMoments(side: Side?): List<MoveReview> =
        moves.filter { (side == null || it.position.sideToMove == side) && !it.isForced && (it.quality >= Quality.MISTAKE || it.isFind) }

    fun count(side: Side, quality: Quality): Int = moves.count { it.position.sideToMove == side && it.quality == quality }
}
