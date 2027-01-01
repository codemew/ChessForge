package com.chessforge.train

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.line
import com.chessforge.board.write
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.coach.CoachWriter
import com.chessforge.coach.Puns
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.coach.spokenOpening
import com.chessforge.design.Art
import com.chessforge.design.ForgeCard
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.design.PillButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.forge
import com.chessforge.engine.Score
import com.chessforge.knowledge.BookMove
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import com.chessforge.study.CardContent
import com.chessforge.study.CardSpace
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.SoundOfCard
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.coach.R as CoachR

interface SparringActions {
    fun play(move: Move)

    /** Shows the good answers. */
    fun show()

    /** On with the answer that was found, or with [instead]. */
    fun goOn(instead: Move? = null)
    fun tryAgain()

    /** Has Professor Hoot play something else. */
    fun replyWith(move: Move)
    fun back()
    fun again()

    /** Takes the position to the laboratory. */
    fun explore()

    /** Plays on from here against the computer. */
    fun playOn()
    fun changeView()
    fun leave()
}

internal val BookMove.score: Score get() = mateIn?.let(Score::Mate) ?: Score.Centipawns(centipawns ?: 0)

/** An opening with Professor Hoot on the other side of the board. He shows the good answers, plays the counters, and asks again later. */
@Composable
fun SparringScreen(ui: SparringUi, actions: SparringActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    val writer = rememberCoachWriter()
    val card = cardContent(ui, writer)
    SoundOfCard(card)
    StudyPage(
        ui.name ?: "sparring",
        {
            ScreenHeader(
                stringResource(R.string.train_sparring_kind),
                (ui.opening?.name ?: ui.name)?.let { spokenOpening(it) } ?: stringResource(R.string.train_sparring_all),
                Modifier.height(GameMetrics.Header),
                onBack = actions::leave,
                backLabel = stringResource(R.string.train_leave),
                titleModifier = Modifier.testTag("status"),
            ) { ViewSwitch(actions::changeView) }
        },
        buttons(ui, actions),
        { room -> Panel(ui, actions, card, writer, room) },
        modifier,
        hinge,
    ) { place ->
        Chessboard(
            position = ui.position,
            orientation = ui.side,
            modifier = place,
            style = LocalBoardStyle.current,
            lastMove = ui.game.plies.lastOrNull()?.move,
            marks = marks(ui),
            interactive = ui.isPlayable,
            onMove = actions::play,
        )
    }
}

/** The best answer in green, the others that the books know in blue, and what punishes a mistake in red. */
private fun marks(ui: SparringUi): BoardMarks = when (val stage = ui.stage) {
    is SparringStage.Asking if stage.isShown -> BoardMarks(arrows = ui.choices.filter { it.isBest || it.isKnown }.associate { it.answer.move to if (it.isBest) Mark.GOOD else Mark.FOCUS })
    is SparringStage.Wrong -> stage.counter?.let { BoardMarks(arrows = mapOf(it to Mark.DANGER)) } ?: BoardMarks.None
    else -> BoardMarks.None
}

@Composable
private fun buttons(ui: SparringUi, actions: SparringActions): List<GameButton> {
    val back = GameButton(stringResource(R.string.train_back), Art.BACK, isEnabled = ui.canGoBack, onClick = actions::back)
    return when (val stage = ui.stage) {
        is SparringStage.Asking if !stage.isShown -> listOf(back, GameButton(stringResource(R.string.train_sparring_show), Art.BULB, isMain = true, onClick = actions::show))
        is SparringStage.Found -> listOf(back, GameButton(stringResource(R.string.train_sparring_on), Art.PAWN, isMain = true) { actions.goOn() })
        is SparringStage.Wrong -> listOf(GameButton(stringResource(R.string.train_try_again), Art.BACK, isMain = true, onClick = actions::tryAgain))
        is SparringStage.Over -> listOf(
            GameButton(stringResource(R.string.train_sparring_play_on), Art.SWORDS, isEnabled = ui.position.terminalState == null, onClick = actions::playOn),
            GameButton(stringResource(R.string.train_sparring_again), Art.OWL, isMain = true, onClick = actions::again),
        )
        else -> listOf(back, GameButton(stringResource(R.string.train_sparring_explore), Art.COMPASS, isEnabled = ui.stage is SparringStage.Asking, onClick = actions::explore))
    }
}

@Composable
private fun cardContent(ui: SparringUi, writer: CoachWriter): CardContent {
    val notation = LocalMoveNotation.current
    val puns = Puns(LocalResources.current)
    val turn = ui.game.plies.size
    fun last(): String = notation.line(ui.game.plies.last().before, listOf(ui.game.plies.last().move))
    fun reason(before: Position, move: Move, why: String?) = why ?: writer.deed(before, move).orEmpty()
    return when (val stage = ui.stage) {
        SparringStage.Waiting -> CardContent(stringResource(R.string.train_sparring_thinking), acts = listOf(Mood.THINKING), isAside = true, isHeard = false, beat = turn)
        is SparringStage.Asking -> {
            val reply = ui.reply
            val count = ui.choices.size
            val task = when {
                stage.isNew -> pluralStringResource(R.plurals.train_sparring_new, count, count)
                stage.isShown -> pluralStringResource(R.plurals.train_sparring_shown, count, count)
                else -> pluralStringResource(R.plurals.train_sparring_recall, count, count)
            }
            if (reply == null) {
                CardContent(
                    (ui.opening?.name ?: ui.name)?.let { spokenOpening(it) } ?: stringResource(R.string.train_sparring_all),
                    ui.guide?.idea ?: stringResource(R.string.train_sparring_begin), next = task, acts = listOf(Mood.WAVING, Mood.SPEAKING, Mood.WATCHING), beat = turn,
                )
            } else {
                val before = ui.game.plies.last().before
                val name = reply.name?.let { spokenOpening(it) }
                CardContent(
                    if (name == null) stringResource(R.string.train_sparring_reply, last()) else stringResource(R.string.train_sparring_reply_name, last(), name),
                    listOf(reason(before, reply.move, reply.why), if (reply.isGood) "" else stringResource(R.string.train_sparring_dubious)).filter { it.isNotEmpty() }.joinToString(" "),
                    next = task,
                    acts = if (reply.isGood) listOf(Mood.SPEAKING, Mood.CURIOUS, Mood.WATCHING) else listOf(Mood.SNEAKY, Mood.WATCHING),
                    beat = turn,
                )
            }
        }
        is SparringStage.Found -> {
            val choice = ui.choices.first { it.answer.move == stage.move }
            CardContent(
                stringResource(R.string.train_sparring_right, last()),
                reason(ui.game.plies.last().before, stage.move, choice.why),
                next = if (ui.choices.size == 1) stringResource(R.string.train_sparring_only) else stringResource(R.string.train_sparring_others),
                meaning = Meaning.GOOD,
                beat = turn,
            )
        }
        SparringStage.Judging -> CardContent(stringResource(R.string.train_sparring_judging), stringResource(R.string.train_sparring_judging_detail), progress = 0 to 0, acts = listOf(Mood.THINKING), beat = turn)
        is SparringStage.Wrong -> wrong(ui, stage, writer, last())
        is SparringStage.Over -> CardContent(
            stringResource(if (stage.isOwnWay) R.string.train_sparring_own_way else R.string.train_sparring_over),
            stage.worth?.let { worth -> writer.evaluation(worth.score, ui.side).let { (words, number) -> stringResource(R.string.train_sparring_worth, words, number) } }.orEmpty(),
            next = knownText(ui.known),
            meaning = Meaning.LEARNED,
            progress = if (ui.known.all == 0) null else ui.known.seen to ui.known.all,
            pun = ui.guide?.pun ?: puns.pick(CoachR.array.coach_pun_learned, turn),
            beat = turn,
        )
    }
}

@Composable
private fun wrong(ui: SparringUi, stage: SparringStage.Wrong, writer: CoachWriter, move: String): CardContent {
    val review = stage.review
    if (review != null) return CardContent(remember(writer, review) { writer.review(review).copy(pun = null) })
    val worth = stage.worth ?: return CardContent(stringResource(R.string.train_sparring_unknown, move), stringResource(R.string.train_sparring_unknown_detail), meaning = Meaning.CAREFUL, beat = ui.game.plies.size)
    val (words, number) = writer.evaluation(worth.score, ui.side)
    val counter = stage.counter?.let { LocalMoveNotation.current.line(ui.position, listOf(it)) }
    return CardContent(
        stringResource(R.string.train_sparring_wrong, move),
        if (counter == null) stringResource(R.string.train_sparring_worth, words, number) else stringResource(R.string.train_sparring_counter, counter, words, number),
        next = stringResource(R.string.train_sparring_wrong_next),
        meaning = Meaning.MISTAKE,
        beat = ui.game.plies.size,
    )
}

/** What he says, and below it the answers, if they are to be seen. */
@Composable
private fun Panel(ui: SparringUi, actions: SparringActions, card: CardContent, writer: CoachWriter, modifier: Modifier) = BoxWithConstraints(modifier) {
    val isOpen = ui.stage is SparringStage.Found || (ui.stage as? SparringStage.Asking)?.isShown == true
    val offersOthers = ui.stage is SparringStage.Asking && ui.others.isNotEmpty()
    // With very little room the card opens over the page, and the board shows the answers with its arrows.
    if (!isOpen && !offersOthers || maxHeight < 200.dp) return@BoxWithConstraints CardSpace(card, Modifier.fillMaxSize())
    Column(Modifier.fillMaxSize(), Arrangement.spacedBy(8.dp)) {
        CardSpace(card, Modifier.fillMaxWidth().heightIn(max = this@BoxWithConstraints.maxHeight * if (isOpen) 0.48f else 0.66f))
        ForgeCard(Modifier.fillMaxWidth().weight(1f, fill = false).testTag("answers")) {
            // Other answers start at the top again.
            key(ui.game.plies.size) {
                Column(Modifier.fillMaxWidth().verticalScroll(rememberScrollState()).padding(horizontal = 14.dp, vertical = 8.dp), Arrangement.spacedBy(4.dp)) {
                    if (isOpen) for (choice in ui.choices) ChoiceRow(ui, choice, writer) { if (ui.stage is SparringStage.Found) actions.goOn(choice.answer.move) else actions.play(choice.answer.move) }
                    if (offersOthers) Others(ui, actions)
                }
            }
        }
    }
}

/** A good answer: its name, why it is played, what is played against it, and how much of what follows is known. */
@Composable
private fun ChoiceRow(ui: SparringUi, choice: Choice, writer: CoachWriter, onClick: () -> Unit) {
    val notation = LocalMoveNotation.current
    // Once it has been found, the move is on the board already.
    val before = if (ui.stage is SparringStage.Found) ui.game.plies.last().before else ui.position
    val move = choice.answer.move
    val after = before.play(move)
    Sounding(Sound.CHOOSE) {
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.small).clickable(role = Role.Button, onClick = onClick).defaultMinSize(minHeight = 48.dp).padding(vertical = 6.dp).testTag("answer:${move.uci}"),
            Arrangement.spacedBy(12.dp),
        ) {
            Column(Modifier.weight(1f)) {
                val name = choice.name?.let { spokenOpening(it) }
                Text(listOfNotNull(notation.line(before, listOf(move)), name).joinToString(" · "), style = MaterialTheme.typography.titleSmall)
                val why = remember(writer, choice) { choice.why ?: writer.deed(before, move, null) }
                if (why != null) Quiet(why)
                if (choice.counters.isNotEmpty()) Text(
                    pluralStringResource(R.plurals.train_sparring_counters, choice.counters.size, choice.counters.withIndex().joinToString(", ") { (index, counter) -> if (index == 0) notation.line(after, listOf(counter)) else notation.write(San.format(after, counter)) }),
                    style = MaterialTheme.typography.bodyMedium,
                )
                if (choice.behind.all > 0) Text(
                    pluralStringResource(R.plurals.train_sparring_behind, choice.behind.all, choice.behind.seen, choice.behind.all),
                    color = MaterialTheme.colorScheme.primary,
                    style = MaterialTheme.typography.labelMedium,
                )
            }
            Text(writer.evaluation(choice.answer.score, ui.side).second, color = MaterialTheme.forge.good.strong, style = MaterialTheme.typography.titleSmall)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Others(ui: SparringUi, actions: SparringActions) {
    val notation = LocalMoveNotation.current
    val before = ui.game.plies.last().before
    Text(stringResource(R.string.train_sparring_instead), Modifier.padding(top = 4.dp).semantics { heading() }, style = MaterialTheme.typography.titleSmall)
    FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), itemVerticalAlignment = Alignment.CenterVertically) {
        for (other in ui.others) PillButton(notation.line(before, listOf(other.move)), { actions.replyWith(other.move) })
    }
}
