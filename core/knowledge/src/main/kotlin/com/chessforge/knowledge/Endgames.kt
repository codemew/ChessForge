package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Position
import com.chessforge.chess.Side

/** A position from the end of a game, to be won or held against the best defence there is. */
class Endgame internal constructor(block: Block) {
    enum class Goal {
        /** Checkmate. */
        MATE,

        /** A pawn becomes a queen, and what follows is easy. */
        QUEEN,

        /** Not to lose. */
        DRAW,
    }

    val id: String = block.id
    val name: String = block["name"]
    val position: Position = Fen.parse(block["at"])
    val goal: Goal = if (block["goal"] == "draw") Goal.DRAW else Goal.valueOf(block["until"].uppercase())

    /** How it is done, without saying which move. */
    val how: String = block["how"]
    val side: Side get() = position.sideToMove

    /** What it is called among everything that is learned and comes back. */
    val lesson: String get() = "endgame:$id"

    override fun toString() = name

    companion object {
        /** From the easiest to the hardest. */
        fun all(language: String = "en"): List<Endgame> = readBlocks(readFile("endgames.txt", language), setOf("endgame")).map(::Endgame)
    }
}
