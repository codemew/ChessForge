package com.chessforge.play

import androidx.compose.runtime.Immutable
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.Seating
import com.chessforge.game.SessionState

@Immutable
data class GameUiState(
    val session: SessionState,
    /** The number of moves shown when looking back, or null when following the game. */
    val viewedPly: Int? = null,
    /** Whether the player has turned the board from its usual orientation. */
    val flipped: Boolean = false,
    val saveFailed: Boolean = false,
) {
    val game: Game get() = session.game
    val mode: GameMode get() = session.mode

    val shownPly: Int get() = viewedPly ?: game.plies.size
    val isLookingBack: Boolean get() = shownPly != game.plies.size
    val position: Position get() = game.positionAt(shownPly)
    val lastMove: Move? get() = game.plies.getOrNull(shownPly - 1)?.move

    val boardIsPlayable: Boolean get() = !isLookingBack && session.acceptsMoves

    val isComputerThinking: Boolean get() = session.computer == ComputerStatus.THINKING

    /** The side at the bottom of the board. */
    val orientation: Side
        get() {
            val usual = when (val mode = mode) {
                is GameMode.VersusComputer -> mode.humanSide
                is GameMode.TwoPlayers -> if (mode.seating == Seating.TURNS && !game.isOver) game.sideToMove else Side.WHITE
            }
            return if (flipped) usual.opposite else usual
        }

    val isFaceToFace: Boolean get() = (mode as? GameMode.TwoPlayers)?.seating == Seating.FACE_TO_FACE

    /** Pieces [by] has captured up to the shown move, most valuable first. */
    fun capturedBy(by: Side): List<Piece> = game.plies.take(shownPly)
        .filter { it.before.sideToMove == by && it.before.isCapture(it.move) }
        .map { ply -> ply.before.pieceAt(ply.move.to) ?: Piece.of(by.opposite, PieceType.PAWN) }
        .sortedByDescending { it.type.ordinal }
}

/** Everything a player can do on the game screen. */
interface GameActions {
    fun play(move: Move)
    fun undo()
    fun redo()
    fun flipBoard()

    /** Shows the position after [ply] moves without changing the game. */
    fun view(ply: Int)
    fun resign()
    fun agreeDraw()
    fun claimDraw()
    fun retryComputer()
    fun playAgain()
    fun share()
    fun leave()
}
