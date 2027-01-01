package com.chessforge.design

import android.graphics.Bitmap
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.SemanticsMatcher
import androidx.compose.ui.test.assert
import androidx.compose.ui.test.captureToImage
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onRoot
import androidx.compose.ui.text.rememberTextMeasurer
import androidx.compose.ui.unit.dp
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import kotlin.math.abs
import kotlin.random.Random
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(qualifiers = "w1400dp-h1900dp-port-mdpi")
class HootTest {

    @get:Rule val compose = createComposeRule()

    private fun rig(mood: Mood, seconds: Float, gaze: Offset = Offset.Zero) = Rig(Mood.WATCHING, Random(1)).also { rig ->
        rig.begin(mood)
        repeat((seconds * 60).toInt()) { rig.advance(1 / 60f, gaze, isTalking = false) }
    }

    /** For someone to look at: every mood at several moments. */
    @OptIn(ExperimentalLayoutApi::class)
    @Test
    fun `every mood can be drawn`() {
        compose.setContent {
            ChessForgeTheme {
                FlowRow(Modifier.fillMaxSize().background(MaterialTheme.colorScheme.background).padding(8.dp), Arrangement.spacedBy(4.dp), Arrangement.spacedBy(4.dp)) {
                    for (mood in Mood.entries) Column {
                        Text(mood.name, color = MaterialTheme.colorScheme.onBackground)
                        Row {
                            for (time in listOf(0.25f, 0.6f, 2.35f)) {
                                val rig = rig(mood, time)
                                val measurer = rememberTextMeasurer()
                                val ink = MaterialTheme.colorScheme.primary
                                Canvas(Modifier.size(150.dp, 182.dp)) { with(HootArtist()) { draw(rig.pose, mood, rig.time, measurer, ink) } }
                            }
                        }
                    }
                }
            }
        }
        val picture = compose.onRoot().captureToImage().asAndroidBitmap()
        File("build/hoot.png").apply { parentFile?.mkdirs() }.outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }

    @Test
    fun `no mood looks like another`() {
        val poses = Mood.entries.associateWith { Rig(it, Random(1)).apply { settle() }.pose.read() }
        for ((mood, pose) in poses) for ((other, its) in poses) if (mood != other) {
            assertWithMessage("$mood and $other").that(pose.zip(its) { a, b -> abs(a - b) }.sum()).isGreaterThan(5f)
        }
    }

    @Test
    fun `he is never quite still, and never leaves his place`() {
        for (mood in Mood.entries) {
            val rig = Rig(mood, Random(1))
            var last = rig.pose.read()
            var moved = 0f
            var isBroken = false
            repeat(60 * 20) {
                rig.advance(1 / 60f, Offset.Zero, isTalking = false)
                val now = rig.pose.read()
                moved += now.zip(last) { a, b -> abs(a - b) }.sum()
                isBroken = isBroken || now.any { it.isNaN() || abs(it) > 260f } || rig.pose.lift !in -8f..30f || abs(rig.pose.lean) > 20f || abs(rig.pose.tilt) > 40f
                last = now
            }
            assertWithMessage(mood.name).that(moved).isGreaterThan(20f)
            assertWithMessage(mood.name).that(isBroken).isFalse()
        }
    }

    @Test
    fun `one mood flows into the next`() {
        for (from in Mood.entries) for (to in Mood.entries) {
            val rig = Rig(from, Random(1))
            repeat(40) { rig.advance(1 / 60f, Offset.Zero, isTalking = false) }
            val before = rig.pose.read()
            rig.begin(to)
            rig.advance(1 / 60f, Offset.Zero, isTalking = false)
            val after = rig.pose.read()
            // No wing jumps by more than a few degrees from one picture to the next.
            assertWithMessage("$from to $to").that(abs(after[16] - before[16])).isLessThan(14f)
            assertWithMessage("$from to $to").that(abs(after[17] - before[17])).isLessThan(14f)
        }
    }

    @Test
    fun `he rests between breaths, and not in the middle of a movement`() {
        val calm = Rig(Mood.WATCHING, Random(1))
        val rests = (1..1200).map { calm.advance(1 / 60f, Offset.Zero, isTalking = false); calm.restMillis }
        assertThat(rests.first()).isEqualTo(0)
        // Most of the time there is nothing to hurry for, but every blink is drawn in full.
        assertThat(rests.count { it > 0 } / 1200f).isGreaterThan(0.7f)
        assertThat(rests.drop(120).count { it == 0L }).isGreaterThan(10)
        for (mood in listOf(Mood.CELEBRATING, Mood.LAUGHING, Mood.THINKING)) assertThat(rig(mood, 2f).restMillis).isEqualTo(0)
    }

    @Test
    fun `one act follows the other, and the last one stays`() {
        val rig = Rig(Mood.WATCHING, Random(1))
        rig.begin(listOf(Mood.SHOCKED, Mood.LAUGHING, Mood.COMFORTING))
        val seen = (1..600).map { rig.advance(1 / 60f, Offset.Zero, isTalking = false); rig.mood }
        assertThat(seen.distinct()).containsExactly(Mood.SHOCKED, Mood.LAUGHING, Mood.COMFORTING).inOrder()
        assertThat(seen.last()).isEqualTo(Mood.COMFORTING)
    }

    @Test
    fun `a second thought changes how he ends, and not how he began`() {
        fun Rig.moods(seconds: Int) = (1..seconds * 60).map { advance(1 / 60f, Offset.Zero, isTalking = false); mood }.distinct()
        val early = Rig(Mood.WATCHING, Random(1)).apply { begin(listOf(Mood.RELIEVED, Mood.WATCHING)); moods(1) }
        val time = early.time
        early.goOnWith(listOf(Mood.RELIEVED, Mood.PROUD))
        assertThat(early.time).isEqualTo(time)
        assertThat(early.moods(5)).containsExactly(Mood.RELIEVED, Mood.PROUD).inOrder()
        // Even when the beginning is long over.
        val late = Rig(Mood.WATCHING, Random(1)).apply { begin(listOf(Mood.RELIEVED, Mood.WATCHING)); moods(8) }
        late.goOnWith(listOf(Mood.RELIEVED, Mood.PROUD))
        assertThat(late.moods(5)).containsExactly(Mood.PROUD)
        // Something altogether different begins at once.
        late.goOnWith(listOf(Mood.WINCING, Mood.WATCHING))
        assertThat(late.mood).isEqualTo(Mood.WINCING)
    }

    @Test
    fun `he looks at what happens, blinks, and talks`() {
        val left = rig(Mood.WATCHING, 1f, Offset(-0.9f, 0f))
        val right = rig(Mood.WATCHING, 1f, Offset(0.9f, 0f))
        assertThat(left.pose.lookX).isLessThan(-0.5f)
        assertThat(right.pose.lookX).isGreaterThan(0.5f)

        val rig = Rig(Mood.WATCHING, Random(1))
        val lids = (1..600).map { rig.advance(1 / 60f, Offset.Zero, isTalking = false); rig.pose.openLeft }
        assertThat(lids.min()).isLessThan(0.3f)
        assertThat(lids.max()).isGreaterThan(0.9f)

        val beaks = (1..120).map { rig.advance(1 / 60f, Offset.Zero, isTalking = true); rig.pose.beak }
        assertThat(beaks.max() - beaks.min()).isGreaterThan(0.3f)
    }

    @Test
    fun `changes of mood are seen, and tests need not wait for him`() {
        var mood by mutableStateOf(Mood.WATCHING)
        val gaze = Gaze().apply { point = Offset(500f, 300f) }
        compose.setContent { ChessForgeTheme { CompositionLocalProvider(LocalGaze provides gaze) { Hoot(listOf(mood), 120.dp) } } }
        val calm = compose.onNodeWithTag("hoot").captureToImage().asAndroidBitmap()
        mood = Mood.SHOCKED
        compose.waitForIdle()
        compose.onNodeWithTag("hoot").assert(SemanticsMatcher.expectValue(MoodKey, Mood.SHOCKED))
        val shocked = compose.onNodeWithTag("hoot").captureToImage().asAndroidBitmap()
        assertThat(shocked.sameAs(calm)).isFalse()
    }

    /** How often he is drawn in each minute on a screen with 120 pictures a second, if nothing new happens. */
    private fun picturesPerMinute(mood: Mood, minutes: Int, seed: Int): List<Int> {
        val rig = Rig(Mood.WATCHING, Random(seed)).apply { begin(mood) }
        return List(minutes) {
            var passed = 0f
            var pictures = 0
            while (passed < 60f) {
                val rest = rig.restMillis
                rig.rested(rest)
                val seconds = rest / 1000f + 1 / 120f
                passed += seconds
                pictures++
                rig.advance(if (rest > Rig.SHORT_REST) 0.016f else seconds, Offset.Zero, isTalking = false)
            }
            pictures
        }
    }

    @Test
    fun `while somebody thinks for minutes, he only moves to blink, whatever he felt before`() {
        for (mood in Mood.entries) {
            // He blinks at random, so one try says little.
            val tries = List(40) { seed -> picturesPerMinute(mood, 3, seed) }
            assertWithMessage("$mood at first").that(tries.map { it[0] }.average()).isAtLeast(400.0)
            assertWithMessage("$mood in the end").that(tries.map { it[2] }.average()).isAtMost(800.0)
        }
    }

    @Test
    fun `he goes on where he was after a rest, without a jump`() {
        val rig = rig(Mood.WATCHING, 90f)
        repeat(200) {
            val before = rig.pose.read()
            val rest = rig.restMillis
            rig.rested(rest)
            rig.advance(if (rest > Rig.SHORT_REST) 0.016f else rest / 1000f + 1 / 120f, Offset.Zero, isTalking = false)
            val after = rig.pose.read()
            for (joint in 0 until Pose.SIZE) if (joint != Pose.OPEN_LEFT && joint != Pose.OPEN_RIGHT) assertThat(after[joint]).isWithin(3f).of(before[joint])
        }
    }
}
