package com.chessforge.board

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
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

/** The carved pieces, decoded once for the life of the app. The pictures are the same in every configuration. */
internal object CarvedPieces {
    private val decoded = ConcurrentHashMap<Int, ImageBitmap>()

    /** Where the middle of the foot is in each picture, as a share of its size. */
    val foot = Offset(0.5f, 1 - 0.3f / 1.7f)

    fun get(resources: Resources, piece: Piece): ImageBitmap {
        val id = drawable(piece)
        return decoded.getOrPut(id) {
            BitmapFactory.decodeResource(resources, id, BitmapFactory.Options().apply { inScaled = false })
                // Smaller versions made in advance keep edges smooth when a piece is drawn small.
                .apply { setHasMipMap(true) }.asImageBitmap()
        }
    }

    @DrawableRes
    private fun drawable(piece: Piece): Int = when (piece) {
        Piece.WHITE_PAWN -> R.drawable.piece_carved_white_pawn
        Piece.WHITE_KNIGHT -> R.drawable.piece_carved_white_knight
        Piece.WHITE_BISHOP -> R.drawable.piece_carved_white_bishop
        Piece.WHITE_ROOK -> R.drawable.piece_carved_white_rook
        Piece.WHITE_QUEEN -> R.drawable.piece_carved_white_queen
        Piece.WHITE_KING -> R.drawable.piece_carved_white_king
        Piece.BLACK_PAWN -> R.drawable.piece_carved_black_pawn
        Piece.BLACK_KNIGHT -> R.drawable.piece_carved_black_knight
        Piece.BLACK_BISHOP -> R.drawable.piece_carved_black_bishop
        Piece.BLACK_ROOK -> R.drawable.piece_carved_black_rook
        Piece.BLACK_QUEEN -> R.drawable.piece_carved_black_queen
        Piece.BLACK_KING -> R.drawable.piece_carved_black_king
    }
}

@Composable
fun piecePainter(piece: Piece, pieces: PieceSet = LocalBoardStyle.current.pieces): Painter =
    rememberVectorPainter(PieceDrawings.get(LocalResources.current, pieces.drawable(piece)))
