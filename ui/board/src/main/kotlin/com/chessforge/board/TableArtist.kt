package com.chessforge.board

import android.graphics.BlurMaskFilter
import android.graphics.Paint
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Stable
import androidx.compose.runtime.remember
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.BlendMode
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ColorFilter
import androidx.compose.ui.graphics.FilterQuality
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.asAndroidPath
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.graphics.toArgb
import androidx.compose.ui.unit.IntOffset
import androidx.compose.ui.unit.IntSize
import androidx.core.graphics.createBitmap
import com.chessforge.chess.Piece
import com.chessforge.chess.Square
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.roundToInt
import kotlin.math.sin
import android.graphics.Canvas as AndroidCanvas
import androidx.compose.ui.graphics.lerp as mix

/** Draws a board that lies on a table, with pieces standing on it. What is on its surface comes from [surface]. */
@Stable
internal class TableArtist(private val view: TiltedView, private val palette: BoardPalette, private val pieces: CarvedSet, private val surface: BoardArtist) {
    private val unit = view.flat.squareSize.toFloat()

    /** Shadows on the board: a deeper tone of its own colour, as black would only make it grey. */
    private val shade = mix(palette.edge, Color.Black, 0.6f)
    private val inShade = ColorFilter.tint(shade)

    /** A piece somewhere on the board: [at] is where its foot stands, in flat pixels. */
    class Standing(
        val piece: Piece,
        val at: Offset,
        val lift: Float = 0f,
        val fall: Float = 0f,
        val scale: Float = 1f,
        /** In degrees about its foot. */
        val turn: Float = 0f,
        val alpha: Float = 1f,
        /** How far it stands in the dark. */
        val shade: Float = 0f,
    )

    /** Draws on the board's surface as if it were seen from above. */
    fun DrawScope.onSurface(draw: BoardArtist.() -> Unit) = withTransform({ transform(view.matrix) }) { surface.draw() }

    private val frame = view.flat.boardSize.toFloat().let { Rect(-view.frame, -view.frame, it + view.frame, it + view.frame) }
    private val rim = outline(frame, unit * 0.42f)
    private val top = pathOf(rim)

    /** The near side of the board: the rim, drawn out downwards. */
    private val side = run {
        val right = rim.indices.maxBy { rim[it].x }
        val left = rim.indices.minBy { rim[it].x }
        val below = Offset(0f, view.thickness)
        fun around(from: Int, to: Int) = generateSequence(from) { (it + 1) % rim.size }.takeWhile { it != to }.map(rim::get) + rim[to]
        // The rim goes round clockwise, so the near half leads from right to left.
        pathOf((around(right, left).map { it + below } + around(left, right)).toList())
    }

    /** Blurred once and in small, which costs little and looks the same everywhere. */
    private val shadow: ImageBitmap = run {
        val reach = unit * SHADOW_REACH
        val scale = SHADOW_WIDTH / (view.size.width + reach * 2)
        val bitmap = createBitmap(SHADOW_WIDTH, ((view.size.height + reach * 2) * scale).roundToInt())
        fun paint(strength: Float, blur: Float) = Paint().apply {
            color = Dark.copy(alpha = strength).toArgb()
            maskFilter = BlurMaskFilter(unit * blur * scale, BlurMaskFilter.Blur.NORMAL)
        }
        AndroidCanvas(bitmap).run {
            scale(scale, scale)
            translate(reach + unit * 0.1f, reach + view.thickness * 1.7f)
            drawPath(top.asAndroidPath(), paint(0.45f, 0.6f))
            // Right below the edge hardly any light gets in.
            translate(-unit * 0.05f, -view.thickness * 0.55f)
            drawPath(top.asAndroidPath(), paint(0.5f, 0.16f))
        }
        bitmap.asImageBitmap()
    }

    /** Reaches beyond the picture of the board. */
    fun DrawScope.shadowOnTable() {
        val reach = unit * SHADOW_REACH
        translate(-reach, -reach) {
            drawImage(shadow, dstSize = IntSize((view.size.width + reach * 2).roundToInt(), (view.size.height + reach * 2).roundToInt()), filterQuality = FilterQuality.Medium)
        }
    }

    fun DrawScope.board() {
        drawPath(side, Brush.verticalGradient(listOf(palette.edge, mix(palette.edge, Color.Black, 0.42f)), view.size.height * 0.8f, view.size.height.toFloat()))
        drawPath(top, Brush.verticalGradient(listOf(mix(palette.frame, Color.White, 0.1f), palette.frame)))
        surface.surface?.let { frame(it) }
        // The edge between the two catches the light.
        drawPath(top, Brush.verticalGradient(0.8f to Color.Transparent, 1f to Color.White.copy(alpha = 0.35f)), style = Stroke(unit * 0.03f))
    }

    /** Four strips around the squares, which cover their inner edges. */
    private fun DrawScope.frame(material: BoardSurface) = clipPath(top) {
        withTransform({ transform(view.matrix) }) {
            val width = view.frame.roundToInt()
            val far = view.flat.boardSize
            fun strip(y: Int) = drawImage(material.sheet, material.strip, material.stripSize, IntOffset(-width, y), IntSize(far + width * 2, width + 1), filterQuality = FilterQuality.Medium)
            strip(-width)
            strip(far)
            // What was across now leads down, and the left side is above.
            rotate(90f, Offset.Zero) {
                strip(0)
                strip(-far - width)
            }
        }
    }

    /** Light from the upper left, which makes a painted surface look like a real one. The squares lie a little lower than the frame. */
    fun DrawScope.sheen() {
        val board = view.flat.boardSize.toFloat()
        val light = Brush.linearGradient(0f to Color.White.copy(alpha = 0.16f), 0.5f to Color.Transparent, 1f to Color.Black.copy(alpha = 0.12f), start = Offset.Zero, end = Offset(board, board))
        withTransform({ transform(view.matrix) }) {
            drawRect(light, size = Size(board, board))
            fun edge(strength: Float, from: Offset, to: Offset, size: Size) {
                val dark = Brush.linearGradient(0f to shade.copy(alpha = strength), 0.35f to shade.copy(alpha = strength * 0.35f), 1f to shade.copy(alpha = 0f), start = from, end = to)
                drawRect(dark, Offset(minOf(from.x, to.x), minOf(from.y, to.y)), size)
            }
            val reach = unit * 0.3f
            // Two sides lie in the shadow of the frame, and at the others only less light gets into the corner.
            edge(0.34f, Offset.Zero, Offset(0f, reach), Size(board, reach))
            edge(0.34f, Offset.Zero, Offset(reach, 0f), Size(reach, board))
            edge(0.16f, Offset(board, 0f), Offset(board - reach, 0f), Size(reach, board))
            edge(0.16f, Offset(0f, board), Offset(0f, board - reach), Size(board, reach))
            drawRect(shade.copy(alpha = 0.4f), size = Size(board, board), style = Stroke(unit * 0.02f))
        }
    }

    /** A rectangle on the board with round corners, clockwise from the right one at the far side. Edges stay straight in perspective. */
    private fun outline(rect: Rect, radius: Float): List<Offset> {
        val inner = rect.deflate(radius)
        return listOf(inner.topRight, inner.bottomRight, inner.bottomLeft, inner.topLeft).flatMapIndexed { corner, center ->
            (0..CORNER_STEPS).map { step ->
                val angle = (corner - 1 + step.toFloat() / CORNER_STEPS) * PI.toFloat() / 2
                view.toScreen(center + Offset(cos(angle), sin(angle)) * radius)
            }
        }
    }

    private fun pathOf(points: List<Offset>) = Path().apply {
        moveTo(points[0].x, points[0].y)
        for (point in points.drop(1)) lineTo(point.x, point.y)
        close()
    }

    fun atRest(pieces: Map<Square, Piece>, except: Set<Square> = emptySet()): List<Standing> =
        pieces.filterKeys { it !in except }.map { (square, piece) -> Standing(piece, view.flat.center(square)) }

    /** Halfway through a move the piece is off the board; a taken one tips over as the other arrives. */
    fun travelling(change: BoardChange, progress: Float): List<Standing> =
        change.travels.map { (piece, from, to) ->
            Standing(piece, lerp(view.flat.center(from), view.flat.center(to), progress), lift = 0.32f * sin(progress * PI.toFloat()))
        } + change.vanished.map { (square, piece) -> Standing(piece, view.flat.center(square), fall = ((progress - 0.45f) / 0.55f).coerceIn(0f, 1f)) }

    /** All shadows first: a shadow must not fall over the piece beside it. */
    fun DrawScope.stand(standing: List<Standing>) {
        withTransform({ transform(view.matrix) }) { for (piece in standing) shadow(piece) }
        for (piece in standing.sortedBy { it.at.y }) piece(piece)
    }

    /** Plays one picture of a [scene] among the [pieces] that have nothing to do with it. Those on [taken] do. */
    fun DrawScope.play(scene: Scene, pieces: Map<Square, Piece>, taken: Set<Square>) {
        translate(scene.shake.x, scene.shake.y) {
            onSurface { ground(scene) }
            val others = atRest(pieces, taken).map { Standing(it.piece, it.at, shade = scene.dim) }
            stand(others + scene.actors.map { Standing(it.piece, it.at, it.lift, scale = it.scale, turn = it.turn, alpha = it.alpha) })
            scene.arrow?.let { (from, to) -> onSurface { arrow(from, to) } }
            for (spark in scene.sparks) drawCircle(spark.color, spark.size * view.scaleAt(spark.at.y), view.toScreen(spark.at) - Offset(0f, spark.lift * unit * view.rise))
        }
    }

    private fun DrawScope.shadow(standing: Standing) {
        val there = (1 - standing.fall) * standing.alpha * pieces.view.material.shadow
        val type = standing.piece.type
        if (standing.lift == 0f) return patch(PieceShadows.under(type), standing.at, standing.scale, there)
        val at = standing.at + PieceShadows.Fall * (standing.lift * 1.6f * unit)
        patch(PieceShadows.below(type), at, standing.scale * (1 + standing.lift * 0.4f), there * (1 - standing.lift).coerceIn(0.4f, 1f))
        // Gone as soon as it has left the board.
        patch(PieceShadows.ring, standing.at, standing.scale * PieceShadows.footOf(type), there * (1 - standing.lift * 6))
    }

    private fun DrawScope.patch(patch: Patch, foot: Offset, scale: Float, strength: Float) {
        if (strength <= 0) return
        val corner = foot - patch.foot * (scale * unit)
        drawImage(
            patch.picture,
            dstOffset = IntOffset(corner.x.roundToInt(), corner.y.roundToInt()),
            dstSize = IntSize((patch.size.width * scale * unit).roundToInt(), (patch.size.height * scale * unit).roundToInt()),
            alpha = strength,
            colorFilter = inShade,
            filterQuality = FilterQuality.Low,
        )
    }

    fun DrawScope.piece(standing: Standing) {
        val foot = view.toScreen(standing.at)
        val width = unit * view.scaleAt(standing.at.y) * standing.scale * PIECE_SIZE
        // The pictures were taken from a few angles only. Between them, pieces are a little shorter or taller than in their picture.
        val size = Size(width, width * pieces.cell.height / pieces.cell.width * cos(view.eye.toRadians()) / cos(pieces.eye.toRadians()))
        val lift = standing.lift * unit * view.rise
        val corner = foot - Offset(size.width * CarvedPieces.foot.x, size.height * CarvedPieces.foot.y + lift)
        rotate(78f * standing.fall * standing.fall + standing.turn, foot - Offset(0f, lift)) {
            drawImage(
                pieces.sheet,
                srcOffset = pieces.corner(standing.piece),
                srcSize = pieces.cell,
                dstOffset = IntOffset(corner.x.roundToInt(), corner.y.roundToInt()),
                dstSize = IntSize(size.width.roundToInt(), size.height.roundToInt()),
                alpha = (1 - ((standing.fall - 0.5f) * 2).coerceIn(0f, 1f)) * standing.alpha,
                colorFilter = if (standing.shade == 0f) null else ColorFilter.tint(Dark.copy(alpha = standing.shade), BlendMode.SrcAtop),
                filterQuality = FilterQuality.Medium,
            )
        }
    }

    companion object {
        private const val SHADOW_REACH = 1.4f
        private const val SHADOW_WIDTH = 240
        private const val CORNER_STEPS = 12
        const val PIECE_SIZE = 1.04f
    }
}

@Composable
internal fun rememberTableArtist(view: TiltedView, style: BoardStyle, surface: BoardArtist): TableArtist {
    val pieces = rememberCarvedPieces(style.material, view.eye, view.flat.squareSize * TableArtist.PIECE_SIZE)
    val palette = style.palette
    return remember(view, palette, surface, pieces) { TableArtist(view, palette, pieces, surface) }
}
