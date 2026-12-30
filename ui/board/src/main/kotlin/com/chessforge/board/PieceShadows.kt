package com.chessforge.board

import android.graphics.Bitmap
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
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
internal class Patch(val picture: ImageBitmap, val size: Size, val foot: Offset)

/**
 * What the pieces take away from the light on the board. Worked out once from their outlines and in small, as it is soft anyway. Nothing
 * of a picture is empty, since drawing many of them costs time by their size.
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

    /** Of a piece that stands: what it throws to the side, and the dark ring close to its foot. */
    private val standing: Map<PieceType, Patch> by lazy {
        Outlines.mapValues { (type, outline) ->
            val foot = footOf(type)
            patch(outline) { x, y, thrown -> 1 - (1 - CAST * thrown) * (1 - CONTACT * ring((x - 0.02f) / foot, y / foot)) }
        }
    }

    /** Of a piece in the air, which only throws a shadow. */
    private val flying: Map<PieceType, Patch> by lazy { Outlines.mapValues { (_, outline) -> patch(outline) { _, _, thrown -> CAST * thrown } } }

    /** The dark ring alone, of a foot with the radius 1, for a piece that is just leaving the board. */
    val ring: Patch by lazy { patch(Size(RING * 2, RING * 2), Offset(RING, RING)) { x, y -> CONTACT * ring(x, y) } }

    fun under(type: PieceType): Patch = standing.getValue(type)
    fun below(type: PieceType): Patch = flying.getValue(type)

    /** Hardly any light gets in between a round foot and the board. */
    private fun ring(x: Float, y: Float): Float {
        val gap = hypot(x, y) - 0.96f
        return if (gap <= 0) 1f else exp(-gap * 5.5f) * (1 - gap / (RING - 0.96f)).coerceAtLeast(0f)
    }

    /** A part of a piece, and how blurred its shadow is: sharp at the foot, and softer and paler the higher the part that throws it. */
    private class Slice(val height: Float, val radius: Float) {
        val soft = 0.06f + 0.14f * height
        val reach = radius + soft
        val middle = Fall * height

        fun darkness(x: Float, y: Float): Float {
            val across = x - middle.x
            val down = y - middle.y
            val distance = across * across + down * down
            return if (distance >= reach * reach) 0f else smooth((reach - sqrt(distance)) / (2 * soft)) * (1 - 0.34f * height)
        }
    }

    /** As large as the shadow is that a piece with this [outline] throws. */
    private fun patch(outline: List<Pair<Float, Float>>, darkness: (x: Float, y: Float, thrown: Float) -> Float): Patch {
        val top = outline.last().first
        val slices = List(SLICES) { step ->
            val height = top * step / (SLICES - 1)
            val next = outline.indexOfFirst { it.first >= height }.coerceAtLeast(1)
            val (from, to) = outline[next - 1] to outline[next]
            // A thin neck lets light past on both sides, so its shadow is as wide and only paler.
            Slice(height, maxOf(NECK, from.second + (to.second - from.second) * ((height - from.first) / (to.first - from.first))))
        }
        val foot = Offset(slices.maxOf { it.reach - it.middle.x }, slices.maxOf { it.reach - it.middle.y }) + Offset(EDGE, EDGE)
        val rest = Size(slices.maxOf { it.reach + it.middle.x }, slices.maxOf { it.reach + it.middle.y })
        // The darkest of all slices, not their sum: one lamp can be hidden only once.
        return patch(Size(foot.x + rest.width, foot.y + rest.height + EDGE), foot) { x, y -> darkness(x, y, slices.maxOf { it.darkness(x, y) }) }
    }

    private fun smooth(share: Float) = share.coerceIn(0f, 1f).let { it * it * (3 - 2 * it) }

    /** @param darkness by the way from the [foot]. */
    private fun patch(size: Size, foot: Offset, darkness: (Float, Float) -> Float): Patch {
        val (width, height) = (size.width * PIXELS).roundToInt() to (size.height * PIXELS).roundToInt()
        val pixels = IntArray(width * height) { index ->
            val x = (index % width + 0.5f) / width * size.width
            val y = (index / width + 0.5f) / height * size.height
            // It fades out before its picture ends.
            val rest = smooth(minOf(x, y, size.width - x, size.height - y) / EDGE)
            (rest * darkness(x - foot.x, y - foot.y).coerceIn(0f, 1f) * 255).roundToInt() shl 24
        }
        val bitmap = createBitmap(width, height, Bitmap.Config.ARGB_8888)
        bitmap.setPixels(pixels, 0, width, 0, 0, width, height)
        return Patch(bitmap.asImageBitmap(), size, foot)
    }

    /** How dark each of the two is at most. */
    private const val CAST = 0.5f
    private const val CONTACT = 0.5f

    /** For each square. */
    private const val PIXELS = 44
    private const val EDGE = 0.08f
    private const val RING = 1.6f
    private const val SLICES = 16
    private const val NECK = 0.17f
}
