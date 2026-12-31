package com.chessforge.learn

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.key
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringArrayResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.BoardTouch
import com.chessforge.board.Chessboard
import com.chessforge.board.LocalBoardStyle
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Move
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.coach.Puns
import com.chessforge.coach.Remark
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ForgeBackground
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.design.PrimaryButton
import com.chessforge.design.Quiet
import com.chessforge.design.ScreenHeader
import com.chessforge.design.SecondaryButton
import com.chessforge.design.Stars
import com.chessforge.design.sentences
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.Sight
import com.chessforge.knowledge.Step
import com.chessforge.player.Confidence
import com.chessforge.player.Outcome
import com.chessforge.sound.LocalSounds
import com.chessforge.sound.Sound
import com.chessforge.sound.SoundOnce
import com.chessforge.study.CardChoice
import com.chessforge.study.CardContent
import com.chessforge.study.GameButton
import com.chessforge.study.GameMetrics
import com.chessforge.study.Hinge
import com.chessforge.study.StudyPage
import com.chessforge.study.ViewSwitch
import com.chessforge.coach.R as CoachR

interface StudyActions {
    fun play(move: Move)
    fun touch(square: Square)

    /** @param index as the lesson lists its answers. */
    fun answer(index: Int)
    fun help()

    /** Nothing to touch. */
    fun none()
    fun sure(confidence: Confidence)
    fun tryAgain()
    fun next()
    fun back()

    /** Another lesson, in place of what is finished. */
    fun open(lesson: Lesson)

    /** The same training with new tasks. */
    fun again()

    /** From the board on a table to the flat one, or back. */
    fun changeView()
    fun leave()
}

/** A lesson, a revision, an examination or a training at the board, laid out like a game. */
@Composable
fun StudyScreen(state: StudyState, actions: StudyActions, modifier: Modifier = Modifier, hinge: Hinge? = null) {
    when (state) {
        StudyState.Loading -> ForgeBackground(modifier.fillMaxSize()) {}
        is StudyState.Finished -> ForgeBackground(modifier.fillMaxSize()) { Finished(state, actions) }
        is StudyState.Ready -> {
            val ui = state.ui
            val review = (ui.stage as? Stage.NotYet)?.review ?: (ui.stage as? Stage.Predicted)?.takeIf { !it.isRight }?.review
            // An explanation says where the pieces are, so it has to wait until they can be seen.
            val remark = review?.takeIf { !ui.isUnseen }?.let {
                val writer = rememberCoachWriter()
                remember(writer, it) { writer.warning(it, 2) }
            }
            StudyPage(ui.lesson?.id ?: "${ui.kind}", { StudyHeader(ui, actions) }, cardContent(ui, remark, actions), buttons(ui, actions), modifier, hinge) { place ->
                Box(place) {
                    Chessboard(
                        position = ui.position,
                        orientation = ui.step.view,
                        modifier = Modifier.fillMaxSize(),
                        style = LocalBoardStyle.current,
                        lastMove = ui.lastMove.takeIf { !ui.isUnseen },
                        marks = remark?.marks ?: marks(ui),
                        seen = ui.seen,
                        interactive = ui.isPlayable,
                        touch = (ui.step as? Step.Touch)?.takeIf { ui.stage is Stage.Thinking }?.let { BoardTouch(it.squares, actions::touch) }
                            ?: (ui.step as? Step.Place)?.takeIf { ui.stage is Stage.Thinking }?.let { BoardTouch(emptySet(), actions::touch) },
                        onMove = actions::play,
                    )
                    val isFound = ui.stage is Stage.Done && ui.stage.outcome != Outcome.SHOWN && ui.kind != StudyKind.EXAMINATION
                    if (isFound && ui.step !is Step.Ask) key(ui.number) { Stars(Modifier.matchParentSize()) }
                }
            }
        }
    }
}

@Composable
private fun StudyHeader(ui: StudyUi, actions: StudyActions) = ScreenHeader(
    stringResource(
        when (ui.kind) {
            StudyKind.LESSON -> R.string.learn_kind_lesson
            StudyKind.GAME -> R.string.learn_kind_game
            StudyKind.REVISION -> R.string.learn_kind_revision
            StudyKind.EXAMINATION -> R.string.learn_kind_examination
            else -> R.string.learn_kind_training
        },
        ui.number, ui.total,
    ),
    studyName(ui.kind, ui.name),
    Modifier.height(GameMetrics.Header),
    onBack = actions::leave,
    backLabel = stringResource(R.string.learn_leave),
    titleModifier = Modifier.testTag("status"),
) { ViewSwitch(actions::changeView) }

/** The lesson, or what the puzzles are about, or the kind of training. */
@Composable
private fun studyName(kind: StudyKind, name: String): String = when {
    !kind.isTraining -> name
    kind == StudyKind.PUZZLES && name.isNotEmpty() -> THEMES[name]?.let { stringResource(it) } ?: name
    else -> stringResource(kind.label)
}

private fun marks(ui: StudyUi): BoardMarks {
    val stage = ui.stage
    // An examination does not give away what was wrong.
    if (stage is Stage.Done && ui.kind == StudyKind.EXAMINATION) return BoardMarks.None
    return when (val step = ui.step) {
        is Step.Show -> {
            val told = (stage as Stage.Reading).told
            val pointers = step.pointers
            when {
                told == 0 -> BoardMarks(
                    pointers.look.associateWith { Mark.FOCUS } + pointers.good.associateWith { Mark.GOOD } + pointers.danger.associateWith { Mark.DANGER },
                    pointers.arrows.associateWith { Mark.FOCUS },
                )
                step.moves[told - 1].isMistake -> BoardMarks(arrows = mapOf(step.moves[told - 1].move to Mark.DANGER))
                else -> BoardMarks.None
            }
        }
        is Step.Find -> when {
            (stage as? Stage.Thinking)?.help == 2 && !ui.isUnseen -> BoardMarks(mapOf(step.problem.line[ui.played].from to Mark.FOCUS))
            else -> BoardMarks.None
        }
        is Step.Touch -> BoardMarks(
            listOfNotNull(step.from.takeIf { !ui.isUnseen }).associateWith { Mark.FOCUS } + ui.touched.associateWith { Mark.GOOD } + listOfNotNull(ui.missed).associateWith { Mark.DANGER },
        )
        is Step.Place -> BoardMarks(listOfNotNull(ui.missed).associateWith { Mark.DANGER })
        is Step.Avoid, is Step.Ask -> BoardMarks.None
    }
}

@Composable
private fun buttons(ui: StudyUi, actions: StudyActions): List<GameButton> {
    val back = GameButton(stringResource(R.string.learn_back), Art.BACK, onClick = actions::back).takeIf { ui.canGoBack }
    val stage = ui.stage
    val isDone = stage is Stage.Reading || stage is Stage.Done || stage is Stage.Predicted
    val isEnd = ui.isLast && (stage is Stage.Done || stage is Stage.Reading && stage.told == (ui.step as Step.Show).moves.size)
    val next = GameButton(stringResource(if (isEnd) R.string.learn_finish else R.string.learn_next), if (isEnd) Art.FLAG else Art.PAWN, isMain = true, isEnabled = isDone, onClick = actions::next)
    val again = GameButton(stringResource(R.string.learn_again), Art.BACK, isMain = true, onClick = actions::tryAgain)
    val help = GameButton(helpLabel(ui), Art.BULB, isEnabled = stage is Stage.Thinking || stage == Stage.Predicting, onClick = actions::help)
    return when (stage) {
        is Stage.Reading, is Stage.Done -> listOfNotNull(back, next)
        is Stage.NotYet, is Stage.AlmostRight -> listOf(again)
        is Stage.Predicted -> listOf(next)
        is Stage.Thinking if asksForAny(ui.step) ->
            listOf(help, GameButton(stringResource(R.string.learn_none), Art.CHECK, onClick = actions::none))
        else -> listOf(help, next)
    }
}

@Composable
private fun helpLabel(ui: StudyUi): String {
    val help = (ui.stage as? Stage.Thinking)?.help ?: 0
    return stringResource(
        when {
            ui.kind == StudyKind.EXAMINATION || ui.stage == Stage.Predicting -> R.string.learn_no_idea
            ui.isUnseen -> R.string.learn_show_board
            ui.step is Step.Avoid && help == 0 -> R.string.learn_hint
            ui.step is Step.Place && ui.step.isHeardOnce && ui.touched.isNotEmpty() && help == 0 -> R.string.learn_place_again
            ui.step !is Step.Find || help >= 2 -> R.string.learn_show_me
            help == 1 -> R.string.learn_which_piece
            else -> R.string.learn_hint
        },
    )
}

@Composable
private fun cardContent(ui: StudyUi, remark: Remark?, actions: StudyActions): CardContent = when (val stage = ui.stage) {
    is Stage.Reading -> reading(ui, ui.step as Step.Show, stage)
    Stage.Watching ->
        if (ui.isUnseen) CardContent(stringResource(R.string.learn_your_turn), told(ui).orEmpty(), acts = listOf(Mood.SPEAKING, Mood.THINKING)) else CardContent(stringResource(R.string.learn_watch), words(ui), acts = listOf(Mood.POINTING))
    is Stage.Sure -> CardContent(
        stringResource(R.string.learn_sure),
        stringResource(R.string.learn_sure_detail),
        acts = listOf(Mood.CURIOUS),
        choices = listOf(Confidence.GUESSING to R.string.learn_sure_guessing, Confidence.FAIRLY to R.string.learn_sure_fairly, Confidence.CERTAIN to R.string.learn_sure_certain)
            .map { (confidence, label) -> CardChoice(stringResource(label)) { actions.sure(confidence) } },
    )
    Stage.Predicting -> CardContent(
        stringResource(R.string.learn_predict),
        stringResource(if (ui.position.sideToMove == Side.WHITE) R.string.learn_predict_white else R.string.learn_predict_black),
        acts = listOf(Mood.CURIOUS, Mood.THINKING),
    )
    is Stage.Predicted -> predicted(ui, stage, remark)
    is Stage.Thinking -> thinking(ui, stage, actions)
    is Stage.Checking -> CardContent(stringResource(R.string.learn_checking), progress = 0 to 0, acts = listOf(Mood.THINKING))
    is Stage.NotYet -> if (ui.step is Step.Avoid && stage.move == ui.step.slip) {
        CardContent(stringResource(R.string.learn_trapped), ui.step.why, meaning = Meaning.TRAP, acts = listOf(Mood.SHOCKED, Mood.COMFORTING), beat = stage)
    } else CardContent(
        stringResource(R.string.learn_not_yet),
        remark?.short ?: stringResource(R.string.learn_not_yet_detail),
        remark?.more.orEmpty(),
        remark?.meaning ?: Meaning.CAREFUL,
        pun = remark?.pun,
        acts = listOf(Mood.WINCING, Mood.COMFORTING),
        beat = stage,
    )
    is Stage.AlmostRight -> CardContent(
        stringResource(R.string.learn_almost),
        (ui.step as? Step.Find)?.other ?: stringResource(if (ui.kind == StudyKind.REPERTOIRE) R.string.learn_almost_line else R.string.learn_almost_detail),
        meaning = Meaning.CAREFUL,
        acts = listOf(Mood.PLEASED, Mood.CURIOUS),
        beat = stage,
    )
    is Stage.Done -> done(ui, ui.step as Step.Task, stage)
}

@Composable
private fun reading(ui: StudyUi, step: Step.Show, stage: Stage.Reading): CardContent {
    if (stage.told == 0) return CardContent(
        stringResource(if (step.isWarning) R.string.learn_warning else R.string.learn_look),
        step.words,
        meaning = if (step.isWarning) Meaning.CAREFUL else Meaning.PLAIN,
        acts = when {
            step.isWarning -> listOf(Mood.ALERT, Mood.SPEAKING)
            step.pointers.isEmpty -> listOf(Mood.SPEAKING, Mood.WATCHING)
            else -> listOf(Mood.SPEAKING, Mood.POINTING)
        },
        beat = ui.number,
    )
    val told = step.moves[stage.told - 1]
    // Until the next thing is said, the last one stands.
    val words = step.moves.take(stage.told).lastOrNull { it.words != null }?.words ?: step.words
    val before = remember(step, stage.told) { step.moves.take(stage.told - 1).fold(step.position) { position, move -> position.play(move.move) } }
    val san = LocalMoveNotation.current.write(remember(before, told) { San.format(before, told.move) })
    return CardContent(
        if (told.isMistake) stringResource(R.string.learn_mistake, san) else san,
        words,
        meaning = if (told.isMistake) Meaning.MISTAKE else Meaning.PLAIN,
        acts = if (told.isMistake) listOf(Mood.WINCING, Mood.SPEAKING) else if (told.words != null) listOf(Mood.SPEAKING, Mood.WATCHING) else listOf(Mood.WATCHING),
        beat = stage.told,
    )
}

/** What the other side really answers, and why, if the player expected something else. */
@Composable
private fun predicted(ui: StudyUi, stage: Stage.Predicted, remark: Remark?): CardContent {
    val problem = (ui.step as Step.Find).problem
    val real = LocalMoveNotation.current.write(remember(ui) { San.format(problem.after(ui.played), problem.line[ui.played]) })
    return when {
        stage.move == problem.line[ui.played] -> CardContent(stringResource(R.string.learn_predict_right), stringResource(R.string.learn_predict_right_detail), meaning = Meaning.GOOD, acts = listOf(Mood.DELIGHTED, Mood.PROUD))
        stage.isRight -> CardContent(stringResource(R.string.learn_predict_right), stringResource(R.string.learn_predict_other, real), meaning = Meaning.GOOD)
        else -> CardContent(
            stringResource(R.string.learn_predict_wrong),
            stringResource(R.string.learn_predict_wrong_detail, real),
            listOfNotNull(remark?.short) + remark?.more.orEmpty(),
            Meaning.CAREFUL,
            acts = listOf(Mood.SHOCKED, Mood.SPEAKING),
        )
    }
}

@Composable
private fun words(ui: StudyUi): String {
    val resources = LocalResources.current
    val step = ui.step as Step.Task
    val told = told(ui)
    val notation = LocalMoveNotation.current
    return when {
        ui.kind == StudyKind.REPERTOIRE -> stringResource(if (step.view == Side.WHITE) R.string.learn_line_white else R.string.learn_line_black, step.words)
        !ui.isUnseen -> resources.taskWords(step, notation)
        ui.sight == Sight.Blind -> listOfNotNull(resources.blindWords(step), told).joinToString(" ")
        step is Step.Touch -> "$told ${resources.taskWords(step, notation)}"
        else -> "${resources.taskWords(step, notation)} ${told ?: stringResource(R.string.learn_still_begin)}"
    }
}

/** The moves that are not shown, or null while there are none. */
@Composable
private fun told(ui: StudyUi): String? {
    val (start, moves) = ui.told?.takeIf { it.second.isNotEmpty() } ?: return null
    val line = LocalMoveNotation.current.line(start, moves)
    return stringResource(if (ui.kind == StudyKind.FOLLOWING) R.string.learn_following_told else R.string.learn_still_told, line)
}

@Composable
private fun thinking(ui: StudyUi, stage: Stage.Thinking, actions: StudyActions): CardContent {
    val resources = LocalResources.current
    val title = stringResource(
        when {
            ui.step is Step.Ask -> R.string.learn_question
            ui.step is Step.Find && ui.step.isGuided -> R.string.learn_together
            ui.kind == StudyKind.LESSON && ui.step.words.isEmpty() -> R.string.learn_on_your_own
            else -> R.string.learn_your_turn
        },
    )
    return when (val step = ui.step as Step.Task) {
        is Step.Find -> CardContent(
            title,
            if (ui.played > 0 && !ui.isUnseen) stringResource(R.string.learn_find_more) else words(ui),
            next = if (stage.help > 0 && ui.played == 0) resources.hint(step) else null,
            sound = if (stage.help > 0) Sound.HINT else if (ui.played > 0 && ui.kind != StudyKind.EXAMINATION) Sound.RIGHT else null,
            acts = waiting(ui, stage),
            beat = ui.number to ui.played,
        )
        is Step.Avoid -> CardContent(title, words(ui), next = if (stage.help > 0) stringResource(R.string.learn_trap_hint) else null, meaning = if (stage.help > 0) Meaning.CAREFUL else Meaning.PLAIN, sound = Sound.HINT.takeIf { stage.help > 0 }, acts = listOf(Mood.SNEAKY), beat = ui.number)
        is Step.Touch -> {
            val left = step.squares.size - ui.touched.size
            CardContent(
                title,
                words(ui),
                next = when {
                    ui.missedAll -> stringResource(R.string.learn_none_wrong)
                    ui.missed != null -> stringResource(R.string.learn_touch_wrong, "${ui.missed}")
                    // How many there are is part of the question.
                    step.look?.isOpen == true -> null
                    else -> pluralStringResource(R.plurals.learn_touch_left, left, left)
                },
                progress = if (step.look?.isOpen == true) null else ui.touched.size to step.squares.size,
                sound = if (ui.missed != null || ui.missedAll) Sound.WRONG else if (ui.touched.isNotEmpty()) Sound.RIGHT else null,
                acts = when {
                    ui.missed != null || ui.missedAll -> listOf(Mood.WINCING, Mood.CURIOUS)
                    ui.touched.isNotEmpty() -> listOf(Mood.PLEASED, Mood.WATCHING)
                    else -> waiting(ui, stage)
                },
                beat = Triple(ui.number, ui.touched.size, ui.missed),
            )
        }
        is Step.Place -> CardContent(
            title,
            resources.placeWords(step, ui.touched.size, hearsAgain = stage.help > 0),
            next = if (ui.missed != null) stringResource(R.string.learn_place_wrong, "${ui.missed}") else null,
            progress = ui.touched.size to step.pieces.size,
            sound = if (ui.missed != null) Sound.WRONG else if (ui.touched.isNotEmpty()) Sound.RIGHT else null,
            acts = when {
                ui.missed != null -> listOf(Mood.WINCING, Mood.CURIOUS)
                ui.touched.isNotEmpty() -> listOf(Mood.PLEASED, Mood.WATCHING)
                else -> listOf(Mood.SPEAKING, Mood.THINKING)
            },
            beat = Triple(ui.number, ui.touched.size, ui.missed),
        )
        is Step.Ask -> CardContent(
            title,
            step.words,
            next = if (ui.ruledOut.isEmpty()) null else stringResource(R.string.learn_answer_wrong),
            sound = if (ui.ruledOut.isEmpty()) null else Sound.WRONG,
            acts = if (ui.ruledOut.isEmpty()) listOf(Mood.CURIOUS) else listOf(Mood.WINCING, Mood.CURIOUS),
            beat = ui.number to ui.ruledOut.size,
            choices = ui.answers.map { index ->
                if (index in ui.ruledOut) CardChoice(step.answers[index], verdict = false) else CardChoice(step.answers[index]) { actions.answer(index) }
            },
        )
    }
}

/** While the player thinks: curious at first, and patient after that. */
private fun waiting(ui: StudyUi, stage: Stage.Thinking): List<Mood> = when {
    ui.kind == StudyKind.EXAMINATION -> listOf(Mood.WATCHING)
    stage.help > 0 -> listOf(Mood.POINTING)
    ui.played > 0 -> listOf(Mood.PLEASED, Mood.CURIOUS)
    else -> listOf(Mood.CURIOUS, Mood.WATCHING)
}

@Composable
private fun done(ui: StudyUi, step: Step.Task, stage: Stage.Done): CardContent {
    if (ui.kind == StudyKind.EXAMINATION) return CardContent(stringResource(R.string.learn_noted), stringResource(R.string.learn_noted_detail), sound = Sound.MARK, acts = listOf(Mood.WATCHING))
    val seed = step.id.hashCode()
    val right = stringArrayResource(R.array.learn_right)
    return CardContent(
        when (stage.outcome) {
            Outcome.ALONE -> right[seed.mod(right.size)]
            Outcome.WITH_HELP -> stringResource(R.string.learn_right_helped)
            Outcome.SHOWN -> stringResource(R.string.learn_shown)
        },
        step.praise ?: stringResource(
            when (stage.outcome) {
                Outcome.ALONE -> R.string.learn_done_alone
                Outcome.WITH_HELP -> R.string.learn_done_helped
                Outcome.SHOWN -> R.string.learn_done_shown
            },
        ),
        meaning = if (stage.outcome == Outcome.SHOWN) Meaning.PLAIN else Meaning.LEARNED,
        acts = when (stage.outcome) {
            Outcome.ALONE -> listOf(if (ui.number % 2 == 0) Mood.DELIGHTED else Mood.CELEBRATING, Mood.PROUD)
            Outcome.WITH_HELP -> listOf(Mood.PLEASED, Mood.WATCHING)
            Outcome.SHOWN -> listOf(Mood.COMFORTING)
        },
        beat = ui.number,
        choices = if (step is Step.Ask) listOf(CardChoice(step.answers.first(), verdict = true)) else emptyList(),
        // Not after every task, or the jokes wear off.
        pun = if (stage.outcome != Outcome.SHOWN && step is Step.Find && ui.number % 2 == 0) Puns(LocalResources.current).pick(step.puns, seed) else null,
    )
}

@Composable
private fun Finished(state: StudyState.Finished, actions: StudyActions) {
    val alone = state.outcomes.count { it == Outcome.ALONE }
    val isGood = !state.isForgotten
    val hasPassed = isGood && (state.kind != StudyKind.EXAMINATION || state.isPassed)
    SoundOnce("finished", if (hasPassed) Sound.FINISHED else Sound.WRONG)
    Box(Modifier.fillMaxSize()) {
        Column(Modifier.fillMaxSize().safeDrawingPadding().verticalScroll(rememberScrollState()).padding(24.dp), Arrangement.Center, Alignment.CenterHorizontally) {
            Column(Modifier.widthIn(max = 460.dp), Arrangement.spacedBy(12.dp), Alignment.CenterHorizontally) {
                val acts = when {
                    !hasPassed -> listOf(Mood.COMFORTING)
                    state.outcomes.isEmpty() || alone * 2 >= state.outcomes.size -> listOf(Mood.CELEBRATING)
                    else -> listOf(Mood.PLEASED, Mood.PROUD)
                }
                val headline = stringResource(
                    when {
                        state.kind == StudyKind.LESSON -> R.string.learn_lesson_over
                        state.kind == StudyKind.GAME -> R.string.learn_game_over
                        state.isPassed -> R.string.learn_examination_passed
                        state.kind == StudyKind.EXAMINATION -> R.string.learn_examination_over
                        state.kind.isTraining -> R.string.learn_training_over
                        isGood -> R.string.learn_revision_over
                        else -> R.string.learn_revision_faded
                    },
                )
                val result = if (state.outcomes.isEmpty()) null else pluralStringResource(R.plurals.learn_result, state.outcomes.size, alone, state.outcomes.size)
                val sounds = LocalSounds.current
                HootsVoice("finished", acts, wait = if (hasPassed) 1_600 else 1_000) { sentences(headline, result, state.results.singleOrNull()?.lesson?.pun) }
                Hoot(acts, 148.dp, isTalking = { sounds.isTalking })
                Text(
                    headline,
                    Modifier.semantics { heading() },
                    style = MaterialTheme.typography.headlineLarge,
                    textAlign = TextAlign.Center,
                )
                Text(studyName(state.kind, state.name), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                if (result != null) Text(
                    result,
                    style = MaterialTheme.typography.bodyLarge,
                    textAlign = TextAlign.Center,
                )
                when (state.kind) {
                    StudyKind.LESSON, StudyKind.GAME -> {
                        Text(state.results.single().lesson!!.pun, style = MaterialTheme.typography.bodyLarge.copy(fontStyle = FontStyle.Italic), textAlign = TextAlign.Center)
                        Quiet(stringResource(if (state.kind == StudyKind.GAME) R.string.learn_game_detail else R.string.learn_returns))
                    }
                    StudyKind.REVISION -> {
                        Text(stringResource(if (isGood) R.string.learn_returns else R.string.learn_read_again), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
                        val pun = if (isGood) CoachR.array.coach_pun_learned else CoachR.array.coach_pun_second_look
                        Quiet(Puns(LocalResources.current).pick(pun, state.name.hashCode() + alone))
                    }
                    StudyKind.EXAMINATION -> Report(state, actions)
                    else -> Trained(state)
                }
                val next = state.next
                if (next != null) PrimaryButton(stringResource(R.string.learn_following, next.name), { actions.open(next) }, Modifier.padding(top = 16.dp).fillMaxWidth())
                if (state.kind.isTraining) {
                    PrimaryButton(stringResource(R.string.learn_once_more), actions::again, Modifier.padding(top = 16.dp).fillMaxWidth())
                    SecondaryButton(stringResource(R.string.learn_to_training), actions::leave, Modifier.fillMaxWidth())
                } else if (state.kind == StudyKind.REVISION && !isGood) {
                    PrimaryButton(stringResource(R.string.learn_open_lesson), { actions.open(state.results.single().lesson!!) }, Modifier.padding(top = 16.dp).fillMaxWidth())
                    SecondaryButton(stringResource(if (state.kind == StudyKind.GAME) R.string.learn_to_training else R.string.learn_to_academy), actions::leave, Modifier.fillMaxWidth())
                } else if (next != null) {
                    SecondaryButton(stringResource(if (state.kind == StudyKind.GAME) R.string.learn_to_training else R.string.learn_to_academy), actions::leave, Modifier.fillMaxWidth())
                } else {
                    PrimaryButton(stringResource(if (state.kind == StudyKind.GAME) R.string.learn_to_training else R.string.learn_to_academy), actions::leave, Modifier.padding(top = 16.dp).fillMaxWidth())
                }
            }
        }
        if (alone > 0 && isGood) Stars(Modifier.matchParentSize())
    }
}

/** What the training has changed. */
@Composable
private fun Trained(state: StudyState.Finished) {
    state.strength?.let { (now, before) ->
        Text(stringResource(R.string.learn_strength, now), style = MaterialTheme.typography.headlineSmall)
        if (now > before) Quiet(pluralStringResource(R.plurals.learn_strength_up, now - before, now - before))
        if (now < before) Quiet(pluralStringResource(R.plurals.learn_strength_down, before - now, before - now))
    }
    val (asked, foreseen) = state.predictions
    if (asked > 0) Text(pluralStringResource(R.plurals.learn_foreseen, asked, foreseen, asked), style = MaterialTheme.typography.bodyLarge, textAlign = TextAlign.Center)
    Quiet(Puns(LocalResources.current).pick(CoachR.array.coach_pun_praise, state.outcomes.hashCode()))
}

/** What the examination says about every lesson. */
@Composable
private fun Report(state: StudyState.Finished, actions: StudyActions) = Column(Modifier.fillMaxWidth(), Arrangement.spacedBy(8.dp)) {
    val (known, open) = state.results.partition { result -> result.outcomes.all { it == Outcome.ALONE } }
    for (lesson in open.mapNotNull { it.lesson }) SecondaryButton(stringResource(R.string.learn_examination_open, lesson.name), { actions.open(lesson) }, Modifier.fillMaxWidth())
    for (lesson in known.mapNotNull { it.lesson }) Row(Modifier.fillMaxWidth().padding(horizontal = 8.dp), Arrangement.spacedBy(10.dp), Alignment.CenterVertically) {
        ArtImage(Art.CHECK, 22.dp)
        Text(lesson.name, style = MaterialTheme.typography.titleSmall)
    }
    if (known.isNotEmpty()) Quiet(stringResource(R.string.learn_examination_good))
}

/** Whether "there is none" can be the answer. */
private fun asksForAny(step: Step): Boolean = (step as? Step.Touch)?.look?.isOpen == true
