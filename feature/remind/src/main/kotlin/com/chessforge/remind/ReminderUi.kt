package com.chessforge.remind

import android.Manifest.permission.POST_NOTIFICATIONS
import android.content.Context
import android.content.Intent
import android.media.RingtoneManager
import android.os.Build
import android.provider.Settings.ACTION_APP_NOTIFICATION_SETTINGS
import android.provider.Settings.EXTRA_APP_PACKAGE
import android.text.format.DateFormat
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.LifecycleResumeEffect
import com.chessforge.data.Settings
import com.chessforge.design.ChoiceTile
import com.chessforge.design.Mood
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.player.ReminderMode
import com.chessforge.player.ReminderTime
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneId
import java.util.Date

private val ReminderMode.label: Int
    get() = when (this) {
        ReminderMode.OFF -> R.string.remind_off
        ReminderMode.NOW_AND_THEN -> R.string.remind_now_and_then
        ReminderMode.DAILY -> R.string.remind_daily
    }

private val ReminderMode.detail: Int
    get() = when (this) {
        ReminderMode.OFF -> R.string.remind_off_detail
        ReminderMode.NOW_AND_THEN -> R.string.remind_now_and_then_detail
        ReminderMode.DAILY -> R.string.remind_daily_detail
    }

private val ReminderTime.label: Int
    get() = when (this) {
        ReminderTime.USUAL -> R.string.remind_usual
        ReminderTime.MORNING -> R.string.remind_morning
        ReminderTime.NOON -> R.string.remind_noon
        ReminderTime.AFTERNOON -> R.string.remind_afternoon
        ReminderTime.EVENING -> R.string.remind_evening
    }

/** Has Android ask whether the app may show notifications, if it has not been allowed to yet. Says at once how it is where nobody has to be asked. */
@Composable
private fun rememberAsking(isAllowed: () -> Boolean, onAnswer: (Boolean) -> Unit): () -> Unit {
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { onAnswer(it) }
    return { if (Build.VERSION.SDK_INT >= 33 && !isAllowed()) launcher.launch(POST_NOTIFICATIONS) else onAnswer(isAllowed()) }
}

/** The part of the settings about reminders. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderSettings(reminders: Reminders, settings: Settings, onChange: ((Settings) -> Settings) -> Unit, modifier: Modifier = Modifier) {
    val context = LocalContext.current
    val mode = settings.reminders
    var isAllowed by remember { mutableStateOf(reminders.isAllowed) }
    // The player may have been to Android's settings and back.
    LifecycleResumeEffect(reminders) {
        isAllowed = reminders.isAllowed
        onPauseOrDispose {}
    }
    val ask = rememberAsking({ reminders.isAllowed }) { isAllowed = it }
    LaunchedEffect(reminders, mode, settings.reminderTime, isAllowed) { reminders.plan() }

    SectionCard(stringResource(R.string.remind_title), modifier, hoot = listOf(if (mode == ReminderMode.OFF) Mood.ASLEEP else Mood.WAVING, if (mode == ReminderMode.OFF) Mood.ASLEEP else Mood.WATCHING)) {
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            for (each in ReminderMode.entries) ChoiceTile(stringResource(each.label), each == mode, {
                onChange { it.copy(reminders = each, hasAnsweredReminders = true) }
                if (each != ReminderMode.OFF) ask()
            })
        }
        Quiet(stringResource(mode.detail))
        if (mode == ReminderMode.OFF) return@SectionCard
        Quiet(stringResource(R.string.remind_manners))
        Text(stringResource(R.string.remind_when), Modifier.padding(top = 6.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            for (each in ReminderTime.entries) ChoiceTile(stringResource(each.label), each == settings.reminderTime, { onChange { it.copy(reminderTime = each) } })
        }
        val time by produceState(settings.reminderTime.time, reminders, settings.reminderTime) { value = settings.reminderTime.time ?: reminders.time() }
        time?.let { Quiet(stringResource(R.string.remind_at, context.write(it))) }
        if (!isAllowed) {
            Quiet(stringResource(R.string.remind_blocked))
            SecondaryButton(stringResource(R.string.remind_allow), {
                runCatching { context.startActivity(Intent(ACTION_APP_NOTIFICATION_SETTINGS).putExtra(EXTRA_APP_PACKAGE, context.packageName)) }
            })
        }
        SecondaryButton(stringResource(R.string.remind_listen), { context.playTune() })
    }
}

/** As the phone writes times, with or without a.m. and p.m. */
private fun Context.write(time: LocalTime): String =
    DateFormat.getTimeFormat(this).format(Date.from(LocalDate.now().atTime(time).atZone(ZoneId.systemDefault()).toInstant()))

/** As loud as a notification would be. */
private fun Context.playTune() {
    RingtoneManager.getRingtone(this, Reminders.tune(this))?.apply { audioAttributes = Reminders.SOUND }?.play()
}

/** Asks once, on the first page, whether the player wants to be reminded. Whatever they say, it does not ask again. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ReminderQuestion(reminders: Reminders, onChange: ((Settings) -> Settings) -> Unit, modifier: Modifier = Modifier) {
    fun answer(mode: ReminderMode) = onChange { it.copy(reminders = mode, hasAnsweredReminders = true) }
    var wanted by remember { mutableStateOf(ReminderMode.OFF) }
    // Whoever says no to Android has said no.
    val ask = rememberAsking({ reminders.isAllowed }) { answer(if (it) wanted else ReminderMode.OFF) }
    fun choose(mode: ReminderMode) {
        wanted = mode
        ask()
    }
    SectionCard(title = null, modifier) {
        // Professor Hoot himself is on this page already.
        Text(stringResource(R.string.remind_ask), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Quiet(stringResource(R.string.remind_ask_detail))
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            PrimaryButton(stringResource(R.string.remind_ask_yes), { choose(ReminderMode.NOW_AND_THEN) })
            PillButton(stringResource(R.string.remind_ask_daily), { choose(ReminderMode.DAILY) })
            PillButton(stringResource(R.string.remind_ask_no), { answer(ReminderMode.OFF) })
        }
    }
}
