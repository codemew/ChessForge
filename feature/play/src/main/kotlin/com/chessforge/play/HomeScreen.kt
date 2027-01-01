package com.chessforge.play

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalDensity
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardDiagram
import com.chessforge.board.LocalBoardStyle
import com.chessforge.chess.Side
import com.chessforge.coach.Puns
import com.chessforge.coach.remedy
import com.chessforge.data.GameSummary
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ForgeCard
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Mood
import com.chessforge.design.Overline
import com.chessforge.design.PageTitle
import com.chessforge.design.Pill
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SpeechBubble
import com.chessforge.design.Stat
import com.chessforge.design.digits
import com.chessforge.design.forge
import com.chessforge.game.ComputerLevel
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.game.TimeControl
import com.chessforge.learn.title
import com.chessforge.player.Challenge
import com.chessforge.player.NextLesson
import com.chessforge.sound.LocalSounds
import java.time.LocalDate
import java.time.LocalTime
import kotlin.math.roundToInt
import com.chessforge.coach.R as CoachR
import com.chessforge.study.R as StudyR

interface HomeActions {
    fun resume(gameId: String)

    /** Sets up a game against [level], or against whoever suits. */
    fun playComputer(level: ComputerLevel?, style: Style?)
    fun playFriend(time: TimeControl?)

    /** Writes down a game that is played on a real board. */
    fun record()
    fun practise()

    /** Opens the lesson, or its revision if that is what it is about. */
    fun learn(next: NextLesson)

    /** What is known about the player, and the games waiting to be gone over. */
    fun showProgress()

    /** Openings with Professor Hoot on the other side. */
    fun spar()

    /** Opens the page on which pieces can be put anywhere, to ask Stockfish about them. */
    fun setUp()
}

private enum class View(val label: Int, val art: Art) {
    TODAY(R.string.play_home_today, Art.COMPASS),
    OPPONENTS(R.string.play_home_opponents, Art.SWORDS),
    FRIENDS(R.string.play_home_friends, Art.PEOPLE),
}

/** How the player is doing, one large button to play, and what else there is to do today. [notice] is about the app itself. */
@Composable
fun HomeScreen(state: HomeState, actions: HomeActions, modifier: Modifier = Modifier, notice: @Composable () -> Unit = {}) {
    if (state !is HomeState.Ready) return
    var view by rememberSaveable { mutableStateOf(View.TODAY) }
    BoxWithConstraints(modifier.fillMaxSize()) {
        val start: @Composable () -> Unit = {
            Welcome(state)
            notice()
            Strength(state, actions::showProgress)
            PrimaryButton(stringResource(R.string.play_home_computer), { actions.playComputer(null, null) }, Modifier.fillMaxWidth(), art = Art.PAWN)
        }
        val rest: @Composable () -> Unit = {
            BoxWithConstraints {
                val showArt = maxWidth >= 400.dp * LocalDensity.current.fontScale
                Row(Modifier.fillMaxWidth().selectableGroup(), Arrangement.spacedBy(8.dp)) {
                    for (each in View.entries) Pill(stringResource(each.label), each == view, { view = each }, Modifier.weight(1f), each.art.takeIf { showArt })
                }
            }
            when (view) {
                View.TODAY -> Today(state, actions)
                View.OPPONENTS -> Opponents(state, actions)
                View.FRIENDS -> Friends(actions)
            }
        }
        val gap = Arrangement.spacedBy(12.dp)
        if (maxWidth >= 720.dp) {
            Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally)) {
                Column(Modifier.widthIn(max = 460.dp).weight(1f).verticalScroll(rememberScrollState()).padding(vertical = 24.dp), gap) { start() }
                Column(Modifier.widthIn(max = 560.dp).weight(1.15f).verticalScroll(rememberScrollState()).padding(vertical = 24.dp), gap) { rest() }
            }
        } else {
            Column(Modifier.fillMaxSize().verticalScroll(rememberScrollState()), horizontalAlignment = Alignment.CenterHorizontally) {
                Column(Modifier.widthIn(max = 560.dp).padding(16.dp), gap) {
                    start()
                    rest()
                }
            }
        }
    }
}

/** The professor at the door. What he says depends on the time of day, and on what is waiting. */
@Composable
private fun Welcome(state: HomeState.Ready) {
    val puns = Puns(LocalResources.current)
    val now = remember { LocalTime.now() }
    val day = remember { LocalDate.now().toEpochDay().toInt() }
    var jokes by rememberSaveable { mutableIntStateOf(0) }
    val words = puns.pick(
        when {
            jokes > 0 -> CoachR.array.hoot_joke
            state.unfinished != null -> R.array.play_hello_unfinished
            now.hour in 5..11 -> R.array.play_hello_morning
            now.hour in 12..17 -> R.array.play_hello_afternoon
            now.hour in 18..22 -> R.array.play_hello_evening
            else -> R.array.play_hello_night
        },
        day + jokes,
    )
    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalAlignment = Alignment.CenterVertically) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(8.dp)) {
            PageTitle(stringResource(R.string.play_home_kind), stringResource(R.string.play_home_title))
            SpeechBubble(words, maxLines = 3)
        }
        val joke = stringResource(StudyR.string.study_joke)
        val sounds = LocalSounds.current
        val acts = if (jokes > 0) listOf(Mood.LAUGHING, Mood.WATCHING) else listOf(Mood.WAVING, Mood.PLEASED, Mood.WATCHING)
        HootsVoice("hello $jokes", acts, isBrief = true, wait = if (jokes > 0) 150 else 700) { words }
        Hoot(
            acts,
            112.dp,
            Modifier.clip(MaterialTheme.shapes.large).clickable(onClickLabel = joke, role = Role.Button) { jokes++ }.semantics { contentDescription = joke },
            beat = jokes,
            isTalking = { sounds.isTalking },
        )
    }
}

/** What the reviewed games say about the player, as a range because that is all they can say. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Strength(state: HomeState.Ready, onClick: () -> Unit) {
    val player = state.player
    val estimate = player.overall.estimate?.takeIf { player.isMeaningful && it.isTelling }
    ForgeCard(Modifier.fillMaxWidth(), onClick, stringResource(R.string.play_home_show_progress), background = MaterialTheme.forge.spotlight) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            Column {
                Overline(stringResource(R.string.play_home_strength))
                Text(
                    estimate?.shown?.let { "${digits(it.first)}–${digits(it.last)}" } ?: stringResource(R.string.play_home_strength_open),
                    style = if (estimate == null) MaterialTheme.typography.headlineSmall else MaterialTheme.typography.displaySmall,
                )
            }
            val focus = player.focus
            Text(
                stringResource(if (player.isMeaningful && focus != null) focus.remedy else R.string.play_home_strength_detail),
                style = MaterialTheme.typography.titleSmall,
            )
            if (player.isMeaningful) {
                ProgressLine(player.soundShare.toFloat())
                Quiet(stringResource(R.string.play_home_sound, (player.soundShare * 100).roundToInt()))
            } else {
                ProgressLine(player.decisions.toFloat() / (player.decisions + player.decisionsNeeded))
                Quiet(pluralStringResource(R.plurals.play_home_needed, player.decisionsNeeded, player.decisionsNeeded))
            }
            FlowRow(horizontalArrangement = Arrangement.spacedBy(16.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                Stat(Art.PAWN, digits(state.games), pluralStringResource(R.plurals.play_home_games, state.games))
                Stat(Art.PUZZLE, digits(state.solved), stringResource(R.string.play_home_solved))
                Stat(Art.STAR, digits(state.mastered), stringResource(R.string.play_home_mastered))
            }
        }
    }
}

@Composable
private fun Today(state: HomeState.Ready, actions: HomeActions) {
    state.unfinished?.let { Unfinished(it) { actions.resume(it.id) } }
    if (state.exercises > 0) ActionCard(
        Art.PUZZLE,
        stringResource(R.string.play_home_practice_kind),
        stringResource(R.string.play_home_practice),
        pluralStringResource(R.plurals.play_home_practice_detail, state.exercises, state.exercises),
        actions::practise,
    )
    if (state.unreviewed > 0) ActionCard(
        Art.OWL,
        stringResource(R.string.play_teacher),
        stringResource(R.string.play_home_review),
        pluralStringResource(R.plurals.play_home_review_detail, state.unreviewed, state.unreviewed),
        actions::showProgress,
    )
    ChallengeCard(state, actions)
    Professor(actions)
    // Until they have met, or nobody would notice that it is ready.
    if (state.twin.isReady && state.twinScore == null) Twin(state, actions)
    ActionCard(
        Art.PEOPLE,
        stringResource(R.string.play_home_two_kind),
        stringResource(R.string.play_home_two),
        stringResource(R.string.play_home_two_detail),
        { actions.playFriend(null) },
    )
    ActionCard(
        Art.FISH,
        stringResource(R.string.play_home_ask_kind),
        stringResource(R.string.play_set_up),
        stringResource(R.string.play_home_ask_detail),
        actions::setUp,
    )
    // Known a moment later than the rest, so it stands where nothing has to make room for it.
    state.lesson?.let { next ->
        ActionCard(Art.BOOKS, stringResource(R.string.play_home_academy, stringResource(next.title)), next.lesson.name, next.lesson.goal, { actions.learn(next) })
    }
}

/** The opponent that teaches most now, and why it is this one. */
@Composable
private fun ChallengeCard(state: HomeState.Ready, actions: HomeActions) {
    val next = state.next
    val opponent = next.level.opponent
    ActionCard(
        opponent.art,
        stringResource(
            when {
                state.scores.isEmpty() -> R.string.play_home_first_opponent
                next.reason == Challenge.Reason.WEAKNESS -> R.string.play_challenge_weakness
                next.reason == Challenge.Reason.STRONGER -> R.string.play_challenge_stronger
                else -> R.string.play_challenge_next
            },
        ),
        stringResource(R.string.play_challenge_title, stringResource(opponent.label), stringResource(next.style.label)),
        stringResource(next.style.about),
        { actions.playComputer(next.level, next.style) },
    )
}

@Composable
private fun Unfinished(game: GameSummary, onClick: () -> Unit) = ForgeCard(Modifier.fillMaxWidth(), onClick) {
    Row(Modifier.padding(12.dp), Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
        val orientation = game.mode.ownSide ?: Side.WHITE
        val description = stringResource(R.string.play_home_board, gameTitle(game.mode))
        BoardDiagram(game.position, orientation, description, Modifier.size(116.dp), LocalBoardStyle.current.forGame(game.id).copy(showCoordinates = false))
        Column(Modifier.weight(1f), Arrangement.spacedBy(2.dp)) {
            Quiet(stringResource(R.string.play_home_unfinished), style = MaterialTheme.typography.labelMedium)
            Text(stringResource(R.string.play_home_continue), style = MaterialTheme.typography.titleMedium)
            Quiet(gameTitle(game.mode))
            val moves = (game.plyCount + 1) / 2
            Quiet(pluralStringResource(R.plurals.play_home_moves, moves, moves))
        }
    }
}

@Composable
private fun Opponents(state: HomeState.Ready, actions: HomeActions) {
    ChallengeCard(state, actions)
    if (state.scores.isNotEmpty()) Column(Modifier.padding(horizontal = 4.dp), Arrangement.spacedBy(6.dp)) {
        ProgressLine(state.beaten.toFloat() / Style.all.size)
        Quiet(pluralStringResource(R.plurals.play_challenge_beaten, Style.all.size, state.beaten, Style.all.size, state.next.level.number))
    }
    Professor(actions)
    Twin(state, actions)
    for (opponent in Opponent.entries) {
        val score = state.scores[opponent.level]
        val level = stringResource(R.string.play_setup_style_value, opponent.level.number, stringResource(opponent.nature.label))
        ActionCard(
            opponent.art,
            withScore(level, score),
            stringResource(opponent.label),
            levelDescription(opponent.level),
            { actions.playComputer(opponent.level, null) },
        )
    }
    Quiet(stringResource(R.string.play_home_opponents_detail), Modifier.padding(horizontal = 4.dp))
}

/** Leads to the openings that Professor Hoot teaches by playing them. */
@Composable
private fun Professor(actions: HomeActions) =
    ActionCard(Art.OWL, stringResource(R.string.play_home_spar_kind), stringResource(R.string.play_home_spar), stringResource(R.string.play_home_spar_detail), actions::spar)

/** Leads to a game against the Twin, or against somebody else while the Twin still has to learn. */
@Composable
private fun Twin(state: HomeState.Ready, actions: HomeActions) {
    val isReady = state.twin.isReady
    TwinCard(state.twin, state.twinScore) { actions.playComputer(state.next.level.takeIf { isReady }, Style.TWIN.takeIf { isReady }) }
}

/** How somebody is described, and how the games against them have gone if there were any. */
@Composable
internal fun withScore(what: String, score: Score?): String =
    if (score == null) what else "$what · " + stringResource(R.string.play_home_score, score.won, score.drawn, score.lost)

@Composable
private fun Friends(actions: HomeActions) {
    ActionCard(Art.SCROLL, stringResource(R.string.play_record_kind), stringResource(R.string.play_record), stringResource(R.string.play_record_detail), actions::record)
    val kind = stringResource(R.string.play_home_two_kind)
    ActionCard(Art.PEOPLE, kind, stringResource(R.string.play_setup_no_clock), stringResource(R.string.play_setup_no_clock_detail), { actions.playFriend(null) })
    for (time in TimeControl.CHOICES) {
        ActionCard(Art.STOPWATCH, kind, timeText(time), stringResource(if (time.increment > 0) R.string.play_setup_increment_detail else R.string.play_setup_clock_detail), { actions.playFriend(time) })
    }
}
