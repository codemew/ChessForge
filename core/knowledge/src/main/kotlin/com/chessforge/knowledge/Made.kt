package com.chessforge.knowledge

import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Piece
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.random.Random

/**
 * Makes up tasks about things no collection of puzzles has: names of squares, written moves, stalemate, castling and the
 * first moves of a game. The rules know every answer, so a lesson can come back again and again with something new.
 */
object Made {
    private const val PREFIX = "made:"
    private val CENTRE = listOf("d4", "d5", "e4", "e5").map(Square::parse)

    private val KINDS: Map<String, (Random) -> Step.Touch?> = mapOf(
        "squares" to ::squares, "notation" to ::notation, "stalemate" to ::stalemate, "castling" to ::castling, "asleep" to ::asleep, "centre" to ::centre, "chased" to ::chased,
    )

    /** Whether a lesson's drill is made up, and not a theme of [Problems]. */
    fun isMade(drill: String): Boolean = drill.startsWith(Reach.PREFIX) || drill.startsWith(PREFIX)

    /** @param drill such as `reach:knight` or `made:castling`. */
    internal fun make(drill: String, random: Random): Step.Touch {
        if (drill.startsWith(Reach.PREFIX)) return Reach.make(drill, random)
        val kind = checkNotNull(KINDS[drill.removePrefix(PREFIX)]) { "Nobody knows how to make $drill" }
        // Not every throw of the dice gives something to ask about.
        while (true) return kind(random) ?: continue
    }

    private fun touch(kind: String, position: Position, view: Side, squares: Set<Square>, look: Look) =
        Step.Touch("$PREFIX$kind:${position.fen.substringBeforeLast(' ')}:${squares.sorted().joinToString("")}", position, view, "", null, squares, null, look)

    /** Three squares to find, from either side of the board. */
    private fun squares(random: Random): Step.Touch {
        val squares = (0 until 64).shuffled(random).take(3).map(::Square)
        return touch("squares", Position.START, Side.entries.random(random), squares.toSet(), Look.Names(squares))
    }

    /** A written move: which piece moves, and where to? */
    private fun notation(random: Random): Step.Touch? {
        val position = opening(random, 4..16).second
        val written = position.legalMoves.associateWith { San.format(position, it) }
        // Plain moves are the most common and the least to be learned from.
        val kinds = listOf<(String) -> Boolean>({ 'x' in it }, { '+' in it }, { it.startsWith("O") }, { it.first() in "NBRQK" && it.filter(Char::isLowerCase).length - (if ('x' in it) 1 else 0) > 1 }, { it.first() in "NBRQ" })
        val fitting = written.filterValues(kinds.random(random)).keys
        val move = fitting.randomOrNull(random) ?: return null
        return touch("notation", position, position.sideToMove, setOf(move.from, move.to), Look.Written(move))
    }

    /** King and queen against a king near the edge, where one careless move is a draw. */
    private fun stalemate(random: Random): Step.Touch? {
        val (white, black, queen) = (0 until 64).shuffled(random).take(3).map(::Square)
        if (black.file in 1..6 && black.rank in 1..6) return null
        val position = Fen.compose(mapOf(white to Piece.WHITE_KING, black to Piece.BLACK_KING, queen to Piece.WHITE_QUEEN), Side.WHITE) ?: return null
        val draws = position.legalMovesFrom(queen).filter { move -> position.play(move).let { it.legalMoves.isEmpty() && !it.isCheck } }.map { it.to }.toSet()
        return if (draws.isEmpty()) null else touch("stalemate", position, Side.WHITE, draws, Look.Stalemate)
    }

    /** Which way can the king castle? Something may stand in between, or look at a square that he has to cross. */
    private fun castling(random: Random): Step.Touch? {
        fun at(name: String) = Square.parse(name)
        val board = mutableMapOf(at("e1") to Piece.WHITE_KING, at("a1") to Piece.WHITE_ROOK, at("h1") to Piece.WHITE_ROOK, at("g8") to Piece.BLACK_KING)
        for (file in 'a'..'h') {
            if (random.nextInt(4) > 0) board[at("${file}2")] = Piece.WHITE_PAWN
            if (file > 'e') board[at("${file}7")] = Piece.BLACK_PAWN
        }
        for ((square, piece) in HOME) if (random.nextInt(5) == 0) board[at(square)] = piece
        repeat(2) { board.putIfAbsent(Square.of(random.nextInt(8), random.nextInt(2, 6)), VISITORS.random(random)) }
        val position = Fen.compose(board, Side.WHITE)?.takeIf { it.terminalState == null } ?: return null
        val squares = position.legalMoves.filter(position::isCastling).map { it.to }.toSet()
        // Mostly there is something to see. Both ways free, or neither, comes up as well.
        return if (squares.size != 1 && random.nextInt(3) > 0) null else touch("castling", position, Side.WHITE, squares, Look.Castling)
    }

    /** Knights and bishops that have not moved yet, in an opening somebody has really played. */
    private fun asleep(random: Random): Step.Touch? {
        val (moves, position) = opening(random, 8..18)
        val side = Side.entries.random(random)
        val touched = moves.flatMapTo(mutableSetOf()) { listOf(it.from, it.to) }
        val asleep = position.pieces.filter { (square, piece) -> piece.side == side && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP) && square !in touched }.keys
        return if (asleep.size !in 1..3) null else touch("asleep", position, side, asleep, Look.Asleep(side))
    }

    /** What the pieces and pawns of one side do for the middle of the board. */
    private fun centre(random: Random): Step.Touch? {
        val position = opening(random, 6..14).second
        val side = Side.entries.random(random)
        val squares = CENTRE.filterTo(mutableSetOf()) { position.isAttacked(it, side) }
        return if (squares.size !in 1..3) null else touch("centre", position, side, squares, Look.Centre(side))
    }

    /** The last move attacks something that is worth more, and so wins time. */
    private fun chased(random: Random): Step.Touch? {
        val (moves, position) = opening(random, 5..18)
        val move = moves.last()
        val attacker = position.pieceAt(move.to) ?: return null
        val chased = position.attacks(move.to).filterTo(mutableSetOf()) { square ->
            position.pieceAt(square)?.let { it.side != attacker.side && it.type != PieceType.KING && worth(it.type) > worth(attacker.type) } ?: false
        }
        return if (chased.isEmpty()) null else touch("chased", position, attacker.side, chased, Look.Chased(position(moves.dropLast(1)), move))
    }

    private fun worth(type: PieceType) = when (type) {
        PieceType.PAWN -> 1
        PieceType.KNIGHT, PieceType.BISHOP -> 3
        PieceType.ROOK -> 5
        PieceType.QUEEN -> 9
        PieceType.KING -> 100
    }

    private fun opening(random: Random, length: IntRange): Pair<List<Move>, Position> {
        val moves = OpeningNames.instance.all.random(random).moves.let { it.take(minOf(it.size, length.random(random))) }
        return if (moves.size < length.first) opening(random, length) else moves to position(moves)
    }

    private fun position(moves: List<Move>) = moves.fold(Position.START, Position::play)

    /** What may still stand between king and rooks. */
    private val HOME = listOf("b1" to Piece.WHITE_KNIGHT, "c1" to Piece.WHITE_BISHOP, "d1" to Piece.WHITE_QUEEN, "f1" to Piece.WHITE_BISHOP, "g1" to Piece.WHITE_KNIGHT)
    private val VISITORS = listOf(Piece.BLACK_QUEEN, Piece.BLACK_ROOK, Piece.BLACK_BISHOP, Piece.BLACK_KNIGHT)
}
