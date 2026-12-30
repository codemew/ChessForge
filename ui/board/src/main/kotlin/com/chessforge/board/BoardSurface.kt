package com.chessforge.board

import androidx.compose.foundation.Canvas
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import com.chessforge.chess.Square
import kotlin.math.roundToInt
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** The squares of a board that is not painted: a [sheet] with the 32 light ones above the 32 dark ones, and below them a strip for the frame. */
internal class BoardSurface(val sheet: ImageBitmap) {
    private val side = sheet.width / 8
    val cell = IntSize(side, side)

    val strip = IntOffset(0, side * 8)
    val stripSize = IntSize(side * 8, side)

    /** Where the picture of [square] begins. No two squares share one. */
    fun corner(square: Square) = IntOffset(square.file * side, ((if (square.isLight) 0 else 4) + square.rank / 2) * side)
}

/** The width of a square's picture, in pixels. */
private const val WIDTH = 160

/** @param width of a square on the board, in pixels. */
@Composable
internal fun rememberBoardSurface(texture: BoardTexture?, width: Int): BoardSurface? {
    val resources = LocalResources.current
    return remember(resources, texture, width) { texture?.let { BoardSurface(Sheets.get(resources, it.sheet, Sheets.sample(WIDTH, width.toFloat()))) } }
}

/** Four squares of a board, to choose by. */
@Composable
fun BoardSample(palette: BoardPalette, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val surface by produceState<BoardSurface?>(null, resources, palette.texture) {
        value = palette.texture?.let { withContext(Dispatchers.Default) { BoardSurface(Sheets.decode(resources, it.sheet, sample = 2)) } }
    }
    Canvas(modifier) {
        val side = (size.minDimension / 2).roundToInt()
        for (square in listOf(Square.of(0, 1), Square.of(1, 1), Square.of(0, 0), Square.of(1, 0))) {
            val corner = IntOffset(square.file * side, (1 - square.rank) * side)
            drawRect(if (square.isLight) palette.light else palette.dark, Offset(corner.x.toFloat(), corner.y.toFloat()), Size(side.toFloat(), side.toFloat()))
            surface?.let { drawImage(it.sheet, it.corner(square), it.cell, corner, IntSize(side, side)) }
        }
    }
}
