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

    /**
     * After how many moves [game] has left what the player is used to, or null if it has not, or if they had no habit there. Either
     * [side], the player, goes another way than nearly always before, or the other side makes a move they have never met.
     */
    fun noveltyIn(game: Game, side: Side): Int? {
        if (game.start != Position.START) return null
        for ((index, ply) in game.plies.take(PLIES).withIndex()) {
            val known = at(ply.before)
            val games = known.values.sumOf { it.games }
            if (games < KNOWN) return null
            val times = known[ply.move]?.games ?: 0
            val isNew = if (ply.before.sideToMove == side) times <= 1 && known.values.maxOf { it.games } >= HABIT * games else times == 0
            if (isNew) return index + 1
        }
        return null
    }

    companion object {
        /** As many moves of both sides are looked at. Beyond them no two games are alike. */
        const val PLIES = 30

        /** It takes so many games to know a position, and so large a share of the same move to call it a habit. */
        private const val KNOWN = 3
        private const val HABIT = 0.6
    }
}
