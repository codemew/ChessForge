package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Side
import com.chessforge.engine.EngineException
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerDecision
import com.chessforge.game.ComputerOpponent
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Trap
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/** What the coach is saying. Each has steps that reveal more, and the player decides whether to go on. */
sealed interface CoachState {
    data object Silent : CoachState

    /** Working out a hint the player asked for. */
    data object Thinking : CoachState

    /**
     * [step] 1 asks a question, 2 shows where to look, 3 explains the best move.
     * [isHabit] once the player has asked at most of the last moves.
     */
    data class Hint(val advice: Advice, val step: Int = 1, val isHabit: Boolean = false) : CoachState

    /**
     * [step] 1 asks the player to look again, 2 shows what the move allows, 3 explains the better move.
     * [trap] is the well-known one that the move falls for, if any.
     */
    data class Warning(val review: MoveReview, val step: Int = 1, val trap: Trap? = null) : CoachState

    /** A word the player did not ask for: about the move just made, about the one to come, or both. */
    data class Talk(val back: Thought?, val ahead: Thought?) : CoachState

    data object Failed : CoachState

    companion object {
        const val LAST_STEP = 3
    }
}

/**
 * Sits beside one game against the computer. It answers when asked, interrupts for the kind of mistake the player chose to
 * hear about, and, if the player likes company, says what [teacher] finds worth saying.
 *
 * Call it from the thread [scope] dispatches to.
 */
class Coach(
    private val analyst: Analyst,
    coaching: Coaching,
    private val side: Side,
    private val scope: CoroutineScope,
    private val log: Log,
    /** Null for a coach without small talk. */
    private val teacher: Teacher? = null,
    lesson: String? = null,
) {
    /** Remembers what the coach had to say, so that a player's own finds can be told from guided ones. */
    interface Log {
        /** The player saw [step] of a hint before making move number [ply]. */
        fun hinted(ply: Int, step: Int)

        /** The player was stopped at a mistake. */
        fun warned(review: MoveReview)

        /** The player wants to learn this opening in this game. */
        fun chose(lesson: OpeningGuide) = Unit
    }

    private val mutableState = MutableStateFlow<CoachState>(CoachState.Silent)
    val state: StateFlow<CoachState> = mutableState.asStateFlow()

    private val mutableJudged = MutableStateFlow<MoveReview?>(null)

    /** The player's last move, once the coach has made up its mind about it. Only a coach that watches for mistakes judges. */
    val judged: StateFlow<MoveReview?> = mutableJudged.asStateFlow()

    private var game: Game? = null
    private var preparation: Job? = null
    private var question: Job? = null
    private var decision: CompletableDeferred<Unit>? = null
    private var lesson: OpeningGuide? = lesson?.let { teacher?.find(it) }

    /** Whether there is still something to say about how [lesson] ended. */
    private var isLessonOpen = this.lesson != null
    private var isOffered = this.lesson != null

    /** How much to say. Can be changed at any time. */
    var coaching: Coaching = coaching
        set(value) {
            if (field == value) return
            field = value
            question?.cancel()
            decision?.complete(Unit)
            mutableState.value = CoachState.Silent
            if (value == Coaching.OFF) preparation?.cancel() else { teach(); prepare() }
        }

    /** Moves the player has already decided to stand by. */
    private var settled: List<Move>? = null

    /** Tells the coach what is on the board. Prepares quietly while the player thinks. */
    fun watch(current: Game) {
        if (current == game) return
        val last = game
        game = current
        question?.cancel()
        // What was said about the player's move may stay while the computer answers it.
        val isAnswer = last != null && current.sideToMove == side && current.plies.size == last.plies.size + 1 && current.moves.dropLast(1) == last.moves
        when (val now = state.value) {
            is CoachState.Warning -> Unit
            is CoachState.Talk -> if (!isAnswer) mutableState.value = CoachState.Silent else if (now.ahead != null) mutableState.value = now.copy(ahead = null)
            else -> mutableState.value = CoachState.Silent
        }
        offer()
        teach()
        prepare()
    }

    // --- Lessons ---

    /** Suggests an opening before the first move, if it is time for one. */
    private fun offer() {
        val current = game ?: return
        if (isOffered || current.plies.isNotEmpty()) return
        isOffered = true
        teacher?.offer(current, coaching)?.let { mutableState.value = CoachState.Talk(null, Thought.Offer(it)) }
    }

    /** Whether the player is still asked if they want to learn an opening. */
    private val isAsking get() = (state.value as? CoachState.Talk)?.ahead is Thought.Offer

    /** Takes up the offer that is being made. Turning it down is [dismiss]. */
    fun accept() {
        val guide = ((state.value as? CoachState.Talk)?.ahead as? Thought.Offer)?.guide ?: return
        mutableState.value = CoachState.Silent
        lesson = guide
        isLessonOpen = true
        log.chose(guide)
        teach()
        decision?.complete(Unit)
    }

    /** Shows the next move of the opening being taught, or says how it ended. */
    private fun teach() {
        val teacher = teacher ?: return
        val guide = lesson ?: return
        val current = game?.takeIf { coaching != Coaching.OFF } ?: return
        val move = teacher.lessonMove(guide, current)
        when {
            // The computer plays along by itself.
            move != null -> if (isPlayersTurn(current)) {
                isLessonOpen = true
                mutableState.value = CoachState.Talk(null, move)
                if (!move.isRecall) log.hinted(current.plies.size + 1, CoachState.LAST_STEP)
            }
            isLessonOpen -> {
                isLessonOpen = false
                val isComplete = teacher.isOnTrack(guide, current)
                if (isComplete) teacher.finish(guide)
                mutableState.value = CoachState.Talk(Thought.LessonOver(guide, isComplete), null)
            }
        }
    }

    /** Call when the player comes back to the board. */
    fun resume() = prepare()

    /** Stops all thinking while nobody is watching. */
    fun pause() {
        preparation?.cancel()
        question?.cancel()
        if (state.value == CoachState.Thinking) mutableState.value = CoachState.Silent
    }

    private fun prepare() {
        val current = game?.takeIf(::isPlayersTurn)
        // Once the player has moved, judging the move needs exactly what is still being worked out.
        if (current == null && coaching >= Coaching.MISTAKES && game?.isOver == false) return
        preparation?.cancel()
        if (current == null) return
        preparation = scope.launch {
            try {
                analyst.evaluate(current.start, current.moves, Effort.LIVE)
                if (coaching >= Coaching.LIVELY) lookAhead(current)
            } catch (_: EngineException) {
                // Reported if the player asks.
            }
        }
    }

    private suspend fun lookAhead(current: Game) {
        val teacher = teacher ?: return
        if ((state.value as? CoachState.Talk)?.ahead != null) return
        val advice = analyst.advise(current)
        // The player may have asked for something in the meantime, or closed the card.
        val now = state.value
        if (current != game || now != CoachState.Silent && now !is CoachState.Talk) return
        val thought = withContext(Dispatchers.Default) { teacher.beenHere(current, advice) ?: teacher.lookAhead(current, advice, coaching) } ?: return
        if (current != game) return
        when (val then = state.value) {
            CoachState.Silent -> mutableState.value = CoachState.Talk(null, thought)
            is CoachState.Talk -> mutableState.value = then.copy(ahead = thought)
            else -> return
        }
        // Knowing that there is something to find is half the way to finding it.
        if (advice.isTense || thought.isAboutTrap || thought is Thought.BeenHere) log.hinted(current.plies.size + 1, 1)
    }

    private val Thought.isAboutTrap get() = this is Thought.TrapIdea || this is Thought.TrapNear || this is Thought.TrapSprung

    private fun isPlayersTurn(game: Game) = coaching != Coaching.OFF && !game.isOver && game.sideToMove == side

    /** Asks for a hint, or for the next step of what is being shown. */
    fun ask() {
        when (val current = state.value) {
            is CoachState.Hint -> if (current.step < CoachState.LAST_STEP) show(current.copy(step = current.step + 1))
            is CoachState.Warning -> if (current.step < CoachState.LAST_STEP) mutableState.value = current.copy(step = current.step + 1)
            CoachState.Thinking -> Unit
            is CoachState.Talk -> askAbout(current.ahead)
            CoachState.Silent, CoachState.Failed -> startHint()
        }
    }

    private fun askAbout(ahead: Thought?) = when (ahead) {
        is Thought.Nudge -> show(CoachState.Hint(ahead.advice, step = 2))
        is Thought.Moment -> show(CoachState.Hint(ahead.advice))
        is Thought.BeenHere -> show(CoachState.Hint(ahead.advice))
        is Thought.TrapSprung -> show(CoachState.Hint(ahead.advice, step = 2))
        is Thought.LessonMove -> reveal()
        else -> startHint()
    }

    /** Shows what a talk card keeps back. */
    fun reveal() {
        val talk = state.value as? CoachState.Talk ?: return
        val ahead = talk.ahead
        val back = talk.back
        when {
            ahead is Thought.LessonMove && ahead.isRecall && !ahead.isOpen -> {
                mutableState.value = talk.copy(ahead = ahead.copy(isOpen = true))
                log.hinted((game?.plies?.size ?: 0) + 1, CoachState.LAST_STEP)
            }
            ahead is Thought.TrapIdea && !ahead.isOpen -> {
                mutableState.value = talk.copy(ahead = ahead.copy(isOpen = true))
                log.hinted((game?.plies?.size ?: 0) + 1, CoachState.LAST_STEP)
            }
            back is Thought.Slip && !back.isOpen -> mutableState.value = talk.copy(back = back.copy(isOpen = true))
        }
    }

    private fun startHint() {
        val current = game?.takeIf(::isPlayersTurn) ?: return
        mutableState.value = CoachState.Thinking
        question = scope.launch {
            try {
                show(CoachState.Hint(analyst.advise(current)))
            } catch (_: EngineException) {
                mutableState.value = CoachState.Failed
            }
        }
    }

    /** The moves at which the player has asked for help, by their number in the game. */
    private val asked = sortedSetOf<Int>()

    private fun show(hint: CoachState.Hint) {
        val ply = (game?.plies?.size ?: 0) + 1
        asked += ply
        // Three of the last four own moves. Whoever leans on somebody does not learn to stand.
        mutableState.value = hint.copy(isHabit = asked.count { it in ply - 6..ply } >= 3)
        log.hinted(ply, hint.step)
    }

    /** Ends what the coach is saying. After a warning, this means playing on. */
    fun dismiss() {
        question?.cancel()
        mutableState.value = CoachState.Silent
        decision?.complete(Unit)
    }

    /** [opponent], made to wait when the player has just made a mistake worth a second look. */
    fun beside(opponent: ComputerOpponent): ComputerOpponent = object : ComputerOpponent by opponent {
        override suspend fun decide(game: Game, mode: GameMode.VersusComputer): ComputerDecision {
            if (game.plies.isEmpty()) waitForAnswer(game)
            val planned = lessonMove(game)
            if (planned == null && !isInLesson(game) && coaching >= Coaching.MISTAKES) giveSecondThought(game)
            return planned?.let { ComputerDecision.Play(it) } ?: opponent.decide(game, mode)
        }
    }

    /** Whether to learn an opening has to be settled before the computer opens the game. */
    private suspend fun waitForAnswer(start: Game) {
        watch(start)
        if (!isAsking) return
        val decided = CompletableDeferred<Unit>()
        decision = decided
        try {
            decided.await()
        } finally {
            decision = null
        }
    }

    private fun isInLesson(game: Game) = lesson?.let { teacher?.isOnTrack(it, game) } ?: false

    /** While an opening is taught, the computer plays its moves. */
    private fun lessonMove(game: Game): Move? = lesson?.takeIf { coaching != Coaching.OFF }?.let { teacher?.lessonMove(it, game) }?.move

    private suspend fun giveSecondThought(game: Game) {
        val last = game.plies.lastOrNull()?.takeIf { it.before.sideToMove == side } ?: return
        if (game.moves == settled || last.before.legalMoves.size == 1) return
        preparation?.join()
        val review = try {
            analyst.review(game, game.plies.size, Effort.LIVE)
        } catch (_: EngineException) {
            return // The computer will ask the same engine next and report the failure.
        }
        mutableJudged.value = review
        if (review.quality < if (coaching == Coaching.EVERYTHING) Quality.INACCURACY else Quality.MISTAKE) {
            val thought = teacher?.let { withContext(Dispatchers.Default) { it.lookBack(game, review, coaching) } } ?: return
            val now = state.value
            if (now == CoachState.Silent) mutableState.value = CoachState.Talk(thought, null)
            return
        }
        val decided = CompletableDeferred<Unit>()
        decision = decided
        mutableState.value = CoachState.Warning(review, trap = teacher?.trapIn(game))
        log.warned(review)
        try {
            decided.await()
            settled = game.moves
        } finally {
            // Also reached when the move is taken back, which cancels the computer's turn.
            decision = null
            if (state.value is CoachState.Warning) mutableState.value = CoachState.Silent
        }
    }
}
