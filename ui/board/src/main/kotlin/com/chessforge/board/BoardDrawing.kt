package com.chessforge.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Piece
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.Figtree

/** What is not lit in a scene. */
internal val Dark = Color(0xFF141031)

/** Draws squares and pieces for one geometry and style. Shared by the playable board and diagrams. */
@Stable
internal class BoardArtist(
    private val geometry: BoardGeometry,
    private val palette: BoardPalette,
    private val painters: List<Painter>,
    /** File letters then rank digits, or null when coordinates are hidden. */
    private val labels: List<TextLayoutResult>?,
    /** Null if the board is painted. */
    val surface: BoardSurface?,
) {
    private val cell = Size(geometry.squareSize.toFloat(), geometry.squareSize.toFloat())

    private fun colorOf(square: Square) = if (square.isLight) palette.light else palette.dark

    fun DrawScope.squares() {
        val board = geometry.boardSize.toFloat()
        drawRect(palette.dark, size = Size(board, board))
        if (surface == null) {
            for (square in Square.all) if (square.isLight) tint(square, palette.light)
            return
        }
        val size = IntSize(geometry.squareSize, geometry.squareSize)
        for (square in Square.all) {
            val corner = geometry.topLeft(square)
            drawImage(surface.sheet, surface.corner(square), surface.cell, IntOffset(corner.x.toInt(), corner.y.toInt()), size, filterQuality = FilterQuality.Medium)
        }
        // Squares that were set into a board one by one have a joint between them.
        val joint = palette.edge.copy(alpha = 0.45f)
        for (line in 1..7) {
            val at = line * cell.width
            drawLine(joint, Offset(at, 0f), Offset(at, board), cell.width * 0.012f)
            drawLine(joint, Offset(0f, at), Offset(board, at), cell.width * 0.012f)
        }
    }

    fun DrawScope.coordinates() {
        if (labels == null) return
        val inset = 2.dp.toPx()
        for (index in 0..7) {
            val fileSquare = checkNotNull(geometry.squareAt(index, 7))
            val fileLabel = labels[fileSquare.file]
            drawText(
                fileLabel,
                contrastTo(fileSquare),
                geometry.topLeft(fileSquare) + Offset(
                    cell.width - fileLabel.size.width - inset,
                    cell.height - fileLabel.size.height,
                ),
            )
            val rankSquare = checkNotNull(geometry.squareAt(0, index))
            drawText(labels[8 + rankSquare.rank], contrastTo(rankSquare), geometry.topLeft(rankSquare) + Offset(inset, 0f))
        }
    }

    private fun contrastTo(square: Square): Color = if (square.isLight) palette.labelOnLight else palette.labelOnDark

    fun DrawScope.tint(square: Square, color: Color) = drawRect(color, geometry.topLeft(square), cell)

    fun DrawScope.checkGlow(square: Square) {
        val center = geometry.topLeft(square) + Offset(cell.width / 2, cell.height / 2)
        val brush = Brush.radialGradient(
            0f to palette.check,
            0.45f to palette.check.copy(alpha = 0.75f),
            1f to palette.check.copy(alpha = 0f),
            center = center,
            radius = cell.width * 0.72f,
        )
        drawRect(brush, geometry.topLeft(square), cell)
    }

    /** A dot on an empty square; a ring around a piece that can be captured. */
    fun DrawScope.target(square: Square, occupied: Boolean) {
        val center = geometry.topLeft(square) + Offset(cell.width / 2, cell.height / 2)
        if (occupied) {
            val width = cell.width * 0.08f
            drawCircle(palette.target, cell.width / 2 - width / 2, center, style = Stroke(width))
        } else {
            drawCircle(palette.target, cell.width * 0.15f, center)
        }
    }

    /** Marks have a pale edge so that they stand out from any board and any piece. */
    fun DrawScope.rings(marks: BoardMarks) {
        for ((square, mark) in marks.rings) {
            val width = cell.width * 0.07f
            val topLeft = geometry.topLeft(square)
            // Different shapes as well as colours, for players who cannot tell the colours apart.
            for ((stroke, color) in listOf(width * 1.7f to Color.White, width to mark.color)) {
                if (mark == BoardMarks.Mark.DANGER) {
                    drawCircle(color, cell.width * 0.44f, topLeft + Offset(cell.width / 2, cell.height / 2), style = Stroke(stroke))
                } else {
                    val inset = cell.width * 0.07f
                    drawRoundRect(
                        color,
                        topLeft + Offset(inset, inset),
                        Size(cell.width - inset * 2, cell.height - inset * 2),
                        CornerRadius(cell.width * 0.16f),
                        style = Stroke(stroke),
                    )
                }
            }
        }
    }

    /** The shorter ones on top, or a pawn's single step would hide under its double step. */
    fun DrawScope.arrows(marks: BoardMarks) {
        for ((move, mark) in marks.arrows.entries.sortedByDescending { (move, _) -> (geometry.center(move.to) - geometry.center(move.from)).getDistanceSquared() }) {
            val path = arrow(geometry.center(move.from), geometry.center(move.to), cell.width)
            drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(cell.width * 0.06f, join = StrokeJoin.Round))
            drawPath(path, mark.color.copy(alpha = 0.88f))
        }
    }

    fun DrawScope.outline(square: Square, color: Color) {
        val width = (cell.width * 0.06f).coerceAtLeast(2.dp.toPx())
        drawRect(
            color,
            geometry.topLeft(square) + Offset(width / 2, width / 2),
            Size(cell.width - width, cell.height - width),
            style = Stroke(width),
        )
    }

    fun DrawScope.piece(
        piece: Piece,
        topLeft: Offset,
        alpha: Float = 1f,
        upsideDown: Boolean = false,
        painter: Painter = painters[piece.ordinal],
        scale: Float = 1f,
    ) {
        val pieceSize = Size(cell.width * scale, cell.height * scale)
        val draw: DrawScope.() -> Unit = {
            translate(topLeft.x, topLeft.y) { with(painter) { draw(pieceSize, alpha) } }
        }
        if (upsideDown) rotate(180f, topLeft + Offset(pieceSize.width / 2, pieceSize.height / 2), draw) else draw()
    }

    /** What lies on the board in a scene: darkness, light and circles. */
    fun DrawScope.ground(scene: Scene) {
        if (scene.dim > 0f) for (square in Square.all) if (square !in scene.lights) tint(square, Dark.copy(alpha = scene.dim))
        for ((square, color) in scene.lights) tint(square, color)
        for (circle in scene.circles) drawCircle(circle.color, circle.radius, circle.center, style = Stroke(circle.width))
    }

    fun DrawScope.arrow(from: Offset, to: Offset) {
        if ((to - from).getDistance() < cell.width * 0.7f) return
        val path = com.chessforge.board.arrow(from, to, cell.width * 1.5f)
        drawPath(path, Color.White.copy(alpha = 0.9f), style = Stroke(cell.width * 0.07f, join = StrokeJoin.Round))
        drawPath(path, BoardMarks.Mark.DANGER.color.copy(alpha = 0.92f))
    }

    /** One picture of a [scene] on the flat board, where height only shows in size and shadow. */
    fun DrawScope.play(scene: Scene, pieces: Map<Square, Piece>, taken: Set<Square>) = translate(scene.shake.x, scene.shake.y) {
        ground(scene)
        piecesAtRest(pieces, taken)
        if (scene.dim > 0f) for (square in pieces.keys - taken - scene.lights.keys) tint(square, Dark.copy(alpha = scene.dim * 0.35f))
        scene.arrow?.let { (from, to) -> arrow(from, to) }
        for (actor in scene.actors) {
            val scale = actor.scale * (1 + 0.18f * actor.lift)
            val side = cell.width * scale
            if (actor.lift > 0.05f) drawCircle(Color.Black.copy(alpha = 0.20f * actor.alpha), side * 0.36f, actor.at + Offset(cell.width * 0.10f, cell.width * 0.22f))
            val center = actor.at - Offset(0f, actor.lift * cell.width * 0.55f)
            rotate(actor.turn, center + Offset(0f, side * 0.30f)) { piece(actor.piece, center - Offset(side / 2, side / 2), actor.alpha, scale = scale) }
        }
        for (spark in scene.sparks) drawCircle(spark.color, spark.size, spark.at - Offset(0f, spark.lift * cell.width * 0.5f))
    }

    fun DrawScope.piecesAtRest(pieces: Map<Square, Piece>, except: Set<Square> = emptySet(), upsideDownSide: Side? = null) {
        for ((square, piece) in pieces) {
            if (square !in except) piece(piece, geometry.topLeft(square), upsideDown = piece.side == upsideDownSide)
        }
    }
}

/** An arrow that starts clear of the piece it belongs to and ends in the middle of the target square. */
private fun arrow(from: Offset, to: Offset, cell: Float): Path {
    val along = (to - from) / (to - from).getDistance()
    val across = Offset(-along.y, along.x)
    val start = from + along * (cell * 0.28f)
    val neck = to - along * (cell * 0.36f)
    val shaft = across * (cell * 0.075f)
    val head = across * (cell * 0.2f)
    return Path().apply {
        moveTo((start + shaft).x, (start + shaft).y)
        for (point in listOf(neck + shaft, neck + head, to, neck - head, neck - shaft, start - shaft)) lineTo(point.x, point.y)
        close()
    }
}

@Composable
internal fun rememberBoardArtist(geometry: BoardGeometry, style: BoardStyle): BoardArtist {
    val painters = Piece.entries.map { piecePainter(it, style.pieces) }
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val density = LocalDensity.current
    val labels = remember(geometry.squareSize, style.showCoordinates, density, measurer) {
        if (!style.showCoordinates) return@remember null
        // Sized to the square, not to the font scale: a larger label would run under the pieces.
        val fontSize = with(density) { (geometry.squareSize * 0.2f).coerceIn(8.dp.toPx(), 14.dp.toPx()).toSp() }
        val textStyle = TextStyle(fontFamily = Figtree, fontWeight = FontWeight.SemiBold, fontSize = fontSize)
        (('a'..'h') + ('1'..'8')).map { measurer.measure(it.toString(), textStyle) }
    }
    val surface = rememberBoardSurface(style.palette.texture, geometry.squareSize)
    return remember(geometry, style.palette, style.pieces, painters, labels, surface) {
        BoardArtist(geometry, style.palette, painters, labels, surface)
    }
}
