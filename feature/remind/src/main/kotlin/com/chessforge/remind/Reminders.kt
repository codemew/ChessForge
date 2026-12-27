package com.chessforge.remind

import android.app.Notification
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.app.job.JobInfo
import android.app.job.JobScheduler
import android.content.ComponentName
import android.content.ContentResolver
import android.content.Context
import android.media.AudioAttributes
import android.net.Uri
import androidx.core.app.NotificationCompat
import androidx.core.content.edit
import com.chessforge.data.SettingsRepository
import com.chessforge.design.Mood
import com.chessforge.design.portrait
import com.chessforge.player.ReminderMode
import com.chessforge.player.isLastReminder
import com.chessforge.player.isStillTimely
import com.chessforge.player.nextReminder
import com.chessforge.player.usualTime
import java.time.Duration
import java.time.Instant
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.ZoneId
import kotlin.random.Random
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

/** What is waiting for the player. A reminder only says what is true. */
data class OnTheTable(
    /** Against whom a game has been begun, or null. */
    val opponent: String? = null,
    val exercises: Int = 0,
    val lessons: Int = 0,
    /** On how many days in a row the player has played, up to the last one they were there. */
    val days: Int = 0,
)

/** Implemented by the application, so that Android can remind the player while the app is closed. */
interface ReminderOwner {
    val reminders: Reminders
}

/**
 * Reminds the player of playing with a pun from Professor Hoot, if they want that. When, and how seldom, is up to [nextReminder].
 * Everything is worked out and kept on this device.
 */
class Reminders(
    private val context: Context,
    private val settings: SettingsRepository,
    private val waiting: suspend () -> OnTheTable,
    /** When the player has played. */
    private val played: suspend () -> List<LocalDateTime>,
    private val clock: () -> Long,
    private val zone: () -> ZoneId = ZoneId::systemDefault,
) {
    private val memory = context.getSharedPreferences("reminders", Context.MODE_PRIVATE)
    private val notifications = context.getSystemService(NotificationManager::class.java)
    private val scheduler = context.getSystemService(JobScheduler::class.java)
    private val planning = Mutex()

    @Volatile private var isOpen = false

    /** Whether Android lets the player see and hear reminders. They can turn them off there as well. */
    val isAllowed: Boolean
        get() = notifications.areNotificationsEnabled() && notifications.getNotificationChannel(CHANNEL)?.importance != NotificationManager.IMPORTANCE_NONE

    /** The player is here, so nobody has to be reminded, and what was ignored is forgotten. */
    fun onOpen() {
        isOpen = true
        notifications.cancel(NOTE)
        memory.edit { putLong(SEEN, clock()).remove(LAST).putInt(IGNORED, 0) }
    }

    suspend fun onLeave() {
        isOpen = false
        memory.edit { putLong(SEEN, clock()) }
        plan()
    }

    /** At what time of day reminders come, as things are now. */
    suspend fun time(): LocalTime = settings.settings.first().reminderTime.time ?: usualTime(played())

    /** Has Android wake the app for the next reminder, or not at all. */
    suspend fun plan() = planning.withLock {
        val next = if (isAllowed) next() else null
        if (next == null) {
            memory.edit { remove(PLANNED) }
            return@withLock scheduler.cancel(JOB)
        }
        val wait = Duration.between(now(), next).toMillis().coerceAtLeast(0)
        memory.edit { putLong(PLANNED, clock() + wait) }
        // Not to the minute: a phone that sleeps may go on sleeping.
        scheduler.schedule(
            JobInfo.Builder(JOB, ComponentName(context, ReminderJob::class.java))
                .setMinimumLatency(wait)
                .setOverrideDeadline(wait + Duration.ofMinutes(30).toMillis())
                .setPersisted(true)
                .build(),
        )
    }

    private suspend fun next(): LocalDateTime? {
        val mode = settings.settings.first().reminders
        if (mode == ReminderMode.OFF) return null
        return nextReminder(mode, time(), moment(SEEN) ?: now(), moment(LAST), memory.getInt(IGNORED, 0), now())
    }

    /** Called when the time has come, as far as Android is concerned. */
    suspend fun remind() {
        val planned = moment(PLANNED)
        val mode = settings.settings.first().reminders
        if (!isOpen && isAllowed && mode != ReminderMode.OFF && planned != null && isStillTimely(planned, now())) show(mode)
        plan()
    }

    private suspend fun show(mode: ReminderMode) {
        val ignored = memory.getInt(IGNORED, 0)
        val count = memory.getInt(COUNT, 0)
        val (pun, truth) = words(count, isLastReminder(mode, ignored), waiting(), now().hour)
        notifications.createNotificationChannel(channel())
        notifications.notify(NOTE, note(pun, truth))
        memory.edit { putLong(LAST, clock()).putInt(IGNORED, ignored + 1).putInt(COUNT, count + 1) }
    }

    private fun note(pun: String, truth: String): Notification {
        val open = checkNotNull(context.packageManager.getLaunchIntentForPackage(context.packageName))
        return NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.remind_owl)
            .setLargeIcon(portrait(context, Mood.WAVING, context.resources.getDimensionPixelSize(android.R.dimen.notification_large_icon_width)))
            .setColor(VIOLET)
            .setContentTitle(pun)
            .setContentText(truth)
            .setContentIntent(PendingIntent.getActivity(context, 0, open, PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT))
            .setCategory(NotificationCompat.CATEGORY_REMINDER)
            .setAutoCancel(true)
            // By the next morning it is old news.
            .setTimeoutAfter(Duration.ofHours(8).toMillis())
            .build()
    }

    /** A tune, but no buzzing, no light, no number on the icon, and nothing that covers what the player is doing. */
    private fun channel() = NotificationChannel(CHANNEL, context.getString(R.string.remind_channel), NotificationManager.IMPORTANCE_DEFAULT).apply {
        description = context.getString(R.string.remind_channel_detail)
        setSound(tune(context), SOUND)
        enableVibration(false)
        enableLights(false)
        setShowBadge(false)
    }

    /** A pun that has not been used for a long time, and something true below it. */
    internal fun words(count: Int, isLast: Boolean, waiting: OnTheTable, hour: Int): Pair<String, String> {
        val resources = context.resources
        if (isLast) return resources.getStringArray(R.array.remind_puns_last).let { it[count % it.size] } to resources.getString(R.string.remind_last_detail)
        val any = resources.getStringArray(R.array.remind_puns).toList()
        val now = when {
            hour < 12 -> resources.getStringArray(R.array.remind_puns_morning).toList()
            hour >= 18 -> resources.getStringArray(R.array.remind_puns_evening).toList()
            else -> emptyList()
        }
        // Every fourth one belongs to the time of day.
        val pun = if (count % 4 == 3 && now.isNotEmpty()) now[count / 4 % now.size] else any.shuffled(Random(count / any.size))[count % any.size]
        val truths = listOfNotNull(
            waiting.opponent?.let { resources.getString(R.string.remind_unfinished, it) },
            waiting.days.takeIf { it >= 2 }?.let { resources.getQuantityString(R.plurals.remind_days, it, it) },
            waiting.exercises.takeIf { it > 0 }?.let { resources.getQuantityString(R.plurals.remind_exercises, it, it) },
            waiting.lessons.takeIf { it > 0 }?.let { resources.getQuantityString(R.plurals.remind_lessons, it, it) },
        )
        return pun to (truths.getOrNull(count % truths.size.coerceAtLeast(1)) ?: resources.getString(R.string.remind_plain))
    }

    private fun now(): LocalDateTime = LocalDateTime.ofInstant(Instant.ofEpochMilli(clock()), zone())
    private fun moment(key: String): LocalDateTime? = memory.getLong(key, 0).takeIf { it > 0 }?.let { LocalDateTime.ofInstant(Instant.ofEpochMilli(it), zone()) }

    companion object {
        /** [com.chessforge.update] has 1 and 2. */
        internal const val JOB = 3
        internal const val NOTE = 1

        /** Android never changes the sound of a channel, so another tune needs another name here. */
        internal const val CHANNEL = "reminders-1"
        private const val SEEN = "seen"
        private const val LAST = "last"
        private const val IGNORED = "ignored"
        private const val COUNT = "count"
        private const val PLANNED = "planned"
        private const val VIOLET = 0xFF6C4DE6.toInt()

        /** Follows the volume for notifications, and is silent whenever they are. */
        internal val SOUND: AudioAttributes = AudioAttributes.Builder().setUsage(AudioAttributes.USAGE_NOTIFICATION).setContentType(AudioAttributes.CONTENT_TYPE_SONIFICATION).build()

        /** ChessForge's own tune; `tools/sounds.py` composes it. By name, as numbers change from one version to the next. */
        internal fun tune(context: Context): Uri = Uri.Builder().scheme(ContentResolver.SCHEME_ANDROID_RESOURCE).authority(context.packageName)
            .appendPath("raw").appendPath(context.resources.getResourceEntryName(R.raw.hoot_tune)).build()
    }
}
