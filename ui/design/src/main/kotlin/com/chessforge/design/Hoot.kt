package com.chessforge.design

import androidx.compose.animation.core.withInfiniteAnimationFrameNanos
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.layout.boundsInWindow
import androidx.compose.ui.layout.onGloballyPositioned
import androidx.compose.ui.platform.InfiniteAnimationPolicy
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.SemanticsPropertyKey
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.Dp
import kotlin.math.abs
import kotlin.math.sin
import kotlin.random.Random
import kotlinx.coroutines.currentCoroutineContext
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.first

/** A place in the window that is worth looking at, such as the square of the last move. Hoot's eyes follow it. */
@Stable
class Gaze {
    var point: Offset? by mutableStateOf(null)
}

val LocalGaze = staticCompositionLocalOf<Gaze?> { null }

/** For tests: how he feels. */
val MoodKey = SemanticsPropertyKey<Mood>("Mood")

/**
 * Professor Hoot himself. He breathes, blinks and follows the game with his eyes, and every change of mood flows out of
 * the last one. Where animations are switched off he changes his expression without moving.
 *
 * @param acts what he feels, one after the other. The last one stays.
 * @param beat something that differs from one occasion to the next, so that the same mood can begin anew.
 * @param isTalking whether his beak moves.
 */
@Composable
fun Hoot(acts: List<Mood>, size: Dp, modifier: Modifier = Modifier, beat: Any? = null, isTalking: () -> Boolean = { false }) {
    val isCalm = isCalm()
    val rig = remember { Rig(acts) }
    val talks by rememberUpdatedState(isTalking)
    val gaze = LocalGaze.current
    var center by remember { mutableStateOf(Offset.Zero) }
    var isSeen by remember { mutableStateOf(true) }
    val occasion = remember { arrayOf<Any?>(null) }
    LaunchedEffect(acts, beat, isCalm) {
        // On the same occasion he may think better of it, but he does not begin all over again.
        if (occasion[0] == null || occasion[0] != listOf(beat)) rig.begin(acts) else rig.goOnWith(acts)
        occasion[0] = listOf(beat)
        if (isCalm || isTested()) {
            rig.settle()
            return@LaunchedEffect
        }
        var last = 0L
        while (true) {
            // Nobody acts for an empty house.
            if (!isSeen) snapshotFlow { isSeen }.first { it }
            // Really asleep in between: to be woken for every frame only to skip it costs nearly as much as to draw it.
            if (!talks()) delay(rig.restMillis)
            withInfiniteAnimationFrameNanos { now ->
                val passed = if (last == 0L) 0.016f else (now - last) / 1e9f
                last = now
                rig.advance(passed.coerceAtMost(0.1f), gaze?.point?.let { towards(it - center) } ?: Offset.Zero, talks())
            }
        }
    }
    val measurer = rememberTextMeasurer(cacheSize = 4)
    val ink = MaterialTheme.colorScheme.primary
    val artist = remember { HootArtist() }
    Canvas(
        modifier
            .size(size)
            .testTag("hoot")
            .semantics { this[MoodKey] = rig.mood }
            .onGloballyPositioned { place ->
                val bounds = place.boundsInWindow()
                isSeen = !bounds.isEmpty
                if (isSeen) center = bounds.center
            }
            // A layer of his own, or everything around him would be drawn again with every breath.
            .graphicsLayer(),
    ) {
        // Reading the frame is what draws the next one.
        rig.frame
        with(artist) { draw(rig.pose, rig.mood, rig.time, measurer, ink) }
    }
}

/** Tests wait for animations to end, and some never do. */
internal suspend fun isTested(): Boolean = currentCoroutineContext()[InfiniteAnimationPolicy] != null

/** From the distance in pixels to how far the eyes turn. */
private fun towards(way: Offset): Offset {
    val length = way.getDistance()
    if (length < 1f) return Offset.Zero
    val strength = (length / 300f).coerceAtMost(1f) * 0.9f
    return Offset(way.x / length * strength, way.y / length * strength)
}

/** Lets every joint follow its aim like something on a spring, so that no movement ever begins or ends abruptly. */
internal class Rig(private var acts: List<Mood>) {
    constructor(mood: Mood) : this(listOf(mood))

    private var act = 0

    /** What he feels now. */
    var mood by mutableStateOf(acts.first())
        private set
    val pose = Pose()
    private val aim = Pose()
    private val at: FloatArray
    private val speed = FloatArray(Pose.SIZE)

    /** Seconds since the mood has begun. */
    var time by mutableFloatStateOf(SETTLED)
        private set
    var frame by mutableIntStateOf(0)
        private set
    private var untilBlink = 0.8f + Random.nextFloat() * 3f
    private var talkTime = 0f

    /** How long to do nothing before the next picture. Fifteen a second are plenty for somebody who only breathes, but not for the blink of an eye. */
    val restMillis: Long
        get() = when {
            !mood.isQuiet || time < 1.2f || untilBlink < 0.07f || abs(speed[Pose.OPEN_LEFT]) > 0.4f || abs(speed[Pose.TILT]) > 12f || abs(speed[Pose.TURN]) > 0.4f -> 0
            else -> 66
        }

    init {
        mood.aim(SETTLED, Offset.Zero, pose)
        at = pose.read()
    }

    fun begin(next: Mood) = begin(listOf(next))

    fun begin(next: List<Mood>) {
        acts = next
        go(0)
    }

    /** Keeps what is common to the old acts and the [next], however far he is. */
    fun goOnWith(next: List<Mood>) {
        val common = acts.zip(next).takeWhile { (a, b) -> a == b }.size
        acts = next
        if (act >= common) go(common.coerceAtMost(next.lastIndex))
    }

    private fun go(to: Int) {
        act = to
        mood = acts[to]
        time = 0f
    }

    /** Takes the first pose at once. */
    fun settle() {
        mood.aim(SETTLED, Offset.Zero, pose)
        pose.read().copyInto(at)
        speed.fill(0f)
        time = SETTLED
        frame++
    }

    fun advance(seconds: Float, gaze: Offset, isTalking: Boolean) {
        time += seconds
        if (act < acts.lastIndex && time > mood.lasting) go(act + 1)
        mood.aim(time, gaze, aim)
        val goal = aim.read()
        blink(seconds, goal)
        if (isTalking) {
            talkTime += seconds
            goal[Pose.BEAK] = maxOf(goal[Pose.BEAK], 0.25f + 0.55f * abs(sin(talkTime * 17f) * sin(talkTime * 6.3f)))
        }
        // The tassel hangs from the cap and comes after everything else.
        goal[Pose.TASSEL] = -(at[Pose.TILT] + at[Pose.LEAN]) * 0.9f - speed[Pose.TILT] * 0.10f
        // Small steps keep stiff springs stable after a pause.
        val steps = (seconds / 0.008f).toInt().coerceIn(1, 14)
        val step = seconds / steps
        repeat(steps) {
            for (joint in 0 until Pose.SIZE) {
                val isLid = joint == Pose.OPEN_LEFT || joint == Pose.OPEN_RIGHT || joint == Pose.BEAK
                val stiffness = if (isLid) 900f else if (joint == Pose.TASSEL) 60f else 190f
                val damping = if (isLid) 52f else if (joint == Pose.TASSEL) 4.5f else 19f
                speed[joint] += ((goal[joint] - at[joint]) * stiffness - speed[joint] * damping) * step
                at[joint] += speed[joint] * step
            }
        }
        pose.write(at)
        frame++
    }

    /** Now and then, sometimes twice, and never in his sleep. */
    private fun blink(seconds: Float, goal: FloatArray) {
        untilBlink -= seconds
        if (untilBlink < 0f && goal[Pose.OPEN_LEFT] > 0.3f) {
            goal[Pose.OPEN_LEFT] = 0f
            goal[Pose.OPEN_RIGHT] = 0f
        }
        if (untilBlink < -0.1f) untilBlink = if (Random.nextInt(5) == 0) 0.16f else 1.8f + Random.nextFloat() * 3.6f
    }

    private companion object {
        /** By then every mood has found its shape, and none is over. */
        const val SETTLED = 0.62f
    }
}
