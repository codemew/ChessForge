package com.chessforge.game

import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import kotlin.time.Duration
import kotlin.time.Duration.Companion.milliseconds
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds

/** Thinking time for each player: [minutes] for the whole game and [increment] seconds more for every move. */
data class TimeControl(val minutes: Int, val increment: Int = 0) {
    init {
        require(minutes > 0 && increment >= 0) { "Not a time control: $minutes+$increment" }
    }

    /**
     * What [side] has left, not counting the move being considered. The first move of the game starts the
     * clocks, so it is free. Everything follows from the recorded think times; no second account is kept.
     */
    fun left(game: Game, side: Side): Duration {
        val timed = game.plies.drop(1).filter { it.before.sideToMove == side }
        val spent = timed.sumOf { it.thinkTimeMillis ?: 0 }.milliseconds
        return (minutes.minutes + increment.seconds * timed.size - spent).coerceAtLeast(Duration.ZERO)
    }

    companion object {
        val CHOICES = listOf(TimeControl(3, 2), TimeControl(5), TimeControl(10), TimeControl(15, 10), TimeControl(30))
    }
}

/**
 * The time of [loser] is up. The other player wins, except with nothing but a king, since then no series of
 * moves could have led to checkmate (FIDE 6.9).
 */
fun Game.runOut(loser: Side): Game {
    val couldWin = position.pieces.values.any { it.side == loser.opposite && it.type != PieceType.KING }
    return end(GameResult(loser.opposite.takeIf { couldWin }, EndReason.TIME))
}
