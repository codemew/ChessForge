package com.chessforge.board

import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextLayoutResult
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.Atkinson

/** Draws squares and pieces for one geometry and style. Shared by the playable board and diagrams. */
@Stable
internal class BoardArtist(
    private val geometry: BoardGeometry,
    private val palette: BoardPalette,
    private val painters: List<Painter>,
    /** File letters then rank digits, or null when coordinates are hidden. */
    private val labels: List<TextLayoutResult>?,
) {
    private val cell = Size(geometry.squareSize.toFloat(), geometry.squareSize.toFloat())

    private fun colorOf(square: Square) = if (square.isLight) palette.light else palette.dark

    fun DrawScope.squares() {
        drawRect(palette.dark, size = Size(geometry.boardSize.toFloat(), geometry.boardSize.toFloat()))
        for (square in Square.all) if (square.isLight) tint(square, palette.light)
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

    private fun contrastTo(square: Square): Color = if (square.isLight) palette.dark else palette.light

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

    fun DrawScope.piecesAtRest(position: Position, except: Set<Square> = emptySet(), upsideDownSide: Side? = null) {
        for ((square, piece) in position.pieces) {
            if (square !in except) piece(piece, geometry.topLeft(square), upsideDown = piece.side == upsideDownSide)
        }
    }
}

@Composable
internal fun rememberBoardArtist(geometry: BoardGeometry, style: BoardStyle): BoardArtist {
    val painters = Piece.entries.map { painterResource(style.pieces.drawable(it)) }
    val measurer = rememberTextMeasurer(cacheSize = 32)
    val density = LocalDensity.current
    val labels = remember(geometry.squareSize, style.showCoordinates, density, measurer) {
        if (!style.showCoordinates) return@remember null
        // Sized to the square, not to the font scale: a larger label would run under the pieces.
        val fontSize = with(density) { (geometry.squareSize * 0.2f).coerceIn(8.dp.toPx(), 14.dp.toPx()).toSp() }
        val textStyle = TextStyle(fontFamily = Atkinson, fontWeight = FontWeight.SemiBold, fontSize = fontSize)
        (('a'..'h') + ('1'..'8')).map { measurer.measure(it.toString(), textStyle) }
    }
    return remember(geometry, style.palette, style.pieces, painters, labels) {
        BoardArtist(geometry, style.palette, painters, labels)
    }
}
