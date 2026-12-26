package com.chessforge.game

import com.chessforge.chess.PgnGame
import com.chessforge.chess.Side
import java.security.MessageDigest

/**
 * A game from a PGN file as one of the player's. Importing it twice gives the same game, not two.
 *
 * @param side which of the two is the player, if either.
 * @param playedAtMillis when it was played, or now if nobody knows.
 */
fun PgnGame.toRecord(side: Side?, playedAtMillis: Long): GameRecord {
    val white = tag("White") ?: "White"
    val black = tag("Black") ?: "Black"
    // By the rules some games end earlier than their record says; what follows is left out.
    var game = Game.new(start)
    for (move in moves) if (!game.isOver) game = game.play(move)
    if (!game.isOver) {
        game = game.end(
            when (result) {
                "1-0" -> GameResult(Side.WHITE, EndReason.NOT_TOLD)
                "0-1" -> GameResult(Side.BLACK, EndReason.NOT_TOLD)
                "1/2-1/2" -> GameResult(null, EndReason.NOT_TOLD)
                else -> GameResult(null, EndReason.UNFINISHED)
            },
        )
    }
    val identity = listOf(white, black, tags["Date"], tags["Round"], start.fen, game.moves.joinToString(" ")).joinToString("|")
    val digest = MessageDigest.getInstance("SHA-256").digest(identity.toByteArray()).take(12).joinToString("") { "%02x".format(it) }
    return GameRecord("pgn-$digest", GameMode.Imported(white, black, side), game, playedAtMillis, playedAtMillis)
}
