package com.chessforge.player

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Game

/** How games went, from the player's side. */
data class Tally(val won: Int = 0, val drawn: Int = 0, val lost: Int = 0) {
    val games: Int get() = won + drawn + lost
    val share: Double get() = if (games == 0) 0.0 else (won + drawn / 2.0) / games
    operator fun plus(other: Tally) = Tally(won + other.won, drawn + other.drawn, lost + other.lost)
}

/** What has been played in the player's own games, by position, and how those games ended. */
class OwnOpenings(games: List<Pair<Side, Game>>) {
    private val moves = HashMap<String, MutableMap<Move, Tally>>()

    init {
        for ((side, game) in games) {
            val result = game.result?.takeIf { it.winner != null || it.isDraw } ?: continue
            val tally = when (result.winner) {
                null -> Tally(drawn = 1)
                side -> Tally(won = 1)
                else -> Tally(lost = 1)
            }
            if (game.start != Position.START) continue
            for (ply in game.plies.take(PLIES)) moves.getOrPut(ply.before.repetitionKey) { mutableMapOf() }.merge(ply.move, tally, Tally::plus)
        }
    }

    /** By move, whoever made it. */
    fun at(position: Position): Map<Move, Tally> = moves[position.repetitionKey].orEmpty()

    private companion object {
        /** Beyond this no two games are alike. */
        const val PLIES = 30
    }
}
