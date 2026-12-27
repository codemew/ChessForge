package com.chessforge.update

import android.content.Intent
import android.net.Uri
import android.provider.Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES
import android.text.format.Formatter
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.selection.toggleable
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.data.Settings
import com.chessforge.data.UpdateMode
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.sound.Switching

interface UpdateActions {
    fun check()
    fun fetchAndInstall()
    fun install()
}

/** What it takes to get an update that has been fetched. */
enum class Arrival {
    /** Nothing: it is installed while the app is put away. */
    BY_ITSELF,

    /** Android wants to be told once that ChessForge may install its updates. */
    AFTER_PERMISSION,

    /** The player installs it, and Android asks each time. */
    WHEN_ASKED;

    companion object {
        fun of(mode: UpdateMode, isQuiet: Boolean, isAllowed: Boolean) = when {
            mode != UpdateMode.AUTOMATIC || !isQuiet -> WHEN_ASKED
            isAllowed -> BY_ITSELF
            else -> AFTER_PERMISSION
        }
    }
}

/** The part of the settings about updates. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun UpdateSettings(
    state: UpdateState,
    installed: String,
    isQuiet: Boolean,
    isAllowed: Boolean,
    settings: Settings,
    onChange: ((Settings) -> Settings) -> Unit,
    actions: UpdateActions,
    modifier: Modifier = Modifier,
) = SectionCard(stringResource(R.string.update_title), modifier, Art.BOX) {
    val arrival = Arrival.of(settings.updates, isQuiet, isAllowed)
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (mode in UpdateMode.entries) {
            ChoiceTile(stringResource(mode.label), mode == settings.updates, { onChange { it.copy(updates = mode) } })
        }
    }
    Quiet(
        stringResource(
            when (settings.updates) {
                UpdateMode.AUTOMATIC -> if (isQuiet) R.string.update_mode_automatic_detail else R.string.update_mode_automatic_asks
                UpdateMode.TELL -> R.string.update_mode_tell_detail
                UpdateMode.OFF -> R.string.update_mode_off_detail
            },
        ),
    )
    if (settings.updates == UpdateMode.AUTOMATIC) Switching(settings.updatesOnMobileData) {
        Row(
            Modifier.fillMaxWidth().heightIn(min = 52.dp).toggleable(settings.updatesOnMobileData, role = Role.Switch) { on ->
                onChange { it.copy(updatesOnMobileData = on) }
            },
            Arrangement.spacedBy(16.dp),
            Alignment.CenterVertically,
        ) {
            Text(stringResource(R.string.update_mobile_data), Modifier.weight(1f), style = MaterialTheme.typography.bodyLarge)
            Switch(settings.updatesOnMobileData, onCheckedChange = null)
        }
    }
    if (arrival == Arrival.AFTER_PERMISSION && state !is UpdateState.Ready) {
        Quiet(stringResource(R.string.update_permission))
        SecondaryButton(stringResource(R.string.update_allow), permissionScreen())
    }
    Quiet(stringResource(R.string.update_version, installed))
    when (state) {
        is UpdateState.None -> {
            if (state.isSure) Quiet(stringResource(R.string.update_none), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
            SecondaryButton(stringResource(R.string.update_check), actions::check)
        }
        UpdateState.Checking -> Quiet(stringResource(R.string.update_checking))
        else -> Update(state, arrival, actions)
    }
}

private val UpdateMode.label
    get() = when (this) {
        UpdateMode.AUTOMATIC -> R.string.update_mode_automatic
        UpdateMode.TELL -> R.string.update_mode_tell
        UpdateMode.OFF -> R.string.update_mode_off
    }

/** Mentions an update on the first page, once there is something for the player to know or do. */
@Composable
fun UpdateNotice(state: UpdateState, arrival: Arrival, actions: UpdateActions, modifier: Modifier = Modifier) {
    // What the app does by itself is not worth a word, but who has pressed the button wants to see it happen.
    var isAsked by rememberSaveable { mutableStateOf(false) }
    val isShown = when (state) {
        is UpdateState.Available, is UpdateState.Ready, is UpdateState.Installing -> true
        is UpdateState.Downloading, is UpdateState.Failed -> isAsked
        is UpdateState.None, UpdateState.Checking -> false
    }
    val noted = object : UpdateActions by actions {
        override fun fetchAndInstall() {
            isAsked = true
            actions.fetchAndInstall()
        }
    }
    if (isShown) SectionCard(title = null, modifier) { Update(state, arrival, noted) }
}

/**
 * Asks whether to install an update, when the app is opened. Stays until it is installed if the player says yes.
 *
 * @param release what to ask about, or null.
 * @param onAnswer whatever the answer is.
 */
@Composable
fun UpdateQuestion(release: Release?, state: UpdateState, installed: String, onAnswer: () -> Unit, actions: UpdateActions) {
    var isWanted by rememberSaveable { mutableStateOf(false) }
    val isUnderWay = isWanted && (state is UpdateState.Downloading || state is UpdateState.Installing || state is UpdateState.Failed)
    if (release == null && !isUnderWay) return
    val context = LocalContext.current
    val browser = LocalUriHandler.current
    val version = "${release?.version ?: state.release?.version}"
    val isReady = state is UpdateState.Ready
    fun leave() {
        if (release != null) onAnswer()
        isWanted = false
    }
    fun install() {
        onAnswer()
        isWanted = true
        if (isReady) actions.install() else actions.fetchAndInstall()
    }
    AlertDialog(
        onDismissRequest = ::leave,
        icon = { ArtImage(Art.BOX, 48.dp) },
        title = {
            Text(
                when (state) {
                    is UpdateState.Downloading -> stringResource(R.string.update_downloading, version)
                    is UpdateState.Installing -> stringResource(R.string.update_installing, version)
                    is UpdateState.Failed -> stringResource(R.string.update_failed)
                    else -> stringResource(if (isReady) R.string.update_ready else R.string.update_available, version)
                },
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                when (state) {
                    is UpdateState.Downloading -> ProgressLine(state.progress, Modifier.padding(vertical = 8.dp))
                    is UpdateState.Installing -> Text(stringResource(R.string.update_ready_detail))
                    is UpdateState.Failed -> Text(reason(state))
                    else -> {
                        Text(stringResource(R.string.update_question, installed))
                        if (release != null && !isReady) Text(stringResource(R.string.update_available_detail, Formatter.formatShortFileSize(context, release.size)))
                        if (release != null) PillButton(stringResource(R.string.update_news), { runCatching { browser.openUri(release.page) } })
                    }
                }
            }
        },
        confirmButton = {
            when (state) {
                is UpdateState.Downloading, is UpdateState.Installing -> Unit
                is UpdateState.Failed -> TextButton({ actions.fetchAndInstall() }) { Text(stringResource(R.string.update_again)) }
                else -> TextButton(::install) { Text(stringResource(R.string.update_install)) }
            }
        },
        dismissButton = { TextButton(::leave) { Text(stringResource(if (release == null) R.string.update_close else R.string.update_later)) } },
    )
}

private val UpdateState.release: Release?
    get() = when (this) {
        is UpdateState.Available -> release
        is UpdateState.Downloading -> release
        is UpdateState.Ready -> release
        is UpdateState.Installing -> release
        is UpdateState.Failed -> release
        is UpdateState.None, UpdateState.Checking -> null
    }

@Composable
private fun reason(state: UpdateState.Failed): String = when (state.problem) {
    UpdateProblem.OFFLINE -> stringResource(R.string.update_failed_offline)
    UpdateProblem.NO_SPACE -> stringResource(R.string.update_failed_space)
    UpdateProblem.DAMAGED -> stringResource(R.string.update_failed_damaged)
    UpdateProblem.OTHER_KEY -> stringResource(R.string.update_failed_key, "${state.release?.version}")
    UpdateProblem.REFUSED -> stringResource(R.string.update_failed_refused)
}

/** Opens the page on which Android lets the player allow it. */
@Composable
private fun permissionScreen(): () -> Unit {
    val context = LocalContext.current
    return { runCatching { context.startActivity(Intent(ACTION_MANAGE_UNKNOWN_APP_SOURCES, Uri.fromParts("package", context.packageName, null))) } }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColumnScope.Update(state: UpdateState, arrival: Arrival, actions: UpdateActions) {
    val browser = LocalUriHandler.current
    val context = LocalContext.current
    fun news(release: Release): Pair<Int, () -> Unit> = R.string.update_news to { runCatching { browser.openUri(release.page) } }
    @Composable
    fun Words(title: Int, version: Version?, detail: String?) = Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
        Text(
            if (version == null) stringResource(title) else stringResource(title, "$version"),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            style = MaterialTheme.typography.titleMedium,
        )
        if (detail != null) Quiet(detail)
    }
    @Composable
    fun Buttons(main: Int, onMain: () -> Unit, other: Pair<Int, () -> Unit>?) =
        FlowRow(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalArrangement = Arrangement.spacedBy(4.dp), itemVerticalAlignment = Alignment.CenterVertically) {
            PrimaryButton(stringResource(main), onMain)
            if (other != null) PillButton(stringResource(other.first), other.second)
        }
    when (state) {
        is UpdateState.Available -> {
            Words(R.string.update_available, state.release.version, stringResource(R.string.update_available_detail, Formatter.formatShortFileSize(context, state.release.size)))
            Buttons(R.string.update_get, actions::fetchAndInstall, news(state.release))
        }
        is UpdateState.Downloading -> {
            Words(R.string.update_downloading, state.release.version, detail = null)
            ProgressLine(state.progress, Modifier.padding(vertical = 4.dp))
        }
        is UpdateState.Ready -> {
            Words(
                R.string.update_ready,
                state.release.version,
                stringResource(
                    when (arrival) {
                        Arrival.BY_ITSELF -> R.string.update_ready_later
                        Arrival.AFTER_PERMISSION -> R.string.update_permission
                        Arrival.WHEN_ASKED -> R.string.update_ready_detail
                    },
                ),
            )
            if (arrival == Arrival.AFTER_PERMISSION) {
                Buttons(R.string.update_allow, permissionScreen(), R.string.update_install to actions::install)
            } else {
                Buttons(R.string.update_install, actions::install, news(state.release))
            }
        }
        is UpdateState.Installing -> Words(R.string.update_installing, state.release.version, stringResource(R.string.update_ready_detail))
        is UpdateState.Failed -> {
            Words(R.string.update_failed, version = null, reason(state))
            Buttons(R.string.update_again, actions::fetchAndInstall, state.release?.let(::news))
        }
        is UpdateState.None, UpdateState.Checking -> Unit
    }
}
