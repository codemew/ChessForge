package com.chessforge.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Square

/**
 * What a player is in the middle of doing on one position. A new position starts with a new input, so a
 * selection can never outlive the board it was made on.
 *
 * Touch, mouse, keyboard and accessibility services all go through [tap] and [drop].
 */
@Stable
internal class BoardInput(val position: Position, val enabled: Boolean) {
    var selected: Square? by mutableStateOf(null)
        private set

    /** Pointer position while the selected piece is being dragged. */
    var dragPoint: Offset? by mutableStateOf(null)

    /** A pawn move waiting for the player to choose a piece. */
    var promotion: Move? by mutableStateOf(null)
        private set

    val targets: Set<Square> get() = targetsFrom(null)

    /** Where the selected piece can go or, while none is, the one on [hovered], over which a mouse or a pen is held. */
    fun targetsFrom(hovered: Square?): Set<Square> =
        (selected ?: hovered?.takeIf(::canPickUp))?.let { from -> position.legalMovesFrom(from).mapTo(mutableSetOf()) { it.to } } ?: emptySet()

    /** Whether touching [square] would do something. */
    fun minds(square: Square): Boolean = canPickUp(square) || square in targets

    fun canPickUp(square: Square): Boolean =
        enabled && promotion == null && position.pieceAt(square)?.side == position.sideToMove

    fun pickUp(square: Square) {
        if (canPickUp(square)) selected = square
    }

    /** Selects, deselects or moves. Returns the move to play, if this tap completed one. */
    fun tap(square: Square): Move? {
        if (!enabled || promotion != null) return null
        val from = selected
        return when {
            from == square -> null.also { selected = null }
            canPickUp(square) -> null.also { selected = square }
            from != null -> attempt(from, square).also { if (promotion == null) selected = null }
            else -> null
        }
    }

    /** Ends a drag. An impossible target puts the piece back but keeps it selected. */
    fun drop(square: Square?): Move? {
        dragPoint = null
        val from = selected ?: return null
        return if (square == null || square == from) null else attempt(from, square)
    }

    fun promote(type: PieceType): Move? = promotion?.copy(promotion = type).also { cancel() }

    fun cancel() {
        selected = null
        dragPoint = null
        promotion = null
    }

    private fun attempt(from: Square, to: Square): Move? {
        val move = Move(from, to)
        if (position.needsPromotion(from, to)) {
            promotion = move
            return null
        }
        return move.takeIf(position::isLegal)
    }
}
