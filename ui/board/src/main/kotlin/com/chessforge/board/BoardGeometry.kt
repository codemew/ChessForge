package com.chessforge.board

import androidx.compose.ui.geometry.Offset
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/** Maps squares to pixels for a board of eight whole-pixel squares per side. */
internal data class BoardGeometry(val squareSize: Int, val orientation: Side) {
    val boardSize: Int get() = squareSize * 8

    /** Column from the left as drawn. */
    fun column(square: Square): Int = if (orientation == Side.WHITE) square.file else 7 - square.file

    /** Row from the top as drawn. */
    fun row(square: Square): Int = if (orientation == Side.WHITE) 7 - square.rank else square.rank

    fun topLeft(square: Square): Offset = Offset(column(square) * squareSize.toFloat(), row(square) * squareSize.toFloat())

    fun center(square: Square): Offset = topLeft(square) + Offset(squareSize / 2f, squareSize / 2f)

    fun squareAt(column: Int, row: Int): Square? {
        if (column !in 0..7 || row !in 0..7) return null
        return if (orientation == Side.WHITE) Square.of(column, 7 - row) else Square.of(7 - column, row)
    }

    fun squareAt(point: Offset): Square? {
        if (point.x < 0 || point.y < 0 || squareSize == 0) return null
        return squareAt((point.x / squareSize).toInt(), (point.y / squareSize).toInt())
    }
}
