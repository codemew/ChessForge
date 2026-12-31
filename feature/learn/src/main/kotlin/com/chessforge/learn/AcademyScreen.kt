package com.chessforge.learn

import android.text.format.DateUtils
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.pluralStringResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.chessforge.coach.label
import com.chessforge.design.ActionCard
import com.chessforge.design.Art
import com.chessforge.design.ForgeCard
import com.chessforge.design.Hoot
import com.chessforge.design.HootsVoice
import com.chessforge.design.ListRow
import com.chessforge.design.Mood
import com.chessforge.design.Overline
import com.chessforge.design.PageTitle
import com.chessforge.design.PrimaryButton
import com.chessforge.design.ProgressLine
import com.chessforge.design.Quiet
import com.chessforge.design.SectionCard
import com.chessforge.design.forge
import com.chessforge.design.sentences
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.Lesson
import com.chessforge.player.Mastery
import com.chessforge.player.NextLesson
import com.chessforge.sound.LocalSounds
import kotlinx.coroutines.launch
import com.chessforge.design.R as DesignR

interface AcademyActions {
    fun open(lesson: Lesson)
    fun revise(lesson: Lesson)
    fun examine(course: Course)
}

/** What to learn next, and the whole curriculum. Nothing in it is locked: everyone may look wherever they like. */
@Composable
fun AcademyScreen(state: AcademyUi?, actions: AcademyActions, modifier: Modifier = Modifier) {
    if (state == null) return
    // The course the player is in the middle of, until they choose another.
    var chosen by rememberSaveable { mutableStateOf<String?>(null) }
    val current = state.next?.let { next -> state.courses.first { course -> course.lessons.any { it.lesson == next.lesson } } } ?: state.courses.first()
    BoxWithConstraints(modifier.fillMaxSize()) {
        val start: LazyListScope.() -> Unit = {
            item(key = "title") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    PageTitle(stringResource(R.string.learn_academy_kind), stringResource(R.string.learn_academy_title))
                    ProgressLine(state.learned.toFloat() / state.total)
                    Quiet(pluralStringResource(R.plurals.learn_learned, state.total, state.learned, state.total))
                }
            }
            item(key = "next") { Next(state.next, actions) }
        }
        if (maxWidth >= 720.dp) {
            val shown = state.courses.firstOrNull { it.course.id == chosen } ?: current
            Row(Modifier.fillMaxSize().padding(horizontal = 24.dp), Arrangement.spacedBy(28.dp, Alignment.CenterHorizontally)) {
                LazyColumn(Modifier.widthIn(max = 460.dp).weight(1f).fillMaxHeight().testTag("courses"), contentPadding = PaddingValues(vertical = 24.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    start()
                    for (course in state.courses) item(key = course.course.id) { CourseCard(course, course == shown, isInList = false) { chosen = course.course.id } }
                }
                LazyColumn(Modifier.widthIn(max = 560.dp).weight(1.15f).fillMaxHeight().testTag("lessons"), contentPadding = PaddingValues(vertical = 24.dp)) {
                    item(key = shown.course.id) { Lessons(shown, actions) }
                }
            }
        } else {
            val list = rememberLazyListState()
            val scope = rememberCoroutineScope()
            LazyColumn(
                Modifier.fillMaxSize().testTag("courses"),
                list,
                contentPadding = PaddingValues(16.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                start()
                state.courses.forEachIndexed { index, course ->
                    val isOpen = course.course.id == chosen
                    item(key = course.course.id) {
                        CourseCard(course, isOpen, isInList = true) {
                            chosen = if (isOpen) "" else course.course.id
                            // The lessons open below the course, which may be at the very bottom of the window.
                            if (!isOpen) scope.launch { list.animateScrollToItem(START_ITEMS + index) }
                        }
                    }
                    if (isOpen) item(key = "${course.course.id} lessons") { Lessons(course, actions) }
                }
            }
        }
    }
}

/** The title and what to do next come before the courses. */
private const val START_ITEMS = 2

@Composable
private fun Next(next: NextLesson?, actions: AcademyActions) {
    ForgeCard(Modifier.fillMaxWidth(), background = MaterialTheme.forge.spotlight) {
        Column(Modifier.padding(16.dp), Arrangement.spacedBy(12.dp)) {
            if (next == null) {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                    Hoot(listOf(Mood.CELEBRATING, Mood.PROUD), 84.dp)
                    Text(stringResource(R.string.learn_all_done), style = MaterialTheme.typography.headlineSmall)
                }
                Text(stringResource(R.string.learn_all_done_detail), style = MaterialTheme.typography.bodyLarge)
                return@Column
            }
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp), verticalAlignment = Alignment.CenterVertically) {
                val acts = if (next is NextLesson.Revise) listOf(Mood.CURIOUS, Mood.WATCHING) else listOf(Mood.WAVING, Mood.SPEAKING, Mood.WATCHING)
                val invitation = sentences(stringResource(next.title), next.lesson.name, next.lesson.goal)
                val sounds = LocalSounds.current
                HootsVoice(next.lesson.id, acts, letters = next.lesson.goal.length) { invitation }
                Hoot(acts, 84.dp, isTalking = { sounds.isTalking })
                Column {
                    Overline(stringResource(next.title))
                    Text(next.lesson.name, style = MaterialTheme.typography.headlineSmall)
                }
            }
            Text(next.lesson.goal, style = MaterialTheme.typography.titleSmall)
            reason(next)?.let { Quiet(it) }
            val label = when (next) {
                is NextLesson.Revise -> R.string.learn_revise
                is NextLesson.Continue -> R.string.learn_continue
                else -> R.string.learn_start
            }
            PrimaryButton(stringResource(label), { if (next is NextLesson.Revise) actions.revise(next.lesson) else actions.open(next.lesson) }, Modifier.fillMaxWidth(), art = Art.BOOKS)
        }
    }
}

val NextLesson.title: Int
    get() = when (this) {
        is NextLesson.Revise -> R.string.learn_next_revise
        is NextLesson.Continue -> R.string.learn_next_continue
        is NextLesson.Helps, is NextLesson.CatchUp -> R.string.learn_next_helps
        is NextLesson.Learn -> R.string.learn_next_learn
    }

/** Why this lesson, unless it is simply the next one. */
@Composable
private fun reason(next: NextLesson): String? = when (next) {
    is NextLesson.Revise ->
        stringResource(R.string.learn_next_revise_detail) + if (next.others > 0) " " + pluralStringResource(R.plurals.learn_next_revise_more, next.others, next.others) else ""
    is NextLesson.Continue -> stringResource(R.string.learn_next_continue_detail, next.step + 1)
    is NextLesson.Helps -> stringResource(R.string.learn_next_helps_detail, stringResource(next.cause.label))
    is NextLesson.CatchUp -> stringResource(R.string.learn_next_catch_up_detail, stringResource(next.ability.label))
    is NextLesson.Learn -> null
}

private val ARTS = mapOf(
    "fundamentals" to Art.PAWN, "opening" to Art.COMPASS, "tactics" to Art.SWORDS, "position" to Art.TARGET,
    "repertoire" to Art.BOOKS, "middlegame" to Art.BRAIN, "endgame" to Art.CROWN, "advanced" to Art.TROPHY,
    "traps" to Art.WARNING,
)

@Composable
private fun CourseCard(course: CourseUi, isOpen: Boolean, isInList: Boolean, onClick: () -> Unit) = ActionCard(
    ARTS[course.course.id] ?: Art.BOOKS,
    pluralStringResource(R.plurals.learn_course_progress, course.lessons.size, course.learned, course.lessons.size),
    course.course.name,
    course.course.about,
    onClick,
    trailing = {
        val label = stringResource(if (isOpen && isInList) R.string.learn_course_close else R.string.learn_course_open)
        // On a wide window the lessons appear beside the list, and in a list of their own below the course otherwise.
        val turn = if (!isInList) 0f else if (isOpen) -90f else 90f
        val color = if (isOpen) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant
        Icon(painterResource(DesignR.drawable.ic_chevron_right), label, Modifier.size(22.dp).rotate(turn), color)
    },
)

@Composable
private fun Lessons(course: CourseUi, actions: AcademyActions) = SectionCard(course.course.name, art = ARTS[course.course.id]) {
    Column {
        for (each in course.lessons) ListRow(
            when (each.studied?.mastery ?: Mastery.NEW) {
                Mastery.NEW -> Art.BOOKS
                Mastery.LEARNING -> if (each.studied?.isLearned == true) Art.CHECK else Art.SEEDLING
                Mastery.RELIABLE, Mastery.MASTERED -> Art.STAR
            },
            each.lesson.name,
            each.lesson.goal,
            status(each),
            isFaded = each.studied?.isLearned != true && each.studied?.mastery != Mastery.LEARNING,
            onClick = { if (each.isDue) actions.revise(each.lesson) else actions.open(each.lesson) },
        )
        val passed = course.passedAtMillis?.let { DateUtils.formatDateTime(LocalContext.current, it, DateUtils.FORMAT_SHOW_DATE or DateUtils.FORMAT_ABBREV_MONTH) }
        ListRow(
            if (passed == null) Art.SCROLL else Art.TROPHY, stringResource(R.string.learn_examination), stringResource(R.string.learn_examination_detail),
            passed?.let { stringResource(R.string.learn_examination_passed_on, it) }, onClick = { actions.examine(course.course) },
        )
    }
}

@Composable
private fun status(each: LessonUi): String? {
    val studied = each.studied ?: return null
    return when {
        each.isDue -> stringResource(R.string.learn_lesson_due)
        studied.step > 0 -> stringResource(R.string.learn_lesson_begun, (studied.step + 1).coerceAtMost(each.lesson.steps.size), each.lesson.steps.size)
        !studied.isLearned -> null
        studied.mastery >= Mastery.RELIABLE -> pluralStringResource(R.plurals.learn_lesson_kept, each.returnsInDays, each.returnsInDays)
        else -> pluralStringResource(R.plurals.learn_lesson_returns, each.returnsInDays, each.returnsInDays)
    }
}
