package com.chessforge.progress

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.selection.selectableGroup
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.chessforge.analysis.Cause
import com.chessforge.coach.label
import com.chessforge.data.Rating
import com.chessforge.design.Art
import com.chessforge.design.ForgeIconButton
import com.chessforge.design.ListRow
import com.chessforge.design.Pill
import com.chessforge.design.PillButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SecondaryButton
import com.chessforge.design.SectionCard
import com.chessforge.design.Stat
import com.chessforge.design.digits
import com.chessforge.player.Confidence
import com.chessforge.player.Count
import com.chessforge.player.Judgement
import com.chessforge.player.LookBack
import com.chessforge.player.Span
import com.chessforge.player.Stretch
import com.chessforge.player.change
import com.chessforge.sound.Sound
import com.chessforge.sound.Sounding
import java.time.format.DateTimeFormatter
import java.time.format.DecimalStyle
import kotlin.math.roundToInt
import com.chessforge.design.R as DesignR

interface RecordActions {
    fun show(span: Span)
    fun earlier()
    fun later()

    /** Writes down what the week or month has taught. */
    fun reflect()
    fun openJournal()

    /** Shows the moves behind a statement. */
    fun showEvidence(cause: Cause)
    fun rate(source: String, value: Int)
    fun delete(rating: Rating)
    fun leave()
}

/** Where the player comes from: one week or month in plain sentences, and the way so far in charts. */
@Composable
fun RecordScreen(ui: RecordUi?, actions: RecordActions, modifier: Modifier = Modifier) = Page(stringResource(R.string.progress_record), actions::leave, modifier, width = 1100.dp) {
    if (ui == null) return@Page
    LazyVerticalStaggeredGrid(
        StaggeredGridCells.Adaptive(minSize = 340.dp),
        Modifier.widthIn(max = 1100.dp).fillMaxSize().testTag("record"),
        contentPadding = PaddingValues(16.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalItemSpacing = 12.dp,
    ) {
        item(key = "back") { Back(ui, actions) }
        item(key = "months") { Months(ui) }
        item(key = "understanding") { Understanding(ui) }
        item(key = "sure") { Sure(ui) }
        item(key = "knowledge") { KnowledgeCard(ui.knowledge) }
        item(key = "ratings") { Ratings(ui.ratings, actions) }
    }
}

@Composable
private fun Back(ui: RecordUi, actions: RecordActions) = SectionCard(null) {
    val back = ui.back
    val span = back.stretch.span
    FlowRow(Modifier.selectableGroup(), Arrangement.spacedBy(8.dp)) {
        Pill(stringResource(R.string.progress_week), span == Span.WEEK, { actions.show(Span.WEEK) })
        Pill(stringResource(R.string.progress_month), span == Span.MONTH, { actions.show(Span.MONTH) })
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        ForgeIconButton(DesignR.drawable.ic_chevron_left, stringResource(R.string.progress_earlier), actions::earlier, enabled = ui.hasEarlier)
        Text(title(back.stretch, ui.isNow), Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
        ForgeIconButton(DesignR.drawable.ic_chevron_right, stringResource(R.string.progress_later), actions::later, enabled = !ui.isNow)
    }
    if (back.isEmpty) {
        Quiet(stringResource(if (ui.isNow) R.string.progress_nothing_yet else R.string.progress_nothing))
        if (ui.written > 0) Written(ui.written, actions)
        return@SectionCard
    }
    Row(Modifier.fillMaxWidth(), Arrangement.SpaceBetween) {
        Stat(Art.CALENDAR, digits(back.days), pluralStringResource(R.plurals.progress_days, back.days))
        Stat(Art.SWORDS, digits(back.games), pluralStringResource(R.plurals.progress_games, back.games))
        Stat(Art.PUZZLE, digits(back.tasks.occasions), pluralStringResource(R.plurals.progress_tasks, back.tasks.occasions))
    }
    Statements(ui, actions)
    SecondaryButton(stringResource(R.string.progress_reflect), actions::reflect, Modifier.fillMaxWidth(), art = Art.SCROLL)
    Quiet(stringResource(if (span == Span.WEEK) R.string.progress_reflect_week else R.string.progress_reflect_month))
}

/** Only what happened. What did not is no reproach. */
@Composable
private fun Statements(ui: RecordUi, actions: RecordActions) = Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
    val back = ui.back
    if (back.games > 0) Text(stringResource(R.string.progress_results, back.won, back.drawn, back.games - back.won - back.drawn), style = MaterialTheme.typography.bodyLarge)
    if (back.decisions.occasions > 0) Compared(
        pluralStringResource(R.plurals.progress_back_sound, back.decisions.occasions, back.decisions.share.percent, back.decisions.occasions),
        ui.before.decisions, back.soundSince(ui.before), back,
    )
    if (back.tasks.occasions > 0) Compared(
        pluralStringResource(R.plurals.progress_back_tasks, back.tasks.occasions, back.tasks.hits, back.tasks.occasions, (back.taskMillis / 60_000f).roundToInt().coerceAtLeast(1)),
        ui.before.tasks, back.tasksSince(ui.before), back,
    )
    if (ui.learned.isNotEmpty()) Text(stringResource(R.string.progress_back_learned, ui.learned.take(MOST_NAMES).joinToString()) + more(ui.learned.size - MOST_NAMES), style = MaterialTheme.typography.bodyLarge)
    if (back.revised > 0) Text(pluralStringResource(R.plurals.progress_back_revised, back.revised, back.revised), style = MaterialTheme.typography.bodyLarge)
    if (back.helped > 0) Quiet(pluralStringResource(R.plurals.progress_back_helped, back.helped, back.helped))
    back.mistakes.take(MOST_CAUSES).forEachIndexed { index, (cause, times) ->
        ListRow(
            if (index == 0) Art.TARGET else Art.LENS, stringResource(cause.label),
            stringResource(if (index == 0) R.string.progress_back_costliest else R.string.progress_back_also, pluralStringResource(R.plurals.progress_times, times, times)),
            null, onClick = { actions.showEvidence(cause) },
        )
    }
    if (ui.written > 0) Written(ui.written, actions)
}

@Composable
private fun Written(entries: Int, actions: RecordActions) = PillButton(pluralStringResource(R.plurals.progress_back_written, entries, entries), actions::openJournal)

private const val MOST_NAMES = 4
private const val MOST_CAUSES = 2

@Composable
private fun more(count: Int) = if (count > 0) " " + pluralStringResource(R.plurals.progress_more, count, count) else ""

/** A share, and what it was the time before. Says "better" only when chance does not explain the difference. */
@Composable
private fun Compared(statement: String, before: Count, change: Int, back: LookBack) = Column {
    Text(statement, style = MaterialTheme.typography.bodyLarge)
    if (before.occasions < 10) return@Column
    val words = when (change) {
        1 -> R.string.progress_compared_better
        -1 -> R.string.progress_compared_worse
        else -> R.string.progress_compared_same
    }
    Quiet(stringResource(words, stringResource(if (back.stretch.span == Span.WEEK) R.string.progress_week_before else R.string.progress_month_before), before.share.percent))
}

@Composable
private fun title(stretch: Stretch, isNow: Boolean): String {
    if (isNow) return stringResource(if (stretch.span == Span.WEEK) R.string.progress_this_week else R.string.progress_this_month)
    val flags = DateUtils.FORMAT_SHOW_DATE or if (stretch.span == Span.WEEK) DateUtils.FORMAT_ABBREV_MONTH else DateUtils.FORMAT_NO_MONTH_DAY or DateUtils.FORMAT_SHOW_YEAR
    return DateUtils.formatDateRange(LocalContext.current, stretch.fromMillis, stretch.untilMillis - 1, flags)
}

/** Four small charts rather than one with four scales. */
@Composable
private fun Months(ui: RecordUi) = SectionCard(stringResource(R.string.progress_months), art = Art.CHART) {
    if (ui.months.count { it.days > 0 } < 2) {
        Quiet(stringResource(R.string.progress_months_empty))
        return@SectionCard
    }
    val locale = LocalConfiguration.current.locales[0]
    val long = DateTimeFormatter.ofPattern("LLLL yyyy", locale).withDecimalStyle(DecimalStyle.of(locale))
    val short = DateTimeFormatter.ofPattern("LLL", locale)
    fun bars(value: (MonthPoint) -> Float?, told: (MonthPoint) -> String, from: (MonthPoint) -> Float? = { null }) = ui.months.map { month ->
        val number = value(month)
        Bar(long.format(month.stretch.from), short.format(month.stretch.from), number, from(month), if (number == null) null else told(month))
    }
    Column(verticalArrangement = Arrangement.spacedBy(20.dp)) {
        MonthChart(
            stringResource(R.string.progress_chart_strength), Form.RANGES,
            bars({ it.strength?.last?.toFloat() }, { "%d–%d".format(locale, it.strength!!.first, it.strength.last) }, { it.strength?.first?.toFloat() }), step = 200f,
        )
        MonthChart(stringResource(R.string.progress_chart_puzzles), Form.LINE, bars({ it.puzzles?.toFloat() }, { "%d".format(locale, it.puzzles) }), step = 200f)
        MonthChart(
            stringResource(R.string.progress_chart_sound), Form.LINE,
            bars({ month -> month.sound.takeIf { it.occasions >= 10 }?.share?.let { (it * 100).toFloat() } }, { "%d%%".format(locale, it.sound.share.percent) }), step = 20f, unit = "%", highest = 100f,
        )
        val days = ui.months.map { month -> pluralStringResource(R.plurals.progress_count_days, month.days, month.days) }
        MonthChart(stringResource(R.string.progress_chart_days), Form.COLUMNS, bars({ it.days.toFloat() }, { days[ui.months.indexOf(it)] }), step = 5f)
    }
    Quiet(stringResource(R.string.progress_months_detail))
}

/** Good moves in games can be luck, or a hint. What is solved alone, and still weeks later, is understood. */
@Composable
private fun Understanding(ui: RecordUi) = SectionCard(stringResource(R.string.progress_understanding), art = Art.BRAIN) {
    Quiet(stringResource(R.string.progress_understanding_detail))
    Share(stringResource(R.string.progress_alone), ui.alone)
    Share(stringResource(R.string.progress_stays), ui.kept)
    val (moves, count) = ui.depth ?: return@SectionCard
    Text(pluralStringResource(R.plurals.progress_depth, moves, moves), style = MaterialTheme.typography.titleSmall)
    Quiet(pluralStringResource(R.plurals.progress_depth_detail, count.occasions, count.hits, count.occasions))
}

@Composable
private fun Share(title: String, count: Count) = Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
    Row {
        Text(title, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
        if (count.occasions >= FEW) Text("${digits(count.share.percent)}%", style = MaterialTheme.typography.titleSmall)
    }
    if (count.occasions >= FEW) ProgressLine(count.share.toFloat())
    Quiet(if (count.occasions == 0) stringResource(R.string.progress_share_none) else pluralStringResource(R.plurals.progress_share, count.occasions, count.hits, count.occasions))
}

/** A share of three out of four says next to nothing. */
private const val FEW = 5

/** What the player said before the answer was known, and how it turned out. */
@Composable
private fun Sure(ui: RecordUi) = SectionCard(stringResource(R.string.progress_sure), art = Art.TARGET) {
    if (ui.confidence.isEmpty()) {
        Quiet(stringResource(R.string.progress_sure_empty))
        return@SectionCard
    }
    for (confidence in Confidence.entries.asReversed()) ui.confidence[confidence]?.let { count ->
        Share(
            stringResource(
                when (confidence) {
                    Confidence.CERTAIN -> R.string.progress_certain
                    Confidence.FAIRLY -> R.string.progress_fairly
                    Confidence.GUESSING -> R.string.progress_guessing
                },
            ),
            count,
        )
    }
    val judgement = when (ui.judgement) {
        Judgement.OVERCONFIDENT -> R.string.progress_overconfident
        Judgement.HESITANT -> R.string.progress_hesitant
        Judgement.SOUND -> R.string.progress_sound_judgement
        null -> R.string.progress_judgement_open
    }
    Text(stringResource(judgement), style = MaterialTheme.typography.bodyLarge)
}

@Composable
private fun KnowledgeCard(knowledge: List<Knowledge>) = SectionCard(stringResource(R.string.progress_knowledge), art = Art.BOOKS) {
    val begun = knowledge.filter { it.learned > 0 }
    if (begun.isEmpty()) Quiet(stringResource(R.string.progress_knowledge_empty))
    for (course in begun) Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
        Row {
            Text(course.name, Modifier.weight(1f), style = MaterialTheme.typography.titleSmall)
            Text(stringResource(R.string.progress_of, course.learned, course.lessons), style = MaterialTheme.typography.titleSmall)
        }
        ProgressLine(course.learned.toFloat() / course.lessons)
        val kept = if (course.kept > 0) pluralStringResource(R.plurals.progress_course_kept, course.kept, course.kept) else null
        val due = if (course.due > 0) pluralStringResource(R.plurals.progress_course_due, course.due, course.due) else null
        listOfNotNull(kept, due).takeIf { it.isNotEmpty() }?.let { Quiet(it.joinToString(" · ")) }
    }
}

/** What others say. It is shown beside the app's own estimate and never mixed with it. */
@Composable
private fun Ratings(ratings: List<Rating>, actions: RecordActions) {
    var asking by rememberSaveable { mutableStateOf(false) }
    SectionCard(stringResource(R.string.progress_ratings), art = Art.TROPHY) {
        Quiet(stringResource(R.string.progress_ratings_detail))
        for (rating in ratings.take(MOST_RATINGS)) Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(stringResource(R.string.progress_rating, rating.source, rating.value), style = MaterialTheme.typography.titleSmall)
                Quiet(DateUtils.formatDateTime(LocalContext.current, rating.atMillis, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH or DateUtils.FORMAT_SHOW_YEAR))
            }
            Sounding(Sound.REMOVE) { ForgeIconButton(DesignR.drawable.ic_delete, stringResource(R.string.progress_rating_delete, rating.source, rating.value), { actions.delete(rating) }) }
        }
        SecondaryButton(stringResource(R.string.progress_rating_add), { asking = true })
    }
    if (asking) RatingDialog(ratings.firstOrNull()?.source.orEmpty(), actions::rate) { asking = false }
}

private const val MOST_RATINGS = 6

@Composable
private fun RatingDialog(usual: String, onRate: (String, Int) -> Unit, onDone: () -> Unit) {
    var source by rememberSaveable { mutableStateOf(usual) }
    var number by rememberSaveable { mutableStateOf("") }
    val value = number.toIntOrNull()?.takeIf { it in 100..3500 }
    AlertDialog(
        onDismissRequest = onDone,
        title = { Text(stringResource(R.string.progress_rating_add)) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(source, { source = it.take(40) }, label = { Text(stringResource(R.string.progress_rating_source)) }, singleLine = true)
                OutlinedTextField(
                    number, { typed -> number = typed.filter(Char::isDigit).take(4) }, label = { Text(stringResource(R.string.progress_rating_value)) },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), singleLine = true,
                )
            }
        },
        confirmButton = { TextButton({ onRate(source.trim(), value!!); onDone() }, enabled = value != null && source.isNotBlank()) { Text(stringResource(R.string.progress_rating_save)) } },
        dismissButton = { TextButton(onDone) { Text(stringResource(R.string.progress_cancel)) } },
    )
}
