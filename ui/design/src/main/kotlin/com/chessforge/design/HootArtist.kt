package com.chessforge.design

import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.graphics.drawscope.scale
import androidx.compose.ui.graphics.drawscope.translate
import androidx.compose.ui.graphics.drawscope.withTransform
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import kotlin.math.PI
import kotlin.math.cos
import kotlin.math.sin

/** Draws Professor Hoot in a space of 120 by 120, his claws at the bottom, whatever [Pose] he is in. */
internal class HootArtist {

    private val feathers = Brush.verticalGradient(listOf(Color(0xFFC07A45), Color(0xFF8E4F28)), 20f, 112f)
    private val wing = Brush.linearGradient(listOf(Color(0xFFA2602F), Color(0xFF70391B)), Offset(0f, 0f), Offset(0f, 38f))
    private val chest = Brush.verticalGradient(listOf(Color(0xFFFBE7C6), Color(0xFFEFCB97)), 68f, 112f)
    private val iris = Brush.radialGradient(listOf(Color(0xFFFFD25E), Color(0xFFF09A1A)), Offset.Zero, 10.5f)
    private val cloth = Brush.verticalGradient(listOf(Color(0xFF5B45C9), Color(0xFF3A2A94)), 6f, 32f)

    private val body = Path().apply {
        moveTo(60f, 50f)
        cubicTo(82f, 50f, 93f, 68f, 91f, 88f)
        cubicTo(90f, 104f, 78f, 111f, 60f, 111f)
        cubicTo(42f, 111f, 30f, 104f, 29f, 88f)
        cubicTo(27f, 68f, 38f, 50f, 60f, 50f)
        close()
    }
    private val head = Path().apply {
        moveTo(60f, 21f)
        cubicTo(86f, 21f, 99f, 33f, 98f, 50f)
        cubicTo(97f, 68f, 82f, 77f, 60f, 77f)
        cubicTo(38f, 77f, 23f, 68f, 22f, 50f)
        cubicTo(21f, 33f, 34f, 21f, 60f, 21f)
        close()
    }

    /** From the shoulder at the origin downwards. */
    private val feather = Path().apply {
        moveTo(-7f, -3f)
        cubicTo(-12f, 12f, -10f, 28f, 1f, 38f)
        cubicTo(9f, 30f, 11f, 12f, 7f, -3f)
        cubicTo(4f, -8f, -4f, -8f, -7f, -3f)
        close()
    }

    /** An ear, from its root at the origin upwards. */
    private val tuft = Path().apply {
        moveTo(-9f, 5f)
        quadraticTo(-8f, -9f, 1f, -19f)
        quadraticTo(8f, -8f, 9f, 4f)
        close()
    }
    private val work = Path()

    fun DrawScope.draw(pose: Pose, mood: Mood, time: Float, measurer: TextMeasurer, ink: Color) {
        val unit = size.minDimension / 120f
        withTransform({ scale(unit, unit, Offset.Zero) }) {
            // Stays on the ground when he jumps.
            val shade = 1f - pose.lift / 45f
            drawOval(Color.Black.copy(alpha = 0.16f * shade), Offset(60f - 27f * shade, 109f), Size(54f * shade, 7f))
            withTransform({
                translate(0f, -pose.lift)
                rotate(pose.lean, Offset(60f, 111f))
                scale(1f - pose.stretch * 0.6f, 1f + pose.stretch, Offset(60f, 111f))
            }) {
                feet()
                drawPath(body, feathers)
                belly()
                // Raised wings pass behind the head, so that they never hide the face.
                if (pose.wingLeft > FRONT) wing(pose.wingLeft, isLeft = true)
                if (pose.wingRight > FRONT) wing(pose.wingRight, isLeft = false)
                withTransform({
                    translate(0f, pose.nod)
                    rotate(pose.tilt, Offset(60f, 72f))
                }) { headAndFace(pose) }
                if (pose.wingLeft <= FRONT) wing(pose.wingLeft, isLeft = true)
                if (pose.wingRight <= FRONT) wing(pose.wingRight, isLeft = false)
            }
            signs(mood, time, measurer, ink)
        }
    }

    private fun DrawScope.feet() {
        for (x in listOf(48f, 72f)) for (toe in -1..1) {
            drawLine(CLAW, Offset(x, 107f), Offset(x + toe * 5.5f, 113f), 4f, StrokeCap.Round)
        }
    }

    private fun DrawScope.belly() {
        drawOval(chest, Offset(39f, 66f), Size(42f, 44f))
        val stroke = Stroke(1.7f, cap = StrokeCap.Round, join = StrokeJoin.Round)
        for ((row, count) in listOf(3, 4, 3).withIndex()) for (index in 0 until count) {
            val x = 60f + (index - (count - 1) / 2f) * 9.5f
            val y = 82f + row * 8f
            work.rewind()
            work.moveTo(x - 3f, y)
            work.quadraticTo(x, y + 4f, x + 3f, y)
            drawPath(work, Color(0xFFCB945A), style = stroke)
        }
    }

    private fun DrawScope.wing(angle: Float, isLeft: Boolean) = withTransform({
        val side = if (isLeft) -1f else 1f
        translate(60f + side * 30f, 66f)
        scale(side, 1f, Offset.Zero)
        rotate(-angle - 6f, Offset.Zero)
    }) {
        drawPath(feather, wing)
        val line = Stroke(1.5f, cap = StrokeCap.Round)
        for (x in listOf(-4f, 0.5f, 5f)) {
            work.rewind()
            work.moveTo(x, 14f + kotlin.math.abs(x))
            work.quadraticTo(x - 1f, 21f, x * 0.7f, 28f - kotlin.math.abs(x))
            drawPath(work, Color(0x55301505), style = line)
        }
    }

    private fun DrawScope.headAndFace(pose: Pose) {
        for (side in listOf(-1f, 1f)) withTransform({
            translate(60f + side * 29f, 32f)
            scale(side, 1f, Offset.Zero)
            rotate(18f - pose.tufts * 22f + (if (pose.tufts < 0) -pose.tufts * 40f else 0f), Offset.Zero)
            scale(1f, 1f + pose.tufts * 0.12f, Offset.Zero)
        }) { drawPath(tuft, Color(0xFF8E4F28)) }
        drawPath(head, feathers)
        val shift = pose.turn * 6f
        // The disc on the far side is seen from the side.
        for (side in listOf(-1f, 1f)) {
            val width = 20f * (1f - 0.16f * (pose.turn * -side).coerceAtLeast(0f))
            val x = 60f + side * 17.5f + shift
            drawOval(Color(0xFFFBE9CB), Offset(x - width, 50f - 20f), Size(width * 2, 40f))
        }
        if (pose.blush > 0.02f) for (side in listOf(-1f, 1f)) {
            drawCircle(Color(0xFFFF7B7B).copy(alpha = 0.42f * pose.blush.coerceIn(0f, 1f)), 6f, Offset(60f + side * 27f + shift, 63f))
        }
        eye(60f - 17f + shift, pose.openLeft, -1f, pose)
        eye(60f + 17f + shift, pose.openRight, 1f, pose)
        // Round glasses, as every professor has.
        val rim = Stroke(2f)
        for (side in listOf(-1f, 1f)) drawCircle(GOLD, 16.2f, Offset(60f + side * 17f + shift, 50f), style = rim)
        beak(60f + shift * 1.4f, pose.beak)
        brow(60f - 17f + shift, 50f - 19f - pose.browLeft, pose.frown)
        brow(60f + 17f + shift, 50f - 19f - pose.browRight, -pose.frown)
        cap(pose)
    }

    private fun DrawScope.eye(x: Float, open: Float, side: Float, pose: Pose) {
        val radius = 13.6f * (0.94f + 0.06f * open.coerceIn(0f, 1.5f)) * if (open > 1f) 1f + (open - 1f) * 0.25f else 1f
        val center = Offset(x, 50f)
        if (open < 0.12f) {
            // Shut: a smile when he is happy, and a line that hangs when he sleeps or winces.
            val bend = if (pose.smile > 0.7f) -7f else 5f
            work.rewind()
            work.moveTo(x - 9f, 50f - bend * 0.3f)
            work.quadraticTo(x, 50f + bend * 1.3f, x + 9f, 50f - bend * 0.3f)
            drawPath(work, Color(0xFF4A2411), style = Stroke(3.4f, cap = StrokeCap.Round))
            return
        }
        work.rewind()
        work.addOval(Rect(center, radius))
        clipPath(work) {
            drawCircle(Color.White, radius, center)
            val look = center + Offset(pose.lookX * 4.2f, pose.lookY * 4.2f)
            translate(look.x, look.y) {
                drawCircle(iris, 9.6f, Offset.Zero)
                drawCircle(Color(0xFF2A1408), 5.9f * pose.pupil.coerceIn(0.3f, 1.5f), Offset.Zero)
                drawCircle(Color.White, 2.3f, Offset(2.8f, -3.2f))
                drawCircle(Color.White.copy(alpha = 0.75f), 1.1f, Offset(-2.6f, 2.8f))
            }
            // The upper lid comes down and leans with the brow, the lower one rises with a smile.
            val lid = (1f - open).coerceIn(0f, 1f) * radius * 2
            if (lid > 0.2f) rotate(pose.frown * side * -0.9f, center) { drawRect(LID, Offset(x - 22f, 50f - radius - 14f), Size(44f, lid + 14f)) }
            if (pose.smile > 0.03f) drawCircle(Color(0xFFF2D3A2), 26f, Offset(x, 50f + radius + 26f - pose.smile * radius * 0.85f))
        }
        drawCircle(Color(0xFF6B3A1C), radius, center, style = Stroke(1.2f))
    }

    private fun DrawScope.brow(x: Float, y: Float, angle: Float) = rotate(angle, Offset(x, y)) {
        work.rewind()
        work.moveTo(x - 9f, y + 1.5f)
        work.quadraticTo(x, y - 4f, x + 9f, y + 1.5f)
        drawPath(work, Color(0xFF5A2D14), style = Stroke(3.6f, cap = StrokeCap.Round))
    }

    private fun DrawScope.beak(x: Float, open: Float) {
        val drop = open.coerceIn(0f, 1.2f) * 6f
        if (drop > 0.6f) {
            work.rewind()
            work.moveTo(x - 4.5f, 60f)
            work.quadraticTo(x, 70f + drop, x + 4.5f, 60f)
            work.close()
            drawPath(work, Color(0xFF8C2F1B))
            work.rewind()
            work.moveTo(x - 3.4f, 62f + drop * 0.8f)
            work.quadraticTo(x, 70f + drop, x + 3.4f, 62f + drop * 0.8f)
            work.close()
            drawPath(work, Color(0xFFE8891C))
        }
        work.rewind()
        work.moveTo(x - 6f, 57f)
        work.quadraticTo(x, 52f, x + 6f, 57f)
        work.quadraticTo(x + 4f, 64f, x, 69f)
        work.quadraticTo(x - 4f, 64f, x - 6f, 57f)
        work.close()
        drawPath(work, Color(0xFFFFB02E))
        drawLine(Color(0x66FFFFFF), Offset(x - 1.8f, 57.5f), Offset(x - 1.4f, 62f), 1.5f, StrokeCap.Round)
    }

    private fun DrawScope.cap(pose: Pose) = withTransform({
        translate(0f, -pose.cap)
        rotate(pose.cap * 0.9f, Offset(60f, 20f))
    }) {
        work.rewind()
        work.moveTo(43f, 17f); work.lineTo(43f, 27f)
        work.quadraticTo(60f, 34f, 77f, 27f)
        work.lineTo(77f, 17f); work.close()
        drawPath(work, Color(0xFF33247F))
        work.rewind()
        work.moveTo(60f, 5f); work.lineTo(92f, 16f); work.lineTo(60f, 27f); work.lineTo(28f, 16f); work.close()
        drawPath(work, cloth)
        drawPath(work, Color(0x40FFFFFF), style = Stroke(1f, join = StrokeJoin.Round))
        drawCircle(GOLD, 2.2f, Offset(60f, 16f))
        drawLine(GOLD, Offset(60f, 16f), Offset(85f, 18f), 1.8f, StrokeCap.Round)
        rotate(pose.tassel, Offset(85f, 18f)) {
            drawLine(GOLD, Offset(85f, 18f), Offset(85f, 28f), 1.8f, StrokeCap.Round)
            drawRoundRect(GOLD, Offset(82.6f, 27f), Size(4.8f, 8f), CornerRadius(1.6f))
        }
    }

    // --- What hangs in the air around him ---

    private fun DrawScope.signs(mood: Mood, time: Float, measurer: TextMeasurer, ink: Color) {
        fun word(text: String, at: Offset, height: Float, alpha: Float, turn: Float = 0f) {
            val layout = measurer.measure(text, TextStyle(color = ink, fontSize = (20f / (density * fontScale)).sp, fontWeight = FontWeight.Black))
            withTransform({
                translate(at.x, at.y)
                rotate(turn, Offset.Zero)
                scale(height / 20f, height / 20f, Offset.Zero)
            }) { drawText(layout, alpha = alpha.coerceIn(0f, 1f), topLeft = Offset(-layout.size.width / 2f, -layout.size.height / 2f)) }
        }
        val pop = (time / 0.25f).coerceAtMost(1f)
        when (mood) {
            Mood.CURIOUS -> word("?", Offset(105f, 20f + 2f * sin(time * 3f)), 27f * pop, pop, 10f)
            Mood.ALERT -> word("!", Offset(106f, 20f), 30f * pop, pop, 8f * sin(time * 9f) * (1f - time / 2f).coerceAtLeast(0f))
            Mood.SHOCKED -> {
                word("!", Offset(108f, 20f), 28f * pop, pop, 12f)
                word("!", Offset(12f, 22f), 24f * pop, pop, -12f)
            }
            Mood.THINKING -> for (dot in 0..2) {
                val beat = ((time * 1.6f - dot * 0.28f) % 1.5f).let { if (it in 0f..0.5f) sin(it * 2 * PI).toFloat() else 0f }
                drawCircle(ink.copy(alpha = 0.5f + 0.5f * beat.coerceIn(0f, 1f)), 3.2f + beat.coerceAtLeast(0f), Offset(94f + dot * 9f, 16f - dot * 4f - 2f * beat))
            }
            Mood.ASLEEP -> for (index in 0..2) {
                val life = ((time / 3.6f + index / 3f) % 1f)
                word("z", Offset(92f + 20f * life + 3f * sin(life * 9f), 34f - 34f * life), 10f + 12f * life, sin(life * PI).toFloat(), -12f)
            }
            Mood.DELIGHTED, Mood.CELEBRATING -> for (index in 0 until 7) {
                val life = (time / 1.3f + index / 7f) % 1f
                val angle = index * 2 * PI.toFloat() / 7 + index
                star(Offset(60f + cos(angle) * (36f + 26f * life), 56f + sin(angle) * (36f + 24f * life)), 5.5f * sin(life * PI).toFloat(), if (index % 2 == 0) GOLD else ink)
            }
            Mood.PROUD, Mood.PLEASED -> for (index in 0..2) {
                val life = ((time / 2.2f + index / 3f) % 1f)
                star(listOf(Offset(108f, 30f), Offset(14f, 38f), Offset(102f, 58f))[index], 5f * sin(life * PI).toFloat(), GOLD)
            }
            Mood.WORRIED, Mood.WINCING -> {
                val fall = (time * 0.7f) % 1f
                val at = Offset(101f, 34f + 22f * fall)
                work.rewind()
                work.moveTo(at.x, at.y - 6f)
                work.cubicTo(at.x + 6f, at.y + 2f, at.x + 4f, at.y + 6f, at.x, at.y + 6f)
                work.cubicTo(at.x - 4f, at.y + 6f, at.x - 6f, at.y + 2f, at.x, at.y - 6f)
                drawPath(work, Color(0xFF56B7F2).copy(alpha = 1f - fall * 0.8f))
            }
            Mood.LAUGHING -> for (index in 0..1) {
                val life = (time * 0.8f + index * 0.5f) % 1f
                word("ha", Offset(if (index == 0) 106f else 14f, 34f - 20f * life), 14f, sin(life * PI).toFloat(), if (index == 0) 14f else -14f)
            }
            Mood.RELIEVED -> {
                val life = (time / 2f).coerceAtMost(1f)
                word("phew", Offset(101f + 5f * life, 16f - 9f * life), 13f, sin(life * PI).toFloat(), 8f)
            }
            Mood.SKEPTICAL -> word("hm", Offset(107f, 12f), 13f * pop, pop * 0.85f, 8f)
            Mood.GLEEFUL -> for (index in 0..1) {
                val life = (time * 0.7f + index * 0.5f) % 1f
                star(Offset(if (index == 0) 103f else 17f, 66f - 26f * life), 5f * sin(life * PI).toFloat(), if (index == 0) GOLD else ink)
            }
            Mood.COMFORTING -> {
                val life = (time / 2.4f) % 1f
                heart(Offset(104f, 40f - 20f * life), 7f * sin(life * PI).toFloat())
            }
            else -> Unit
        }
    }

    private fun DrawScope.star(center: Offset, radius: Float, color: Color) {
        if (radius < 0.4f) return
        work.rewind()
        for (point in 0 until 8) {
            val angle = point * PI.toFloat() / 4
            val reach = if (point % 2 == 0) radius else radius * 0.38f
            val at = center + Offset(sin(angle) * reach, -cos(angle) * reach)
            if (point == 0) work.moveTo(at.x, at.y) else work.lineTo(at.x, at.y)
        }
        work.close()
        drawPath(work, color)
    }

    private fun DrawScope.heart(center: Offset, size: Float) {
        if (size < 0.4f) return
        work.rewind()
        work.moveTo(center.x, center.y + size)
        work.cubicTo(center.x - size * 1.6f, center.y - size * 0.1f, center.x - size * 0.8f, center.y - size * 1.2f, center.x, center.y - size * 0.35f)
        work.cubicTo(center.x + size * 0.8f, center.y - size * 1.2f, center.x + size * 1.6f, center.y - size * 0.1f, center.x, center.y + size)
        work.close()
        drawPath(work, Color(0xFFFF5C7A))
    }

    private companion object {
        /** Up to here a wing is held before the chest. */
        const val FRONT = -30f
        val GOLD = Color(0xFFF7B731)
        val CLAW = Color(0xFFF39A1F)
        val LID = Color(0xFFA5642F)
    }
}
