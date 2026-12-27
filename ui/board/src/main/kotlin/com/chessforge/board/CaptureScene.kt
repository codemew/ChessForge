package com.chessforge.board

import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.lerp
import androidx.compose.ui.graphics.Color
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.sound.Sound
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.cos
import kotlin.math.sin

/** Ways to show that the other side takes a piece, slowly enough to look up from a button and still see which one. */
enum class CaptureStyle {
    /** Whichever of the others fits best. */
    AUTOMATIC, SPOTLIGHT, LEAP, ARROW, DUEL, CARRIED_OFF,

    /** Like any other move. */
    QUICK,
}

/**
 * A scene in which a piece is taken.
 *
 * @property landsAt seconds after which it is taken, and heard to be.
 * @property cues what else is heard, and when.
 */
internal enum class CaptureShow(val landsAt: Float, val cues: List<Pair<Float, Sound>>) {
    /** The light goes out, and on again. */
    SPOTLIGHT(0.97f, listOf(0f to Sound.OFF, 1.30f to Sound.ON)),
    LEAP(0.85f, listOf(0.15f to Sound.LIFT, 0.31f to Sound.LIFT)),
    ARROW(0.98f, listOf(0.04f to Sound.MARK)),
    DUEL(1.05f, listOf(0.60f to Sound.LIFT, 0.88f to Sound.LIFT)),
    CARRIED_OFF(0.74f, listOf(0.04f to Sound.LIFT, 1.14f to Sound.UNDO)),
}

internal const val CAPTURE_SECONDS = 1.5f

/** The scene for this capture, or null if it is to be quick. */
internal fun CaptureStyle.showFor(attacker: PieceType, from: Square, to: Square, victim: PieceType): CaptureShow? = when (this) {
    CaptureStyle.QUICK -> null
    CaptureStyle.SPOTLIGHT -> CaptureShow.SPOTLIGHT
    CaptureStyle.LEAP -> CaptureShow.LEAP
    CaptureStyle.ARROW -> CaptureShow.ARROW
    CaptureStyle.DUEL -> CaptureShow.DUEL
    CaptureStyle.CARRIED_OFF -> CaptureShow.CARRIED_OFF
    CaptureStyle.AUTOMATIC -> {
        val distance = maxOf(abs(from.file - to.file), abs(from.rank - to.rank))
        when {
            // What hurts most is shown largest.
            victim == PieceType.QUEEN || victim == PieceType.ROOK -> CaptureShow.CARRIED_OFF
            attacker == PieceType.KNIGHT -> CaptureShow.LEAP
            distance == 1 -> CaptureShow.DUEL
            // Whoever comes from afar has often been overlooked.
            distance >= FAR -> CaptureShow.ARROW
            else -> CaptureShow.SPOTLIGHT
        }
    }
}

private const val FAR = 4

/** Milliseconds until [move], made by the other side in [before], has taken a piece on a board that shows losses. 0 if it takes none, or quickly. */
fun BoardStyle.lossMillis(before: Position, move: Move): Long {
    if (!animateMoves || !before.isLegal(move) || !before.isCapture(move) || move.promotion != null) return 0
    val attacker = before.pieceAt(move.from)?.type ?: return 0
    val show = captures.showFor(attacker, move.from, move.to, before.pieceAt(move.to)?.type ?: PieceType.PAWN) ?: return 0
    return (show.landsAt * 1000).toLong()
}

/** A piece in a scene. [at] is where its foot stands, in flat pixels; it is turned by [turn] degrees about its foot. */
internal class Actor(val piece: Piece, val at: Offset, val lift: Float = 0f, val turn: Float = 0f, val scale: Float = 1f, val alpha: Float = 1f)

/** One picture of a scene. Lengths are in flat pixels. */
internal class Scene(
    val actors: List<Actor>,
    /** How dark everything becomes that does not take part. */
    val dim: Float = 0f,
    val lights: Map<Square, Color> = emptyMap(),
    val circles: List<Circle> = emptyList(),
    val arrow: Pair<Offset, Offset>? = null,
    val sparks: List<Spark> = emptyList(),
    /** Moves the whole board. */
    val shake: Offset = Offset.Zero,
) {
    class Circle(val center: Offset, val radius: Float, val width: Float, val color: Color)
    class Spark(val at: Offset, val lift: Float, val size: Float, val color: Color)
}

private val Red = Color(0xFFE5484D)
private val Gold = Color(0xFFFFC83D)

/** What happens when [attacker] goes from [from] to [to] and takes [victim], who stands on [victimAt]. [unit] is the size of a square. */
internal class Capture(val attacker: Piece, val from: Square, val to: Square, val victim: Piece, val victimAt: Square, private val geometry: BoardGeometry) {
    private val unit = geometry.squareSize.toFloat()
    private val start = geometry.center(from)
    private val end = geometry.center(to)
    private val place = geometry.center(victimAt)
    private val way = (end - start) / (end - start).getDistance()

    /** The side to which things fall: on with the movement. */
    private val sense = if (way.x < -0.1f) -1f else 1f

    /** The picture after so many [seconds]. */
    fun at(seconds: Float, show: CaptureShow): Scene = when (show) {
        CaptureShow.SPOTLIGHT -> spotlight(seconds)
        CaptureShow.LEAP -> leap(seconds)
        CaptureShow.ARROW -> arrow(seconds)
        CaptureShow.DUEL -> duel(seconds)
        CaptureShow.CARRIED_OFF -> carriedOff(seconds)
    }

    private fun spotlight(t: Float): Scene {
        val moved = smooth(ramp(t, 0.45f, 1.00f))
        val fallen = ramp(t, 0.88f, 1.22f)
        val dark = smooth(ramp(t, 0f, 0.18f)) * (1 - smooth(ramp(t, 1.28f, 1.5f)))
        val pulse = 0.45f + 0.35f * sin(t * 2 * PI.toFloat() * 2.2f)
        return Scene(
            listOf(
                Actor(victim, place + way * (unit * 0.55f * fallen) + Offset(sense * unit * 0.25f * fallen, 0f), turn = sense * 84 * fallen * fallen, alpha = 1 - ramp(t, 1.20f, 1.40f)),
                Actor(attacker, lerp(start, end, moved), lift = 0.34f * hill(moved)),
            ),
            dim = 0.55f * dark,
            lights = mapOf(victimAt to Red.copy(alpha = pulse * dark), from to Gold.copy(alpha = 0.40f * dark * (1 - moved))),
        )
    }

    private fun leap(t: Float): Scene {
        val hop = if (t < 0.32f) 0.16f * abs(sin(t / 0.16f * PI.toFloat())) else 0f
        val flown = ramp(t, 0.36f, 0.85f)
        val hit = ramp(t, 0.85f, 1.25f)
        val thrown = ramp(t, 0.85f, 1.42f)
        val rest = 1 - ramp(t, 0.85f, 1.12f)
        val threat = ramp(t, 0f, 0.12f) * (1 - ramp(t, 0.80f, 0.86f))
        return Scene(
            listOf(
                Actor(victim, place + way * (unit * 2.0f * thrown), lift = 1.1f * hill(thrown), turn = sense * 420 * thrown, alpha = 1 - ramp(t, 1.18f, 1.42f)),
                Actor(attacker, lerp(start, end, flown), lift = hop + 1.35f * hill(flown), scale = 1 + 0.24f * hill(flown)),
            ),
            circles = listOfNotNull(
                Scene.Circle(place, unit * (0.44f + 0.05f * sin(t * 20)), unit * 0.08f, Red.copy(alpha = threat)).takeIf { threat > 0 },
                Scene.Circle(end, unit * (0.45f + 1.1f * out(hit)), unit * 0.10f * (1 - hit), Color.White.copy(alpha = 0.9f * (1 - hit))).takeIf { hit > 0 && hit < 1 },
            ),
            shake = if (t > 0.85f && rest > 0) Offset(sin(t * 95) * 0.045f, cos(t * 80) * 0.05f) * (unit * rest) else Offset.Zero,
        )
    }

    private fun arrow(t: Float): Scene {
        val drawn = smooth(ramp(t, 0.02f, 0.40f))
        val moved = smooth(ramp(t, 0.55f, 1.00f))
        val burst = ramp(t, 0.98f, 1.48f)
        val ring = ramp(t, 0.32f, 0.45f) * (1 - ramp(t, 0.92f, 1.02f))
        val color = if (victim.side == Side.WHITE) Color(0xFFFFF4DC) else Color(0xFF3A2F2A)
        return Scene(
            listOf(
                Actor(attacker, lerp(start, end, moved), lift = 0.30f * hill(moved)),
                Actor(victim, place, lift = 0.25f * ramp(t, 0.90f, 1.05f), scale = 1 + 0.35f * ramp(t, 0.90f, 1.10f), alpha = 1 - ramp(t, 1.00f, 1.14f)),
            ),
            circles = listOfNotNull(Scene.Circle(place, unit * 0.44f, unit * 0.08f, Red.copy(alpha = ring)).takeIf { ring > 0 }),
            arrow = (lerp(start, end, moved) to lerp(start, end, drawn)).takeIf { drawn > 0.25f && moved < 0.8f },
            sparks = if (burst <= 0 || burst >= 1) emptyList() else List(26) { i ->
                val angle = i * 2.399f
                val far = 0.50f + 1.00f * ((i * 7) % 26) / 26f
                Scene.Spark(
                    place + Offset(cos(angle), sin(angle)) * (unit * far * out(burst)),
                    lift = 0.35f + 0.55f * hill((burst * 1.1f).coerceAtMost(1f)) * far,
                    size = unit * (0.19f - 0.09f * (i % 3) / 2f) * (1 - burst * 0.6f),
                    color = (if (i % 4 == 0) Gold else color).copy(alpha = 1 - burst * burst * burst),
                )
            },
        )
    }

    private fun duel(t: Float): Scene {
        val gap = minOf((end - start).getDistance() * 0.45f, unit * 0.66f)
        val near = end - way * gap
        val walked = smooth(ramp(t, 0.04f, 0.46f))
        val stepped = smooth(ramp(t, 1.14f, 1.42f))
        val bump = hill(ramp(t, 0.52f, 0.68f)) + 1.25f * hill(ramp(t, 0.78f, 0.98f))
        val fallen = ramp(t, 0.90f, 1.22f)
        return Scene(
            listOf(
                Actor(victim, place + way * (unit * (0.05f * bump + 0.22f * fallen)), turn = sense * (9 * hill(ramp(t, 0.58f, 0.80f)) + 86 * fallen * fallen), alpha = 1 - ramp(t, 1.24f, 1.46f)),
                Actor(attacker, lerp(lerp(start, near, walked), end, stepped) + way * (unit * 0.20f * bump), lift = 0.16f * hill(walked) + 0.12f * hill(stepped), turn = sense * 10 * bump),
            ),
            lights = mapOf(victimAt to Red.copy(alpha = 0.50f * ramp(t, 0f, 0.2f) * (1 - ramp(t, 1.2f, 1.45f)))),
            circles = listOfNotNull(Scene.Circle(place, unit * (0.40f + 0.35f * bump), unit * 0.05f, Color.White.copy(alpha = 0.7f * bump.coerceAtMost(1f))).takeIf { bump > 0.05f }),
        )
    }

    private fun carriedOff(t: Float): Scene {
        val fear = ramp(t, 0f, 0.08f) * (1 - ramp(t, 0.55f, 0.70f))
        val moved = smooth(ramp(t, 0.30f, 0.76f))
        val raised = smooth(ramp(t, 0.55f, 0.92f))
        val gone = ramp(t, 1.12f, 1.5f).let { it * it }
        // To the side of the board on which the other player sits.
        val away = Offset(geometry.boardSize / 2f, -unit * 0.8f)
        return Scene(
            listOf(
                Actor(attacker, lerp(start, end, moved), lift = 0.22f * hill(moved)),
                Actor(victim, lerp(place, away, gone), lift = 1.15f * raised, turn = 7 * fear * sin(t * 46) + sense * 14 * gone, scale = 1 + 0.55f * raised * (1 - 0.8f * gone), alpha = 1 - ramp(t, 1.36f, 1.5f)),
            ),
            dim = 0.32f * smooth(ramp(t, 0.05f, 0.3f)) * (1 - smooth(ramp(t, 1.2f, 1.5f))),
            lights = mapOf(victimAt to Red.copy(alpha = 0.55f * ramp(t, 0f, 0.12f) * (1 - ramp(t, 0.8f, 1.2f)))),
        )
    }

    private companion object {
        fun ramp(t: Float, from: Float, to: Float): Float = ((t - from) / (to - from)).coerceIn(0f, 1f)
        fun smooth(x: Float): Float = x * x * (3 - 2 * x)
        fun out(x: Float): Float = 1 - (1 - x) * (1 - x) * (1 - x)

        /** 0 at both ends and 1 in the middle. */
        fun hill(x: Float): Float = 4 * x * (1 - x)
    }
}
