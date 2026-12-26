package com.chessforge.learn

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Square
import com.chessforge.data.StudyRepository
import com.chessforge.engine.EngineException
import com.chessforge.game.Game
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Answer
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.Step
import com.chessforge.player.Outcome
import com.chessforge.player.overall
import kotlin.random.Random
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** What the player has sat down for. */
enum class StudyKind {
    /** Something new, page by page. */
    LESSON,

    /** Fresh tasks about something learned before. */
    REVISION,

    /** A bit of everything from one course, without help. */
    EXAMINATION,
}

/** Where the player is with the page in front of them. */
sealed interface Stage {
    /** The first [told] of its moves are on the board. While it [isMoving], more follow by themselves. */
    data class Reading(val told: Int = 0, val isMoving: Boolean = false) : Stage

    /** The other side is moving, or the solution is being shown. */
    data object Watching : Stage

    /** The player's turn, after so much [help]: 1 is a hint in words, 2 shows the piece. */
    data class Thinking(val help: Int = 0) : Stage

    /** The engine is looking at [move]. */
    data class Checking(val move: Move) : Stage

    /** A mistake. [review] shows why; it is null if the engine could not tell. */
    data class NotYet(val move: Move, val review: MoveReview?) : Stage

    /** A good move, but not the one that is wanted. */
    data class AlmostRight(val move: Move) : Stage

    /** [move] is the last one, if it was another than expected. */
    data class Done(val outcome: Outcome, val move: Move? = null) : Stage
}

@Immutable
data class StudyUi(
    val kind: StudyKind,
    /** The lesson's or the course's name. */
    val name: String,
    val number: Int,
    val total: Int,
    val lesson: Lesson,
    val step: Step,
    val stage: Stage,
    /** Moves of the solution on the board so far; -1 before the other side has made the position. */
    val played: Int = 0,
    /** Squares found so far, and the last one that was none. */
    val touched: Set<Square> = emptySet(),
    val missed: Square? = null,
    /** The order in which answers are offered, and those that turned out wrong. */
    val answers: List<Int> = emptyList(),
    val ruledOut: Set<Int> = emptySet(),
) {
    private val before: Position
        get() = when (step) {
            is Step.Show -> step.moves.take(told).fold(step.position) { position, told -> position.play(told.move) }
            is Step.Find -> if (played < 0) step.problem.origin else step.problem.after(played)
            is Step.Avoid -> if (played < 0) step.origin else step.position
            else -> step.position
        }

    /** The move that is on the board only to be looked at. */
    val tried: Move?
        get() = when (stage) {
            is Stage.Checking -> stage.move
            is Stage.NotYet -> stage.move
            is Stage.AlmostRight -> stage.move
            is Stage.Done -> stage.move
            else -> null
        }
    val position: Position get() = tried?.let(before::play) ?: before

    private val told: Int get() = (stage as? Stage.Reading)?.told ?: 0

    val lastMove: Move?
        get() = tried ?: when (step) {
            is Step.Show -> step.moves.getOrNull(told - 1)?.move
            is Step.Find -> if (played > 0) step.problem.line[played - 1] else step.problem.lead.takeIf { played == 0 }
            is Step.Avoid -> step.lead.takeIf { played == 0 }
            else -> null
        }

    val isPlayable: Boolean get() = (step is Step.Find || step is Step.Avoid) && stage is Stage.Thinking
    val isLast: Boolean get() = number == total
    val canGoBack: Boolean get() = kind == StudyKind.LESSON && (told > 0 || number > 1)
}

/** How it went with the tasks about [lesson]. */
data class Result(val lesson: Lesson, val outcomes: List<Outcome>)

sealed interface StudyState {
    data object Loading : StudyState
    data class Ready(val ui: StudyUi) : StudyState

    data class Finished(
        val kind: StudyKind,
        val name: String,
        val results: List<Result>,
        /** The one that follows in the curriculum. */
        val next: Lesson?,
    ) : StudyState {
        val outcomes: List<Outcome> get() = results.flatMap { it.outcomes }
    }
}

/**
 * Goes through a lesson, its revision or an examination, one page at a time.
 *
 * @param id of the lesson, or of the course to be examined in.
 */
class StudyViewModel(
    private val kind: StudyKind,
    private val id: String,
    private val load: suspend () -> Academy,
    private val study: StudyRepository,
    private val analyst: Analyst,
    private val clock: () -> Long,
) : ViewModel() {

    private class Page(val lesson: Lesson, val step: Step)

    private val mutableState = MutableStateFlow<StudyState>(StudyState.Loading)
    val state: StateFlow<StudyState> = mutableState.asStateFlow()

    private lateinit var academy: Academy
    private lateinit var name: String
    private var pages = emptyList<Page>()
    private var index = 0

    /** By the number of the page. Only the first attempt at a task counts. */
    private val outcomes = sortedMapOf<Int, Outcome>()
    private var hadHelp = false
    private var thinkingSince = 0L

    /** What the engine is doing, and pieces moving by themselves. */
    private var work: Job? = null
    private var motion: Job? = null

    private val ui: StudyUi? get() = (state.value as? StudyState.Ready)?.ui

    init {
        viewModelScope.launch {
            academy = load()
            val seenAt = study.seenAt()
            val seed = clock().hashCode()
            when (kind) {
                StudyKind.LESSON -> begin(checkNotNull(academy.find(id)), seenAt, seed)
                StudyKind.REVISION -> {
                    val lesson = checkNotNull(academy.find(id))
                    val stage = study.lessons.first()[id]?.progress?.stage ?: 0
                    name = lesson.name
                    pages = academy.revision(lesson, stage, seenAt, seed).map { Page(lesson, it) }
                }
                StudyKind.EXAMINATION -> {
                    val course: Course = academy.courses.first { it.id == id }
                    name = course.name
                    pages = academy.examination(course, seenAt, seed).map { (lesson, task) -> Page(lesson, task) }
                }
            }
            open(index)
        }
    }

    /** The lesson itself, and then something nobody has explained: only that shows whether it was understood. */
    private suspend fun begin(lesson: Lesson, seenAt: Map<String, Long>, seed: Int) {
        name = lesson.name
        val own = lesson.tasks.mapTo(mutableSetOf()) { it.id }
        val fresh = academy.revision(lesson, 0, seenAt, seed).filter { it !is Step.Ask && it.id !in own }.take(ALONE)
        pages = (lesson.steps + fresh).map { Page(lesson, it) }
        index = (study.lessons.first()[lesson.id]?.step ?: 0).coerceIn(0, minOf(lesson.steps.size, pages.lastIndex))
        if (index == 0) return
        val tries = study.tries.first().associateBy { it.task }
        lesson.steps.take(index).forEachIndexed { page, step -> if (step is Step.Task) tries[step.id]?.let { outcomes[page] = it.outcome } }
    }

    private fun open(page: Int) {
        motion?.cancel()
        if (page > pages.lastIndex) return finish()
        index = page
        hadHelp = false
        val (lesson, step) = pages[page].let { it.lesson to it.step }
        if (kind == StudyKind.LESSON) study.reach(lesson.id, minOf(page, lesson.steps.size))
        val done = outcomes[page]
        val problem = (step as? Step.Find)?.problem
        val stage = when {
            step is Step.Show -> Stage.Reading()
            done != null -> Stage.Done(done)
            problem?.lead != null || step is Step.Avoid -> Stage.Watching
            else -> Stage.Thinking(firstHelp(step))
        }
        show(
            StudyUi(
                kind, name, page + 1, pages.size, lesson, step, stage,
                played = if (done != null && problem != null) problem.line.size else if (stage == Stage.Watching) -1 else 0,
                touched = if (done != null && step is Step.Touch) step.squares else emptySet(),
                answers = (step as? Step.Ask)?.answers?.indices?.shuffled(Random(step.id.hashCode())).orEmpty(),
            ),
        )
        if (stage == Stage.Watching) move(listOf { show(checkNotNull(ui).copy(played = 0, stage = Stage.Thinking())) })
        think()
    }

    /** In a guided exercise the hint is part of the task. */
    private fun firstHelp(step: Step) = if (step is Step.Find && step.isGuided && step.hint != null) 1 else 0

    private fun show(ui: StudyUi) {
        mutableState.value = StudyState.Ready(ui)
    }

    /** Lets a moment pass, so that the eye can follow the pieces, and then does the [steps] one after the other. */
    private fun move(steps: List<() -> Unit>) {
        motion = viewModelScope.launch {
            for (step in steps) {
                delay(PAUSE_MILLIS)
                step()
            }
            think()
        }
    }

    /** From here on the player's time counts. The engine looks at the position too, so that its answer comes at once. */
    private fun think() {
        val ui = ui ?: return
        if (ui.stage !is Stage.Thinking) return
        if (ui.played <= 0) thinkingSince = clock()
        prepare()
    }

    private fun prepare() {
        val ui = ui?.takeIf { it.isPlayable && work?.isActive != true } ?: return
        val game = game(ui) ?: return
        work = viewModelScope.launch {
            try {
                analyst.evaluate(game.start, game.moves, Effort.LIVE)
            } catch (_: EngineException) {
                // The lesson knows its solution without the engine.
            }
        }
    }

    /** The problem as a game, so that the engine sees what led to it. */
    private fun game(ui: StudyUi, vararg next: Move): Game? {
        if (ui.step is Step.Avoid) return (listOf(ui.step.lead) + next).fold(Game.new(ui.step.origin)) { game, move -> game.play(move) }
        val problem = (ui.step as? Step.Find)?.problem ?: return null
        return (listOfNotNull(problem.lead) + problem.line.take(ui.played) + next).fold(Game.new(problem.origin)) { game, move -> game.play(move) }
    }

    // --- Doing ---

    fun play(move: Move) {
        val ui = ui?.takeIf { it.isPlayable && it.position.isLegal(move) } ?: return
        val problem = (ui.step as? Step.Find)?.problem ?: return check(ui, move)
        when (problem.answer(ui.played, move)) {
            Answer.Solved -> finish(ui, move)
            is Answer.Right -> {
                show(ui.copy(played = ui.played + 1, stage = Stage.Watching))
                val now = ui.copy(played = ui.played + 2, stage = Stage.Thinking())
                // Some solutions end with the reply, because it shows what the move was good for.
                move(listOf { if (now.played < problem.line.size) show(now) else finish(now) })
            }
            Answer.Wrong -> check(ui, move)
        }
    }

    private fun check(ui: StudyUi, move: Move) {
        val before = work
        show(ui.copy(stage = Stage.Checking(move)))
        work = viewModelScope.launch {
            before?.join()
            val review = try {
                val game = checkNotNull(game(ui, move))
                analyst.review(game, game.plies.size, Effort.LIVE)
            } catch (_: EngineException) {
                null
            }
            val slip = (ui.step as? Step.Avoid)?.slip
            when {
                // Anything that is not a real mistake walks past the trap. Without the engine, anything but the known one does.
                slip != null && move != slip && (review == null || review.quality <= Quality.INACCURACY) -> finish(ui, move)
                // No reason to complain about a good move, even if there is a better one.
                slip == null && review != null && review.quality <= Quality.GOOD -> show(ui.copy(stage = Stage.AlmostRight(move)))
                kind == StudyKind.EXAMINATION -> finish(ui, move, Outcome.SHOWN)
                else -> {
                    hadHelp = true
                    show(ui.copy(stage = Stage.NotYet(move, review)))
                }
            }
        }
    }

    fun touch(square: Square) {
        val ui = ui?.takeIf { it.stage is Stage.Thinking } ?: return
        val step = ui.step as? Step.Touch ?: return
        when {
            square in ui.touched || square == step.from -> return
            square !in step.squares -> {
                hadHelp = true
                if (kind == StudyKind.EXAMINATION) finish(ui.copy(missed = square), outcome = Outcome.SHOWN) else show(ui.copy(missed = square))
            }
            else -> {
                val now = ui.copy(touched = ui.touched + square, missed = null)
                if (now.touched == step.squares) finish(now) else show(now)
            }
        }
    }

    /** @param index of the answer as the lesson lists them; the first is right. */
    fun answer(index: Int) {
        val ui = ui?.takeIf { it.stage is Stage.Thinking && it.step is Step.Ask && index !in it.ruledOut } ?: return
        when {
            index == 0 -> finish(ui)
            kind == StudyKind.EXAMINATION -> finish(ui.copy(ruledOut = setOf(index)), outcome = Outcome.SHOWN)
            else -> {
                hadHelp = true
                val now = ui.copy(ruledOut = ui.ruledOut + index)
                // With one answer left there is nothing to choose.
                if (now.answers.size - now.ruledOut.size == 1) finish(now, outcome = Outcome.SHOWN) else show(now)
            }
        }
    }

    /** A little more help each time, and in the end the answer. */
    fun help() {
        val ui = ui ?: return
        val stage = ui.stage as? Stage.Thinking ?: return
        when {
            kind == StudyKind.EXAMINATION || stage.help >= 2 -> reveal(ui)
            // Knowing that there is a trap is help enough.
            ui.step is Step.Avoid && stage.help == 0 -> {
                hadHelp = true
                show(ui.copy(stage = Stage.Thinking(1)))
            }
            ui.step !is Step.Find -> reveal(ui)
            else -> {
                hadHelp = true
                val hasWords = ui.step.hint != null || ui.step.problem.themes.isNotEmpty()
                show(ui.copy(stage = Stage.Thinking(if (stage.help == 0 && !hasWords) 2 else stage.help + 1)))
            }
        }
    }

    private fun reveal(ui: StudyUi) {
        val step = ui.step
        when {
            step is Step.Find && kind != StudyKind.EXAMINATION -> {
                val line = step.problem.line
                show(ui.copy(stage = Stage.Watching))
                val moves = (ui.played + 1..line.size).map { played -> { show(ui.copy(played = played, stage = Stage.Watching)) } }
                move(moves + { finish(ui.copy(played = line.size), outcome = Outcome.SHOWN) })
            }
            step is Step.Touch -> finish(ui.copy(touched = step.squares), outcome = Outcome.SHOWN)
            else -> finish(ui, outcome = Outcome.SHOWN)
        }
    }

    private fun finish(ui: StudyUi, move: Move? = null, outcome: Outcome = if (hadHelp) Outcome.WITH_HELP else Outcome.ALONE) {
        val task = ui.step as Step.Task
        outcomes[index] = outcome
        study.note(task.id, ui.lesson.id, outcome, clock() - thinkingSince)
        show(ui.copy(stage = Stage.Done(outcome, move)))
    }

    fun tryAgain() {
        val ui = ui ?: return
        if (ui.stage is Stage.NotYet || ui.stage is Stage.AlmostRight) show(ui.copy(stage = Stage.Thinking(if (ui.played == 0) firstHelp(ui.step) else 0)))
    }

    // --- Reading ---

    fun next() {
        val ui = ui ?: return
        when (val stage = ui.stage) {
            is Stage.Done -> open(index + 1)
            is Stage.Reading -> {
                val moves = (ui.step as Step.Show).moves
                when {
                    // Whoever is in a hurry does not have to watch.
                    stage.isMoving -> {
                        motion?.cancel()
                        show(ui.copy(stage = Stage.Reading(spoken(moves.map { it.words }, stage.told))))
                    }
                    stage.told >= moves.size -> open(index + 1)
                    else -> tell(ui, stage.told, spoken(moves.map { it.words }, stage.told + 1))
                }
            }
            else -> Unit
        }
    }

    /** The next move with something said about it, counted from 1. */
    private fun spoken(words: List<String?>, from: Int): Int = (from..words.size).firstOrNull { words[it - 1] != null } ?: words.size

    private fun tell(ui: StudyUi, told: Int, until: Int) {
        show(ui.copy(stage = Stage.Reading(told + 1, isMoving = told + 1 < until)))
        move((told + 2..until).map { now -> { show(ui.copy(stage = Stage.Reading(now, isMoving = now < until))) } })
    }

    fun back() {
        val ui = ui?.takeIf { it.canGoBack } ?: return
        val stage = ui.stage
        motion?.cancel()
        if (stage is Stage.Reading && stage.told > 0) show(ui.copy(stage = Stage.Reading())) else open(index - 1)
    }

    private fun finish() {
        val results = pages.withIndex().groupBy({ it.value.lesson }) { outcomes[it.index] }.map { (lesson, all) -> Result(lesson, all.filterNotNull()) }
        for (result in results) {
            if (kind == StudyKind.EXAMINATION) study.examine(result.lesson.id, result.outcomes) else study.finish(result.lesson.id, result.outcomes)
        }
        val next = if (kind == StudyKind.LESSON) academy.lessons.getOrNull(academy.lessons.indexOf(results.single().lesson) + 1) else null
        mutableState.value = StudyState.Finished(kind, name, results, next)
    }

    /** The engine only works while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        if (isVisible) {
            prepare()
            return
        }
        work?.cancel()
        ui?.let { if (it.stage is Stage.Checking) show(it.copy(stage = Stage.Thinking(firstHelp(it.step)))) }
    }

    private companion object {
        /** Tasks at the end of a lesson that nobody has prepared the player for. */
        const val ALONE = 2
        const val PAUSE_MILLIS = 650L
    }
}

/** Whether what was learned has mostly gone again. */
val StudyState.Finished.isForgotten: Boolean get() = overall(outcomes) == Outcome.SHOWN
