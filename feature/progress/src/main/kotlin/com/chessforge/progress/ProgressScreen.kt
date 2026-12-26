package com.chessforge.progress

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridItemSpan
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.keepScreenOn
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.LiveRegionMode
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.liveRegion
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.Cause
import com.chessforge.coach.label
import com.chessforge.coach.remedy
import com.chessforge.data.Settings
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.PageTitle
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.design.forge
import com.chessforge.play.label
import com.chessforge.play.opponent
import com.chessforge.player.Challenge
import com.chessforge.player.Estimate
import com.chessforge.player.Habit
import com.chessforge.player.Mastery
import com.chessforge.player.Measure
import com.chessforge.player.NextLesson
import com.chessforge.player.PlayerModel
import com.chessforge.player.Skill
import com.chessforge.player.Task
import com.chessforge.player.Trend
import com.chessforge.player.Weakness
import kotlin.math.roundToInt
import com.chessforge.design.R as DesignR

/** A few things to work on at a time. A longer list only discourages. */
private const val MAX_WEAKNESSES = 3
private const val MAX_HABITS = 4

interface ProgressActions {
    fun openSettings()
    fun reviewAll()
    fun stop()
    fun setMinutes(minutes: Int)
    fun practise()

    /** Opens the lesson, or its revision if that is what it is about. */
    fun learn(next: NextLesson)
    fun play(challenge: Challenge)

    /** Shows the moves behind a statement. */
    fun showEvidence(cause: Cause)
    fun showEvidence(measure: Measure, happened: Boolean)
}

/** The Chess Twin: what the player's own games say about them, always with the numbers and the moves behind it. */
@Composable
fun ProgressScreen(state: ProgressState?, actions: ProgressActions, modifier: Modifier = Modifier) {
    if (state == null) return
    val player = state.player
    val isWorking = state.work is Work.Running
    LazyVerticalStaggeredGrid(
        StaggeredGridCells.Adaptive(minSize = 340.dp),
        modifier.fillMaxSize().testTag("progress").then(if (isWorking) Modifier.keepScreenOn() else Modifier),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
    ) {
        item(span = StaggeredGridItemSpan.FullLine) {
            Row(Modifier.padding(bottom = 6.dp), Arrangement.SpaceBetween, Alignment.CenterVertically) {
                PageTitle(stringResource(R.string.progress_kind), stringResource(R.string.progress_title), Modifier.weight(1f))
                SecondaryButton(stringResource(R.string.progress_settings), actions::openSettings, art = Art.GEAR)
            }
        }
        if (state.unreviewed > 0 || isWorking) {
            item(key = "work", span = StaggeredGridItemSpan.FullLine) { Reviewing(state, actions) }
        }
        item(key = "plan") { Plan(state, actions) }
        when {
            player.isMeaningful -> {
                item(key = "overall") { Overall(player) }
                item(key = "weaknesses") { Weaknesses(player, actions) }
                item(key = "skills") { Skills(player, actions) }
                item(key = "habits") { Habits(player, actions) }
            }
            player.games > 0 -> item(key = "needed") {
                SectionCard(stringResource(R.string.progress_overall), art = Art.HOURGLASS) {
                    ProgressLine(player.decisions.toFloat() / (player.decisions + player.decisionsNeeded))
                    Quiet(pluralStringResource(R.plurals.progress_needed, player.decisionsNeeded, player.decisionsNeeded))
                }
            }
            state.unreviewed == 0 -> item(key = "empty") {
                SectionCard(stringResource(R.string.progress_overall), art = Art.SEEDLING) { Quiet(stringResource(R.string.progress_empty)) }
            }
        }
        if (state.practice.mastery.isNotEmpty()) item(key = "practice") { Practice(state.practice) }
    }
}

@Composable
private fun Reviewing(state: ProgressState, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_reviews), art = Art.OWL) {
    when (val work = state.work) {
        is Work.Running -> {
            Text(
                stringResource(R.string.progress_reviewing, work.game, work.games),
                Modifier.semantics { liveRegion = LiveRegionMode.Polite },
                style = MaterialTheme.typography.titleMedium,
            )
            ProgressLine(work.done, Modifier.padding(vertical = 4.dp))
            Quiet(stringResource(R.string.progress_reviewing_detail))
            SecondaryButton(stringResource(R.string.progress_stop), actions::stop)
        }
        Work.None -> {
            Text(pluralStringResource(R.plurals.progress_unreviewed, state.unreviewed, state.unreviewed), style = MaterialTheme.typography.bodyLarge)
            PrimaryButton(pluralStringResource(R.plurals.progress_review_all, state.unreviewed), actions::reviewAll)
        }
        Work.Failed -> {
            Text(stringResource(R.string.progress_failed), style = MaterialTheme.typography.bodyLarge)
            PrimaryButton(stringResource(R.string.progress_try_again), actions::reviewAll)
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Plan(state: ProgressState, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_plan), art = Art.CALENDAR) {
    for (task in state.plan) {
        when (task) {
            is Task.Practise -> Step(
                Art.PUZZLE,
                pluralStringResource(R.plurals.progress_plan_practise, task.exercises, task.exercises),
                task.focus?.let { stringResource(R.string.progress_plan_first, stringResource(it.label)) }
                    ?: stringResource(R.string.progress_plan_practise_detail),
                task,
                // More of the same is welcome, but only while something is waiting.
                actions::practise.takeIf { state.practice.waiting > 0 },
            )
            is Task.Revise -> Step(
                Art.BOOKS,
                pluralStringResource(R.plurals.progress_plan_revise, task.lessons, task.lessons),
                state.due?.let { stringResource(R.string.progress_plan_first, it.name) } ?: stringResource(R.string.progress_plan_revise_detail),
                task,
                state.due?.let { due -> { actions.learn(NextLesson.Revise(due, others = 0)) } },
            )
            is Task.Learn -> Step(
                Art.SEEDLING,
                task.next?.let { stringResource(R.string.progress_plan_learn, it.lesson.name) } ?: stringResource(R.string.progress_plan_learned),
                task.next?.lesson?.goal ?: stringResource(R.string.progress_plan_learned_detail),
                task,
                task.next?.let { next -> { actions.learn(next) } },
            )
            is Task.Play -> Step(
                task.challenge.level.opponent.art,
                stringResource(R.string.progress_plan_play, stringResource(task.challenge.level.opponent.label), stringResource(task.challenge.style.label), task.challenge.level.number),
                stringResource(task.focus?.remedy ?: R.string.progress_plan_play_detail),
                task,
                { actions.play(task.challenge) },
            )
        }
    }
    Text(stringResource(R.string.progress_plan_minutes), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleSmall)
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
        for (minutes in Settings.DAILY_MINUTES) {
            ChoiceTile(pluralStringResource(R.plurals.progress_minutes, minutes, minutes), minutes == state.minutes, { actions.setMinutes(minutes) })
        }
    }
}

@Composable
private fun Step(art: Art, title: String, detail: String, task: Task, onClick: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.small)
            .clickable(enabled = onClick != null, role = Role.Button) { onClick?.invoke() }
            .padding(vertical = 8.dp),
        Arrangement.spacedBy(14.dp),
        Alignment.CenterVertically,
    ) {
        val done = stringResource(R.string.progress_plan_done)
        ArtImage(if (task.isDone) Art.CHECK else art, 36.dp, Modifier.semantics { if (task.isDone) contentDescription = done })
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Quiet(detail)
        }
        Text(pluralStringResource(R.plurals.progress_minutes, task.minutes, task.minutes), style = MaterialTheme.typography.labelMedium)
    }
}

@Composable
private fun Overall(player: PlayerModel) = SectionCard(stringResource(R.string.progress_overall), art = Art.CHART, background = MaterialTheme.forge.spotlight) {
    val estimate = player.overall.estimate
    if (estimate != null) {
        if (estimate.isTelling) Text("${estimate.shown.first}–${estimate.shown.last}", style = MaterialTheme.typography.displaySmall)
        Text(strength(estimate), style = MaterialTheme.typography.titleMedium)
        Range(estimate)
        Quiet(stringResource(R.string.progress_strength_detail, estimate.shown.first, estimate.shown.last))
    }
    Text(stringResource(R.string.progress_sound, player.soundShare.percent), style = MaterialTheme.typography.bodyLarge)
    TrendLine(player.overall.trend)
    Quiet(
        stringResource(
            R.string.progress_counted,
            pluralStringResource(R.plurals.progress_count_moves, player.decisions, player.decisions),
            pluralStringResource(R.plurals.progress_count_games, player.games, player.games),
        ),
    )
    if (player.helpedMoves > 0) Quiet(pluralStringResource(R.plurals.progress_helped, player.helpedMoves, player.helpedMoves))
}

/** In words when the games allow it, and otherwise that they do not yet. */
@Composable
private fun strength(estimate: Estimate): String {
    if (!estimate.isTelling) return stringResource(R.string.progress_strength_open)
    val (from, to) = estimate.levels.run { start to endInclusive }
    return if (from == to) stringResource(from.label) else stringResource(R.string.progress_strength_between, stringResource(from.label), stringResource(to.label))
}

/** The estimate as a stretch of the whole scale, so that its width shows how sure it is. The text says the same. */
@Composable
private fun Range(estimate: Estimate) {
    val track = MaterialTheme.colorScheme.surfaceContainerHighest
    val stretch = MaterialTheme.forge.actionStart
    Canvas(Modifier.fillMaxWidth().height(10.dp)) {
        fun x(rating: Double) = size.height / 2 + ((rating - Estimate.LOWEST) / (Estimate.HIGHEST - Estimate.LOWEST)).toFloat() * (size.width - size.height)
        drawLine(track, Offset(x(Estimate.LOWEST), center.y), Offset(x(Estimate.HIGHEST), center.y), size.height, StrokeCap.Round)
        drawLine(stretch, Offset(x(estimate.low), center.y), Offset(x(estimate.high), center.y), size.height, StrokeCap.Round)
    }
}

@Composable
private fun Weaknesses(player: PlayerModel, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_habits), art = Art.TARGET) {
    if (player.weaknesses.isEmpty()) Quiet(stringResource(R.string.progress_no_habits))
    for (weakness in player.weaknesses.sortedByDescending { it.cause == player.focus }.take(MAX_WEAKNESSES)) {
        Statement(stringResource(weakness.cause.label), stringResource(weakness.cause.remedy), numbers(weakness), weakness.trend) {
            actions.showEvidence(weakness.cause)
        }
    }
}

@Composable
private fun numbers(weakness: Weakness): String = stringResource(
    R.string.progress_habit_count,
    pluralStringResource(R.plurals.progress_times, weakness.times, weakness.times),
    pluralStringResource(R.plurals.progress_count_games, weakness.games, weakness.games),
    weakness.shareOfCost.percent,
)

@Composable
private fun Skills(player: PlayerModel, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_skills), art = Art.BRAIN) {
    for (skill in player.skills) {
        val standing = when (skill) {
            player.strongest -> R.string.progress_strongest
            player.weakest -> R.string.progress_weakest
            else -> null
        }
        Statement(
            stringResource(skill.measure.text.name),
            stringResource(standing ?: skill.measure.text.detail),
            numbers(skill),
            skill.trend,
            { skill.estimate?.let { Range(it) } },
            { actions.showEvidence(skill.measure, happened = true) }.takeIf { skill.count.hits > 0 },
        )
    }
    Quiet(stringResource(R.string.progress_not_judged))
}

@Composable
private fun numbers(skill: Skill): String {
    val usual = skill.usual
    if (skill.estimate == null || usual == null) {
        val needed = PlayerModel.MIN_OCCASIONS - skill.count.occasions
        return if (needed > 0) pluralStringResource(R.plurals.progress_skill_needed, needed, needed) else ""
    }
    val counted = pluralStringResource(R.plurals.progress_wrong, skill.count.occasions, skill.count.hits, skill.count.occasions)
    val compared = stringResource(R.string.progress_usual, skill.count.share.percent, usual.percent)
    val estimate = skill.estimate!!.takeIf { it.isTelling } ?: return "$counted $compared"
    return "$counted $compared ${strength(estimate)}."
}

@Composable
private fun Habits(player: PlayerModel, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_tendencies), art = Art.LENS) {
    if (player.habits.isEmpty()) Quiet(stringResource(R.string.progress_no_tendencies))
    for (habit in player.habits.take(MAX_HABITS)) {
        val text = habit.measure.text
        Statement(stringResource(if (habit.isMore) text.more else text.less), stringResource(text.detail).takeIf { habit.isMore }, numbers(habit), habit.trend) {
            actions.showEvidence(habit.measure, habit.isMore)
        }
    }
}

@Composable
private fun numbers(habit: Habit): String =
    pluralStringResource(R.plurals.progress_happened, habit.count.occasions, habit.count.hits, habit.count.occasions) + " " +
        stringResource(R.string.progress_usual, habit.count.share.percent, habit.usual.percent)

@Composable
private fun Practice(practice: PracticeRecord) = SectionCard(stringResource(R.string.progress_practice), art = Art.STAR) {
    for (mastery in Mastery.entries) {
        val positions = practice.mastery[mastery] ?: continue
        Text(
            pluralStringResource(
                when (mastery) {
                    Mastery.NEW, Mastery.LEARNING -> R.plurals.progress_mastery_learning
                    Mastery.RELIABLE -> R.plurals.progress_mastery_reliable
                    Mastery.MASTERED -> R.plurals.progress_mastery_mastered
                },
                positions,
                positions,
            ),
            style = MaterialTheme.typography.bodyLarge,
        )
    }
    val kept = practice.kept
    if (kept.occasions > 0) Quiet(pluralStringResource(R.plurals.progress_kept, kept.occasions, kept.hits, kept.occasions))
}

/** One thing said about the player. Opens the moves it is based on, if there are any. */
@Composable
private fun Statement(title: String, body: String?, numbers: String, trend: Trend?, picture: @Composable () -> Unit = {}, onClick: (() -> Unit)?) {
    Row(
        Modifier
            .fillMaxWidth()
            .defaultMinSize(minHeight = 48.dp)
            .clip(MaterialTheme.shapes.small)
            .then(
                if (onClick == null) Modifier else Modifier.clickable(onClickLabel = stringResource(R.string.progress_show_moves), role = Role.Button, onClick = onClick),
            )
            .padding(vertical = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Column(Modifier.weight(1f), Arrangement.spacedBy(3.dp)) {
            Text(title, style = MaterialTheme.typography.titleSmall, maxLines = 2, overflow = TextOverflow.Ellipsis)
            if (body != null) Text(body, style = MaterialTheme.typography.bodyMedium)
            picture()
            if (numbers.isNotEmpty()) Quiet(numbers)
            TrendLine(trend)
        }
        if (onClick != null) {
            Icon(painterResource(DesignR.drawable.ic_chevron_right), contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun TrendLine(trend: Trend?) {
    if (trend == null) return
    val tone = if (trend == Trend.BETTER) MaterialTheme.forge.good else MaterialTheme.forge.careful
    Text(
        stringResource(if (trend == Trend.BETTER) R.string.progress_better else R.string.progress_worse),
        Modifier.background(tone.soft, MaterialTheme.shapes.extraSmall).padding(horizontal = 8.dp, vertical = 3.dp),
        tone.strong,
        style = MaterialTheme.typography.labelMedium,
    )
}

private val Double.percent: Int get() = (this * 100).roundToInt()
