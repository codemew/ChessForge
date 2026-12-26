package com.chessforge.opponent

import com.chessforge.analysis.Exchange
import com.chessforge.analysis.WinChance
import com.chessforge.analysis.captured
import com.chessforge.chess.Position
import com.chessforge.engine.ChessEngine
import com.chessforge.engine.EngineLine
import com.chessforge.engine.SearchLimits
import com.chessforge.engine.SearchRequest
import com.chessforge.game.Game

/** Asks Stockfish how likely the other side is to go wrong after a move, if it plays what looks natural. */
internal class Bait(private val engine: ChessEngine) {

    /** From 0, when every natural answer is fine, to 1, when they all lose something. */
    suspend fun after(game: Game, line: EngineLine): Double {
        val position = game.position.play(line.move)
        if (position.legalMoves.size < 3) return 0.0
        val answers = engine.search(SearchRequest(game.start, game.moves + line.move, SearchLimits(depth = DEPTH, moveTimeMillis = 300), SearchRequest.MAX_LINES)).lines
        val best = WinChance.of(answers.maxOfOrNull { it.score } ?: return 0.0)
        // Someone who is lost anyway cannot fall for anything.
        if (best < 0.2) return 0.0
        val natural = answers.map { it to position.naturalness(it) }
        val wrong = natural.filter { (answer) -> best - WinChance.of(answer.score) >= MISTAKE }
        return wrong.sumOf { it.second } / natural.sumOf { it.second }
    }

    /** What catches the eye first: something to take, then a check, then whatever else there is. */
    private fun Position.naturalness(answer: EngineLine): Double {
        val taken = captured(answer.move)
        return when {
            taken != null && Exchange.gain(this, answer.move) > 0 -> 6.0
            taken != null -> 2.0
            play(answer.move).isCheck -> 1.5
            else -> 0.4
        }
    }

    private companion object {
        const val DEPTH = 5

        /** Chance to win given away. */
        const val MISTAKE = 0.12
    }
}
