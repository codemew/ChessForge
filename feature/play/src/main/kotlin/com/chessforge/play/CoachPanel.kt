package com.chessforge.play

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.remember
import androidx.compose.ui.platform.LocalResources
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.analysis.Thought
import com.chessforge.board.BoardMarks
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Side
import com.chessforge.coach.Puns
import com.chessforge.coach.Remark
import com.chessforge.coach.TalkWriter
import com.chessforge.coach.glyph
import com.chessforge.coach.label
import com.chessforge.coach.remedy
import com.chessforge.coach.rememberCoachWriter
import com.chessforge.coach.retold
import com.chessforge.coach.spokenOpening
import com.chessforge.design.Meaning
import com.chessforge.design.Mood
import com.chessforge.game.Coaching
import com.chessforge.game.GameMode
import com.chessforge.game.Style
import com.chessforge.knowledge.Ambush
import com.chessforge.learn.THEMES
import com.chessforge.player.theme
import com.chessforge.sound.Sound
import com.chessforge.study.CardContent
import com.chessforge.study.CardRow
import com.chessforge.study.asideContent
import com.chessforge.study.say
import kotlinx.coroutines.delay
import com.chessforge.coach.R as PunR

/** What the coach says about the position on the board, or null when it says nothing about it. */
@Composable
private fun currentRemark(ui: GameUiState): Remark? {
    val writer = rememberCoachWriter()
    val resources = LocalResources.current
    val seed = ui.punSeed
    val review = ui.review
    val judged = review?.takeIf { !it.overview }?.found?.of(ui.shownPly)
    return remember(writer, resources, seed, ui.coach, judged, ui.ambushStage) {
        val coach = ui.coach
        when {
            judged != null -> writer.review(judged, seed)
            coach is CoachState.Hint -> writer.hint(coach.advice, coach.step)
            coach is CoachState.Warning -> writer.warning(coach.review, coach.step, coach.trap, seed)
            coach is CoachState.Talk && ui.ambushStage == null -> TalkWriter(resources, writer, (ui.mode as GameMode.VersusComputer).humanSide, seed).talk(coach)
            else -> null
        }
    }
}

/** What to point at on the board. Nothing while an earlier position or another line is shown. */
@Composable
internal fun currentMarks(ui: GameUiState): BoardMarks {
    val remark = currentRemark(ui)
    val fits = if (ui.review != null) ui.review.variation == null else !ui.isLookingBack
    return remark?.marks?.takeIf { fits } ?: BoardMarks.None
}

/** The teacher's card, or null while the teacher has nothing to say. */
@Composable
internal fun coachContent(ui: GameUiState, actions: GameActions, onAsk: (Question) -> Unit): CardContent? {
    // Without a storyteller, which is how the app comes, this is the coach's own remark.
    val remark = retold(currentRemark(ui), ui.position)
    val review = ui.review
    if (review != null) return reviewContent(ui, review, remark, actions)
    return when (val coach = ui.coach) {
        is CoachState.Hint -> CardContent(
            checkNotNull(remark).let { if (coach.isHabit && coach.step == 1) it.copy(next = stringResource(R.string.play_hint_habit)) else it },
            actions = when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_where) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_move) to actions::askCoach)
                else -> emptyList()
            },
            onClose = actions::dismissCoach,
            acts = coach.acts,
            sound = Sound.HINT,
        )
        is CoachState.Warning -> CardContent(
            checkNotNull(remark),
            listOfNotNull(reminder(ui, coach)),
            when (coach.step) {
                1 -> listOf(stringResource(R.string.play_coach_why) to actions::askCoach)
                2 -> listOf(stringResource(R.string.play_coach_better) to actions::askCoach)
                else -> emptyList()
            },
            acts = coach.acts,
            // Like his first words, which do not say yet how bad it is.
            sound = Sound.CAREFUL,
        )
        CoachState.Failed -> CardContent(
            stringResource(R.string.play_coach_failed),
            stringResource(R.string.play_coach_failed_detail),
            actions = listOf(stringResource(R.string.play_try_again) to actions::askCoach),
            onClose = actions::dismissCoach,
            acts = coach.acts,
        )
        CoachState.Thinking -> CardContent(stringResource(R.string.play_coach_thinking), onClose = actions::dismissCoach, progress = 0 to 0, acts = coach.acts)
        is CoachState.Talk -> ambushContent(ui, actions) ?: CardContent(checkNotNull(remark), actions = talkActions(coach, actions), onClose = actions::dismissCoach, acts = coach.acts)
        CoachState.Silent -> ambushContent(ui, actions) ?: greeting(ui, onAsk) ?: aside(ui, onAsk)
    }
}

/** He is there at every turn, with a word in passing or just a look. Whoever taps him gets a joke. */
@Composable
private fun aside(ui: GameUiState, onAsk: (Question) -> Unit): CardContent? {
    val game = ui.game
    val steps by produceState(0, game.plies.size, ui.isLookingBack) {
        value = 0
        for ((index, seconds) in PATIENCE_SECONDS.withIndex()) {
            delay((seconds - (PATIENCE_SECONDS.getOrNull(index - 1) ?: 0)) * 1_000L)
            value = index + 1
        }
    }
    val reaction = remember(ui, steps) { whileWaiting(ui, steps) ?: reactionTo(ui) } ?: return null
    if (Mood.ASLEEP in reaction.acts) {
        return CardContent(stringResource(R.string.play_asleep), acts = reaction.acts, tag = "aside", isAside = true, isHeard = false, onPoke = stringResource(R.string.play_wake) to { onAsk(Question.COACHING) })
    }
    return asideContent(reaction, ui.phrases, ui.shownPly, beat = game.plies.size to steps, isHeard = isHeard(ui, reaction, isAboutMove = steps == 0))
}

/** What can be answered to something the teacher said without being asked. */
@Composable
private fun talkActions(talk: CoachState.Talk, actions: GameActions): List<Pair<String, () -> Unit>> {
    val ahead = talk.ahead
    val back = talk.back
    return buildList {
        when (ahead) {
            is Thought.Offer -> {
                add(stringResource(R.string.play_talk_teach) to actions::acceptLesson)
                add(stringResource(R.string.play_talk_not_today) to actions::dismissCoach)
            }
            is Thought.LessonMove -> if (ahead.isRecall && !ahead.isOpen) add(stringResource(R.string.play_talk_show_me) to actions::revealTalk)
            is Thought.TrapIdea -> if (!ahead.isOpen) add(stringResource(R.string.play_talk_trap) to actions::revealTalk)
            is Thought.TrapSprung, is Thought.Nudge -> add(stringResource(R.string.play_coach_where) to actions::askCoach)
            is Thought.Moment, is Thought.BeenHere -> add(stringResource(R.string.play_talk_hint) to actions::askCoach)
            else -> if (back is Thought.Slip && !back.isOpen) add(stringResource(R.string.play_coach_better) to actions::revealTalk)
        }
    }
}

/** A training game with something lurking: what it is about, and how it went. Never says where to look. */
@Composable
private fun ambushContent(ui: GameUiState, actions: GameActions): CardContent? {
    val stage = ui.ambushStage ?: return null
    val ambush = checkNotNull(ui.ambush)
    val puns = Puns(LocalResources.current)
    val name = if (ambush.theme == Ambush.OPENING) null else THEMES[ambush.theme]?.let { stringResource(it) }
    return when (stage) {
        AmbushStage.SPRUNG -> CardContent(
            stringResource(R.string.play_ambush_sprung),
            if (name == null) stringResource(R.string.play_ambush_sprung_opening) else stringResource(R.string.play_ambush_sprung_theme, name),
            listOf(stringResource(R.string.play_ambush_remember)),
            Meaning.TRAP,
            acts = listOf(Mood.SHOCKED, Mood.LAUGHING, Mood.COMFORTING),
            actions = listOfNotNull(
                (stringResource(R.string.play_undo) to actions::undo).takeIf { ui.canUndo },
                name?.let { stringResource(R.string.play_ambush_practise) to { actions.practise(ambush.theme) } },
            ),
            pun = puns.pick(PunR.array.coach_pun_allowed_tactic, ui.punSeed),
        )
        AmbushStage.AVOIDED -> CardContent(
            stringResource(R.string.play_ambush_avoided),
            if (name == null) stringResource(R.string.play_ambush_avoided_opening) else stringResource(R.string.play_ambush_avoided_theme, name),
            meaning = Meaning.GOOD,
            acts = listOf(Mood.CELEBRATING, Mood.PROUD),
            pun = puns.pick(PunR.array.coach_pun_praise, ui.punSeed),
        )
        AmbushStage.LURKING -> CardContent(stringResource(R.string.play_ambush), stringResource(if (name == null) R.string.play_ambush_opening else R.string.play_ambush_detail), meaning = Meaning.CAREFUL, acts = listOf(Mood.SNEAKY))
    }
}

/** What to expect of the teacher, said once at the start. */
@Composable
private fun greeting(ui: GameUiState, onAsk: (Question) -> Unit): CardContent? {
    val mode = ui.mode as? GameMode.VersusComputer ?: return null
    if (ui.game.plies.size > 1 || ui.game.isOver) return null
    val text = when (mode.coaching) {
        Coaching.OFF -> return null
        Coaching.HINTS -> R.string.play_greeting_hints
        Coaching.MISTAKES -> R.string.play_greeting_mistakes
        Coaching.LIVELY -> R.string.play_greeting_lively
        Coaching.EVERYTHING -> R.string.play_greeting_everything
    }
    return CardContent(
        stringResource(R.string.play_teacher),
        stringResource(text),
        actions = listOf(stringResource(R.string.play_coaching_change) to { onAsk(Question.COACHING) }),
        // Knowing the opponent is half the preparation, and knowing oneself the other half.
        more = listOfNotNull(if (mode.style == Style.UNIVERSAL) null else stringResource(R.string.play_about_opponent, stringResource(mode.label), stringResource(mode.style.about))),
        next = ui.aim?.let { stringResource(R.string.play_aim, stringResource(it.remedy)) },
        pun = Puns(LocalResources.current).pick(PunR.array.coach_pun_start, ui.punSeed),
        acts = listOf(Mood.WAVING, Mood.LAUGHING, Mood.WATCHING),
    )
}

/** Said once the player knows what went wrong; before that it would give away where to look. */
@Composable
private fun reminder(ui: GameUiState, warning: CoachState.Warning): String? {
    val games = ui.knownMistakes[warning.review.cause]?.takeIf { warning.step == 2 } ?: return null
    return pluralStringResource(R.plurals.play_coach_again, games, games)
}

@Composable
private fun reviewContent(ui: GameUiState, review: ReviewUi, remark: Remark?, actions: GameActions): CardContent {
    val variation = review.variation
    val total = ui.game.plies.size
    val progress = (review.found.moves.size to total).takeIf { review.isWorking }
    val again = stringResource(R.string.play_try_again) to actions::review
    return when {
        variation != null -> CardContent(
            stringResource(R.string.play_review_variation),
            stringResource(R.string.play_review_variation_detail),
            remark?.paragraphs.orEmpty(),
            Meaning.GOOD,
            sound = null,
            onClose = actions::dismissCoach,
            acts = variationActs(variation),
            beat = variation.shown,
        )
        review.overview -> {
            CardContent(
                stringResource(if (progress != null) R.string.play_review_working else R.string.play_review_title),
                overviewText(review, ui.mode.ownSide),
                openingLine(ui, review),
                actions = listOfNotNull(again.takeIf { review.failed }, (stringResource(R.string.play_what_if) to actions::explore).takeIf { progress == null && !review.failed }),
                onClose = actions::dismissCoach,
                progress = progress,
                acts = if (review.failed) listOf(Mood.SAD) else overviewActs(review.found, progress != null, turningPoints(review.found, ui.mode.ownSide).isEmpty()),
                rows = turningPoints(review.found, ui.mode.ownSide).take(MAX_TURNING_POINTS).sortedBy { it.ply }.map { turningPoint(it, ui, actions) },
            )
        }
        remark != null -> {
            val judged = checkNotNull(review.found.of(ui.shownPly))
            val hasBetter = judged.cause != null && judged.better.moves.size > 1
            // What was planned before this move, or noted after it.
            val written = ui.written.lastOrNull { (ply, _) -> ply == ui.shownPly - 1 || ply == ui.shownPly }?.let { (_, text) ->
                stringResource(R.string.play_you_wrote, text.replace('\n', ' ').let { if (it.length > MOST_QUOTED) it.take(MOST_QUOTED).trimEnd() + "…" else it })
            }
            CardContent(
                if (written == null) remark else remark.copy(next = written),
                actions = listOfNotNull(
                    (stringResource(R.string.play_review_play) to { actions.showVariation(true) }).takeIf { hasBetter },
                    judged.theme?.takeIf { judged.quality >= Quality.MISTAKE }?.let { theme -> stringResource(R.string.play_similar) to { actions.practise(theme) } },
                    judged.cause?.let { cause -> stringResource(R.string.play_review_learn) to { actions.learnAbout(cause, judged.lapse?.ground) } }
                        .takeIf { judged.quality >= Quality.MISTAKE && ui.mode.ownSide.let { it == null || it == judged.position.sideToMove } },
                ),
                onClose = actions::dismissCoach,
                progress = progress,
                acts = reviewActs(judged, ui.mode.ownSide),
                // Whoever leafs through a game hears the pieces, and where something went wrong.
                sound = Sound.WRONG.takeIf { remark.meaning == Meaning.MISTAKE },
                beat = ui.shownPly,
            )
        }
        else -> CardContent(
            stringResource(if (ui.shownPly == 0) R.string.play_review_start else R.string.play_review_not_yet),
            actions = listOfNotNull(again.takeIf { review.failed }),
            onClose = actions::dismissCoach,
            progress = progress,
        )
    }
}

/** Enough to remember what it was about. */
private const val MOST_QUOTED = 110

/** Three are remembered, ten are not. */
private const val MAX_TURNING_POINTS = 3

@Composable
private fun overviewText(review: ReviewUi, side: Side?): String {
    if (review.failed) return stringResource(R.string.play_review_failed)
    val found: GameReview = review.found
    if (!found.isComplete) return stringResource(R.string.play_review_working_detail)
    fun sound(side: Side): Pair<Int, Int> {
        val counts = Quality.entries.associateWith { found.count(side, it) }
        return counts.getValue(Quality.BEST) + counts.getValue(Quality.GOOD) to counts.values.sum()
    }
    val points = stringResource(if (turningPoints(found, side).isEmpty()) R.string.play_review_clean else R.string.play_review_turning_points)
    if (side != null) return sound(side).let { (sound, all) -> pluralStringResource(R.plurals.play_review_sound, all, sound, all) } + " " + points
    val (white, whiteAll) = sound(Side.WHITE)
    val (black, blackAll) = sound(Side.BLACK)
    return stringResource(R.string.play_review_sound_both, white, whiteAll, black, blackAll) + " " + points
}

/** Of the player, or of both sides in a game of others. */
private fun turningPoints(found: GameReview, side: Side?): List<MoveReview> =
    if (side != null) found.turningPoints(side) else Side.entries.flatMap(found::turningPoints).sortedByDescending { it.cost }

/** What was played in the opening, and from where on the players had to think for themselves. */
@Composable
private fun openingLine(ui: GameUiState, review: ReviewUi): List<String> {
    val (book, plies) = review.opening ?: return emptyList()
    val name = spokenOpening(book)
    val next = plies + 1
    if (next > ui.game.plies.size) return listOf(stringResource(R.string.play_review_opening, name))
    return listOf(stringResource(R.string.play_review_opening_left, name, moveNumber(next, ui.game.start.sideToMove, ui.game.start.fullmoveNumber)))
}

@Composable
private fun turningPoint(point: MoveReview, ui: GameUiState, actions: GameActions): CardRow {
    val number = moveNumber(point.ply, ui.game.start.sideToMove, ui.game.start.fullmoveNumber)
    val san = LocalMoveNotation.current.write(ui.game.plies[point.ply - 1].san)
    return CardRow("$number $san${point.quality.glyph}", stringResource(checkNotNull(point.cause).label)) { actions.view(point.ply) }
}
