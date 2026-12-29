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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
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
import com.chessforge.data.Rating
import com.chessforge.data.Settings
import com.chessforge.design.Art
import com.chessforge.design.ArtImage
import com.chessforge.design.ChoiceTile
import com.chessforge.design.ListRow
import com.chessforge.design.Mood
import com.chessforge.design.PageTitle
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.design.digits
import com.chessforge.design.forge
import com.chessforge.learn.detail
import com.chessforge.learn.label
import com.chessforge.play.label
import com.chessforge.play.opponent
import com.chessforge.player.Ability
import com.chessforge.player.Advice
import com.chessforge.player.Challenge
import com.chessforge.player.Count
import com.chessforge.player.Drill
import com.chessforge.player.Estimate
import com.chessforge.player.Goal
import com.chessforge.player.Habit
import com.chessforge.player.MIN_TASKS
import com.chessforge.player.Mastery
import com.chessforge.player.Measure
import com.chessforge.player.NextLesson
import com.chessforge.player.PlayerModel
import com.chessforge.player.Skill
import com.chessforge.player.Source
import com.chessforge.player.Span
import com.chessforge.player.Standing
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
    fun train(drill: Drill)

    /** Opens what helps with it. */
    fun follow(advice: Advice)
    fun openRecord()
    fun openJournal()

    /** Opens all of the player's mistakes. */
    fun openLibrary()

    /** Opens what makes the player better at this. */
    fun improve(ability: Ability)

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
        item(key = "way") { Way(state, actions) }
        if (state.advice.isNotEmpty()) item(key = "advice") { AdviceCard(state.advice, actions) }
        when {
            player.isMeaningful -> {
                item(key = "overall") { Overall(player, state.rating) }
                item(key = "weaknesses") { Weaknesses(player, actions) }
                item(key = "character") { CharacterCard(state, actions::showEvidence) }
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
        // New tasks say something as well, long before there are enough games.
        if (player.isMeaningful || state.profile.standings.any { it.estimate != null }) item(key = "skills") { Abilities(state, actions) }
        if (state.practice.mastery.isNotEmpty()) item(key = "practice") { Practice(state.practice) }
    }
}

@Composable
private fun Reviewing(state: ProgressState, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_reviews), hoot = listOf(Mood.THINKING, Mood.WATCHING)) {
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

/** The plan for today, this week or this month. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Plan(state: ProgressState, actions: ProgressActions) {
    var span by rememberSaveable { mutableStateOf<Span?>(null) }
    SectionCard(stringResource(R.string.progress_plan), art = Art.CALENDAR) {
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
            Pill(stringResource(R.string.progress_today), span == null, { span = null })
            Pill(stringResource(R.string.progress_week), span == Span.WEEK, { span = Span.WEEK })
            Pill(stringResource(R.string.progress_month), span == Span.MONTH, { span = Span.MONTH })
        }
        when (val chosen = span) {
            null -> TodayPlan(state, actions)
            else -> Ahead(state, chosen, actions)
        }
        Text(stringResource(R.string.progress_plan_minutes), Modifier.padding(top = 4.dp), style = MaterialTheme.typography.titleSmall)
        FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp), Arrangement.spacedBy(8.dp)) {
            for (minutes in Settings.DAILY_MINUTES) {
                ChoiceTile(pluralStringResource(R.plurals.progress_minutes, minutes, minutes), minutes == state.minutes, { actions.setMinutes(minutes) })
            }
        }
    }
}

/** What there is to do in a longer time, and how far it has come. */
@Composable
private fun Ahead(state: ProgressState, span: Span, actions: ProgressActions) {
    for (goal in state.goals.getValue(span)) {
        val (art, title) = when (goal.kind) {
            Goal.Kind.REVISE -> Art.BOOKS to R.plurals.progress_plan_revise
            Goal.Kind.PRACTISE -> Art.PUZZLE to R.plurals.progress_plan_practise
            Goal.Kind.LEARN -> Art.SEEDLING to R.plurals.progress_goal_learn
            Goal.Kind.SOLVE -> Art.TARGET to R.plurals.progress_goal_solve
            Goal.Kind.PLAY -> Art.SWORDS to R.plurals.progress_goal_play
        }
        val done = stringResource(R.string.progress_plan_done)
        Row(Modifier.fillMaxWidth().padding(vertical = 6.dp).semantics(mergeDescendants = true) {}, Arrangement.spacedBy(14.dp), Alignment.CenterVertically) {
            ArtImage(if (goal.isReached) Art.CHECK else art, 36.dp, Modifier.semantics { if (goal.isReached) contentDescription = done })
            Column(Modifier.weight(1f), Arrangement.spacedBy(5.dp)) {
                Row {
                    Text(pluralStringResource(title, goal.amount, goal.amount), Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
                    Text(stringResource(R.string.progress_of, goal.done, goal.amount), style = MaterialTheme.typography.labelMedium)
                }
                ProgressLine((goal.done.toFloat() / goal.amount).coerceAtMost(1f))
            }
        }
    }
    state.player.focus?.let { focus -> Statement(stringResource(R.string.progress_keep_in_mind), stringResource(focus.remedy), "", null) { actions.showEvidence(focus) } }
    if (span == Span.MONTH) state.course?.let { (name, left) -> Quiet(pluralStringResource(R.plurals.progress_course_left, left, name, left)) }
    Quiet(stringResource(if (span == Span.WEEK) R.string.progress_goals_week else R.string.progress_goals_month))
}

/** Where the player comes from, and what they have written on the way. */
@Composable
private fun Way(state: ProgressState, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_way), art = Art.COMPASS) {
    Column {
        val week = state.week
        ListRow(
            Art.CHART, stringResource(R.string.progress_record),
            if (week.isEmpty) stringResource(R.string.progress_record_detail)
            else stringResource(
                R.string.progress_record_week,
                pluralStringResource(R.plurals.progress_count_days, week.days, week.days), pluralStringResource(R.plurals.progress_count_games, week.games, week.games),
                pluralStringResource(R.plurals.progress_count_tasks, week.tasks.occasions, week.tasks.occasions),
            ),
            null, onClick = actions::openRecord,
        )
        ListRow(Art.TARGET, stringResource(R.string.progress_library), stringResource(R.string.progress_library_open), null, onClick = actions::openLibrary)
        ListRow(
            Art.SCROLL, stringResource(R.string.progress_journal),
            if (state.written == 0) stringResource(R.string.progress_journal_detail) else pluralStringResource(R.plurals.progress_entries, state.written, state.written),
            null, onClick = actions::openJournal,
        )
    }
}

@Composable
private fun AdviceCard(advice: List<Advice>, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_advice), hoot = listOf(Mood.SPEAKING, Mood.WATCHING)) {
    Column {
        for (each in advice) {
            val (title, detail) = words(each)
            Statement(title, detail.first, detail.second, null) { actions.follow(each) }
        }
    }
}

/** What to do, why, and the numbers behind it. */
@Composable
private fun words(advice: Advice): Pair<String, Pair<String, String>> {
    @Composable
    fun share(count: Count) = pluralStringResource(R.plurals.progress_share, count.occasions, count.hits, count.occasions)
    return when (advice) {
        is Advice.Revise -> stringResource(R.string.progress_advice_revise) to (stringResource(R.string.progress_advice_revise_why) to share(advice.kept))
        is Advice.LookTwice -> stringResource(R.string.progress_advice_twice) to (stringResource(R.string.progress_advice_twice_why) to share(advice.certain))
        is Advice.TrustYourself -> stringResource(R.string.progress_advice_trust) to (stringResource(R.string.progress_advice_trust_why) to share(advice.guesses))
        is Advice.LessHelp -> stringResource(R.string.progress_advice_help) to
            (stringResource(R.string.progress_advice_help_why) to pluralStringResource(R.plurals.progress_happened, advice.helped.occasions, advice.helped.hits, advice.helped.occasions))
        is Advice.SlowDown -> stringResource(R.string.progress_advice_slow) to (stringResource(Measure.QUICK_MISTAKE.text.detail) to numbers(advice.habit))
        is Advice.LookAhead -> stringResource(R.string.progress_advice_ahead) to (stringResource(R.string.progress_advice_ahead_why) to share(advice.foreseen))
        is Advice.Strengthen -> stringResource(R.string.progress_advice_skill, stringResource(advice.skill.measure.text.name)) to
            (stringResource(R.string.progress_weakest) to numbers(advice.skill))
    }
}

@Composable
private fun TodayPlan(state: ProgressState, actions: ProgressActions) {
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
            is Task.Train -> {
                val (art, title, detail) = when (task.drill) {
                    Drill.PUZZLES -> Triple(Art.TARGET, R.string.progress_drill_puzzles, R.string.progress_drill_puzzles_detail)
                    Drill.OPENINGS -> Triple(Art.COMPASS, R.string.progress_drill_openings, R.string.progress_drill_openings_detail)
                    Drill.ENDGAMES -> Triple(Art.CROWN, R.string.progress_drill_endgames, R.string.progress_drill_endgames_detail)
                    Drill.THINKING -> Triple(Art.BRAIN, R.string.progress_drill_thinking, R.string.progress_drill_thinking_detail)
                }
                Step(art, stringResource(title), stringResource(detail), task) { actions.train(task.drill) }
            }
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
private fun Overall(player: PlayerModel, rating: Rating?) = SectionCard(stringResource(R.string.progress_overall), art = Art.CHART, background = MaterialTheme.forge.spotlight) {
    val estimate = player.overall.estimate
    if (estimate != null) {
        if (estimate.isTelling) Text("${digits(estimate.shown.first)}–${digits(estimate.shown.last)}", style = MaterialTheme.typography.displaySmall)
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
    if (rating != null) Quiet(stringResource(R.string.progress_rating_elsewhere, rating.source, rating.value))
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

/** Twelve things that make up playing chess, each judged by its own evidence. The one to work on comes first. */
@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun Abilities(state: ProgressState, actions: ProgressActions) = SectionCard(stringResource(R.string.progress_skills), art = Art.BRAIN) {
    val profile = state.profile
    Quiet(stringResource(R.string.progress_skills_detail))
    for (standing in profile.standings.sortedByDescending { it.ability == profile.behind }) {
        val ability = standing.ability
        val measured = ability.measures.map { state.player.skillOf(it) }
        Statement(
            stringResource(R.string.progress_ability, stringResource(ability.label), stringResource(standing.level?.label ?: R.string.progress_strength_open)),
            stringResource(if (ability == profile.behind) R.string.progress_ability_behind else ability.detail),
            "",
            measured.firstNotNullOfOrNull { it.trend },
            {
                standing.estimate?.let { Range(it) }
                Quiet(evidence(standing))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PillButton(stringResource(R.string.progress_ability_improve), { actions.improve(ability) })
                    val shown = ability.measures.firstOrNull { state.player.count(it).hits > 0 }
                    if (shown != null) PillButton(stringResource(R.string.progress_ability_moves), { actions.showEvidence(shown, happened = true) })
                }
            },
            null,
        )
    }
    Quiet(stringResource(R.string.progress_skills_basis))
}

/** What was counted, and what is still missing. */
@Composable
private fun evidence(standing: Standing): String {
    val games = standing.games
    val tasks = standing.tasks
    val short = PlayerModel.MIN_OCCASIONS - games.occasions
    val fresh = MIN_TASKS - tasks.occasions
    return listOfNotNull(
        if (games.occasions > 0) pluralStringResource(R.plurals.progress_ability_games, games.occasions, games.hits, games.occasions) else null,
        if (tasks.occasions > 0) pluralStringResource(R.plurals.progress_ability_tasks, tasks.occasions, tasks.hits, tasks.occasions) else null,
        if (Source.TASKS in standing.missing && standing.estimate == null) pluralStringResource(R.plurals.progress_ability_need_tasks, fresh, fresh) else null,
        if (Source.GAMES in standing.missing && standing.estimate == null) pluralStringResource(R.plurals.progress_ability_need_games, short, short) else null,
        if (standing.isHeldBack) stringResource(if (Source.GAMES in standing.missing) R.string.progress_ability_show_games else R.string.progress_ability_show_tasks) else null,
    ).joinToString(" ")
}

@Composable
internal fun numbers(skill: Skill): String {
    val usual = skill.usual ?: return ""
    val counted = pluralStringResource(R.plurals.progress_wrong, skill.count.occasions, skill.count.hits, skill.count.occasions)
    return "$counted ${stringResource(R.string.progress_usual, skill.count.share.percent, usual.percent)}"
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
internal fun numbers(habit: Habit): String =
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
internal fun Statement(title: String, body: String?, numbers: String, trend: Trend?, picture: @Composable () -> Unit = {}, onClick: (() -> Unit)?) {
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

internal val Double.percent: Int get() = (this * 100).roundToInt()
