package com.chessforge.library

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.chess.PgnGame
import com.chessforge.chess.PgnProblem
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ForgeBackground
import com.chessforge.design.ForgeCard
import com.chessforge.design.Meaning
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader

/** Brings in games from elsewhere: where from, what was found, and who the player is in them. */
@Composable
fun ImportScreen(
    state: ImportState,
    onOpenFile: () -> Unit,
    onPaste: () -> Unit,
    onChoose: (String?) -> Unit,
    onImport: () -> Unit,
    onLeave: () -> Unit,
    modifier: Modifier = Modifier,
) = ForgeBackground(modifier.fillMaxSize()) {
    val games = state.games
    Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
        ScreenHeader(stringResource(R.string.library_title), stringResource(R.string.library_import), Modifier.widthIn(max = 640.dp), onLeave, stringResource(R.string.library_back)) {
            // As wide as the way back, so that the title is in the middle.
            Box(Modifier.size(48.dp))
        }
        Column(Modifier.weight(1f).verticalScroll(rememberScrollState())) {
            Column(Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp, vertical = 12.dp), Arrangement.spacedBy(12.dp)) {
                ActionCard(Art.BOX, null, stringResource(R.string.library_import_file), stringResource(R.string.library_import_file_detail), onOpenFile)
                ActionCard(Art.SCROLL, null, stringResource(R.string.library_import_paste), stringResource(R.string.library_import_paste_detail), onPaste)
                when {
                    state.isReading -> LinearProgressIndicator(Modifier.fillMaxWidth())
                    games == null -> Quiet(stringResource(R.string.library_import_hint), Modifier.padding(horizontal = 4.dp))
                    games.isEmpty() -> ForgeCard(Modifier.fillMaxWidth(), meaning = Meaning.CAREFUL) {
                        Text(stringResource(R.string.library_import_nothing), Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }, style = MaterialTheme.typography.bodyLarge)
                    }
                    else -> {
                        Found(games)
                        if (state.names.isNotEmpty()) WhoAreYou(state, onChoose)
                    }
                }
            }
        }
        if (!games.isNullOrEmpty()) PrimaryButton(
            pluralStringResource(R.plurals.library_import_go, games.size, games.size),
            onImport,
            Modifier.widthIn(max = 600.dp).padding(horizontal = 16.dp, vertical = 10.dp).fillMaxWidth(),
            art = Art.SCROLL,
        )
    }
}

@Composable
private fun Found(games: List<PgnGame>) = ForgeCard(Modifier.fillMaxWidth()) {
    Column(Modifier.padding(16.dp).semantics { liveRegion = LiveRegionMode.Polite }, Arrangement.spacedBy(8.dp)) {
        Text(pluralStringResource(R.plurals.library_import_found, games.size, games.size), style = MaterialTheme.typography.titleMedium)
        for (game in games.take(SHOWN)) Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
            ArtImage(Art.PAWN, 24.dp)
            Column {
                Text("${game.tag("White") ?: "?"} – ${game.tag("Black") ?: "?"}", style = MaterialTheme.typography.titleSmall)
                val moves = (game.moves.size + 1) / 2
                Quiet(listOfNotNull(game.tag("Date")?.substringBefore(".?"), pluralStringResource(R.plurals.library_import_moves, moves, moves), game.result).joinToString(" · "))
                game.problem?.let { Text(problem(it), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall) }
            }
        }
        if (games.size > SHOWN) Quiet(pluralStringResource(R.plurals.library_import_more, games.size - SHOWN, games.size - SHOWN))
        val broken = games.drop(SHOWN).count { it.problem != null }
        if (broken > 0) Text(pluralStringResource(R.plurals.library_import_broken, broken, broken), color = MaterialTheme.colorScheme.error, style = MaterialTheme.typography.bodySmall)
    }
}

private const val SHOWN = 5

@Composable
private fun problem(problem: PgnProblem): String =
    problem.moveNumber?.let { stringResource(R.string.library_import_problem, it, problem.text) } ?: stringResource(R.string.library_import_no_start)

/** Only the player's own moves can say anything about them. */
@Composable
private fun WhoAreYou(state: ImportState, onChoose: (String?) -> Unit) = Column(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
    Text(stringResource(R.string.library_import_who), Modifier.padding(start = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleMedium)
    for (name in state.names) ChoiceTile(name, name == state.self, { onChoose(name) }, Modifier.fillMaxWidth())
    ChoiceTile(stringResource(R.string.library_import_nobody), state.self == null, { onChoose(null) }, Modifier.fillMaxWidth())
    Quiet(stringResource(R.string.library_import_who_detail), Modifier.padding(horizontal = 4.dp))
}
