package com.chessforge.board

import androidx.compose.foundation.gestures.awaitEachGesture
import androidx.compose.foundation.gestures.awaitFirstDown
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.SideEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.input.pointer.PointerEventPass
import androidx.compose.ui.input.pointer.PointerType
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.semantics.stateDescription
import androidx.compose.ui.unit.dp
import kotlin.math.abs
import kotlin.math.roundToInt
import kotlin.math.sign

/**
 * Lets the player tilt the board on the table. Every such board follows [trial] at once, while the rest of the app only hears of
 * the angle when it has been chosen: changing the style of the board draws every page anew.
 *
 * @param save keeps an angle for good, in degrees above the table.
 */
@Stable
class BoardTilt(private val save: (Int) -> Unit) {
    /** The angle that is being tried, until it has been saved. */
    var trial: Float? by mutableStateOf(null)
        private set

    private var isHeld = false
    private var saved: Int? = null

    fun change(angle: Float) {
        isHeld = true
        trial = angle.coerceIn(BoardStyle.Angles)
    }

    fun finish() {
        isHeld = false
        val chosen = trial?.roundToInt() ?: return
        if (chosen == saved) trial = null else save(chosen)
    }

    /** To be told which angle is kept, at the beginning and whenever that changes. */
    fun keeps(angle: Int) {
        saved = angle
        if (!isHeld) trial = null
    }
}

/** Null where boards cannot be tilted. */
val LocalBoardTilt = staticCompositionLocalOf<BoardTilt?> { null }

/** Tilts the board with two fingers, as on a map: upwards to look along the table, downwards to look from above. */
internal fun Modifier.tiltedByTwoFingers(tilt: BoardTilt, angle: () -> Float): Modifier = pointerInput(tilt) {
    awaitEachGesture {
        // Before anybody else, and without taking anything away until it is clear what the fingers want.
        awaitFirstDown(requireUnconsumed = false, pass = PointerEventPass.Initial)
        var fingers = currentEvent.changes.filter { it.pressed && it.type == PointerType.Touch }
        while (fingers.size == 1) fingers = awaitPointerEvent(PointerEventPass.Initial).changes.filter { it.pressed && it.type == PointerType.Touch }
        if (fingers.size != 2) return@awaitEachGesture
        val from = fingers.associate { it.id to it.position.y }
        val before = angle()
        var isTilting = false
        try {
            while (true) {
                val event = awaitPointerEvent(PointerEventPass.Initial)
                val ways = event.changes.filter { it.pressed && it.id in from }.map { it.position.y - from.getValue(it.id) }
                if (ways.size < 2) break
                // Both have to go the same way. A thumb that holds the tablet does not.
                if (!isTilting && ways.all { abs(it) > viewConfiguration.touchSlop && sign(it) == sign(ways[0]) }) isTilting = true
                if (!isTilting) continue
                event.changes.forEach { it.consume() }
                tilt.change(before + ways.average().toFloat() / PER_DEGREE.toPx())
            }
        } finally {
            if (isTilting) tilt.finish()
        }
        while (isTilting && currentEvent.changes.any { it.pressed }) awaitPointerEvent(PointerEventPass.Initial).changes.forEach { it.consume() }
    }
}

/** How far two fingers go for one degree. */
private val PER_DEGREE = 6.dp

/** Chooses the angle that boards on a table are seen from. They follow at once. */
@Composable
fun AngleSlider(modifier: Modifier = Modifier) {
    val tilt = LocalBoardTilt.current ?: return
    val angle = tilt.trial ?: LocalBoardStyle.current.angle
    val label = stringResource(R.string.board_angle)
    val state = angle.roundToInt().let { pluralStringResource(R.plurals.board_angle_degrees, it, it) }
    val slider = remember { SliderState(angle, trackRange = BoardStyle.Angles) }
    // Two fingers on the board move it as well.
    SideEffect { slider.value = angle }
    Column(modifier) {
        Slider(slider, tilt::change, Modifier.fillMaxWidth().semantics { contentDescription = label; stateDescription = state }, onValueChangeFinished = tilt::finish)
        Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
            for (end in listOf(R.string.board_angle_low, R.string.board_angle_high)) {
                Text(stringResource(end), style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
    }
}
