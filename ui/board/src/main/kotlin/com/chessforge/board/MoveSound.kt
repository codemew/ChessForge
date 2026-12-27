package com.chessforge.board

import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.sound.Sound
import kotlin.math.abs

/** Two moves taken back at once, one of them castling, change no more squares than this. */
private const val MOST_CHANGES = 8

/**
 * What is heard when the pieces go from [before] to [after]: a move, the way back, or another position. Null if they stay.
 *
 * @param move the one that led to [after], if any.
 * @param near the side that sits at the lower edge of the board.
 * @param isSeen whether the player sees the pieces. If not, the sound must not tell more than that something was moved.
 */
internal fun soundOf(before: Position, after: Position, move: Move?, near: Side, isSeen: Boolean = true): Sound? {
    val changes = Square.all.count { before.pieceAt(it) != after.pieceAt(it) }
    if (changes == 0) return null
    val plain = if (before.sideToMove == near) Sound.MOVE else Sound.ANSWER
    val isMove = move != null && before.isLegal(move) && before.play(move).pieces == after.pieces
    return when {
        !isMove -> if (after.ply < before.ply && changes <= MOST_CHANGES) Sound.UNDO else if (changes <= 2) Sound.MOVE else Sound.SETUP
        !isSeen -> plain
        after.isCheck -> if (after.legalMoves.isEmpty()) Sound.MATE else Sound.CHECK
        move.promotion != null -> Sound.PROMOTE
        before.isCapture(move) -> Sound.CAPTURE
        before.pieceAt(move.from)?.type == PieceType.KING && abs(move.from.file - move.to.file) == 2 -> Sound.CASTLE
        else -> plain
    }
}

/** Moves since the game began. */
private val Position.ply: Int get() = 2 * fullmoveNumber + if (sideToMove == Side.BLACK) 1 else 0
