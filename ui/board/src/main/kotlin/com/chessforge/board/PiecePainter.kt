package com.chessforge.board

import android.content.res.Resources
import android.graphics.BitmapFactory
import androidx.annotation.DrawableRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.util.lerp
import com.chessforge.chess.Piece
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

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

/** Pictures of all carved pieces, in the order of [Piece], seen from [eye] degrees above the table. */
internal class CarvedSet(val number: Int, val eye: Float, val pictures: List<ImageBitmap>)

/** The carved pieces, rendered from several angles by `tools/pieces.py`. */
internal object CarvedPieces {
    /** Where the eye is in each set of pictures, in degrees above the table. */
    private val Eyes = floatArrayOf(28f, 31.5f, 35f, 38f, 44.5f, 51f, 58f)

    /** Where the middle of the foot is in each picture, as a share of its size. */
    val foot = Offset(0.5f, 1 - 0.34f / 1.9f)

    /** The last two sets that were wanted. All of them would take much memory, and hardly anybody wants them. */
    private val decoded = ArrayDeque<CarvedSet>()

    /**
     * Where the eye is for the pieces if it is [angle] degrees above the table for the board. It is lower, as pieces look squat and
     * alike from above.
     */
    fun eye(angle: Float): Float {
        val usual = BoardStyle.USUAL_ANGLE
        val (end, eye) = if (angle < usual) BoardStyle.Angles.start to Eyes.first() else BoardStyle.Angles.endInclusive to Eyes.last()
        return lerp(Eyes[3], eye, (angle - usual) / (end - usual))
    }

    /** The set that comes closest. */
    fun nearest(eye: Float): Int = Eyes.indices.minBy { abs(Eyes[it] - eye) }

    @Synchronized
    fun get(resources: Resources, number: Int): CarvedSet {
        decoded.firstOrNull { it.number == number }?.let { return it }
        if (decoded.size == 2) decoded.removeFirst()
        return CarvedSet(number, Eyes[number], Piece.entries.map { decode(resources, drawables(it)[number]) }).also(decoded::addLast)
    }

    private fun decode(resources: Resources, id: Int): ImageBitmap =
        BitmapFactory.decodeResource(resources, id, BitmapFactory.Options().apply { inScaled = false })
            // Smaller versions made in advance keep edges smooth when a piece is drawn small.
            .apply { setHasMipMap(true) }.asImageBitmap()

    private fun drawables(piece: Piece): IntArray = when (piece) {
        Piece.WHITE_PAWN -> intArrayOf(
            R.drawable.piece_carved_white_pawn_1, R.drawable.piece_carved_white_pawn_2, R.drawable.piece_carved_white_pawn_3, R.drawable.piece_carved_white_pawn_4,
            R.drawable.piece_carved_white_pawn_5, R.drawable.piece_carved_white_pawn_6, R.drawable.piece_carved_white_pawn_7,
        )
        Piece.WHITE_KNIGHT -> intArrayOf(
            R.drawable.piece_carved_white_knight_1, R.drawable.piece_carved_white_knight_2, R.drawable.piece_carved_white_knight_3, R.drawable.piece_carved_white_knight_4,
            R.drawable.piece_carved_white_knight_5, R.drawable.piece_carved_white_knight_6, R.drawable.piece_carved_white_knight_7,
        )
        Piece.WHITE_BISHOP -> intArrayOf(
            R.drawable.piece_carved_white_bishop_1, R.drawable.piece_carved_white_bishop_2, R.drawable.piece_carved_white_bishop_3, R.drawable.piece_carved_white_bishop_4,
            R.drawable.piece_carved_white_bishop_5, R.drawable.piece_carved_white_bishop_6, R.drawable.piece_carved_white_bishop_7,
        )
        Piece.WHITE_ROOK -> intArrayOf(
            R.drawable.piece_carved_white_rook_1, R.drawable.piece_carved_white_rook_2, R.drawable.piece_carved_white_rook_3, R.drawable.piece_carved_white_rook_4,
            R.drawable.piece_carved_white_rook_5, R.drawable.piece_carved_white_rook_6, R.drawable.piece_carved_white_rook_7,
        )
        Piece.WHITE_QUEEN -> intArrayOf(
            R.drawable.piece_carved_white_queen_1, R.drawable.piece_carved_white_queen_2, R.drawable.piece_carved_white_queen_3, R.drawable.piece_carved_white_queen_4,
            R.drawable.piece_carved_white_queen_5, R.drawable.piece_carved_white_queen_6, R.drawable.piece_carved_white_queen_7,
        )
        Piece.WHITE_KING -> intArrayOf(
            R.drawable.piece_carved_white_king_1, R.drawable.piece_carved_white_king_2, R.drawable.piece_carved_white_king_3, R.drawable.piece_carved_white_king_4,
            R.drawable.piece_carved_white_king_5, R.drawable.piece_carved_white_king_6, R.drawable.piece_carved_white_king_7,
        )
        Piece.BLACK_PAWN -> intArrayOf(
            R.drawable.piece_carved_black_pawn_1, R.drawable.piece_carved_black_pawn_2, R.drawable.piece_carved_black_pawn_3, R.drawable.piece_carved_black_pawn_4,
            R.drawable.piece_carved_black_pawn_5, R.drawable.piece_carved_black_pawn_6, R.drawable.piece_carved_black_pawn_7,
        )
        Piece.BLACK_KNIGHT -> intArrayOf(
            R.drawable.piece_carved_black_knight_1, R.drawable.piece_carved_black_knight_2, R.drawable.piece_carved_black_knight_3, R.drawable.piece_carved_black_knight_4,
            R.drawable.piece_carved_black_knight_5, R.drawable.piece_carved_black_knight_6, R.drawable.piece_carved_black_knight_7,
        )
        Piece.BLACK_BISHOP -> intArrayOf(
            R.drawable.piece_carved_black_bishop_1, R.drawable.piece_carved_black_bishop_2, R.drawable.piece_carved_black_bishop_3, R.drawable.piece_carved_black_bishop_4,
            R.drawable.piece_carved_black_bishop_5, R.drawable.piece_carved_black_bishop_6, R.drawable.piece_carved_black_bishop_7,
        )
        Piece.BLACK_ROOK -> intArrayOf(
            R.drawable.piece_carved_black_rook_1, R.drawable.piece_carved_black_rook_2, R.drawable.piece_carved_black_rook_3, R.drawable.piece_carved_black_rook_4,
            R.drawable.piece_carved_black_rook_5, R.drawable.piece_carved_black_rook_6, R.drawable.piece_carved_black_rook_7,
        )
        Piece.BLACK_QUEEN -> intArrayOf(
            R.drawable.piece_carved_black_queen_1, R.drawable.piece_carved_black_queen_2, R.drawable.piece_carved_black_queen_3, R.drawable.piece_carved_black_queen_4,
            R.drawable.piece_carved_black_queen_5, R.drawable.piece_carved_black_queen_6, R.drawable.piece_carved_black_queen_7,
        )
        Piece.BLACK_KING -> intArrayOf(
            R.drawable.piece_carved_black_king_1, R.drawable.piece_carved_black_king_2, R.drawable.piece_carved_black_king_3, R.drawable.piece_carved_black_king_4,
            R.drawable.piece_carved_black_king_5, R.drawable.piece_carved_black_king_6, R.drawable.piece_carved_black_king_7,
        )
    }
}

/** The carved pieces as they look from [eye] degrees above the table, or nearly. */
@Composable
internal fun rememberCarvedPieces(eye: Float): CarvedSet {
    val resources = LocalResources.current
    val number = CarvedPieces.nearest(eye)
    var shown by remember(resources) { mutableStateOf(CarvedPieces.get(resources, number)) }
    // Reading them takes longer than a frame. While the board is being tilted, those from before will do until then.
    LaunchedEffect(resources, number) {
        if (shown.number != number) shown = withContext(Dispatchers.Default) { CarvedPieces.get(resources, number) }
    }
    return shown
}

@Composable
fun piecePainter(piece: Piece, pieces: PieceSet = LocalBoardStyle.current.pieces): Painter =
    rememberVectorPainter(PieceDrawings.get(LocalResources.current, pieces.drawable(piece)))
