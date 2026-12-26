package com.chessforge.board

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color
import com.chessforge.chess.Move
import com.chessforge.chess.Square

/** Rings and arrows drawn over a board to point something out. */
@Immutable
data class BoardMarks(val rings: Map<Square, Mark> = emptyMap(), val arrows: Map<Move, Mark> = emptyMap()) {

    enum class Mark(internal val color: Color) {
        /** Worth a look. */
        FOCUS(Color(0xFF2F6FDB)),

        /** In danger, or the move that causes it. */
        DANGER(Color(0xFFD0341F)),

        /** Recommended. */
        GOOD(Color(0xFF1E8E4E)),

        /** Drawn by the player. */
        OWN(Color(0xFFE07A10)),
    }

    operator fun plus(other: BoardMarks) = if (other == None) this else BoardMarks(rings + other.rings, arrows + other.arrows)

    companion object {
        val None = BoardMarks()
    }
}
