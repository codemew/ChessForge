package com.chessforge.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Rect
import androidx.compose.ui.geometry.RoundRect
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.DrawScope
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.input.pointer.PointerEventType
import androidx.compose.ui.input.pointer.isPrimaryPressed
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextMeasurer
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.drawText
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.design.forge
import kotlin.math.ceil
import kotlin.math.floor

/** One value a month. [from] is where a range begins; without it the value is a single number. */
internal class Bar(val label: String, val short: String, val value: Float?, val from: Float? = null, /** The value in words. */ val told: String?)

internal enum class Form {
    /** Amounts, growing from zero. */
    COLUMNS,

    /** Something that changes over time. Months without a value leave a gap. */
    LINE,

    /** As much as is known: from here to there. */
    RANGES,
}

/**
 * One measure over the months, in one colour, with its latest value beside the title. Touching a month, or pointing at
 * it, tells its value; a screen reader is told all of them.
 *
 * @param step what the scale is rounded to.
 */
@Composable
internal fun MonthChart(title: String, form: Form, bars: List<Bar>, step: Float, modifier: Modifier = Modifier, unit: String = "", highest: Float? = null) {
    val known = bars.filter { it.value != null }
    if (known.isEmpty()) return
    var chosen by rememberSaveable(title) { mutableStateOf<Int?>(null) }
    val shown = chosen?.let(bars::getOrNull)?.takeIf { it.value != null } ?: known.last()
    val low = if (form == Form.LINE || form == Form.RANGES) floor(known.minOf { it.from ?: it.value!! } / step) * step else 0f
    val top = (ceil(known.maxOf { it.value!! } / step) * step).coerceAtLeast(low + step).let { if (highest == null) it else minOf(it, maxOf(highest, low + step)) }
    val measurer = rememberTextMeasurer()
    val locale = LocalConfiguration.current.locales[0]
    val quiet = MaterialTheme.typography.labelSmall.copy(color = MaterialTheme.colorScheme.onSurfaceVariant)
    val mark = MaterialTheme.colorScheme.primary
    val surface = MaterialTheme.forge.card
    val line = MaterialTheme.colorScheme.outlineVariant
    val description = known.joinToString(". ", "$title. ") { "${it.label}: ${it.told}" }
    Column(modifier.semantics(mergeDescendants = true) { contentDescription = description }, Arrangement.spacedBy(6.dp)) {
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp), Alignment.Bottom) {
            Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Text("${shown.short}  ${shown.told}", style = MaterialTheme.typography.titleSmall, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Canvas(
            Modifier.fillMaxWidth().height(112.dp).pointerInput(bars) {
                detectTapGestures { at -> chosen = slotAt(at.x, size.width.toFloat(), bars.size, SCALE_WIDTH.dp.toPx()) }
            }.pointerInput(bars) {
                awaitPointerEventScope {
                    while (true) {
                        val event = awaitPointerEvent()
                        when (event.type) {
                            PointerEventType.Move -> if (!event.buttons.isPrimaryPressed) chosen = slotAt(event.changes.first().position.x, size.width.toFloat(), bars.size, SCALE_WIDTH.dp.toPx())
                            PointerEventType.Exit -> chosen = null
                        }
                    }
                }
            },
        ) {
            val plot = Rect(SCALE_WIDTH.dp.toPx(), 8.dp.toPx(), size.width, size.height - 20.dp.toPx())
            fun y(value: Float) = plot.bottom - (value - low) / (top - low) * plot.height
            val slot = plot.width / bars.size
            fun x(index: Int) = plot.left + slot * (index + 0.5f)
            for (value in listOf(low, (low + top) / 2, top)) {
                drawLine(line, Offset(plot.left, y(value)), Offset(plot.right, y(value)), 1.dp.toPx())
                if (value != (low + top) / 2) scale(measurer, "%d%s".format(locale, value.toInt(), unit), y(value), quiet)
            }
            if (chosen != null) drawRect(mark.copy(alpha = 0.1f), Offset(x(bars.indexOf(shown)) - slot / 2, plot.top), Size(slot, plot.height))
            when (form) {
                Form.COLUMNS, Form.RANGES -> for ((index, bar) in bars.withIndex()) {
                    val value = bar.value?.takeIf { it > 0 } ?: continue
                    val width = minOf(slot * 0.6f, 24.dp.toPx())
                    column(x(index) - width / 2, y(value), width, y(bar.from ?: low), isRange = form == Form.RANGES, mark)
                }
                Form.LINE -> curve(bars.mapIndexed { index, bar -> bar.value?.let { Offset(x(index), y(it)) } }, mark, surface)
            }
            // Every month where they fit, and otherwise every other one or fewer, counted from the latest. That one may have to move aside.
            val names = bars.map { measurer.measure(it.short, quiet, maxLines = 1) }
            val widest = names.maxOf { it.size.width }
            val needed = widest + ((widest - slot) / 2).coerceAtLeast(0f) + 4.dp.toPx()
            val every = ceil(needed / slot).toInt()
            for ((index, text) in names.withIndex()) {
                if ((bars.lastIndex - index) % every != 0) continue
                drawText(text, topLeft = Offset((x(index) - text.size.width / 2).coerceIn(plot.left - slot / 2, size.width - text.size.width), size.height - text.size.height))
            }
        }
    }
}

private const val SCALE_WIDTH = 40

private fun slotAt(x: Float, width: Float, slots: Int, left: Float): Int? =
    if (x < left || slots == 0) null else ((x - left) / (width - left) * slots).toInt().coerceIn(0, slots - 1)

private fun DrawScope.scale(measurer: TextMeasurer, words: String, y: Float, style: TextStyle) {
    val text = measurer.measure(words, style, maxLines = 1)
    drawText(text, topLeft = Offset(SCALE_WIDTH.dp.toPx() - 6.dp.toPx() - text.size.width, (y - text.size.height / 2).coerceAtLeast(0f)))
}

/** Rounded where the value is, and square where it stands on the ground. */
private fun DrawScope.column(left: Float, top: Float, width: Float, bottom: Float, isRange: Boolean, color: Color) {
    val round = CornerRadius(minOf(4.dp.toPx(), width / 2))
    val foot = if (isRange) round else CornerRadius.Zero
    val rect = Rect(left, minOf(top, bottom - 1.dp.toPx()), left + width, bottom)
    drawPath(Path().apply { addRoundRect(RoundRect(rect, round, round, foot, foot)) }, color)
}

private fun DrawScope.curve(points: List<Offset?>, color: Color, surface: Color) {
    val path = Path()
    var isDrawing = false
    for (point in points) {
        if (point == null) isDrawing = false
        else if (isDrawing) path.lineTo(point.x, point.y)
        else path.moveTo(point.x, point.y).also { isDrawing = true }
    }
    drawPath(path, color, style = Stroke(2.dp.toPx(), cap = StrokeCap.Round, join = StrokeJoin.Round))
    for (point in points.filterNotNull()) {
        drawCircle(surface, 6.dp.toPx(), point)
        drawCircle(color, 4.dp.toPx(), point)
    }
}
