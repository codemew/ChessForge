package com.chessforge.sync

import android.text.format.DateUtils
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts.RequestPermission
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.DialogProperties
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.chessforge.data.MergeResult
import com.chessforge.design.Art
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard

/** Has Android ask whether the app may talk to other devices. Before Android 17 nobody has to be asked. */
@Composable
private fun rememberAsking(sync: LocalSync): () -> Unit {
    val launcher = rememberLauncherForActivityResult(RequestPermission()) { sync.noteAllowed() }
    return { launcher.launch(LocalSync.PERMISSION) }
}

/** Asks for a username. [onChosen] is told once it has been taken. */
@Composable
private fun NameField(sync: LocalSync, before: String, onChosen: () -> Unit = {}) {
    var words by rememberSaveable(before) { mutableStateOf(before) }
    val isFine = Username.of(words) != null
    fun choose() {
        if (sync.choose(words)) onChosen()
    }
    OutlinedTextField(
        words, { words = it.take(Username.LONGEST) }, Modifier.fillMaxWidth().testTag("username"),
        label = { Text(stringResource(R.string.sync_username)) },
        supportingText = if (words.isNotBlank() && !isFine) ({ Text(stringResource(R.string.sync_username_letters)) }) else null,
        singleLine = true, shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Done),
        keyboardActions = KeyboardActions { choose() },
    )
    PrimaryButton(stringResource(R.string.sync_choose), ::choose, enabled = isFine && words != before)
}

/** Asks once, on the first page, for the name by which the player's own devices know each other. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyncQuestion(sync: LocalSync, modifier: Modifier = Modifier) {
    val state by sync.state.collectAsStateWithLifecycle()
    if (state.hasAnswered != false) return
    val ask = rememberAsking(sync)
    SectionCard(title = null, modifier) {
        Text(stringResource(R.string.sync_ask), Modifier.semantics { heading() }, style = MaterialTheme.typography.titleMedium)
        Quiet(stringResource(R.string.sync_ask_detail))
        // Only a small card on a page that is about playing.
        var isOpen by rememberSaveable { mutableStateOf(false) }
        if (isOpen) NameField(sync, "", ask)
        FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            if (!isOpen) PillButton(stringResource(R.string.sync_ask_yes), { isOpen = true })
            PillButton(stringResource(R.string.sync_ask_no), sync::decline)
        }
    }
}

/** Greets those who have come from an earlier version, where there was no such thing. Also only once. */
@Composable
fun SyncGreeting(sync: LocalSync) {
    val state by sync.state.collectAsStateWithLifecycle()
    if (state.hasAnswered != false) return
    val ask = rememberAsking(sync)
    AlertDialog(
        onDismissRequest = sync::decline,
        title = { Text(stringResource(R.string.sync_greeting)) },
        text = {
            Column(Modifier.testTag("greeting"), Arrangement.spacedBy(10.dp)) {
                Text(stringResource(R.string.sync_greeting_detail))
                NameField(sync, "", ask)
            }
        },
        confirmButton = { TextButton(sync::decline) { Text(stringResource(R.string.sync_ask_no)) } },
        // It is shown only once, so not to be lost by a touch beside it.
        properties = DialogProperties(dismissOnClickOutside = false),
    )
}

/** Shows the code that two devices have worked out. Wherever in the app the player is, for the other device is waiting. */
@Composable
fun PairingDialog(sync: LocalSync) {
    val state by sync.state.collectAsStateWithLifecycle()
    val pairing = state.pairing ?: return
    AlertDialog(
        onDismissRequest = { sync.confirm(false) },
        title = { Text(stringResource(R.string.sync_pair_title, pairing.name)) },
        text = {
            Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                // In two halves, which are easier to compare.
                Text(pairing.code.chunked(3).joinToString(" "), Modifier.testTag("code"), style = MaterialTheme.typography.displayMedium, textAlign = TextAlign.Center)
                Text(stringResource(if (pairing.hasAgreed) R.string.sync_pair_waiting else R.string.sync_pair_detail), Modifier.semantics { liveRegion = LiveRegionMode.Polite })
                if (pairing.hasAgreed) LinearProgressIndicator(Modifier.fillMaxWidth())
            }
        },
        confirmButton = { if (!pairing.hasAgreed) TextButton({ sync.confirm(true) }) { Text(stringResource(R.string.sync_pair_yes)) } },
        dismissButton = { if (!pairing.hasAgreed) TextButton({ sync.confirm(false) }) { Text(stringResource(R.string.sync_pair_no)) } },
    )
}

/** The part of the settings about the player's other devices. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SyncSettings(sync: LocalSync, modifier: Modifier = Modifier) {
    val state by sync.state.collectAsStateWithLifecycle()
    val ask = rememberAsking(sync)
    val username = state.username
    SectionCard(stringResource(R.string.sync_title), modifier.testTag("sync"), Art.SHIELD) {
        Quiet(stringResource(R.string.sync_detail))
        if (username == null) return@SectionCard NameField(sync, "", ask)
        var isRenaming by rememberSaveable { mutableStateOf(false) }
        Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Text(stringResource(R.string.sync_known_as, username), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium)
            PillButton(stringResource(R.string.sync_change), { isRenaming = !isRenaming })
        }
        if (isRenaming) NameField(sync, username) { isRenaming = false }
        if (state.isBlocked) {
            Text(stringResource(R.string.sync_blocked), color = MaterialTheme.colorScheme.error)
            SecondaryButton(stringResource(R.string.sync_allow), ask)
            return@SectionCard
        }
        for (partner in state.partners) PartnerRow(partner, sync)
        for (stranger in state.strangers) Row(Modifier.fillMaxWidth(), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stranger.name, style = MaterialTheme.typography.titleMedium)
                Quiet(stringResource(R.string.sync_found))
            }
            PrimaryButton(stringResource(R.string.sync_connect), { sync.pair(stranger.id) })
        }
        if (state.partners.isEmpty() && state.strangers.isEmpty()) Quiet(stringResource(R.string.sync_nobody_yet))
        Search(state, sync)
        PillButton(stringResource(R.string.sync_turn_off), sync::turnOff)
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun PartnerRow(partner: PartnerUi, sync: LocalSync) = Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(4.dp)) {
    Text(partner.name, style = MaterialTheme.typography.titleMedium)
    val now = System.currentTimeMillis()
    val synced = partner.syncedAtMillis?.let {
        if (now - it < DateUtils.MINUTE_IN_MILLIS) stringResource(R.string.sync_just_now) else DateUtils.getRelativeTimeSpanString(it, now, DateUtils.MINUTE_IN_MILLIS).toString()
    }
    Quiet(
        when (partner.status) {
            PartnerStatus.AWAY -> if (synced == null) stringResource(R.string.sync_away) else stringResource(R.string.sync_away_since, synced)
            PartnerStatus.NEAR -> if (synced == null) stringResource(R.string.sync_near) else stringResource(R.string.sync_alike, synced)
            PartnerStatus.SYNCING -> stringResource(R.string.sync_syncing)
            PartnerStatus.FAILED -> stringResource(R.string.sync_failed)
            PartnerStatus.OLDER_HERE -> stringResource(R.string.sync_older_here)
            PartnerStatus.OLDER_THERE -> stringResource(R.string.sync_older_there)
            PartnerStatus.FORGOTTEN -> stringResource(R.string.sync_forgotten)
        },
        Modifier.semantics { liveRegion = LiveRegionMode.Polite },
    )
    partner.last?.takeIf { !it.isNothing && partner.status == PartnerStatus.NEAR }?.let { Quiet(arrived(it)) }
    if (partner.status == PartnerStatus.SYNCING) LinearProgressIndicator(Modifier.fillMaxWidth())
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        if (partner.status != PartnerStatus.FORGOTTEN) PillButton(stringResource(R.string.sync_now), { sync.syncNow(partner.id) })
        PillButton(stringResource(R.string.sync_forget), { sync.forget(partner.id) })
    }
}

@Composable
private fun arrived(result: MergeResult): String = stringResource(
    R.string.sync_arrived,
    pluralStringResource(R.plurals.sync_games, result.games, result.games),
    pluralStringResource(R.plurals.sync_positions, result.positions, result.positions),
    pluralStringResource(R.plurals.sync_entries, result.entries, result.entries),
)

/** For networks that do not say who is there, and for devices at the other end of a VPN. */
@Composable
private fun Search(state: SyncState, sync: LocalSync) {
    var place by rememberSaveable(state.place) { mutableStateOf(state.place) }
    OutlinedTextField(
        place, { place = it.take(18) }, Modifier.fillMaxWidth().padding(top = 4.dp).testTag("place"),
        label = { Text(stringResource(R.string.sync_place)) }, placeholder = { Text(stringResource(R.string.sync_place_example)) },
        supportingText = { Text(stringResource(R.string.sync_place_detail)) },
        isError = state.problem == SearchProblem.NO_PLACE, singleLine = true, shape = MaterialTheme.shapes.small,
        keyboardOptions = KeyboardOptions(KeyboardCapitalization.None, autoCorrectEnabled = false, imeAction = ImeAction.Search),
        keyboardActions = KeyboardActions { sync.search(place) },
    )
    state.problem?.let {
        Text(
            stringResource(
                when (it) {
                    SearchProblem.NO_PLACE -> R.string.sync_problem_place
                    SearchProblem.NOBODY -> R.string.sync_problem_nobody
                    SearchProblem.NOT_CONFIRMED -> R.string.sync_problem_code
                },
            ),
            Modifier.semantics { liveRegion = LiveRegionMode.Polite },
            color = MaterialTheme.colorScheme.error,
        )
    }
    if (state.isSearching) LinearProgressIndicator(Modifier.fillMaxWidth())
    SecondaryButton(stringResource(if (place.isBlank()) R.string.sync_search else R.string.sync_search_there), { sync.search(place) }, enabled = !state.isSearching)
}
