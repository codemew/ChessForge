package com.chessforge.board

import android.content.res.Resources
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.vectorResource
import com.chessforge.chess.Piece
import java.util.concurrent.ConcurrentHashMap

/**
 * Every piece drawing used so far, parsed once for the life of the app.
 *
 * `painterResource` holds its parsed vectors weakly and drops them when the window changes, so a board would
 * parse a full set again in the middle of a drag or a fold. These drawings are the same in every configuration.
 */
private object PieceDrawings {
    private val parsed = ConcurrentHashMap<Int, ImageVector>()

    fun get(resources: Resources, id: Int): ImageVector =
        parsed.getOrPut(id) { ImageVector.vectorResource(theme = null, res = resources, resId = id) }
}

@Composable
fun piecePainter(piece: Piece, pieces: PieceSet = LocalBoardStyle.current.pieces): Painter =
    rememberVectorPainter(PieceDrawings.get(LocalResources.current, pieces.drawable(piece)))
