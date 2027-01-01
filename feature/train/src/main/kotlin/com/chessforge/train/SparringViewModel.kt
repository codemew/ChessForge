package com.chessforge.train

import androidx.compose.runtime.Immutable
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.chessforge.analysis.Analyst
import com.chessforge.analysis.Effort
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.data.StudyRepository
import com.chessforge.engine.EngineException
import com.chessforge.engine.Score
import com.chessforge.game.Game
import com.chessforge.knowledge.AnswerBook
import com.chessforge.knowledge.BookMove
import com.chessforge.knowledge.Counter
import com.chessforge.knowledge.NamedOpening
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Question
import com.chessforge.player.Outcome
import com.chessforge.player.Studied
import com.chessforge.player.afterLesson
import kotlin.math.sqrt
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** How much of something has been gone through: [seen] questions of [all], and [known] of them answered from memory on a later day. */
data class Known(val seen: Int, val known: Int, val all: Int)

fun Set<Question>.known(studied: Map<String, Studied>): Known {
    val own = mapNotNull { studied[it.lesson]?.progress }
    return Known(own.size, own.count { it.stage > 0 }, size)
}

/** A good answer, with what the player should know about it. */
@Immutable
data class Choice(
    val answer: BookMove,
    /** What the opening is called then, as far as that is new. */
    val name: String?,
    /** Why it is played, in the words of the books. */
    val why: String?,
    /** What the other side plays against it, the best first. */
    val counters: List<Move>,
    /** What can come up after it. Empty where no opening goes on. */
    val behind: Known,
    /** Whether the books know it. Others are as good, but nobody has given them a name. */
    val isKnown: Boolean,
    /** Whether Stockfish likes none better. */
    val isBest: Boolean,
)

/** A move of Professor Hoot's, and why he plays it. */
@Immutable
data class Reply(val move: Move, val name: String?, val why: String?, val isGood: Boolean)

/** Where a game with Professor Hoot stands. */
sealed interface SparringStage {
    /** The answers are being read, or he makes his move. */
    data object Waiting : SparringStage

    /** The player's turn. The good answers are shown ([isShown]) where they are new or were asked for. */
    data class Asking(val isNew: Boolean, val isShown: Boolean) : SparringStage

    /** A good answer. The player looks at the others before it goes on. */
    data class Found(val move: Move) : SparringStage

    /** Stockfish looks at a move that no opening knows. */
    data object Judging : SparringStage

    /** A move that gives something away. [counter] shows why; [review] says it, if Stockfish had to be asked. */
    data class Wrong(val move: Move, val worth: BookMove?, val counter: Move?, val review: MoveReview?) : SparringStage

    /** No opening goes on from here. [isOwnWay] if the player has found something good that is in no book. */
    data class Over(val worth: BookMove?, val isOwnWay: Boolean = false) : SparringStage
}

@Immutable
data class SparringUi(
    val side: Side,
    /** From the first move, with those that lead to the opening. */
    val game: Game,
    /** Moves that were on the board before the two of them began. */
    val beginning: Int,
    val name: String?,
    val guide: OpeningGuide? = null,
    val stage: SparringStage = SparringStage.Waiting,
    val choices: List<Choice> = emptyList(),
    /** Professor Hoot's last move, and what else he may play instead of it. */
    val reply: Reply? = null,
    val others: List<Reply> = emptyList(),
    val known: Known = Known(0, 0, 0),
    /** What the position on the board is called, or the last one before it that has a name. */
    val opening: NamedOpening? = null,
) {
    val position: Position get() = game.position
    val isPlayable: Boolean get() = stage is SparringStage.Asking

    /** The player's last turn before this one, in moves from the start. */
    internal val lastTurn: Int? get() = (beginning..<game.plies.size).lastOrNull { (it % 2 == 0) == (side == Side.WHITE) }
    val canGoBack: Boolean get() = lastTurn != null && stage !is SparringStage.Waiting && stage !is SparringStage.Judging
}

/**
 * Plays an opening with the player, again and again, until every counter and every good answer to it has been on the board. New
 * answers are shown; those that have been are asked for from memory, and come back when they are about to be forgotten.
 */
class SparringViewModel(
    private val beginning: List<Move>,
    private val side: Side,
    private val name: String?,
    private val study: StudyRepository,
    private val analyst: Analyst,
    private val random: Random,
    private val clock: () -> Long,
    private val books: suspend () -> Pair<AnswerBook, Openings>,
) : ViewModel() {

    private val mutableState = MutableStateFlow(SparringUi(side, start(), beginning.size, name))
    val state: StateFlow<SparringUi> = mutableState.asStateFlow()
    private val ui get() = state.value

    private lateinit var book: AnswerBook
    private lateinit var openings: Openings
    private var studied: Map<String, Studied> = emptyMap()
    private var all: Set<Question> = emptySet()
    private var work: Job? = null

    /** The question on the board, as it was asked. */
    private var asked = SparringStage.Asking(isNew = false, isShown = false)

    /** Something went wrong at the question on the board, or the answers were shown. */
    private var hadHelp = false

    /** The positions that have been noted this time, so that going back and forth proves nothing. */
    private val noted = mutableSetOf<Question>()

    /** What was learned since the page was opened. Storing it takes a moment, and the next choice cannot wait for that. */
    private val learned = mutableMapOf<String, Studied>()

    init {
        begin()
    }

    private fun start() = beginning.fold(Game.new(), Game::play)

    private fun begin() = work {
        withContext(Dispatchers.Default) {
            val (answers, words) = books()
            book = answers
            openings = words
            studied = study.lessons.first() + learned
            all = book.questions(start().position, side)
        }
        val guide = openings.nameOf(start().position)?.let(openings::guideFor)
        mutableState.update { SparringUi(side, start(), beginning.size, name, guide, known = all.known(studied)) }
        turn()
    }

    private fun work(block: suspend () -> Unit) {
        work?.cancel()
        work = viewModelScope.launch { block() }
    }

    private suspend fun turn() = if (ui.position.sideToMove == side) ask() else answer()

    // --- The player's turn ---

    /** The position and the question about it change together, or a move would be judged by the answers to another question. */
    private suspend fun ask(game: Game = ui.game, reply: Reply? = null, others: List<Reply> = emptyList()) {
        val (choices, opening) = withContext(Dispatchers.Default) {
            val good = book.at(game.position)?.good.orEmpty()
            // First what the books know, and there as elsewhere the best first.
            good.map { choice(game, it, isBest = it == good.first()) }.sortedByDescending { it.isKnown } to game.opening()
        }
        hadHelp = false
        val isNew = studied[book.questionAt(game.position).lesson]?.isLearned != true
        asked = SparringStage.Asking(isNew, isShown = isNew)
        mutableState.update { it.copy(game = game, reply = reply, others = others, opening = opening, choices = choices, stage = if (choices.isEmpty()) end(game) else asked) }
    }

    /** What the position is called, or the last one before it that has a name. */
    private fun Game.opening(): NamedOpening? = (plies.size downTo 1).firstNotNullOfOrNull { openings.nameOf(positionAt(it)) }

    private fun choice(game: Game, answer: BookMove, isBest: Boolean): Choice {
        val after = game.position.play(answer.move)
        val moves = game.moves + answer.move
        val next = book.at(after)
        // What the books play, as far as it is good. Otherwise what Stockfish found.
        val counters = next?.good?.sortedByDescending { after.play(it.move) in book }?.take(COUNTERS)?.map { it.move } ?: listOfNotNull(answer.reply)
        return Choice(answer, openings.nameOf(after)?.after(game.opening()), openings.why(moves), counters, book.questions(after, side).known(studied), isKnown = after in book, isBest)
    }

    fun show() {
        val stage = ui.stage as? SparringStage.Asking ?: return
        hadHelp = true
        asked = stage.copy(isShown = true)
        mutableState.update { it.copy(stage = asked) }
    }

    fun play(move: Move) {
        val stage = ui.stage as? SparringStage.Asking ?: return
        val game = ui.game
        if (!game.position.isLegal(move)) return
        val answers = book.at(game.position) ?: return
        val played = game.play(move)
        when {
            answers.good.any { it.move == move } -> {
                note(book.questionAt(game.position), if (stage.isNew || hadHelp) Outcome.SHOWN else Outcome.ALONE)
                mutableState.update { it.copy(game = played, stage = SparringStage.Found(move)) }
                // Whoever has just read the answers need not read them again.
                if (stage.isShown) goOn()
            }
            else -> {
                hadHelp = true
                val worth = answers.others.firstOrNull { it.move == move }
                mutableState.update { it.copy(game = played, stage = SparringStage.Judging) }
                if (worth != null) wrong(move, worth) else judge(move, played)
            }
        }
    }

    private fun note(question: Question, outcome: Outcome) {
        if (!noted.add(question)) return
        study.finish(question.lesson, listOf(outcome))
        val before = studied[question.lesson] ?: Studied(step = 0, progress = null)
        learned[question.lesson] = before.copy(progress = afterLesson(before.progress, listOf(outcome), clock()))
        studied = studied + learned
        mutableState.update { it.copy(known = all.known(studied)) }
    }

    private fun wrong(move: Move, worth: BookMove) {
        mutableState.update { it.copy(stage = SparringStage.Wrong(move, worth, book.at(it.position)?.good?.firstOrNull()?.move ?: worth.reply, review = null)) }
    }

    private fun judge(move: Move, played: Game) = work {
        val review = try {
            analyst.review(played, played.plies.size, Effort.LIVE)
        } catch (_: EngineException) {
            null
        }
        mutableState.update {
            when {
                review != null && review.quality <= Quality.GOOD -> it.copy(stage = SparringStage.Over(worth(review.playedScore, move), isOwnWay = true), choices = emptyList())
                else -> it.copy(stage = SparringStage.Wrong(move, null, review?.reply?.moves?.firstOrNull(), review))
            }
        }
    }

    private fun worth(score: Score, move: Move) = when (score) {
        is Score.Centipawns -> BookMove(move, score.value)
        is Score.Mate -> BookMove(move, null, score.moves)
    }

    /** Takes back the move that gave something away. */
    fun tryAgain() {
        if (ui.stage !is SparringStage.Wrong) return
        mutableState.update { it.copy(game = it.game.upTo(it.game.plies.size - 1), stage = asked) }
    }

    /** On from a good answer, or from another one of them: [instead]. */
    fun goOn(instead: Move? = null) {
        if (ui.stage !is SparringStage.Found) return
        if (instead != null) mutableState.update { it.copy(game = it.game.upTo(it.game.plies.size - 1).play(instead)) }
        work { answer() }
    }

    // --- Professor Hoot's turn ---

    private suspend fun answer() {
        mutableState.update { it.copy(stage = SparringStage.Waiting, choices = emptyList(), reply = null, others = emptyList()) }
        val game = ui.game
        val counters = withContext(Dispatchers.Default) { book.counters(game.position) }
        // A moment to follow the pieces by eye.
        delay(PAUSE_MILLIS)
        if (counters.isEmpty()) return mutableState.update { it.copy(stage = end(game)) }
        reply(game, counters, pick(counters))
    }

    /**
     * The counter that there is most to learn from. Those with more behind them come up more often, but none is forgotten: every
     * question that has been answered makes it wait a little longer.
     */
    private fun pick(counters: List<Counter>): Counter {
        val now = clock()
        val waiting = counters.associateWith { counter -> counter.questions.count { studied[it.lesson].let { own -> own?.isLearned != true || own.isDue(now) } } }
        if (waiting.values.all { it == 0 }) return counters.random(random)
        return counters.filter { waiting.getValue(it) > 0 }.maxBy { sqrt(it.questions.size.toDouble()) / (1 + it.questions.size - waiting.getValue(it)) }
    }

    private suspend fun reply(before: Game, counters: List<Counter>, chosen: Counter) {
        val all = withContext(Dispatchers.Default) { counters.map { reply(before, it) } }
        val reply = all.first { it.move == chosen.answer.move }
        ask(before.play(reply.move), reply, all - reply)
    }

    private fun reply(before: Game, counter: Counter): Reply {
        val move = counter.answer.move
        return Reply(move, openings.nameOf(before.position.play(move))?.after(before.opening()), openings.why(before.moves + move), counter.isGood)
    }

    /** He takes his move back and plays [move] instead. */
    fun replyWith(move: Move) {
        val ui = ui
        if (ui.stage !is SparringStage.Asking || ui.others.none { it.move == move }) return
        val before = ui.game.upTo(ui.game.plies.size - 1)
        work {
            val counters = withContext(Dispatchers.Default) { book.counters(before.position) }
            reply(before, counters, counters.first { it.answer.move == move })
        }
    }

    // --- The end, and back again ---

    private fun end(game: Game): SparringStage.Over {
        val best = book.at(game.position)?.good?.firstOrNull()
        // Seen from the player's side.
        return SparringStage.Over(if (game.sideToMove == side) best else best?.let { BookMove(it.move, it.centipawns?.unaryMinus(), it.mateIn?.unaryMinus()) })
    }

    /** To the player's turn before this one. */
    fun back() {
        val turn = ui.lastTurn?.takeIf { ui.canGoBack } ?: return
        val game = ui.game.upTo(turn)
        work { ask(game) }
    }

    /** Another round, in which other counters have their turn. */
    fun again() {
        noted.clear()
        begin()
    }

    private companion object {
        const val PAUSE_MILLIS = 600L

        /** More than these are hard to keep in mind at once. */
        const val COUNTERS = 3
    }
}
