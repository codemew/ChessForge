package com.chessforge.learn

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.analysis.WarmUp
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.data.RepertoireLine
import com.chessforge.data.StudyRepository
import com.chessforge.engine.EngineException
import com.chessforge.game.Game
import com.chessforge.knowledge.Academy
import com.chessforge.knowledge.Answer
import com.chessforge.knowledge.Course
import com.chessforge.knowledge.Lesson
import com.chessforge.knowledge.OpeningNames
import com.chessforge.knowledge.Problem
import com.chessforge.knowledge.Problems
import com.chessforge.knowledge.Sight
import com.chessforge.knowledge.Step
import com.chessforge.knowledge.Vision
import com.chessforge.knowledge.VisionTask
import com.chessforge.player.Confidence
import com.chessforge.player.Count
import com.chessforge.player.Outcome
import com.chessforge.player.Topic
import com.chessforge.player.Try
import com.chessforge.player.overall
import com.chessforge.player.puzzleStrength
import com.chessforge.player.puzzleTarget
import com.chessforge.player.trainingLevel
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the player has sat down for. */
enum class StudyKind {
    /** Something new, page by page. */
    LESSON,

    /** A famous game, to guess along with. */
    GAME,

    /** Fresh tasks about something learned before. */
    REVISION,

    /** A bit of everything from one course, without help. */
    EXAMINATION,

    /** Positions about one theme, or about anything. */
    PUZZLES,

    /** The questions to ask before every move, and then the move. */
    THINKING,

    /** The move, and what the other side will answer. */
    CALCULATION,

    /** The player's own opening lines, by heart. */
    REPERTOIRE,

    /** Where a piece can go, on an empty board. */
    SQUARES,

    /** Where a piece stands after moves that are only told. */
    FOLLOWING,

    /** Solving something while the pieces on the board stay where they are. */
    STILL,

    /** Setting up a position from words. */
    PLACING,

    /** Solving something without seeing any pieces. */
    BLINDFOLD;

    /** Whether it is read page by page, and can be gone back in. */
    val isRead: Boolean get() = this == LESSON || this == GAME

    /** Whether it is made up anew every time and belongs to no lesson. */
    val isTraining: Boolean get() = this >= PUZZLES

    /** Whether the player sees less than there is. */
    val isInTheHead: Boolean get() = this >= SQUARES
}

/** Where the player is with the page in front of them. */
sealed interface Stage {
    /** The first [told] of its moves are on the board. While it [isMoving], more follow by themselves. */
    data class Reading(val told: Int = 0, val isMoving: Boolean = false) : Stage

    /** The other side is moving, or the solution is being shown. */
    data object Watching : Stage

    /** The player's turn, after so much [help]: 1 is a hint in words, 2 shows the piece. */
    data class Thinking(val help: Int = 0) : Stage

    /** [move] has been chosen, and the player is asked how sure they are of it. */
    data class Sure(val move: Move) : Stage

    /** The player says what the other side will answer. */
    data object Predicting : Stage

    /** What came of that. [review] shows what was better about the real answer; it is null if there is nothing to show. */
    data class Predicted(val move: Move, val isRight: Boolean, val review: MoveReview?) : Stage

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
    /** The lesson's or the course's name, or the theme of a training. */
    val name: String,
    val number: Int,
    val total: Int,
    /** Null in training. */
    val lesson: Lesson?,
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
    /** The player thinks that there is nothing to touch, and is wrong. */
    val missedAll: Boolean = false,
    val sight: Sight = Sight.Open,
    /** The player has asked to see the board. */
    val isRevealed: Boolean = false,
) {
    private val before: Position
        get() = when (step) {
            is Step.Show -> step.moves.take(read).fold(step.position) { position, told -> position.play(told.move) }
            is Step.Find -> if (played < 0) step.problem.origin else step.problem.after(played)
            is Step.Avoid -> if (played < 0) step.origin else step.position
            else -> step.position
        }

    /** The move that is on the board only to be looked at. */
    val tried: Move?
        get() = when (stage) {
            is Stage.Checking -> stage.move
            is Stage.Sure -> stage.move
            is Stage.Predicted -> stage.move
            is Stage.NotYet -> stage.move
            is Stage.AlmostRight -> stage.move
            is Stage.Done -> stage.move
            else -> null
        }
    val position: Position get() = tried?.let(before::play) ?: before

    private val read: Int get() = (stage as? Stage.Reading)?.told ?: 0

    val lastMove: Move?
        get() = tried ?: when (step) {
            is Step.Show -> step.moves.getOrNull(read - 1)?.move
            is Step.Find -> if (played > 0) step.problem.line[played - 1] else step.problem.lead.takeIf { played == 0 }
            is Step.Avoid -> step.lead.takeIf { played == 0 }
            else -> null
        }

    val isPlayable: Boolean get() = stage is Stage.Thinking && (step is Step.Find || step is Step.Avoid) || stage == Stage.Predicting

    /** Whether the player has to do without what is really on the board. */
    val isUnseen: Boolean get() = sight != Sight.Open && !isRevealed && stage !is Stage.Done

    /** The pieces to show, or null for those that are really there. */
    val seen: Map<Square, Piece>?
        get() = when {
            step is Step.Place && stage !is Stage.Done -> step.position.pieces.filterKeys { it in touched }
            !isUnseen -> null
            sight is Sight.Still -> sight.position.pieces
            else -> emptyMap()
        }

    /** The moves that are only told, and the position before them. */
    val told: Pair<Position, List<Move>>?
        get() {
            val start = sight as? Sight.Still
            val own = (step as? Step.Find)?.problem?.line?.take(played.coerceAtLeast(0)).orEmpty() + listOfNotNull(tried)
            return when {
                !isUnseen -> null
                start != null -> start.position to start.moves + own
                step is Step.Find -> step.position to own
                else -> null
            }
        }
    val isLast: Boolean get() = number == total
    val canGoBack: Boolean get() = kind.isRead && (read > 0 || number > 1)
}

/** How it went with the tasks about [lesson], which is null in training. */
data class Result(val lesson: Lesson?, val outcomes: List<Outcome>)

sealed interface StudyState {
    data object Loading : StudyState
    data class Ready(val ui: StudyUi) : StudyState

    data class Finished(
        val kind: StudyKind,
        val name: String,
        val results: List<Result>,
        /** The one that follows in the curriculum. */
        val next: Lesson? = null,
        /** The rating of puzzles the player can now solve half of, and what it was before. */
        val strength: Pair<Int, Int>? = null,
        /** Answers of the other side that were asked for, and those that were foreseen. */
        val predictions: Count = Count.NONE,
    ) : StudyState {
        val outcomes: List<Outcome> get() = results.flatMap { it.outcomes }

        /** At least three of four tasks of an examination were right. */
        val isPassed: Boolean get() = kind == StudyKind.EXAMINATION && overall(outcomes) == Outcome.ALONE
    }
}

/**
 * Goes through a lesson, its revision, an examination or a training, one page at a time.
 *
 * @param id of the lesson, or of the course to be examined in, or the theme of puzzles. Empty for all themes.
 * @param playing how strong the player is in games, or null if that is not known.
 * @param asksConfidence whether the player wants to be asked how sure they are.
 */
class StudyViewModel(
    private val kind: StudyKind,
    private val id: String,
    private val load: suspend () -> Academy,
    private val study: StudyRepository,
    private val analyst: Analyst,
    private val clock: () -> Long,
    private val playing: suspend () -> Int? = { null },
    private val asksConfidence: suspend () -> Boolean = { false },
    private val repertoire: suspend () -> List<RepertoireLine> = { emptyList() },
) : ViewModel() {

    /** @property topic what the records say it was for. */
    private class Page(val lesson: Lesson?, val step: Step, val topic: String, val sight: Sight = Sight.Open) {
        constructor(lesson: Lesson, step: Step) : this(lesson, step, lesson.id)
        constructor(topic: String, task: VisionTask) : this(null, task.step, topic, task.sight)
    }

    private val mutableState = MutableStateFlow<StudyState>(StudyState.Loading)
    val state: StateFlow<StudyState> = mutableState.asStateFlow()

    private lateinit var academy: Academy
    private lateinit var name: String
    private var pages = emptyList<Page>()
    private var index = 0

    /** By the number of the page. Only the first attempt at a task counts. */
    private val outcomes = sortedMapOf<Int, Outcome>()
    private var hadHelp = false

    /** How sure the player was of the move on this page; asked once. */
    private var confidence: Confidence? = null
    private var isAsking = false
    private var predictions = Count.NONE
    private var before: List<Try> = emptyList()
    private val fresh = mutableListOf<Try>()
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
                StudyKind.LESSON, StudyKind.GAME -> begin(checkNotNull(academy.find(id)), seenAt, seed)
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
                else -> {
                    name = id
                    before = study.tries.first()
                    isAsking = asksConfidence()
                    pages = withContext(Dispatchers.Default) { train(seenAt, Random(seed)) }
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

    /** Something new to practise, as hard as it has to be. */
    private suspend fun train(seenAt: Map<String, Long>, random: Random): List<Page> {
        val strength = puzzleStrength(before, academy.problems::ratingOf, playing())
        val target = puzzleTarget(strength)

        /** Problems near the target. If there are too few of them, their difficulty matters less than their theme. */
        fun choose(themes: Set<String>, count: Int, target: Int, isMeant: (Problems.Entry) -> Boolean = { true }): List<Problem> =
            listOf(200, 500, 3_000).firstNotNullOfOrNull { width ->
                academy.problems.choose(themes, target - width..target + width, target, seenAt, count, isMeant).takeIf { it.size == count || width == 3_000 }
            }.orEmpty()

        fun level(topic: String, highest: Int) = trainingLevel(before, topic, highest)
        return when (kind) {
            StudyKind.THINKING -> {
                // Fewer questions the better they are answered, until only the move is left.
                val questions = (2 - level(Topic.THINKING, 6) / 3).coerceAtLeast(0)
                choose(emptySet(), 4, target).flatMap { problem ->
                    WarmUp.questions(problem, questions).map { Page(null, it, Topic.THINKING) } + Page(null, Academy.find(problem), Topic.THINKING)
                }
            }
            StudyKind.CALCULATION -> choose(emptySet(), 6, target) { it.length in 2..4 }.map { Page(null, Academy.find(it), Topic.CALCULATION) }
            StudyKind.SQUARES -> level(Topic.SQUARES, Vision.SQUARES).let { level -> List(6) { Page(Topic.SQUARES, Vision.squares(level, random)) } }
            StudyKind.FOLLOWING -> level(Topic.FOLLOWING, Vision.FOLLOWING).let { level -> List(6) { Page(Topic.FOLLOWING, Vision.following(level, OpeningNames.instance, random)) } }
            StudyKind.REPERTOIRE -> {
                val studied = study.lessons.first()
                // Those about to be forgotten first, then new ones, and if there is neither, everything once more.
                val (due, fresh) = repertoire().map { it to studied[it.lesson] }.filter { (_, own) -> own?.isLearned != true || own.isDue(clock()) }.partition { it.second?.isLearned == true }
                (due + fresh).ifEmpty { repertoire().shuffled(random).map { it to null } }.take(LINES).map { (line, _) ->
                    val lead = line.moves.first().takeIf { line.side == Side.BLACK }
                    val problem = Problem(line.lesson, Position.START, lead, line.moves.drop(if (lead == null) 0 else 1))
                    Page(null, Step.Find(problem, line.name, null, null, null, isGuided = false), line.lesson)
                }
            }
            StudyKind.STILL -> {
                // Two moves to see in the head first, and more of them later.
                val length = 2 + level(Topic.STILL, 6) / 3
                choose(emptySet(), 6, target - 200) { it.length == length }.map { Page(null, Academy.find(it), Topic.STILL, Sight.Still(it.position, emptyList())) }
            }
            StudyKind.PLACING -> {
                val level = level(Topic.PLACING, 6)
                // A few pieces to look up while they are placed, and later more of them, heard only once.
                choose(emptySet(), 6, target) { it.pieces in 3 + level..5 + 2 * level }.map { problem ->
                    Page(null, Step.Place("place:${problem.id}", problem.position, problem.side, isHeardOnce = level >= 2), Topic.PLACING)
                }
            }
            StudyKind.BLINDFOLD -> {
                val pieces = BLIND_PIECES + 2 * level(Topic.BLINDFOLD, 6)
                val easy = choose(emptySet(), 6, target - 300) { it.pieces <= pieces && it.length <= 2 }
                easy.map { Page(null, Academy.find(it), Topic.BLINDFOLD, Sight.Blind) }
            }
            else -> choose(setOf(id) - "", SET, target).shuffled(random).map { Page(null, Academy.find(it), Topic.PUZZLES) }
        }
    }

    private fun open(page: Int) {
        motion?.cancel()
        if (page > pages.lastIndex) return finish()
        index = page
        hadHelp = false
        confidence = null
        val lesson = pages[page].lesson
        val step = pages[page].step
        val sight = pages[page].sight
        if (kind.isRead && lesson != null) study.reach(lesson.id, minOf(page, lesson.steps.size))
        val done = outcomes[page]
        val problem = (step as? Step.Find)?.problem
        val stage = when {
            step is Step.Show -> Stage.Reading()
            done != null -> Stage.Done(done)
            // What cannot be seen need not be watched.
            (problem?.lead != null || step is Step.Avoid) && sight == Sight.Open -> Stage.Watching
            else -> Stage.Thinking(firstHelp(step))
        }
        show(
            StudyUi(
                kind, name, page + 1, pages.size, lesson, step, stage,
                played = if (done != null && problem != null) problem.line.size else if (stage == Stage.Watching) -1 else 0,
                touched = if (done == null) emptySet() else (step as? Step.Touch)?.squares ?: (step as? Step.Place)?.position?.pieces?.keys.orEmpty(),
                answers = (step as? Step.Ask)?.answers?.indices?.shuffled(Random(step.id.hashCode())).orEmpty(),
                sight = sight,
            ),
        )
        // Without anything to say first, the pieces begin to move.
        if (step is Step.Show && step.words.isEmpty()) ui?.let { tell(it, 0, spoken(step.moves.map { told -> told.words }, 1)) }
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
        if (ui.stage !is Stage.Thinking && ui.stage != Stage.Predicting) return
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
        when {
            ui.stage == Stage.Predicting -> predict(ui, move)
            isAsking && confidence == null && ui.played == 0 && ui.step is Step.Find -> show(ui.copy(stage = Stage.Sure(move)))
            else -> judge(ui, move)
        }
    }

    /** Asked before the player is told anything, or the answer would be worth nothing. */
    fun sure(answer: Confidence) {
        val ui = ui ?: return
        val stage = ui.stage as? Stage.Sure ?: return
        confidence = answer
        judge(ui.copy(stage = Stage.Thinking()), stage.move)
    }

    private fun judge(ui: StudyUi, move: Move) {
        val problem = (ui.step as? Step.Find)?.problem ?: return check(ui, move)
        when (problem.answer(ui.played, move)) {
            Answer.Solved -> finish(ui, move)
            is Answer.Right -> if (kind == StudyKind.CALCULATION && ui.played + 2 < problem.line.size) {
                show(ui.copy(played = ui.played + 1, stage = Stage.Predicting))
                think()
            } else {
                show(ui.copy(played = ui.played + 1, stage = Stage.Watching))
                val now = ui.copy(played = ui.played + 2, stage = Stage.Thinking())
                // Some solutions end with the reply, because it shows what the move was good for.
                move(listOf { if (now.played < problem.line.size) show(now) else finish(now) })
            }
            Answer.Wrong -> check(ui, move)
        }
    }

    /** Any answer that holds as well as the best one was foreseen well. */
    private fun predict(ui: StudyUi, move: Move) {
        val task = ui.step as Step.Find
        fun settle(isRight: Boolean, review: MoveReview?) {
            predictions += Count(1, if (isRight) 1 else 0)
            study.note("${task.id}:${ui.played}", Topic.PREDICTION, if (isRight) Outcome.ALONE else Outcome.SHOWN, 0)
            show(ui.copy(stage = Stage.Predicted(move, isRight, review)))
        }
        if (move == task.problem.line[ui.played]) return settle(isRight = true, review = null)
        val before = work
        show(ui.copy(stage = Stage.Checking(move)))
        work = viewModelScope.launch {
            before?.join()
            val review = review(ui, move)
            settle(isRight = review != null && review.quality <= Quality.GOOD, review)
        }
    }

    private suspend fun review(ui: StudyUi, move: Move): MoveReview? = try {
        val game = checkNotNull(game(ui, move))
        analyst.review(game, game.plies.size, Effort.LIVE)
    } catch (_: EngineException) {
        null
    }

    private fun check(ui: StudyUi, move: Move) {
        val before = work
        show(ui.copy(stage = Stage.Checking(move)))
        work = viewModelScope.launch {
            before?.join()
            val review = review(ui, move)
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
        val step = ui.step as? Step.Touch ?: return place(ui, square)
        when {
            square in ui.touched || square == step.from -> return
            square !in step.squares -> {
                hadHelp = true
                if (kind == StudyKind.EXAMINATION) finish(ui.copy(missed = square), outcome = Outcome.SHOWN) else show(ui.copy(missed = square))
            }
            else -> {
                val now = ui.copy(touched = ui.touched + square, missed = null, missedAll = false)
                if (now.touched == step.squares) finish(now) else show(now)
            }
        }
    }

    private fun place(ui: StudyUi, square: Square) {
        val step = ui.step as? Step.Place ?: return
        when (square) {
            in ui.touched -> Unit
            in step.next(ui.touched) -> {
                val now = ui.copy(touched = ui.touched + square, missed = null, stage = Stage.Thinking())
                if (now.touched.size == step.pieces.size) finish(now) else show(now)
            }
            else -> {
                hadHelp = true
                show(ui.copy(missed = square))
            }
        }
    }

    /** There is nothing to touch, the player says. */
    fun none() {
        val ui = ui?.takeIf { it.stage is Stage.Thinking } ?: return
        val step = ui.step as? Step.Touch ?: return
        if (step.squares.isEmpty()) return finish(ui)
        hadHelp = true
        show(ui.copy(missed = null, missedAll = true))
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
        if (ui.stage == Stage.Predicting) return skip(ui)
        val stage = ui.stage as? Stage.Thinking ?: return
        when {
            // Seeing the board is the first help when it cannot be seen.
            ui.isUnseen -> {
                hadHelp = true
                show(ui.copy(isRevealed = true))
            }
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

    /** The player does not know what the other side will do. */
    private fun skip(ui: StudyUi) {
        predictions += Count(1, 0)
        study.note("${(ui.step as Step.Find).id}:${ui.played}", Topic.PREDICTION, Outcome.SHOWN, 0)
        goOn(ui)
    }

    /** The other side answers, and it is the player's turn again. */
    private fun goOn(ui: StudyUi) {
        show(ui.copy(stage = Stage.Watching))
        move(listOf { show(ui.copy(played = ui.played + 1, stage = Stage.Thinking())) })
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
            // To hear it again comes first.
            step is Step.Place && step.isHeardOnce && ui.touched.isNotEmpty() && (ui.stage as? Stage.Thinking)?.help == 0 -> {
                hadHelp = true
                show(ui.copy(stage = Stage.Thinking(help = 1)))
            }
            step is Step.Place -> finish(ui.copy(touched = step.position.pieces.keys), outcome = Outcome.SHOWN)
            else -> finish(ui, outcome = Outcome.SHOWN)
        }
    }

    private fun finish(ui: StudyUi, move: Move? = null, outcome: Outcome = if (hadHelp) Outcome.WITH_HELP else Outcome.ALONE) {
        val task = ui.step as Step.Task
        outcomes[index] = outcome
        val millis = clock() - thinkingSince
        val topic = pages[index].topic
        study.note(task.id, topic, outcome, millis, confidence)
        fresh += Try(task.id, topic, clock(), outcome, millis, confidence)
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
            is Stage.Predicted -> goOn(ui)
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
        // Every line comes back on its own.
        if (kind == StudyKind.REPERTOIRE) pages.forEachIndexed { index, page -> outcomes[index]?.let { study.finish(page.topic, listOf(it)) } }
        for ((lesson, outcomes) in results) when {
            lesson == null -> Unit
            kind == StudyKind.EXAMINATION -> study.examine(lesson.id, outcomes)
            else -> study.finish(lesson.id, outcomes)
        }
        val next = when (kind) {
            StudyKind.LESSON -> academy.lessons
            StudyKind.GAME -> academy.games.lessons
            else -> null
        }?.let { all -> all.getOrNull(all.indexOf(results.single().lesson) + 1) }
        if (!kind.isTraining) {
            val end = StudyState.Finished(kind, name, results, next)
            if (end.isPassed) study.finish(academy.courses.first { it.id == id }.examination, end.outcomes)
            mutableState.value = end
            return
        }
        viewModelScope.launch {
            val own = playing()
            fun strength(tries: List<Try>) = puzzleStrength(tries, academy.problems::ratingOf, own)
            mutableState.value = StudyState.Finished(kind, name, results, strength = (strength(before + fresh) to strength(before)).takeIf { kind == StudyKind.PUZZLES }, predictions = predictions)
        }
    }

    /** The engine only works while someone is watching. */
    fun setVisible(isVisible: Boolean) {
        if (isVisible) {
            prepare()
            return
        }
        work?.cancel()
        ui?.let {
            val isPredicting = kind == StudyKind.CALCULATION && it.played % 2 == 1
            if (it.stage is Stage.Checking) show(it.copy(stage = if (isPredicting) Stage.Predicting else Stage.Thinking(firstHelp(it.step))))
        }
    }

    private companion object {
        /** Tasks at the end of a lesson that nobody has prepared the player for. */
        const val ALONE = 2

        /** Opening lines in one go. */
        const val LINES = 6

        /** Puzzles in one go. */
        const val SET = 10

        /** The most pieces in the first positions to be solved without a board. */
        const val BLIND_PIECES = 8
        const val PAUSE_MILLIS = 650L
    }
}

/** Whether what was learned has mostly gone again. */
val StudyState.Finished.isForgotten: Boolean get() = overall(outcomes) == Outcome.SHOWN
