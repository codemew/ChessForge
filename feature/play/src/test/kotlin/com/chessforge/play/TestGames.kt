package com.chessforge.play

import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.game.ComputerLevel
import com.chessforge.game.ComputerStatus
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.Seating
import com.chessforge.game.SessionState

/** Builds real games from move text, so that tests can only show legal positions. */
internal object TestGames {
    fun game(san: String): Game = san.split(' ').filter { it.isNotEmpty() && !it.endsWith('.') }
        .fold(Game.new()) { game, text -> game.play(checkNotNull(San.parse(game.position, text)) { "$text in ${game.position}" }) }

    /** Morphy against the Duke of Brunswick and Count Isouard, Paris 1858. */
    val opera = game(
        "1. e4 e5 2. Nf3 d6 3. d4 Bg4 4. dxe5 Bxf3 5. Qxf3 dxe5 6. Bc4 Nf6 7. Qb3 Qe7 8. Nc3 c6 9. Bg5 b5 " +
            "10. Nxb5 cxb5 11. Bxb5+ Nbd7 12. O-O-O Rd8 13. Rxd7 Rxd7 14. Rd1 Qe6 15. Bxd7+ Nxd7 16. Qb8+ Nxb8 17. Rd8#",
    )

    val computer = GameMode.VersusComputer(Side.WHITE, ComputerLevel.LEVEL_3, takebacksAllowed = true)
    fun local(seating: Seating = Seating.FIXED) = GameMode.TwoPlayers("Ann", "Ben", seating)

    fun ui(
        game: Game = Game.new(),
        mode: GameMode = computer,
        status: ComputerStatus = ComputerStatus.IDLE,
        viewedPly: Int? = null,
    ) = GameUiState(SessionState(GameRecord("test", mode, game, 0, 0), status), viewedPly)

    fun Game.back(plies: Int): Game = (1..plies).fold(this) { game, _ -> game.undo() }
}

internal open class NoActions : GameActions {
    override fun play(move: Move) = Unit
    override fun undo() = Unit
    override fun redo() = Unit
    override fun flipBoard() = Unit
    override fun view(ply: Int) = Unit
    override fun resign() = Unit
    override fun agreeDraw() = Unit
    override fun claimDraw() = Unit
    override fun retryComputer() = Unit
    override fun playAgain() = Unit
    override fun share() = Unit
    override fun leave() = Unit
}
