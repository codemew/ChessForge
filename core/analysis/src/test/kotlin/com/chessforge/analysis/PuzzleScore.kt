package com.chessforge.analysis

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import java.io.File
import java.util.stream.Collectors

/** A Lichess puzzle: the position after the opponent's slip, the solution, and themes other people gave it. */
internal class Puzzle(val id: String, val line: Line, val themes: Set<String>) {
    companion object {
        fun parse(row: String): Puzzle {
            val (id, fen, moves) = row.split(',')
            val before = Fen.parse(fen)
            val all = moves.split(' ').map(Move::parseUci)
            val previous = before.captured(all.first())?.let { Capture(all.first().to, it) }
            return Puzzle(id, Line(before.play(all.first()), all.drop(1), previous), row.split(',')[7].split(' ').toSet())
        }
    }
}

internal val Idea.theme: String?
    get() = when (this) {
        // The label is only used for undefended pieces, never for pawns.
        is Idea.LoosePiece -> "hangingPiece".takeIf { undefended && type != PieceType.PAWN }
        is Idea.Fork -> "fork"
        is Idea.Pin, is Idea.PinnedDefender -> "pin"
        is Idea.Skewer -> "skewer"
        is Idea.Discovery -> "discoveredAttack"
        is Idea.DoubleCheck -> "doubleCheck"
        is Idea.RemovedDefender -> "capturingDefender"
        is Idea.TrappedPiece -> "trappedPiece"
        is Idea.Promotion -> "promotion"
        is Idea.BackRankMate -> "backRankMate"
        is Idea.SmotheredMate -> "smotheredMate"
    }

/** How often a theme is claimed, how often the label agrees, and how often a labelled one is found. */
internal class Agreement(val theme: String, val claimed: Int, val right: Int, val labelled: Int) {
    val precision get() = if (claimed == 0) 1.0 else right.toDouble() / claimed
    val recall get() = if (labelled == 0) 1.0 else right.toDouble() / labelled
}

internal fun score(puzzles: List<Puzzle>): List<Agreement> {
    val results = puzzles.parallelStream().map { it.themes to it.line.ideas.mapNotNullTo(mutableSetOf()) { idea -> idea.theme } }.collect(Collectors.toList())
    val themes = listOf(
        "hangingPiece", "fork", "pin", "skewer", "discoveredAttack", "doubleCheck", "capturingDefender", "trappedPiece",
        "promotion", "backRankMate", "smotheredMate",
    )
    return themes.map { theme ->
        Agreement(theme, results.count { theme in it.second }, results.count { theme in it.second && theme in it.first }, results.count { theme in it.first })
    }
}

fun main(args: Array<String>) {
    val skip = args[1].toIntOrNull() ?: 0
    val take = args[2].toIntOrNull() ?: 20_000
    val puzzles = File(args[0]).useLines { rows -> rows.drop(1 + skip).take(take).map(Puzzle::parse).toList() }
    println("%-18s %8s %9s %7s".format("theme", "claimed", "agreement", "found"))
    for (it in score(puzzles)) println("%-18s %8d %8.1f%% %6.1f%%".format(it.theme, it.claimed, it.precision * 100, it.recall * 100))
    if (args[3].isNotEmpty()) {
        puzzles.filter { puzzle -> puzzle.line.ideas.any { it.theme == args[3] } && args[3] !in puzzle.themes }.take(12).forEach {
            println("${it.id} ${it.line.start} ${it.line.moves} ${it.themes} -> ${it.line.haul} ${it.line.ideas}")
        }
    }
}
