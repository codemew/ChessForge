package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.random.Random

/** What a lesson points at on the board. */
data class Pointers(
    val look: Set<Square> = emptySet(),
    val good: Set<Square> = emptySet(),
    val danger: Set<Square> = emptySet(),
    /** From one square to another, whether or not a piece can go there. */
    val arrows: Set<Move> = emptySet(),
) {
    val isEmpty: Boolean get() = look.isEmpty() && good.isEmpty() && danger.isEmpty() && arrows.isEmpty()
}

/** A move that is shown, and why it matters. [isMistake] if it is played to see what goes wrong. */
data class Told(val move: Move, val words: String?, val isMistake: Boolean = false)

/** What to look for in a position nobody has written a text for. */
sealed interface Look {
    /** Whether finding out how many there are, and whether there are any, is part of the task. */
    val isOpen: Boolean get() = true

    /** Own pieces that can be taken for nothing or for less. */
    data object Loose : Look

    /** Pieces of the other side that nothing protects. */
    data object Unprotected : Look

    /** Squares from which, or on which, a check can be given. */
    data object Checks : Look

    /** Own pieces with something to take, or a check to give: where candidate moves begin. */
    data object Forcing : Look

    /** The own piece that should begin taking on [square], if it is worth it once everything has been taken back. */
    data class Exchange(val square: Square) : Look

    /** Squares in front of the own pawns in the middle that no pawn can guard any more. */
    data object Weak : Look

    /** The own piece that sees the least of the board. */
    data object Idle : Look {
        override val isOpen get() = false
    }

    data class WhereIs(val piece: Piece) : Look {
        override val isOpen get() = false
    }

    /** Squares that are only named. */
    data class Names(val squares: List<Square>) : Look {
        override val isOpen get() = false
    }

    /** The piece that moves and the square it goes to, when the move is only written down. */
    data class Written(val move: Move) : Look {
        override val isOpen get() = false
    }

    /** Where the queen must not go, or the other side has no move left. */
    data object Stalemate : Look

    /** Where White's king can go by castling. */
    data object Castling : Look

    /** Knights and bishops of [side] that have not moved. */
    data class Asleep(val side: Side) : Look

    /** Squares in the middle that [side] looks at. */
    data class Centre(val side: Side) : Look

    /** What [move], played in the position [before], attacks although it is worth more. */
    data class Chased(val before: Position, val move: Move) : Look
}

/** One page of a lesson: something to look at, or something to do. */
sealed interface Step {
    val position: Position

    /** Whose side of the board is nearest. */
    val view: Side
    val words: String

    /** Told and shown. Without [words] the [moves] speak for themselves. [isWarning] if it is an example of what goes wrong. */
    class Show(override val position: Position, override val view: Side, override val words: String, val pointers: Pointers, val moves: List<Told>, val isWarning: Boolean) :
        Step

    /** Something that is done on the board. */
    sealed interface Task : Step {
        /** Names the task in the player's records. */
        val id: String

        /** Said when it has been done. */
        val praise: String?
    }

    /** Find the move. While [isGuided] the hint is offered from the start. */
    class Find(val problem: Problem, override val words: String, val hint: String?, override val praise: String?, val other: String?, val isGuided: Boolean) : Task {
        override val id get() = problem.id
        override val position get() = problem.position
        override val view get() = problem.side
    }

    /**
     * Somebody has just set a trap with [lead]. Any sound move will do, only [slip] will not.
     *
     * @property after how [slip] is punished.
     * @property why how the trap works, for those who fall for it.
     */
    class Avoid(
        override val id: String,
        val origin: Position,
        val lead: Move,
        override val words: String,
        val slip: Move,
        val after: List<Move>,
        val why: String,
        override val praise: String?,
    ) : Task {
        override val position: Position = origin.play(lead)
        override val view: Side get() = position.sideToMove
    }

    /** Touch all [squares]. [from] is the piece in question, if there is one. With a [look], there may be none to touch. */
    class Touch(
        override val id: String,
        override val position: Position,
        override val view: Side,
        override val words: String,
        val from: Square?,
        val squares: Set<Square>,
        override val praise: String?,
        val look: Look? = null,
    ) : Task

    /**
     * Put the pieces of [position] on an empty board, in the order of [pieces], after hearing where they are.
     *
     * @param isHeardOnce the words are gone as soon as the first piece stands.
     */
    class Place(override val id: String, override val position: Position, override val view: Side, val isHeardOnce: Boolean) : Task {
        override val words: String get() = ""
        override val praise: String? get() = null
        val pieces: List<Piece> = position.pieces.values.sortedWith(compareBy({ it.side }, { -it.type.ordinal }))

        /** Where the next piece may go after [placed]: pieces of a kind are all the same. */
        fun next(placed: Set<Square>): Set<Square> = pieces.getOrNull(placed.size)?.let { piece -> position.pieces.filterValues { it == piece }.keys - placed }.orEmpty()
    }

    /** A question with one right answer, which comes first in [answers]. */
    class Ask(override val id: String, override val position: Position, override val view: Side, override val words: String, val answers: List<String>, override val praise: String?) :
        Task
}

/** Something the player comes to understand in ten minutes, and keeps by being asked again. */
class Lesson internal constructor(
    val id: String,
    val name: String,
    /** What can be done afterwards that could not be done before. */
    val goal: String,
    val pun: String,
    makeSteps: () -> List<Step>,
    /** What new positions to look for later: themes of [Problems], or something to be [Made]. */
    val drills: List<String>,
    val rating: IntRange,
    /** The mistakes in games that this helps against, by the names of `Cause`. */
    val helps: List<String> = emptyList(),
    /** The openings that go with it; see [OpeningGuide.id]. */
    val openings: List<String> = emptyList(),
) {
    internal constructor(block: Block, makeSteps: () -> List<Step>) : this(
        block.id, block["name"], block["goal"], block["pun"], makeSteps,
        drills = block.words("drills"),
        rating = block.find("rating")?.split(' ')?.map { it.toInt() }?.let { (from, to) -> from..to } ?: 400..1000,
        helps = block.words("helps"),
        openings = block.words("openings"),
    )

    /** Set up when the lesson is opened: playing through all lessons takes a phone seconds, and the first page only wants a name. */
    val steps: List<Step> by lazy(LazyThreadSafetyMode.PUBLICATION, makeSteps)

    val tasks: List<Step.Task> get() = steps.filterIsInstance<Step.Task>()

    override fun toString() = name
}

class Course internal constructor(block: Block, val lessons: List<Lesson>) {
    val id: String = block.id
    val name: String = block["name"]
    val about: String = block["about"]

    /** What its examination is called among everything the player has learned. */
    val examination: String get() = "examination:$id"
    override fun toString() = name
}

/** The curriculum, from the first move to advanced play. */
class Academy internal constructor(
    val courses: List<Course>,
    problems: Lazy<Problems>,
    /** Famous games to guess along with. They are made like lessons, but nobody has to learn them. */
    val games: Course,
) {

    val problems: Problems by problems
    val lessons: List<Lesson> = courses.flatMap { it.lessons }

    fun find(id: String): Lesson? = lessons.firstOrNull { it.id == id } ?: games.lessons.firstOrNull { it.id == id }

    fun courseOf(lesson: Lesson): Course = courses.first { lesson in it.lessons }

    /**
     * What to ask later about [lesson]: positions the player has not seen, and one of its questions.
     *
     * @param stage how often it was remembered so far; the positions become harder with it.
     * @param seenAt when each task was last tried.
     */
    fun revision(lesson: Lesson, stage: Int, seenAt: Map<String, Long>, seed: Int, count: Int = REVISION): List<Step.Task> {
        val random = Random(seed)
        val span = lesson.rating
        val target = span.first + (span.last - span.first) * stage.coerceIn(0, 4) / 4
        val (made, themes) = lesson.drills.partition(Made::isMade)
        val question = lesson.tasks.filterIsInstance<Step.Ask>().minByOrNull { seenAt[it.id] ?: 0L }
        // The trap itself comes back every time, since it has to be seen in a game as well.
        val traps = lesson.tasks.filterIsInstance<Step.Avoid>()
        val rest = count - traps.size - if (question == null) 0 else 1
        val fresh = if (themes.isEmpty()) emptyList() else problems.choose(themes.toSet(), span, target, seenAt, rest - if (made.isEmpty()) 0 else rest / 2).map(::find)
        val reached = if (made.isEmpty()) emptyList() else List(rest - fresh.size) { Made.make(made[it % made.size], random) }
        // A lesson about something no collection has is asked with its own positions.
        val own = lesson.tasks.filter { it !is Step.Ask && it !is Step.Avoid }.sortedBy { seenAt[it.id] ?: 0L }.take(rest - fresh.size - reached.size)
        return (traps + fresh + reached + own).shuffled(random) + listOfNotNull(question)
    }

    /** A bit of everything in [course], to find out what is already known. Each task comes with its lesson. */
    fun examination(course: Course, seenAt: Map<String, Long>, seed: Int, count: Int = EXAMINATION): List<Pair<Lesson, Step.Task>> {
        val random = Random(seed)
        val each = (count + course.lessons.size - 1) / course.lessons.size
        val seen = seenAt.toMutableMap()
        val all = course.lessons.map { lesson ->
            // Lessons may share a theme, but nothing is asked twice.
            revision(lesson, 2, seen, seed, each + 1).filter { it !is Step.Ask || each > 1 }.take(each).onEach { seen[it.id] = Long.MAX_VALUE }.map { lesson to it }
        }
        // Every lesson gets its first task before any gets a second.
        return (0 until each).flatMap { round -> all.mapNotNull { it.getOrNull(round) } }.take(maxOf(count, course.lessons.size)).shuffled(random)
    }

    companion object {
        const val REVISION = 4
        const val EXAMINATION = 10

        private val COURSES = listOf("fundamentals", "opening", "tactics", "position", "repertoire", "middlegame", "endgame", "advanced")

        /** A problem from the collection as something to find. */
        fun find(problem: Problem): Step.Find = Step.Find(problem, "", null, null, null, isGuided = false)

        /** Takes a moment on a slow phone, so call this off the main thread. The same goes for the first use of [problems]. */
        fun load(language: String = "en"): Academy = Academy(
            COURSES.map { readCourse(readFile("academy/$it.txt", language)) } + trapCourse(Traps.read(language), readFile("academy/traps.txt", language)),
            lazy { Problems.load() },
            readCourse(readFile("academy/games.txt", language)),
        )
    }
}

private val STEPS = setOf("show", "slip", "touch", "try", "find", "ask")

private fun readCourse(lines: Sequence<String>): Course {
    val blocks = readBlocks(lines, STEPS + setOf("course", "lesson"))
    val course = blocks.first()
    check(course.kind == "course") { "A file starts with its course, not with ${course.kind} ${course.id}" }
    val lessons = mutableListOf<Lesson>()
    var rest = blocks.drop(1)
    while (rest.isNotEmpty()) {
        val lesson = rest.first()
        check(lesson.kind == "lesson") { "${lesson.kind} stands outside a lesson of ${course.id}" }
        val steps = rest.drop(1).takeWhile { it.kind != "lesson" }
        lessons += Lesson(lesson) { readSteps(lesson.id, steps) }
        rest = rest.drop(1 + steps.size)
    }
    return Course(course, lessons)
}

private fun readSteps(lesson: String, blocks: List<Block>): List<Step> {
    var last = Position.START
    return blocks.mapIndexed { index, block ->
        val id = "$lesson:${index + 1}"
        try {
            val position = block.find("at")?.let(Fen::parse)
                ?: block.find("after")?.let { readMoves(it).fold(Position.START, Position::play) }
                ?: last
            readStep(id, block, position).also { step ->
                last = if (step is Step.Show) step.moves.fold(position) { now, told -> now.play(told.move) } else position
            }
        } catch (e: IllegalArgumentException) {
            throw IllegalStateException("Step $id: ${e.message}", e)
        } catch (e: IllegalStateException) {
            throw IllegalStateException("Step $id: ${e.message}", e)
        }
    }
}

private fun readStep(id: String, block: Block, position: Position): Step {
    val view = block.find("view")?.let { Side.valueOf(it.uppercase()) }
    // Moves that simply go on need no introduction.
    val say = if (block.kind == "show" && block.find("play") != null) block.find("say").orEmpty() else block["say"]
    return when (block.kind) {
        "show", "slip" -> Step.Show(position, view ?: Side.WHITE, say, readPointers(block), readTold(block.all("play"), position), block.kind == "slip")
        "touch" -> {
            val from = block.find("from")?.let(Square::parse)
            val squares = block.find("squares")?.split(' ')?.map(Square::parse) ?: position.legalMovesFrom(checkNotNull(from) { "no squares" }).map { it.to }
            check(squares.isNotEmpty()) { "nothing to touch" }
            Step.Touch(id, position, view ?: Side.WHITE, say, from, squares.toSet(), block.find("right"))
        }
        "try", "find" -> {
            val also = block.find("also")?.split(' ')?.map { readMoves(it, position).single() }.orEmpty()
            val problem = Problem(id, position, null, readMoves(block["line"], position), also.toSet())
            Step.Find(problem, say, block.find("hint"), block["right"], block.find("other"), block.kind == "try")
        }
        "ask" -> Step.Ask(id, position, view ?: Side.WHITE, say, listOf(block["yes"]) + block.all("no"), block.find("right"))
        else -> error("What is ${block.kind}?")
    }
}

private fun readPointers(block: Block): Pointers {
    fun squares(key: String) = block.find(key)?.split(' ')?.map(Square::parse).orEmpty().toSet()
    return Pointers(squares("look"), squares("good"), squares("danger"), block.find("arrows")?.split(' ')?.map(Move::parseUci).orEmpty().toSet())
}

/** Each line is a move, or several, and what is said about the last of them. */
private fun readTold(lines: List<String>, start: Position): List<Told> {
    var position = start
    return lines.flatMap { line ->
        val moves = readMoves(line.substringBefore(": "), position)
        position = moves.fold(position, Position::play)
        val words = line.substringAfter(": ", "").ifEmpty { null }
        val marks = line.substringBefore(": ").split(' ').filter { it.isNotEmpty() }.map { it.endsWith('?') }
        moves.mapIndexed { index, move -> Told(move, words.takeIf { index == moves.lastIndex }, marks[index]) }
    }
}
