package com.chessforge.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.unit.IntSize
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/** How the board is seen. Everything on its surface is drawn in the flat pixels of [flat] and lands where [toScreen] says. */
internal sealed interface BoardView {
    val flat: BoardGeometry

    /** The whole picture, in pixels. */
    val size: IntSize

    fun toScreen(point: Offset): Offset
    fun toBoard(point: Offset): Offset

    fun center(square: Square): Offset = toScreen(flat.center(square))
    fun squareAt(point: Offset): Square? = flat.squareAt(toBoard(point))

    /** The part of the picture that a square takes up. */
    fun bounds(square: Square): Rect

    /**
     * What a finger at [point] means. On a leaning board a tall piece stands in front of the square behind it, so
     * the square counts first if touching it would do something, and otherwise the piece that is seen there.
     */
    fun pick(point: Offset, pieces: Map<Square, Piece>, matters: (Square) -> Boolean): Square? = squareAt(point)
}

/** Seen from straight above. */
internal data class FlatView(override val flat: BoardGeometry) : BoardView {
    override val size get() = IntSize(flat.boardSize, flat.boardSize)
    override fun toScreen(point: Offset) = point
    override fun toBoard(point: Offset) = point
    override fun bounds(square: Square) = Rect(flat.topLeft(square), flat.topLeft(square) + Offset(flat.squareSize.toFloat(), flat.squareSize.toFloat()))
}

/**
 * Lying on a table in front of the player. The front edge has the size of the flat board; everything shrinks
 * towards the back.
 */
internal data class TiltedView(override val flat: BoardGeometry) : BoardView {
    private val unit = flat.squareSize.toFloat()

    /** Width of the frame around the squares. */
    val frame = FRAME * unit
    val thickness = THICKNESS * unit

    override val size = IntSize((WIDTH * unit).toInt(), (HEIGHT * unit).toInt())

    private val centerX = size.width / 2f
    private val front = flat.boardSize + frame
    private val frontOnScreen = size.height - thickness - MARGIN * unit

    /** How much smaller things at this distance from the front look. 1 at the front edge. */
    private fun shrink(y: Float) = 1 + DEPTH * (front - y) / unit

    fun scaleAt(y: Float): Float = 1 / shrink(y)

    override fun toScreen(point: Offset): Offset {
        val shrink = shrink(point.y)
        return Offset(centerX + (point.x - flat.boardSize / 2f) / shrink, frontOnScreen - (front - point.y) * LEAN / shrink)
    }

    override fun toBoard(point: Offset): Offset {
        val up = (frontOnScreen - point.y).coerceAtMost(LEAN * unit / DEPTH * 0.9f)
        val away = up / (LEAN - DEPTH / unit * up)
        val y = front - away
        return Offset((point.x - centerX) * shrink(y) + flat.boardSize / 2f, y)
    }

    /** The same as [toScreen], for a canvas. */
    val matrix: Matrix = Matrix().apply {
        val perspective = -DEPTH / unit
        val whole = 1 + DEPTH * front / unit
        this[0, 0] = 1f
        this[1, 0] = centerX * perspective
        this[3, 0] = centerX * whole - flat.boardSize / 2f
        this[1, 1] = frontOnScreen * perspective + LEAN
        this[3, 1] = frontOnScreen * whole - LEAN * front
        this[1, 3] = perspective
        this[3, 3] = whole
    }

    override fun bounds(square: Square): Rect {
        val corner = flat.topLeft(square)
        val far = listOf(corner, corner + Offset(unit, 0f)).map(::toScreen)
        val near = listOf(corner + Offset(0f, unit), corner + Offset(unit, unit)).map(::toScreen)
        val all = far + near
        return Rect(all.minOf { it.x }, far[0].y, all.maxOf { it.x }, near[0].y)
    }

    override fun pick(point: Offset, pieces: Map<Square, Piece>, matters: (Square) -> Boolean): Square? {
        val below = squareAt(point)
        if (below != null && matters(below)) return below
        // From the front to the back, as the pieces hide each other.
        val seen = pieces.entries.sortedByDescending { flat.row(it.key) }.firstOrNull { (square, piece) ->
            val foot = center(square)
            val scale = unit * scaleAt(flat.center(square).y)
            point.x in foot.x - 0.3f * scale..foot.x + 0.3f * scale && point.y in foot.y - piece.type.tallness * scale..foot.y + 0.25f * scale
        }?.key
        return if (seen != null && matters(seen)) seen else below
    }

    companion object {
        private const val FRAME = 0.34f
        private const val THICKNESS = 0.24f
        private const val MARGIN = 0.12f

        /** How much the view narrows with every square towards the back. */
        private const val DEPTH = 0.021f

        /** Height of a square's picture for its width: the sine of the angle it is seen from. */
        private const val LEAN = 0.84f

        private const val WIDTH = 8 + 2 * FRAME + 0.12f

        /** Room for a king on the far rank, standing taller than the board's edge. */
        private const val HEIGHT = 7.35f

        const val ASPECT = HEIGHT / WIDTH

        fun fitting(width: Int, height: Int, orientation: Side) =
            TiltedView(BoardGeometry(minOf(width / WIDTH, height / HEIGHT).toInt(), orientation))
    }
}

/** How far a carved piece rises above the middle of its foot in the picture, in squares. */
internal val PieceType.tallness: Float
    get() = when (this) {
        PieceType.PAWN -> 0.81f
        PieceType.KNIGHT -> 1.07f
        PieceType.BISHOP -> 1.1f
        PieceType.ROOK -> 1.03f
        PieceType.QUEEN -> 1.2f
        PieceType.KING -> 1.36f
    }
