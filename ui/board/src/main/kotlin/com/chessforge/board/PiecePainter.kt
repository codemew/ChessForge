package com.chessforge.board

import android.content.res.Resources
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.painter.Painter
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.graphics.vector.rememberVectorPainter
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.vectorResource
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.util.lerp
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import java.util.concurrent.ConcurrentHashMap
import kotlin.math.abs
import kotlin.math.roundToInt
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

/**
 * Which pictures of the carved pieces to use.
 *
 * @property number the place in the list of views.
 * @property sample by how much they are shrunk.
 */
internal data class CarvedView(val material: PieceMaterial, val number: Int, val sample: Int = 1)

/**
 * All carved pieces of one material on one [sheet], seen from [eye] degrees above the table: white in the upper row and black in the
 * lower one, in the order of [PieceType].
 */
internal class CarvedSet(val view: CarvedView, val eye: Float, val sheet: ImageBitmap) {
    /** The size of a piece's picture. */
    val cell = IntSize(sheet.width / PieceType.entries.size, sheet.height / Side.entries.size)

    /** Where the picture of [piece] begins. */
    fun corner(piece: Piece) = IntOffset(piece.type.ordinal * cell.width, piece.side.ordinal * cell.height)
}

/** The carved pieces, rendered from several angles by `tools/pieces.py`. */
internal object CarvedPieces {
    /** Where the eye is in each set of pictures, in degrees above the table. */
    private val Eyes = floatArrayOf(28f, 31.5f, 35f, 38f, 44.5f, 51f, 58f)

    /** Where the middle of the foot is in each picture, as a share of its size. */
    val foot = Offset(0.5f, 1 - 0.34f / 1.9f)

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

    /** The pictures for a board on which a piece is [width] pixels wide. */
    fun view(material: PieceMaterial, eye: Float, width: Float) = CarvedView(material, nearest(eye), Sheets.sample(WIDTH, width))

    fun get(resources: Resources, view: CarvedView) = CarvedSet(view, Eyes[view.number], Sheets.get(resources, view.material.sheets[view.number], view.sample))

    /** The same if no time is needed to read them, or null. */
    fun ready(view: CarvedView): CarvedSet? = Sheets.ready(view.material.sheets[view.number], view.sample)?.let { CarvedSet(view, Eyes[view.number], it) }

    /** Small pictures of [material] to choose by, from the usual view. */
    fun sample(resources: Resources, material: PieceMaterial): CarvedSet =
        CarvedView(material, nearest(eye(BoardStyle.USUAL_ANGLE)), sample = 4).let { CarvedSet(it, Eyes[it.number], Sheets.decode(resources, material.sheets[it.number], it.sample)) }

    /** The width of a piece's picture, in pixels. */
    private const val WIDTH = 320
}

/** The carved pieces of [material] as they look from [eye] degrees above the table, or nearly, on a board on which they are [width] pixels wide. */
@Composable
internal fun rememberCarvedPieces(material: PieceMaterial, eye: Float, width: Float): CarvedSet {
    val resources = LocalResources.current
    val wanted = CarvedPieces.view(material, eye, width)
    var shown by remember(resources) { mutableStateOf(CarvedPieces.get(resources, wanted)) }
    // Reading them takes longer than a frame. While the board is being tilted, those from before will do until then.
    LaunchedEffect(resources, wanted) {
        if (shown.view != wanted) shown = CarvedPieces.ready(wanted) ?: withContext(Dispatchers.Default) { CarvedPieces.get(resources, wanted) }
    }
    return shown
}

/** The two kings of [material] side by side, as tall as [modifier] says. */
@Composable
fun MaterialSample(material: PieceMaterial, modifier: Modifier = Modifier) {
    val resources = LocalResources.current
    val pieces by produceState<CarvedSet?>(null, resources, material) { value = withContext(Dispatchers.Default) { CarvedPieces.sample(resources, material) } }
    Canvas(modifier.aspectRatio(SAMPLE_WIDTH)) {
        val set = pieces ?: return@Canvas
        val width = size.width / (1 + SAMPLE_STEP)
        // The upper part of the picture is empty, as it leaves room for higher views.
        val top = (set.cell.height * SAMPLE_TOP).roundToInt()
        for ((index, king) in listOf(Piece.WHITE_KING, Piece.BLACK_KING).withIndex()) {
            drawImage(
                set.sheet,
                srcOffset = set.corner(king) + IntOffset(0, top),
                srcSize = IntSize(set.cell.width, set.cell.height - top),
                dstOffset = IntOffset((index * SAMPLE_STEP * width).roundToInt(), 0),
                dstSize = IntSize(width.roundToInt(), size.height.roundToInt()),
                filterQuality = FilterQuality.Medium,
            )
        }
    }
}

private const val SAMPLE_TOP = 0.08f

/** The second king stands this far to the right of the first, for the width of one. */
private const val SAMPLE_STEP = 0.72f
private const val SAMPLE_WIDTH = (1 + SAMPLE_STEP) / (1.9f * (1 - SAMPLE_TOP))

@Composable
fun piecePainter(piece: Piece, pieces: PieceSet = LocalBoardStyle.current.pieces): Painter =
    rememberVectorPainter(PieceDrawings.get(LocalResources.current, pieces.drawable(piece)))
