package com.chessforge.analysis

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.chess.TerminalState
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.Game
import com.chessforge.knowledge.NamedOpening
import com.chessforge.knowledge.OpeningGuide
import com.chessforge.knowledge.Openings
import com.chessforge.knowledge.Trap
import com.chessforge.knowledge.Traps

/** Something the coach says without having been asked. None of these names the move to play, except in a lesson. */
sealed interface Thought {

    /** The player's last move led to an opening that has a name. */
    data class Opening(val named: NamedOpening, val guide: OpeningGuide?) : Thought

    /** The known moves of [guide] have ended. Now a plan has to do. */
    data class OnYourOwn(val guide: OpeningGuide) : Thought

    /** The player found something that was not easy to find. */
    data class WellPlayed(val review: MoveReview) : Thought

    /** Not worth stopping the game for. [isOpen] once the player has asked what was better. */
    data class Slip(val review: MoveReview, val isOpen: Boolean = false) : Thought

    /** What a sound move does. */
    data class Sound(val review: MoveReview) : Thought

    /** The player went past a well-known trap. */
    data class TrapAvoided(val trap: Trap) : Thought

    /** The next move could set a trap. [isOpen] once the player has asked how it works. */
    data class TrapIdea(val trap: Trap, val isOpen: Boolean = false) : Thought

    /** The opponent has set a trap, and the player is about to choose. */
    data class TrapNear(val trap: Trap) : Thought

    /** The opponent has fallen for it. */
    data class TrapSprung(val trap: Trap, val advice: Advice) : Thought

    /** The player has been in this very position before, and went wrong with [then]. */
    data class BeenHere(val advice: Advice, val then: Move, val times: Int) : Thought

    /** Something is there to be won or lost. Which of the two, and what, is for the player to find out. */
    data class Moment(val advice: Advice) : Thought

    /** The question that matters in this position. */
    data class Nudge(val advice: Advice) : Thought

    data class Advise(val tip: Tip) : Thought

    /** "Shall we try the Scotch today?" */
    data class Offer(val guide: OpeningGuide) : Thought

    /**
     * The next move of the opening being taught. The first time it is shown and explained; later the player is asked to
     * remember it ([isRecall]), and it is shown on request ([isOpen]).
     */
    data class LessonMove(val guide: OpeningGuide, val index: Int, val before: String?, val why: String?, val isRecall: Boolean, val isOpen: Boolean) : Thought {
        val move: Move get() = guide.moves[index]
    }

    /** [isComplete] when the line was played to its end, otherwise the player went another way. */
    data class LessonOver(val guide: OpeningGuide, val isComplete: Boolean) : Thought
}

/** What the coach has told this player in earlier games, so that it does not say the same things every time. */
interface Memory {
    fun times(topic: String): Int
    fun note(topic: String)

    /** Games against the computer since an opening was last offered. */
    val gamesSinceOffer: Int

    /** The last mistake the player made in this position in another game, and in how many games it went wrong. */
    suspend fun mistakeIn(position: Position): Pair<Move, Int>? = null

    /** For players and tests without a past. */
    class Fresh : Memory {
        private val counts = mutableMapOf<String, Int>()
        override fun times(topic: String) = counts[topic] ?: 0
        override fun note(topic: String) { counts[topic] = times(topic) + 1 }
        override val gamesSinceOffer get() = if (times(OFFER) == 0) Int.MAX_VALUE else 0
    }

    companion object {
        const val OFFER = "offer"
        fun offer(guide: OpeningGuide) = "offer:${guide.id}"
        fun lesson(guide: OpeningGuide) = "lesson:${guide.id}"
    }
}

/**
 * Decides what is worth saying in one game, and when to keep quiet. It looks at the board and the engine's findings, and
 * returns thoughts, not words.
 */
class Teacher(
    private val openings: Openings,
    private val traps: Traps,
    private val side: Side,
    private val level: ComputerLevel,
    private val memory: Memory,
    /** Off when the player has already chosen what to play. */
    private val offers: Boolean = true,
) {
    /** Topics already mentioned in this game. */
    private val told = mutableSetOf<String>()

    /** The number of the player's own move at which something was last said. */
    private var lastWord = -REST
    private var moments = 0
    private var guide: OpeningGuide? = null
    private var lastNamed = 0

    // --- Openings to learn ---

    /** An opening to try in a game that is about to begin, every now and then. */
    fun offer(game: Game, coaching: Coaching): OpeningGuide? {
        val pause = when (coaching) {
            Coaching.LIVELY -> 2
            Coaching.EVERYTHING -> 1
            else -> return null
        }
        if (!offers || game.plies.isNotEmpty() || !game.isUsual || memory.gamesSinceOffer < pause) return null
        val suited = when (level.number) {
            in 1..3 -> 1..1
            in 4..6 -> 1..2
            else -> 1..3
        }
        val guide = openings.guides.filter { it.side == side && it.level in suited }.minByOrNull { memory.times(Memory.offer(it)) } ?: return null
        memory.note(Memory.OFFER)
        memory.note(Memory.offer(guide))
        return guide
    }

    /** The player has seen [guide] to its end, and will be asked for the moves next time. */
    fun finish(guide: OpeningGuide) = memory.note(Memory.lesson(guide))

    fun find(lesson: String): OpeningGuide? = openings.find(lesson)

    /** The next move of [guide], or null when the game has left its line or reached its end. */
    fun lessonMove(guide: OpeningGuide, game: Game): Thought.LessonMove? {
        val played = game.moves
        if (!isOnTrack(guide, game) || played.size >= guide.moves.size) return null
        return Thought.LessonMove(
            guide, played.size,
            before = if (played.isEmpty()) null else openings.why(played),
            why = openings.why(guide.moves.take(played.size + 1)),
            isRecall = memory.times(Memory.lesson(guide)) > 0,
            isOpen = false,
        )
    }

    fun isOnTrack(guide: OpeningGuide, game: Game): Boolean =
        game.isUsual && game.plies.size <= guide.moves.size && game.moves == guide.moves.take(game.plies.size)

    /** The well-known trap that the last move has just fallen for. */
    fun trapIn(game: Game): Trap? = traps.at(game.position).firstOrNull { it.isSprung && it.trap.by != side }?.trap

    /** The last well-known trap the player fell for in [game]. */
    fun fallenFor(game: Game): Trap? = (1..minOf(game.plies.size, OPENING)).reversed()
        .firstNotNullOfOrNull { ply -> traps.at(game.positionAt(ply)).firstOrNull { it.isSprung && it.trap.by != side }?.trap }

    // --- After the player's move ---

    /** What to say about the player's last move, which [review] judges. */
    fun lookBack(game: Game, review: MoveReview, coaching: Coaching): Thought? {
        if (coaching < Coaching.LIVELY) return null
        val before = game.plies.last().before
        val number = ownMoves(game)

        val avoided = traps.at(before).firstOrNull { it.isSet && it.trap.by != side && it.trap.moves[it.next] != review.move }?.trap
        if (avoided != null && review.quality <= Quality.GOOD && tell("avoid:${avoided.id}")) return speak(number, Thought.TrapAvoided(avoided))
        if (review.isFind) return speak(number, Thought.WellPlayed(review))
        opening(game)?.let { return speak(number, it) }
        if (review.quality == Quality.INACCURACY && (coaching == Coaching.EVERYTHING || isDue(number))) return speak(number, Thought.Slip(review))
        return if (coaching == Coaching.EVERYTHING) Thought.Sound(review) else null
    }

    /** The name of the opening once it is clear, and the plan once the known moves are over. */
    private fun opening(game: Game): Thought? {
        val named = game.plies.size.let { size -> openings.nameOf(game.positionAt(size)) ?: openings.nameOf(game.positionAt(size - 1)) }
        val known = guide
        if (named != null) {
            lastNamed = game.plies.size
            val found = openings.guideFor(named)
            if (found != null && found != known) {
                guide = found
                if (tell("opening:${found.id}")) return Thought.Opening(named, found)
            }
            // Early names such as "King's Pawn Game" say nothing.
            if (found == null && known == null && game.plies.size >= 5 && told.none { it.startsWith("opening:") } && tell("opening:${named.family}")) {
                return Thought.Opening(named, guide = null)
            }
        } else if (known != null && game.plies.size >= lastNamed + 3 && game.plies.size >= 9 && tell("plan:${known.id}")) {
            return Thought.OnYourOwn(known)
        }
        return null
    }

    // --- Before the player's move ---

    /** Whether the player went wrong in this very position before. Nothing teaches more than the same crossroads again. */
    suspend fun beenHere(game: Game, advice: Advice): Thought? {
        val (move, times) = memory.mistakeIn(game.position)?.takeIf { (move, _) -> game.position.isLegal(move) } ?: return null
        return if (told.add("before:${game.plies.size}")) speak(ownMoves(game) + 1, Thought.BeenHere(advice, move, times)) else null
    }

    /** Something to think about before the next move. */
    fun lookAhead(game: Game, advice: Advice, coaching: Coaching): Thought? {
        if (coaching < Coaching.LIVELY || advice.position.legalMoves.size == 1) return null
        val number = ownMoves(game) + 1
        for (stage in traps.at(game.position)) {
            val trap = stage.trap
            when {
                trap.by == side && stage.isSprung -> if (tell("sprung:${trap.id}")) return speak(number, Thought.TrapSprung(trap, advice))
                // Not every way into the line is a good move here, but the line itself has been checked.
                trap.by == side && stage.next == trap.slip - 1 -> if (tell("idea:${trap.id}")) return speak(number, Thought.TrapIdea(trap))
                trap.by != side && stage.isSet && coaching == Coaching.EVERYTHING -> if (tell("near:${trap.id}")) return speak(number, Thought.TrapNear(trap))
            }
        }
        if (advice.isTense) {
            if (coaching == Coaching.EVERYTHING) return Thought.Nudge(advice)
            if (moments < MOMENTS && isDue(number)) {
                moments++
                return speak(number, Thought.Moment(advice))
            }
            // Whoever wants to know more can ask.
            return null
        }
        if (isDue(number)) tip(game)?.let { return speak(number, it) }
        return if (coaching == Coaching.EVERYTHING) Thought.Nudge(advice) else null
    }

    /** The advice this player has heard least often. */
    private fun tip(game: Game): Thought? {
        val tip = findTips(game.position, side, game.moves).filter { "tip:${it.strategy}" !in told }.minByOrNull { memory.times("tip:${it.strategy}") }
        return tip?.takeIf { tell("tip:${it.strategy}") }?.let(Thought::Advise)
    }

    // --- When to speak ---

    private fun ownMoves(game: Game) = game.plies.count { it.before.sideToMove == side }

    private fun isDue(number: Int) = number - lastWord >= REST || number < lastWord

    private fun tell(topic: String): Boolean = told.add(topic).also { if (it) memory.note(topic) }

    private fun <T : Thought> speak(number: Int, thought: T): T {
        lastWord = number
        return thought
    }

    private val Game.isUsual get() = start == Position.START

    private companion object {
        /** No known trap takes longer, in moves of both sides. */
        const val OPENING = 30

        /** Own moves without a word, at least. */
        const val REST = 3

        /** Calls to pay attention in one game. More would play the game for the player. */
        const val MOMENTS = 2
    }
}


/** A move that wins something the easy way does not, or the only one that holds. */
val MoveReview.isFind: Boolean
    get() {
        if (quality != Quality.BEST || isForced || after.position.terminalState is TerminalState.Checkmate) return false
        val isTakingBack = previous?.square == move.to
        val second = before.lines.getOrNull(1)?.score ?: return false
        val margin = WinChance.of(betterScore) - WinChance.of(second)
        val idea = better.ideas.firstOrNull()
        val wins = isMating(betterScore) || better.haul.points >= 2 && idea != null && idea !is Idea.LoosePiece
        return !isTakingBack && margin >= if (wins) 0.1 else 0.25
    }

/** Whether a piece or the game is at stake, on either side. */
val Advice.isTense: Boolean
    get() {
        val threatened = threat?.let { it.mateIn != null || it.line.haul.points >= 3 } ?: false
        return mateIn != null || line.haul.points >= 3 || threatened && question != Question.TAKE_BACK
    }
