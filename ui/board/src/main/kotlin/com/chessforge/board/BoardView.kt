package com.chessforge.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.graphics.Matrix
import androidx.compose.ui.unit.IntSize
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.math.cos
import kotlin.math.sin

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
 *
 * @property angle how far above the table the player's eye is, in degrees.
 */
internal data class TiltedView(override val flat: BoardGeometry, val angle: Float = BoardStyle.USUAL_ANGLE) : BoardView {
    private val unit = flat.squareSize.toFloat()
    private val depth = depth(angle)
    private val lean = lean(angle)

    /** Where the pieces are seen from, in degrees above the table. */
    val eye = CarvedPieces.eye(angle)

    /** How much of its height is left of something that is lifted, compared with the usual angle. */
    val rise = cos(eye.toRadians()) / cos(CarvedPieces.eye(BoardStyle.USUAL_ANGLE).toRadians())

    /** Width of the frame around the squares. */
    val frame = FRAME * unit
    val thickness = thickness(angle) * unit

    override val size = IntSize((WIDTH * unit).toInt(), (height(angle) * unit).toInt())

    private val centerX = size.width / 2f
    private val front = flat.boardSize + frame
    private val frontOnScreen = size.height - thickness - MARGIN * unit

    /** How much smaller things at this distance from the front look. 1 at the front edge. */
    private fun shrink(y: Float) = 1 + depth * (front - y) / unit

    fun scaleAt(y: Float): Float = 1 / shrink(y)

    override fun toScreen(point: Offset): Offset {
        val shrink = shrink(point.y)
        return Offset(centerX + (point.x - flat.boardSize / 2f) / shrink, frontOnScreen - (front - point.y) * lean / shrink)
    }

    override fun toBoard(point: Offset): Offset {
        val up = (frontOnScreen - point.y).coerceAtMost(lean * unit / depth * 0.9f)
        val away = up / (lean - depth / unit * up)
        val y = front - away
        return Offset((point.x - centerX) * shrink(y) + flat.boardSize / 2f, y)
    }

    /** The same as [toScreen], for a canvas. */
    val matrix: Matrix = Matrix().apply {
        val perspective = -depth / unit
        val whole = 1 + depth * front / unit
        this[0, 0] = 1f
        this[1, 0] = centerX * perspective
        this[3, 0] = centerX * whole - flat.boardSize / 2f
        this[1, 1] = frontOnScreen * perspective + lean
        this[3, 1] = frontOnScreen * whole - lean * front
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
            point.x in foot.x - 0.3f * scale..foot.x + 0.3f * scale && point.y in foot.y - piece.type.tallness(eye) * scale..foot.y + 0.25f * scale
        }?.key
        return if (seen != null && matters(seen)) seen else below
    }

    companion object {
        private const val FRAME = 0.34f
        private const val THICKNESS = 0.44f
        private const val MARGIN = 0.12f

        private const val WIDTH = 8 + 2 * FRAME + 0.12f

        /** How close the eye is: one square for this many between them. */
        private const val CLOSENESS = 1 / 26f

        /** Height of a square's picture for its width. */
        private fun lean(angle: Float) = sin(angle.toRadians())

        /** How much the view narrows with every square towards the back. */
        private fun depth(angle: Float) = CLOSENESS * cos(angle.toRadians())

        /** The side of the board that can be seen. */
        private fun thickness(angle: Float) = THICKNESS * cos(angle.toRadians())

        /** Room for a king on the far rank, standing taller than the board's edge. */
        private fun height(angle: Float): Float {
            val away = 7.5f + FRAME
            val shrink = 1 + depth(angle) * away
            val king = PieceType.KING.tallness(CarvedPieces.eye(angle)) * TableArtist.PIECE_SIZE
            return (away * lean(angle) + king) / shrink + thickness(angle) + 2 * MARGIN
        }

        /** Height of the whole picture for its width. */
        fun aspect(angle: Float) = height(angle) / WIDTH

        fun fitting(width: Int, height: Int, orientation: Side, angle: Float = BoardStyle.USUAL_ANGLE) =
            TiltedView(BoardGeometry(minOf(width / WIDTH, height / height(angle)).toInt(), orientation), angle)
    }
}

/** How far a carved piece rises above the middle of its foot in its picture, in squares, if the eye is [eye] degrees above the table. */
internal fun PieceType.tallness(eye: Float): Float {
    // How high it is, and how broad at the top, of which more is seen from above.
    val (height, breadth) = when (this) {
        PieceType.PAWN -> 0.95f to 0.1f
        PieceType.KNIGHT -> 1.35f to 0.01f
        PieceType.BISHOP -> 1.36f to 0.04f
        PieceType.ROOK -> 1.1f to 0.265f
        PieceType.QUEEN -> 1.37f to 0.2f
        PieceType.KING -> 1.71f to 0.02f
    }
    return height * cos(eye.toRadians()) + breadth * sin(eye.toRadians())
}
