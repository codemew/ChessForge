package com.chessforge.play

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.data.TwinState
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeCard
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.opponent.Twin
import kotlin.math.roundToInt

/** The player's Twin: somebody to play against once it has seen enough, and until then how far it has come. */
@Composable
internal fun TwinCard(twin: TwinState, score: Score?, onPlay: () -> Unit) {
    if (twin.isReady) {
        ActionCard(Art.PARROT, withScore(stringResource(R.string.play_twin_level), score), stringResource(R.string.play_name_twin), twinDetail(twin), onPlay)
        return
    }
    ForgeCard(Modifier.fillMaxWidth(), onPlay) {
        Row(Modifier.padding(14.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            ArtImage(Art.PARROT, 44.dp)
            Column(Modifier.weight(1f), Arrangement.spacedBy(5.dp)) {
                Quiet(stringResource(if (twin.waiting > 0) R.string.play_twin_learning else R.string.play_twin_watching), style = MaterialTheme.typography.labelMedium)
                Text(stringResource(R.string.play_name_twin), style = MaterialTheme.typography.titleMedium)
                ProgressLine(twin.progress)
                val games = Twin.GAMES_NEEDED - twin.games
                val moves = Twin.MOVES_NEEDED - twin.moves
                Quiet(
                    if (games > 0) pluralStringResource(R.plurals.play_twin_games, games, twin.games, Twin.GAMES_NEEDED, games)
                    else pluralStringResource(R.plurals.play_twin_moves, moves, moves),
                )
            }
        }
    }
}

/** What the Twin is made of, and how well it does. */
@Composable
internal fun twinDetail(state: TwinState): String {
    val twin = state.twin ?: return stringResource(R.string.play_style_twin_detail)
    return stringResource(R.string.play_twin_ready, twin.games, twin.moves, (twin.agreement * 100).roundToInt())
}
