package com.chessforge.train

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.items
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.knowledge.Endgame
import com.chessforge.knowledge.Lesson
import com.chessforge.player.Mastery
import com.chessforge.player.Studied

/** Endgames to play out, from the easiest to the hardest. [studied] says how each of them stands. */
@Composable
fun EndgamesScreen(endgames: List<Endgame>, studied: Map<String, Studied>, nowMillis: Long, onOpen: (Endgame) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) =
    ListPage(stringResource(R.string.train_endgames), stringResource(R.string.train_endgames_about), onLeave, modifier) {
        items(endgames, key = { it.id }) { endgame ->
            val own = studied[endgame.lesson]
            ActionCard(
                art(own) ?: if (endgame.goal == Endgame.Goal.DRAW) Art.SHIELD else Art.CROWN,
                listOfNotNull(stringResource(if (endgame.goal == Endgame.Goal.DRAW) R.string.train_draw else R.string.train_win), status(own, nowMillis)).joinToString(" · "),
                endgame.name,
                goalText(endgame.goal),
                { onOpen(endgame) },
            )
        }
    }

/** Famous games to guess along with. */
@Composable
fun GreatGamesScreen(games: List<Lesson>, studied: Map<String, Studied>, onOpen: (Lesson) -> Unit, onLeave: () -> Unit, modifier: Modifier = Modifier) =
    ListPage(stringResource(R.string.train_games), stringResource(R.string.train_games_about), onLeave, modifier) {
        items(games, key = { it.id }) { game ->
            val own = studied[game.id]
            val status = when {
                own?.isLearned == true && own.step == 0 -> stringResource(R.string.train_seen)
                own != null -> stringResource(R.string.train_begun)
                else -> null
            }
            ActionCard(if (own?.isLearned == true) Art.STAR else Art.TROPHY, status, game.name, game.goal, { onOpen(game) })
        }
    }

private fun art(studied: Studied?): Art? = when {
    studied?.isLearned != true -> null
    studied.mastery >= Mastery.RELIABLE -> Art.STAR
    else -> Art.CHECK
}

@Composable
private fun status(studied: Studied?, nowMillis: Long): String? = when {
    studied?.isLearned != true -> null
    studied.isDue(nowMillis) -> stringResource(R.string.train_due)
    studied.mastery >= Mastery.RELIABLE -> stringResource(R.string.train_known)
    else -> stringResource(R.string.train_done)
}

@Composable
private fun ListPage(title: String, about: String, onLeave: () -> Unit, modifier: Modifier, content: LazyListScope.() -> Unit) =
    ForgeBackground(modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding(), horizontalAlignment = Alignment.CenterHorizontally) {
            ScreenHeader(stringResource(R.string.train_title), title, Modifier.widthIn(max = 680.dp), onLeave, stringResource(R.string.train_leave)) {
                // As wide as the way back, so that the title is in the middle.
                Box(Modifier.size(48.dp))
            }
            LazyColumn(Modifier.widthIn(max = 640.dp).fillMaxSize().testTag("list"), contentPadding = PaddingValues(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                item(key = "about") { Quiet(about) }
                content()
            }
        }
    }
