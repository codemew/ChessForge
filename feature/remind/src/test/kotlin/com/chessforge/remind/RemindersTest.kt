package com.chessforge.remind

import android.app.Notification
import android.app.NotificationManager
import android.app.job.JobScheduler
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.content.pm.ActivityInfo
import android.graphics.Bitmap
import android.media.AudioAttributes
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.chessforge.data.Settings
import com.chessforge.data.SettingsRepository
import com.chessforge.design.Mood
import com.chessforge.design.portrait
import com.chessforge.player.ReminderMode
import com.chessforge.player.ReminderTime
import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.io.File
import java.time.LocalDateTime
import java.time.ZoneOffset
import kotlinx.coroutines.runBlocking
import org.junit.Before
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.Shadows.shadowOf
import org.robolectric.annotation.GraphicsMode

@RunWith(AndroidJUnit4::class)
@GraphicsMode(GraphicsMode.Mode.NATIVE)
class RemindersTest {

    private val context = ApplicationProvider.getApplicationContext<Context>()
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val scheduler = context.getSystemService(JobScheduler::class.java)
    private val settings = SettingsRepository(context)
    private var now = LocalDateTime.of(2026, 3, 2, 20, 0)
    private var waiting = OnTheTable()
    private val reminders = Reminders(context, settings, { waiting }, { emptyList() }, { now.toInstant(ZoneOffset.UTC).toEpochMilli() }, { ZoneOffset.UTC })

    @Before
    fun setUp() {
        shadowOf(notifications).setNotificationsEnabled(true)
        runBlocking { settings.update { Settings() } }
        // The app has a first page to open.
        val main = ActivityInfo().apply { packageName = context.packageName; name = "Main" }
        shadowOf(context.packageManager).apply {
            addOrUpdateActivity(main)
            addIntentFilterForActivity(android.content.ComponentName(context, "Main"), IntentFilter(Intent.ACTION_MAIN).apply { addCategory(Intent.CATEGORY_LAUNCHER) })
        }
    }

    private fun want(mode: ReminderMode, time: ReminderTime = ReminderTime.AFTERNOON) = runBlocking { settings.update { it.copy(reminders = mode, reminderTime = time) } }
    private val shown: Notification? get() = shadowOf(notifications).allNotifications.singleOrNull()

    /** When Android would wake the app next. */
    private val planned: LocalDateTime? get() = scheduler.getPendingJob(Reminders.JOB)?.let { now.plusSeconds(it.minLatencyMillis / 1000) }

    private fun visit() = runBlocking { reminders.onOpen(); reminders.onLeave() }

    /** Lets Android wake the app at the planned time, or [late] by some minutes. */
    private fun sleep(late: Long = 0) = runBlocking {
        now = planned!!.plusMinutes(late)
        reminders.remind()
    }

    @Test
    fun `nobody is reminded who has not asked for it`() {
        visit()
        assertThat(planned).isNull()
        want(ReminderMode.DAILY)
        visit()
        assertThat(planned).isEqualTo(LocalDateTime.of(2026, 3, 3, 17, 0))
        // Changing one's mind is enough.
        want(ReminderMode.OFF)
        runBlocking { reminders.plan() }
        assertThat(planned).isNull()
    }

    @Test
    fun `a reminder comes with its own tune, and without a fuss`() {
        want(ReminderMode.DAILY)
        waiting = OnTheTable(opponent = "Clover")
        visit()
        sleep()
        val note = shown!!
        assertThat(note.extras.getString(Notification.EXTRA_TITLE)).isNotEmpty()
        assertThat(note.extras.getString(Notification.EXTRA_TEXT)).isEqualTo("Your game against Clover is still on the table.")
        assertThat(note.contentIntent).isNotNull()
        assertThat(note.timeoutAfter).isGreaterThan(0)
        val channel = notifications.getNotificationChannel(note.channelId)
        assertThat("${channel.sound}").isEqualTo("android.resource://${context.packageName}/raw/hoot_tune")
        assertThat(channel.audioAttributes.usage).isEqualTo(AudioAttributes.USAGE_NOTIFICATION)
        assertThat(channel.importance).isEqualTo(NotificationManager.IMPORTANCE_DEFAULT)
        assertThat(channel.shouldVibrate()).isFalse()
        assertThat(channel.canShowBadge()).isFalse()
    }

    @Test
    fun `whoever does not come hears less and less, and is told when it is over`() {
        want(ReminderMode.NOW_AND_THEN)
        visit()
        val days = mutableListOf<Int>()
        val words = mutableListOf<String>()
        while (planned != null) {
            sleep()
            days += now.dayOfYear
            words += shown!!.extras.getString(Notification.EXTRA_TITLE)!!
        }
        val first = LocalDateTime.of(2026, 3, 2, 0, 0).dayOfYear
        assertThat(days.map { it - first }).containsExactly(2, 6, 13, 27).inOrder()
        assertThat(words).containsNoDuplicates()
        assertThat(shown!!.extras.getString(Notification.EXTRA_TEXT)).isEqualTo("No more reminders until you come back.")
        // Coming back takes the note away, and begins it all anew.
        visit()
        assertThat(shown).isNull()
        assertThat(planned).isEqualTo(now.toLocalDate().plusDays(2).atTime(17, 0))
    }

    @Test
    fun `nothing is shown in the middle of the night, or while the app is open`() {
        want(ReminderMode.DAILY)
        visit()
        // The phone has slept until ten.
        sleep(late = 5 * 60)
        assertThat(shown).isNull()
        assertThat(planned).isEqualTo(LocalDateTime.of(2026, 3, 4, 17, 0))
        reminders.onOpen()
        sleep()
        assertThat(shown).isNull()
    }

    @Test
    fun `where Android does not allow it, nothing is even planned`() {
        want(ReminderMode.DAILY)
        shadowOf(notifications).setNotificationsEnabled(false)
        visit()
        assertThat(reminders.isAllowed).isFalse()
        assertThat(planned).isNull()
    }

    @Test
    fun `only what is true is said, and the puns do not repeat themselves`() {
        assertThat(reminders.words(0, false, OnTheTable(), 17).second).isEqualTo("Ten minutes are plenty.")
        assertThat(reminders.words(0, false, OnTheTable(exercises = 1), 17).second).isEqualTo("1 position from your games wants another look.")
        assertThat(reminders.words(1, false, OnTheTable(exercises = 1, lessons = 3), 17).second).isEqualTo("3 lessons are about to slip your mind.")
        // One day is no row.
        assertThat(reminders.words(0, false, OnTheTable(days = 1), 17).second).isEqualTo("Ten minutes are plenty.")
        assertThat(reminders.words(0, false, OnTheTable(days = 4), 17).second).isEqualTo("4 days in a row so far. Keep it going?")
        val size = context.resources.getStringArray(R.array.remind_puns).size
        for (round in 0..2) assertThat((0 until size).map { reminders.words(round * size + it, false, OnTheTable(), 15).first }).containsNoDuplicates()
        val evening = context.resources.getStringArray(R.array.remind_puns_evening).toList()
        assertThat((0 until size).count { reminders.words(it, false, OnTheTable(), 19).first in evening }).isEqualTo(size / 4)
        assertThat((0 until 100).map { reminders.words(it, false, OnTheTable(), 9).first }).containsNoneIn(evening)
    }

    @Test
    fun `every pun fits one line, and Professor Hoot can be seen beside it`() {
        for (list in listOf(R.array.remind_puns, R.array.remind_puns_morning, R.array.remind_puns_evening, R.array.remind_puns_last)) {
            for (pun in context.resources.getStringArray(list)) assertWithMessage("%s", pun).that(pun.length).isAtMost(45)
        }
        val picture = portrait(context, Mood.WAVING, 192)
        val colors = (0 until 192 step 3).flatMap { x -> (0 until 192 step 3).map { y -> picture.getPixel(x, y) } }
        assertThat(colors.count { it ushr 24 > 200 } / colors.size.toDouble()).isIn(com.google.common.collect.Range.closed(0.25, 0.75))
        File("build/portrait.png").outputStream().use { picture.compress(Bitmap.CompressFormat.PNG, 100, it) }
    }
}
