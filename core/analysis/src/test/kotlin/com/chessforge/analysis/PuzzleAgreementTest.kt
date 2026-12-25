package com.chessforge.analysis

import com.chessforge.chess.PieceType
import com.chessforge.chess.Square
import com.google.common.truth.Truth.assertWithMessage
import org.junit.Test

/**
 * Compares the detectors with puzzles labelled by Lichess (public domain, CC0), none of which were used to
 * write them. `./gradlew puzzleScore` does the same on as many as you like.
 */
class PuzzleAgreementTest {

    private val puzzles = checkNotNull(javaClass.getResource("/puzzles.csv")).readText().lines().filter { it.isNotEmpty() }.map(Puzzle::parse)

    @Test
    fun `what the detectors claim matches the labels`() {
        // Removed defenders are left out: the labels use a narrower definition than ours.
        val agreed = mapOf(
            "fork" to 0.8, "skewer" to 0.8, "discoveredAttack" to 0.9, "doubleCheck" to 0.95, "trappedPiece" to 0.8,
            "promotion" to 0.95, "smotheredMate" to 0.95, "backRankMate" to 0.95, "pin" to 0.6, "hangingPiece" to 0.6,
        )
        val scores = score(puzzles).associateBy { it.theme }
        for ((theme, rate) in agreed) {
            val it = scores.getValue(theme)
            assertWithMessage("$theme: claimed ${it.claimed} times").that(it.claimed).isAtLeast(10)
            assertWithMessage("$theme: agreement over ${it.claimed} claims").that(it.precision).isAtLeast(rate)
        }
    }

    /** Whatever the labels say, the board must bear out every square named. */
    @Test
    fun `every claim can be checked on the board`() {
        for (puzzle in puzzles) for (idea in puzzle.line.ideas) {
            val before = puzzle.line.positions[idea.ply]
            val after = puzzle.line.positions[idea.ply + 1]
            val us = puzzle.line.side
            val what = "${puzzle.id}: $idea after ${puzzle.line.moves[idea.ply]} in $before"
            fun ours(square: Square) = after.pieceAt(square)?.side == us
            fun theirs(square: Square) = after.pieceAt(square)?.side == us.opposite
            val holds = when (idea) {
                is Idea.LoosePiece -> before.pieceAt(idea.square)?.let { it.side != us && it.type == idea.type } ?: true
                is Idea.Fork -> ours(idea.by) && idea.targets.size > 1 && idea.targets.all { theirs(it) && it in after.attacks(idea.by) }
                is Idea.Pin -> ours(idea.by) && theirs(idea.pinned) && theirs(idea.behind) && idea.pinned in after.attacks(idea.by)
                is Idea.PinnedDefender -> theirs(idea.pinned) && after.legalMoves.none { it.from == idea.pinned && it.to == idea.guarded }
                is Idea.Skewer -> ours(idea.by) && idea.front in after.attacks(idea.by) && theirs(idea.behind)
                is Idea.Discovery -> ours(idea.by) && theirs(idea.target) && idea.target in after.attacks(idea.by) &&
                    idea.target !in before.attacks(idea.by)
                is Idea.DoubleCheck -> after.attackers(idea.king, us).size == 2
                is Idea.RemovedDefender -> idea.target in before.attacks(idea.defender) && theirs(idea.target)
                is Idea.TrappedPiece -> theirs(idea.square) && after.isAttacked(idea.square, us)
                is Idea.Promotion -> ours(idea.square) && after.pieceAt(idea.square)?.type != PieceType.PAWN
                is Idea.BackRankMate, is Idea.SmotheredMate -> after.isCheck && after.legalMoves.isEmpty()
            }
            assertWithMessage(what).that(holds).isTrue()
        }
    }
}
