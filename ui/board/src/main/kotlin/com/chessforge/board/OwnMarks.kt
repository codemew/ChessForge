package com.chessforge.board

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.input.pointer.PointerEvent
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.PointerInputScope
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.isSecondaryPressed
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.chess.Move
import com.chessforge.chess.Square

/**
 * Arrows and rings of the player's own, to think with. They are drawn with the right mouse button or with a pen while its
 * button is held, and stay until the position changes or the board is touched in any other way.
 */
@Stable
internal class OwnMarks {
    private var drawn: BoardMarks by mutableStateOf(BoardMarks.None)
    private var from: Square? by mutableStateOf(null)
    private var to: Square? by mutableStateOf(null)

    /** With the one that is just being drawn. */
    val shown: BoardMarks
        get() {
            val from = from ?: return drawn
            val to = to ?: return drawn
            return if (from == to) drawn.copy(rings = drawn.rings + (from to Mark.OWN)) else drawn.copy(arrows = drawn.arrows + (Move(from, to) to Mark.OWN))
        }

    fun begin(square: Square?) {
        from = square
        to = square
    }

    fun lead(square: Square?) {
        to = square
    }

    /** Drawing the same thing once more takes it away. Returns whether there was anything to draw. */
    fun end(): Boolean {
        val from = from
        val to = to
        if (from != null && to != null) {
            val move = Move(from, to)
            drawn = when {
                from == to -> drawn.copy(rings = if (from in drawn.rings) drawn.rings - from else drawn.rings + (from to Mark.OWN))
                else -> drawn.copy(arrows = if (move in drawn.arrows) drawn.arrows - move else drawn.arrows + (move to Mark.OWN))
            }
        }
        begin(null)
        return from != null && to != null
    }

    fun clear() {
        drawn = BoardMarks.None
        begin(null)
    }
}

/** Whether this is meant for drawing rather than for playing. A pen's tip counts as no button at all. */
private val PointerEvent.isDrawing: Boolean
    get() = when (changes.firstOrNull()?.type) {
        PointerType.Mouse -> buttons.isSecondaryPressed
        PointerType.Stylus -> buttons.isPrimaryPressed || buttons.isSecondaryPressed
        else -> false
    }

/**
 * Sees every event before the board does and keeps those that are for drawing. Also tells where a mouse or a pen is held
 * over the board.
 */
internal suspend fun PointerInputScope.drawMarks(marks: OwnMarks, squareAt: (Offset) -> Square?, onDrawn: () -> Unit, onHover: (Offset?) -> Unit) {
    awaitPointerEventScope {
        var isDrawing = false
        while (true) {
            val event = awaitPointerEvent(PointerEventPass.Initial)
            val change = event.changes.firstOrNull() ?: continue
            when (event.type) {
                PointerEventType.Enter, PointerEventType.Move -> if (!change.pressed && change.type != PointerType.Touch) onHover(change.position)
                PointerEventType.Exit -> onHover(null)
            }
            when {
                !isDrawing && event.type == PointerEventType.Press && event.isDrawing -> {
                    isDrawing = true
                    marks.begin(squareAt(change.position))
                }
                !isDrawing && event.type == PointerEventType.Press -> marks.clear()
                isDrawing && event.type == PointerEventType.Release -> {
                    isDrawing = false
                    if (marks.end()) onDrawn()
                    event.changes.forEach { it.consume() }
                }
                isDrawing && event.type == PointerEventType.Move -> marks.lead(squareAt(change.position))
            }
            if (isDrawing) event.changes.forEach { it.consume() }
        }
    }
}
