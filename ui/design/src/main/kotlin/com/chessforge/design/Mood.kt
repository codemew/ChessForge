package com.chessforge.design

import androidx.compose.ui.geometry.Offset
import kotlin.math.PI
import kotlin.math.abs
import kotlin.math.exp
import kotlin.math.sin

/** What Professor Hoot feels, and shows from the cap to the claws. */
enum class Mood {
    /** Follows the game. */
    WATCHING,
    THINKING,

    /** Something might be interesting. */
    CURIOUS,

    /** Explains something. */
    SPEAKING,

    /** Shows a place on the board. */
    POINTING,
    PLEASED,
    DELIGHTED,
    PROUD,

    /** At one of his own jokes. */
    LAUGHING,

    /** A check, or something else that must not be missed. */
    ALERT,

    /** Has seen a trap. */
    SNEAKY,
    WORRIED,

    /** That hurt a little. */
    WINCING,
    SHOCKED,
    SAD,

    /** Puts a wing around somebody. */
    COMFORTING,
    CELEBRATING,
    WAVING,

    /** One brow goes up. He would like to hear the reason. */
    SKEPTICAL,

    /** Holds his breath, because something is at stake. */
    BREATHLESS,

    /** That was close: he wipes his forehead. */
    RELIEVED,

    /** Rubs his wings, because somebody is about to have a problem. */
    GLEEFUL,

    /** It has been a long time since anybody moved. */
    YAWNING,
    ASLEEP;

    /** Not much moves, so that it need not be drawn as often. */
    internal val isQuiet: Boolean get() = this == WATCHING || this == ASLEEP || this == PROUD || this == SAD || this == SKEPTICAL

    /** Nobody could keep that to himself. */
    val isStrong: Boolean get() = when (this) {
        DELIGHTED, PROUD, LAUGHING, ALERT, WINCING, SHOCKED, CELEBRATING, BREATHLESS, RELIEVED, GLEEFUL, YAWNING -> true
        else -> false
    }

    /** How long it lasts if another one follows, in seconds. */
    internal val lasting: Float get() = when (this) {
        SHOCKED, WINCING -> 1.7f
        LAUGHING, RELIEVED -> 2.3f
        YAWNING -> 3.6f
        else -> 2.8f
    }
}

/** Everything about him that can move. Angles are in degrees, lengths in the units he is drawn in, 120 for his whole height. */
internal class Pose {
    /** How high he is off the ground. */
    var lift = 0f

    /** Above 0 he is stretched, below 0 squeezed. */
    var stretch = 0f

    /** Of the whole body, to the right. */
    var lean = 0f

    /** Of the head alone. */
    var tilt = 0f

    /** The face turns to the left or right, from -1 to 1. */
    var turn = 0f

    /** The head goes down. */
    var nod = 0f
    var openLeft = 1f
    var openRight = 1f

    /** Raises the lower lids, from 0 to 1. */
    var smile = 0f
    var pupil = 1f
    var lookX = 0f
    var lookY = 0f
    var browLeft = 0f
    var browRight = 0f

    /** Above 0 the brows are worried, below 0 determined. */
    var frown = 0f
    var beak = 0f

    /** 0 hangs down, 90 points sideways, 150 up, and -70 is held before the chest. */
    var wingLeft = 0f
    var wingRight = 0f

    /** The ears: 1 upright, -1 hanging. */
    var tufts = 0f
    var blush = 0f

    /** How far the cap has jumped off his head. */
    var cap = 0f
    var tassel = 0f

    fun clear() = write(FloatArray(SIZE).also { it[OPEN_LEFT] = 1f; it[OPEN_RIGHT] = 1f; it[PUPIL] = 1f })

    fun read(): FloatArray = floatArrayOf(
        lift, stretch, lean, tilt, turn, nod, openLeft, openRight, smile, pupil, lookX, lookY, browLeft, browRight, frown, beak, wingLeft, wingRight, tufts, blush, cap, tassel,
    )

    fun write(values: FloatArray) {
        lift = values[0]; stretch = values[1]; lean = values[2]; tilt = values[3]; turn = values[4]; nod = values[5]
        openLeft = values[OPEN_LEFT]; openRight = values[OPEN_RIGHT]; smile = values[8]; pupil = values[PUPIL]
        lookX = values[10]; lookY = values[11]; browLeft = values[12]; browRight = values[13]; frown = values[14]; beak = values[BEAK]
        wingLeft = values[16]; wingRight = values[17]; tufts = values[18]; blush = values[19]; cap = values[20]; tassel = values[21]
    }

    companion object {
        const val SIZE = 22
        const val OPEN_LEFT = 6
        const val OPEN_RIGHT = 7
        const val PUPIL = 9
        const val BEAK = 15
        const val TASSEL = 21
        const val TILT = 3
        const val TURN = 4
        const val LEAN = 2
    }
}

private fun wave(t: Float, seconds: Float, phase: Float = 0f): Float = sin((t / seconds + phase) * 2 * PI).toFloat()

/** Goes up once and comes down again, beginning [from] seconds after the start and lasting [seconds]. */
private fun hop(t: Float, seconds: Float, from: Float = 0f): Float = ((t - from) / seconds).let { if (it in 0f..1f) sin(it * PI).toFloat() else 0f }

/** 1 at the beginning, and soon nothing. */
private fun fading(t: Float, seconds: Float): Float = exp(-t / seconds)

/**
 * Where everything should be [t] seconds after the mood has begun. The joints follow with springs, so this may jump.
 *
 * @param gaze where to look, from -1 to 1 in both directions.
 */
internal fun Mood.aim(t: Float, gaze: Offset, pose: Pose) = with(pose) {
    clear()
    lookX = gaze.x
    lookY = gaze.y
    turn = gaze.x * 0.5f
    // Everybody breathes.
    stretch = 0.012f * wave(t, 3.4f)
    when (this@aim) {
        Mood.WATCHING -> {
            // Now and then he shifts his weight or looks at whoever is playing.
            val rest = (t / 9f).let { it - it.toInt() }
            tilt = 5f * wave(t, 11f) + if (rest > 0.8f) 7f else 0f
            if (rest in 0.55f..0.64f) { lookX = 0f; lookY = 0.1f; turn = 0f; browLeft = 1.5f; browRight = 1.5f }
            wingLeft = 3f; wingRight = 3f
        }
        Mood.THINKING -> {
            tilt = 9f + 3f * wave(t, 4f)
            lookX = 0.55f + 0.25f * wave(t, 2.8f); lookY = -0.75f
            browLeft = 3f; browRight = 1f; frown = -4f
            openLeft = 0.8f; openRight = 0.92f
            // A wing at the chin.
            wingRight = -84f + 5f * wave(t, 1.1f)
            nod = 1f
        }
        Mood.CURIOUS -> {
            tilt = -20f + 3f * wave(t, 3f) + 8f * fading(t, 0.25f)
            openLeft = 1.05f; openRight = 1.15f; pupil = 1.2f
            browRight = 5f; browLeft = 1f; tufts = 0.6f
            lean = -3f; nod = 2f
        }
        Mood.SPEAKING -> {
            tilt = 4f * wave(t, 2.6f)
            nod = 1.2f * abs(wave(t, 1.7f))
            wingRight = 42f + 20f * wave(t, 1.5f); wingLeft = 12f + 8f * wave(t, 1.9f, 0.3f)
            browLeft = 2f + 1.5f * wave(t, 1.3f); browRight = 2f + 1.5f * wave(t, 1.3f)
        }
        Mood.POINTING -> {
            wingLeft = 104f + 7f * wave(t, 0.9f)
            lean = -5f; tilt = -6f
            turn = -0.5f + gaze.x * 0.5f
            browLeft = 3f; browRight = 3f; tufts = 0.4f; smile = 0.15f
        }
        Mood.PLEASED -> {
            // Nods twice.
            nod = 5f * (hop(t, 0.35f) + hop(t, 0.35f, 0.45f)) + 0.8f * abs(wave(t, 2.8f))
            smile = 0.62f; blush = 0.5f; browLeft = 2f; browRight = 2f; tufts = 0.4f
            wingLeft = 10f; wingRight = 10f; tilt = 4f * wave(t, 3f)
        }
        Mood.DELIGHTED -> {
            val jump = hop(t % 1.3f, 0.5f) * if (t < 3.9f) 1f else 0.25f
            lift = 15f * jump; stretch = 0.10f * jump - 0.06f * hop(t % 1.3f, 0.2f, 0.52f)
            smile = 1f; openLeft = 0.04f; openRight = 0.04f; blush = 1f; tufts = 1f; beak = 0.8f
            wingLeft = 70f + 55f * abs(wave(t, 0.42f)); wingRight = 70f + 55f * abs(wave(t, 0.42f))
            cap = 5f * jump
        }
        Mood.PROUD -> {
            stretch = 0.06f + 0.012f * wave(t, 3f); openLeft = 0.03f; openRight = 0.03f; smile = 1f; blush = 0.7f
            nod = -4f; tilt = 3f * wave(t, 4f); wingLeft = 24f; wingRight = 24f; tufts = 0.5f
        }
        Mood.LAUGHING -> {
            val shake = fading(t, 2.2f)
            lift = 2.5f * abs(wave(t, 0.26f)) * shake; stretch = 0.05f * wave(t, 0.26f) * shake
            openLeft = 0.04f; openRight = 0.04f; smile = 1f; blush = 0.9f; beak = 0.35f + 0.6f * abs(wave(t, 0.26f)) * shake
            tilt = 7f * wave(t, 1.1f) * shake; wingLeft = 40f * shake; wingRight = 100f * shake + 6f; nod = -2f
        }
        Mood.ALERT -> {
            lift = 7f * hop(t, 0.3f); stretch = 0.08f
            openLeft = 1.2f; openRight = 1.2f; pupil = 0.8f; tufts = 1f; browLeft = 5f; browRight = 5f
            wingLeft = 34f + 6f * wave(t, 0.5f); wingRight = 34f + 6f * wave(t, 0.5f)
            nod = 2.5f; lean = 1.5f * wave(t, 0.7f) * fading(t, 1.5f)
        }
        Mood.SNEAKY -> {
            openLeft = 0.5f; openRight = 0.5f; frown = -13f; browLeft = -2f; browRight = -2f
            lookX = 0.8f * wave(t, 3.2f).let { if (abs(it) > 0.3f) if (it > 0) 1f else -1f else it / 0.3f }; lookY = 0.1f
            nod = 4f; stretch = -0.05f; smile = 0.25f
            wingLeft = 26f + 5f * wave(t, 0.8f); wingRight = 26f + 5f * wave(t, 0.8f, 0.5f); tufts = -0.2f
        }
        Mood.WORRIED -> {
            frown = 15f; browLeft = 2f; browRight = 2f; pupil = 0.8f; openLeft = 1.05f; openRight = 1.05f
            tilt = 4f * wave(t, 1.6f); tufts = -0.6f; stretch = -0.03f + 0.01f * wave(t, 1.2f)
            // Wrings his wings.
            wingLeft = -66f + 5f * wave(t, 0.5f); wingRight = -66f + 5f * wave(t, 0.5f, 0.5f)
        }
        Mood.WINCING -> {
            val pain = fading(t, 1.6f)
            openLeft = 0.05f; openRight = 0.72f - 0.2f * pain; smile = 0.3f; frown = 8f
            turn = 0.7f; tilt = 12f * pain + 5f; lean = 5f * pain; stretch = -0.07f * pain; tufts = -0.7f; beak = 0.25f
            wingLeft = 88f * pain + 12f
        }
        Mood.SHOCKED -> {
            lift = 13f * hop(t, 0.34f); stretch = 0.12f * fading(t, 0.9f) + 0.02f
            openLeft = 1.32f; openRight = 1.32f; pupil = 0.5f; tufts = 1f; browLeft = 7f; browRight = 7f; frown = 7f
            beak = 1f; cap = 13f * hop(t, 0.5f)
            wingLeft = 95f * fading(t, 1.6f) + 40f; wingRight = 95f * fading(t, 1.6f) + 40f
            lean = 2.5f * wave(t, 0.12f) * fading(t, 0.6f)
        }
        Mood.SAD -> {
            openLeft = 0.55f; openRight = 0.55f; frown = 17f; tufts = -1f; nod = 6f; stretch = -0.05f + 0.012f * wave(t, 4.2f)
            lookX = 0f; lookY = 0.7f; tilt = 6f + 2f * wave(t, 5f); turn = 0f
        }
        Mood.COMFORTING -> {
            smile = 0.4f; frown = 7f; tilt = -9f + 3f * wave(t, 3.2f); blush = 0.45f; nod = 2f
            wingLeft = 62f + 9f * wave(t, 1.8f); wingRight = 62f + 9f * wave(t, 1.8f, 0.5f)
        }
        Mood.CELEBRATING -> {
            val jump = hop(t % 0.8f, 0.55f)
            lift = 17f * jump; stretch = 0.10f * jump; lean = 7f * wave(t, 1.6f)
            smile = 1f; openLeft = 0.04f; openRight = 0.04f; beak = 0.9f; blush = 1f; tufts = 1f
            wingLeft = 142f + 12f * wave(t, 0.4f); wingRight = 142f + 12f * wave(t, 0.4f, 0.5f)
            // Up it goes, as caps do on such days.
            cap = 34f * hop(t % 2.4f, 0.9f, 0.2f)
        }
        Mood.WAVING -> {
            wingRight = 118f + 22f * wave(t, 0.55f) * if (t < 2.8f) 1f else 0.2f
            smile = 0.6f; blush = 0.4f; tilt = 8f * wave(t, 1.1f) * fading(t, 3f) + 3f; tufts = 0.5f; browLeft = 3f; browRight = 3f
            lookX = 0f; lookY = 0f; turn = 0f; lift = 4f * hop(t, 0.4f)
        }
        Mood.SKEPTICAL -> {
            browLeft = 7f; browRight = -2.5f; frown = -7f
            openLeft = 1.12f; openRight = 0.6f; pupil = 0.9f
            tilt = -11f + 2f * wave(t, 5f); lean = 3f; turn = gaze.x * 0.5f + 0.25f; nod = 1f; tufts = 0.2f
            // Folds his wings.
            wingLeft = -62f; wingRight = -62f
        }
        Mood.BREATHLESS -> {
            openLeft = 1.24f; openRight = 1.24f; pupil = 0.72f; browLeft = 6f; browRight = 6f; frown = 5f
            stretch = 0.09f; tufts = 0.9f; blush = 0.35f + 0.5f * (t / 2.5f).coerceAtMost(1f); lean = 0.9f * wave(t, 0.17f)
            // Both wings at the beak, so that no sound gets out.
            wingLeft = -92f; wingRight = -92f; nod = 1f
        }
        Mood.RELIEVED -> {
            val wipe = hop(t, 1.2f)
            wingRight = 14f + 128f * wipe; wingLeft = 10f
            tilt = 9f * wipe; openLeft = if (t < 1.1f) 0.05f else 0.85f; openRight = openLeft; smile = 0.55f
            frown = 9f * (1f - (t / 1.6f).coerceAtMost(1f)); beak = 0.55f * hop(t, 0.9f, 0.9f)
            // And breathes out.
            stretch = 0.05f * wipe - 0.07f * hop(t, 1f, 1f); tufts = -0.3f + 0.6f * (t / 1.6f).coerceAtMost(1f); blush = 0.3f
        }
        Mood.GLEEFUL -> {
            wingLeft = -74f + 13f * wave(t, 0.3f); wingRight = -74f - 13f * wave(t, 0.3f)
            openLeft = 0.72f; openRight = 0.72f; frown = -9f; smile = 0.75f; blush = 0.7f; tufts = 0.7f; browLeft = 3f; browRight = 3f
            lift = 2.5f * abs(wave(t, 0.6f)); tilt = 5f * wave(t, 1.2f); nod = 3f; beak = 0.2f
        }
        Mood.YAWNING -> {
            val yawn = hop(t, 2.4f, 0.4f)
            beak = 1.2f * yawn; openLeft = if (yawn > 0.3f) 0.05f else 0.62f; openRight = openLeft; nod = 2f - 6f * yawn; stretch = 0.09f * yawn - 0.03f
            wingRight = 8f - 96f * yawn; wingLeft = 8f + 60f * yawn; tufts = -0.6f; tilt = 7f + 3f * wave(t, 4f); browLeft = 4f * yawn; browRight = 4f * yawn
        }
        Mood.ASLEEP -> {
            openLeft = 0f; openRight = 0f; nod = 6f + 1.6f * wave(t, 4.4f); stretch = -0.04f + 0.03f * wave(t, 4.4f)
            tilt = 9f; tufts = -0.7f; beak = 0.12f + 0.1f * wave(t, 4.4f); cap = 0f; lookX = 0f; turn = 0f
        }
    }
}
