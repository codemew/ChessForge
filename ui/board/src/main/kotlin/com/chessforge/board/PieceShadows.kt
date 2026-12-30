package com.chessforge.board

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.graphics.createBitmap
import com.chessforge.chess.PieceType
import kotlin.math.exp
import kotlin.math.hypot
import kotlin.math.roundToInt
import kotlin.math.sqrt

/**
 * A dark patch on the board seen from above, for any colour it is drawn in. Lengths are in squares.
 *
 * @property foot where the middle of the piece's foot is, from the corner of the [picture].
 */
internal class Patch(val picture: ImageBitmap, val width: Float, val foot: Offset)

/**
 * What the pieces take away from the light on the board. Worked out once from their outlines and in small, as it is soft anyway, so
 * a shadow costs no more to draw than a picture.
 */
internal object PieceShadows {
    /** How far the shadow of something one square high reaches. The lamp stands high, in front on the left, as for the pictures of the pieces. */
    val Fall = Offset(0.44f, 0.03f)

    /** Radius by height, a few of each, from the outlines in `tools/pieces.py`. The knight's head is round here, as nobody will tell from its shadow. */
    private val Outlines = mapOf(
        PieceType.PAWN to listOf(0f to 0.31f, 0.1f to 0.31f, 0.24f to 0.21f, 0.5f to 0.12f, 0.63f to 0.19f, 0.8f to 0.18f, 0.93f to 0.12f, 0.96f to 0f),
        PieceType.KNIGHT to listOf(0f to 0.35f, 0.1f to 0.35f, 0.24f to 0.24f, 0.5f to 0.21f, 0.75f to 0.27f, 0.95f to 0.19f, 1.15f to 0.08f, 1.2f to 0f),
        PieceType.BISHOP to listOf(0f to 0.34f, 0.1f to 0.34f, 0.24f to 0.23f, 0.6f to 0.12f, 0.77f to 0.21f, 0.87f to 0.13f, 1.03f to 0.18f, 1.24f to 0.1f, 1.37f to 0f),
        PieceType.ROOK to listOf(0f to 0.35f, 0.1f to 0.35f, 0.24f to 0.24f, 0.6f to 0.18f, 0.82f to 0.26f, 1.09f to 0.26f, 1.1f to 0f),
        PieceType.QUEEN to listOf(0f to 0.37f, 0.1f to 0.37f, 0.25f to 0.25f, 0.7f to 0.14f, 0.9f to 0.24f, 1f to 0.14f, 1.33f to 0.25f, 1.38f to 0.08f, 1.47f to 0f),
        PieceType.KING to listOf(0f to 0.37f, 0.1f to 0.37f, 0.25f to 0.25f, 0.7f to 0.14f, 0.94f to 0.24f, 1.05f to 0.14f, 1.37f to 0.23f, 1.47f to 0.06f, 1.7f to 0.06f),
    )

    fun footOf(type: PieceType): Float = Outlines.getValue(type).first().second

    /** The shadow each kind of piece throws: sharp at its foot, and softer and paler the higher the part that throws it. */
    private val cast: Map<PieceType, Patch> by lazy { Outlines.mapValues { (_, outline) -> cast(outline) } }

    fun castBy(type: PieceType): Patch = cast.getValue(type)

    /** Round a foot of the radius 1, where hardly any light gets in between the piece and the board. */
    val contact: Patch by lazy {
        patch(width = CONTACT_WIDTH, foot = Offset(CONTACT_WIDTH / 2, CONTACT_WIDTH / 2)) { x, y ->
            val gap = hypot(x, y) - 0.96f
            if (gap <= 0) 1f else exp(-gap * 5.5f) * (1 - gap / (CONTACT_WIDTH / 2 - 0.96f)).coerceAtLeast(0f)
        }
    }

    private fun cast(outline: List<Pair<Float, Float>>): Patch {
        val top = outline.last().first
        val slices = List(SLICES) { step ->
            val height = top * step / (SLICES - 1)
            val next = outline.indexOfFirst { it.first >= height }.coerceAtLeast(1)
            val (from, to) = outline[next - 1] to outline[next]
            // A thin neck lets light past on both sides, so its shadow is as wide and only paler.
            height to maxOf(NECK, from.second + (to.second - from.second) * ((height - from.first) / (to.first - from.first)))
        }
        return patch(CAST_WIDTH, CAST_FOOT) { x, y ->
            // The darkest of all slices, not their sum: one lamp can be hidden only once.
            slices.maxOf { (height, radius) ->
                val soft = 0.06f + 0.14f * height
                val reach = radius + soft
                val across = x - Fall.x * height
                val down = y - Fall.y * height
                val distance = across * across + down * down
                if (distance >= reach * reach) 0f else smooth((reach - sqrt(distance)) / (2 * soft)) * (1 - 0.34f * height)
            }
        }
    }

    private fun smooth(share: Float) = share.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

    /** @param darkness by the way from the [foot]. */
    private fun patch(width: Float, foot: Offset, darkness: (Float, Float) -> Float): Patch {
        val pixels = IntArray(PIXELS * PIXELS) { index ->
            val x = (index % PIXELS + 0.5f) / PIXELS * width - foot.x
            val y = (index / PIXELS + 0.5f) / PIXELS * width - foot.y
            (darkness(x, y).coerceIn(0f, 1f) * 255).roundToInt() shl 24
        }
        val bitmap = createBitmap(PIXELS, PIXELS, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, PIXELS, 0, 0, PIXELS, PIXELS)
        return Patch(bitmap.asImageBitmap(), width, foot)
    }

    private const val PIXELS = 72
    private const val SLICES = 16
    private const val NECK = 0.17f
    private const val CONTACT_WIDTH = 3.2f
    private const val CAST_WIDTH = 1.8f
    private val CAST_FOOT = Offset(0.52f, 0.85f)
}
