package com.chessforge.play

import androidx.compose.runtime.Immutable
import com.chessforge.analysis.Cause
import com.chessforge.analysis.CoachState
import com.chessforge.analysis.GameReview
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Quality
import com.chessforge.analysis.points
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.coach.Phrasebook
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Game
import com.chessforge.game.GameDetails
import com.chessforge.game.GameMode
import com.chessforge.game.Ply
import com.chessforge.game.Seating
import com.chessforge.game.SessionState
import com.chessforge.knowledge.Ambush
import com.chessforge.knowledge.Trap

@Immutable
data class GameUiState(
    val session: SessionState,
    /** The number of moves shown when looking back, or null when following the game. */
    val viewedPly: Int? = null,
    /** Whether the player has turned the board from its usual orientation. */
    val flipped: Boolean = false,
    val saveFailed: Boolean = false,
    /** Whether the player wants to do without seeing the pieces. */
    val hidesPieces: Boolean = false,
    val coach: CoachState = CoachState.Silent,
    /** Null unless a finished game is being looked at with the coach. */
    val review: ReviewUi? = null,
    /** Kinds of mistakes that keep coming back, with the number of games they happened in. */
    val knownMistakes: Map<Cause, Int> = emptyMap(),
    /** What the player is working on: the kind of mistake that costs them most. */
    val aim: Cause? = null,
    /** What the coach thinks of the last move he has judged, for a coach who watches for mistakes. */
    val judged: MoveReview? = null,
    /** A well-known trap the player has fallen for in this game. */
    val trap: Trap? = null,
    /** What the player wrote in the journal during this game: after how many moves, and what. */
    val written: List<Pair<Int, String>> = emptyList(),
    /** Everything the coach has thought about moves of this game, by their number. Some may have been taken back since. */
    val judgements: Map<Int, MoveReview> = emptyMap(),
    val noticed: Noticed = Noticed.NOTHING,
    /** Keeps the professor from repeating himself. */
    val phrases: Phrasebook = Phrasebook(session.record.id.hashCode()),
) {
    val game: Game get() = session.game

    /** How good the player's moves were, by their number, as far as somebody has watched. */
    val verdicts: Map<Int, Quality>
        get() = judgements.filter { (ply, review) -> game.plies.getOrNull(ply - 1)?.let { it.move == review.move && it.before == review.position } == true }.mapValues { it.value.quality }
    val mode: GameMode get() = session.mode

    /** What the player was sent into, in a training game that began with something lurking. */
    val ambush: Ambush? get() = Ambush.of((mode as? GameMode.VersusComputer)?.opening)

    /** Where the player stands with it, as long as there is something to say about it. Then that comes before all small talk. */
    val ambushStage: AmbushStage?
        get() {
            val ambush = ambush?.takeIf { hasCoach && !game.isOver && !isLookingBack } ?: return null
            val moves = game.moves
            return when {
                ambush.hasSprung(moves) -> AmbushStage.SPRUNG.takeIf { moves.size <= ambush.line.size + 1 }
                ambush.isAvoided(moves) -> AmbushStage.AVOIDED.takeIf { moves.size <= ambush.slip + 2 }
                // On the way to an opening trap it is said once, and not at every move.
                moves.size <= ambush.slip && (ambush.theme != Ambush.OPENING || moves.size < 2) -> AmbushStage.LURKING
                else -> null
            }
        }

    /** A finished game has nothing left to hide. */
    val isBlindfold: Boolean get() = hidesPieces && !game.isOver

    val shownPly: Int get() = viewedPly ?: game.plies.size
    /** Taking back or replaying a move while going over the game would end the review by surprise. */
    val canUndo: Boolean get() = session.canUndo && review == null
    val canRedo: Boolean get() = session.canRedo && review == null

    val isLookingBack: Boolean get() = shownPly != game.plies.size
    private val variation: Variation? get() = review?.variation

    /** Where the arrows for browsing are: in the game, or in the better line being played through. */
    val cursor: Int get() = variation?.shown ?: shownPly
    val cursorEnd: Int get() = variation?.line?.moves?.size ?: game.plies.size

    val position: Position get() = variation?.let { it.line.positions[it.shown] } ?: game.positionAt(shownPly)
    val lastMove: Move? get() = variation.let { if (it != null) it.line.moves.getOrNull(it.shown - 1) else game.plies.getOrNull(shownPly - 1)?.move }

    val boardIsPlayable: Boolean get() = !isLookingBack && session.acceptsMoves

    /** The computer also waits its turn while the coach has a question about the player's last move. */
    val isComputerThinking: Boolean get() = session.computer == ComputerStatus.THINKING && coach !is CoachState.Warning

    val hasCoach: Boolean get() = (mode as? GameMode.VersusComputer)?.let { it.coaching != Coaching.OFF } ?: false

    /** Whether the board takes its time to show what the computer takes. Not with a clock, which would go on running, and not while somebody leafs through the game. */
    val showsLosses: Boolean get() = mode is GameMode.VersusComputer && session.timeControl == null && viewedPly == null && review == null && game.undone.isEmpty()

    /** The computer's move, if that was the last one. */
    val lastReply: Ply? get() = game.plies.lastOrNull()?.takeIf { (mode as? GameMode.VersusComputer)?.humanSide == it.after.sideToMove }

    /** Whether there is a coach whose talk can be turned up and down. */
    val canChooseCoaching: Boolean get() = (mode as? GameMode.VersusComputer)?.takebacksAllowed == true && !game.isOver

    /** Differs from game to game, so that the teacher's jokes do too. */
    val punSeed: Int get() = session.record.id.hashCode()

    /** Whether the coach is saying something, or about to. */
    val coachSpeaks: Boolean get() = coach != CoachState.Silent || review != null

    val canAskCoach: Boolean get() = hasCoach && boardIsPlayable && coach != CoachState.Thinking

    /** Whether a game on a real board is being written down. Until it is over, nothing may help with it. */
    val isRecording: Boolean get() = (mode as? GameMode.Imported)?.isRecorded == true && !game.isOver

    /** Nobody can play an imported game again. */
    val canPlayAgain: Boolean get() = mode !is GameMode.Imported

    /** Trying things out with an engine at hand is for games that are over, or in which moves can be taken back anyway. */
    val canExplore: Boolean
        get() = mode.isReviewable && game.plies.isNotEmpty() && (game.isOver || (mode as? GameMode.VersusComputer)?.takebacksAllowed == true)

    /** Writing gives nothing away, so it is welcome in serious games too. */
    val canWrite: Boolean get() = mode.isReviewable

    /** Two people keep their games to themselves. */
    val canReview: Boolean get() = mode.isReviewable && game.isOver && game.plies.isNotEmpty()

    /** The side at the bottom of the board. */
    val orientation: Side
        get() {
            val usual = when (val mode = mode) {
                is GameMode.VersusComputer -> mode.humanSide
                is GameMode.Imported -> mode.side ?: Side.WHITE
                is GameMode.TwoPlayers -> if (mode.seating == Seating.TURNS && !game.isOver) game.sideToMove else Side.WHITE
            }
            return if (flipped) usual.opposite else usual
        }

    val isFaceToFace: Boolean get() = (mode as? GameMode.TwoPlayers)?.seating == Seating.FACE_TO_FACE

    /** Pieces [by] has captured up to the shown move, most valuable first. */
    fun capturedBy(by: Side): List<Piece> = shownMoves()
        .filter { (before, move) -> before.sideToMove == by && before.isCapture(move) }
        .map { (before, move) -> before.pieceAt(move.to) ?: Piece.of(by.opposite, PieceType.PAWN) }
        .sortedByDescending { it.type.ordinal }

    /**
     * By how many points of material [side] is ahead. Only told in games with a teacher; anywhere else counting
     * is up to the players.
     */
    fun lead(side: Side): Int = if (hasCoach) position.pieces.values.filter { it.type != PieceType.KING }.sumOf { (if (it.side == side) 1 else -1) * it.type.points } else 0

    private fun shownMoves(): List<Pair<Position, Move>> {
        val line = variation ?: return game.plies.take(shownPly).map { it.before to it.move }
        return game.plies.take(line.from).map { it.before to it.move } + line.line.positions.zip(line.line.moves).take(line.shown)
    }
}

enum class AmbushStage { LURKING, SPRUNG, AVOIDED }

/** A finished game seen with the coach. */
@Immutable
data class ReviewUi(
    /** Covers the first part of the game while the rest is still being worked out. */
    val found: GameReview,
    val failed: Boolean = false,
    /** Whether the overview is shown rather than the move on the board. */
    val overview: Boolean = true,
    val variation: Variation? = null,
    /** What the opening is called, and after how many moves of both sides the game left what has a name. */
    val opening: Pair<String, Int>? = null,
) {
    val isWorking: Boolean get() = !found.isComplete && !failed
}

/** The better line at some point of the game, being played through on the board. */
@Immutable
data class Variation(
    val line: Line,
    /** How many moves of the game come before the line. */
    val from: Int,
    val shown: Int,
)

/** Everything a player can do on the game screen. */
interface GameActions {
    /** Opens the laboratory with a copy of the game, at the move that is shown. */
    fun explore()

    /** Opens the page on which pieces can be put anywhere, beginning with the position that is shown. */
    fun setUp()

    /** Opens the journal for the position that is shown. */
    fun write()

    /** Goes through the decisions of the game once more, without seeing what was played. */
    fun decideAgain()

    /** Opens a lesson that helps against this kind of mistake. */
    fun learnAbout(cause: Cause, ground: Ground?)

    /** Opens puzzles about [theme]. */
    fun practise(theme: String)

    /** Opens the lesson about a trap. */
    fun learn(trap: Trap)
    fun play(move: Move)
    fun undo()
    fun redo()
    fun flipBoard()

    /** Takes the pieces out of sight, or brings them back. */
    fun changeBlindfold()

    /** From the board on a table to the flat one, or back. */
    fun changeView()

    /** Shows the position after [ply] moves without changing the game. */
    fun view(ply: Int)

    /** Like [view], but stays within the better line while that is being played through. */
    fun browse(index: Int)

    /** Asks the coach for a hint, or to go on with what it is saying. */
    fun askCoach()

    /** Shows what the coach's remark keeps back. */
    fun revealTalk()

    /** Wants to learn the opening the coach has suggested. */
    fun acceptLesson()

    /** Sets how much the coach says, now and in games to come. */
    fun setCoaching(coaching: Coaching)

    /** Has heard enough. After a warning, this means standing by the move. */
    fun dismissCoach()
    fun review()
    fun showOverview()

    /** Plays through the better line for the move on the board, or returns to the game. */
    fun showVariation(show: Boolean)
    fun resign()
    fun agreeDraw()

    /** Says whose game it was that has been written down, when it was played and how it ended. */
    fun describe(details: GameDetails)

    /** Asks the computer for a draw. */
    fun offerDraw()
    fun claimDraw()
    fun retryComputer()
    fun playAgain()
    fun share()
    fun leave()
}
