package com.chessforge.opponent

import com.chessforge.analysis.Exchange
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import kotlin.math.sqrt

/**
 * What somebody may go by when they choose between the legal moves of a position, each between -1 and 1. How much every cue
 * counts for a person is learned from their games, see [Twin].
 *
 * @property trait where the cue is one of the traits that styles are made of.
 */
enum class Cue(internal val trait: Trait? = null) {
    /** Chance to win given away as far as can be seen at a glance, and as it shows a few moves deeper. */
    LOSS_AT_A_GLANCE,
    LOSS_DEEPER,

    /** The same as a square root, because giving away a little already matters. */
    SMALL_LOSS_AT_A_GLANCE,
    SMALL_LOSS_DEEPER,
    BEST_AT_A_GLANCE,
    BEST_DEEPER,
    CAPTURE,
    TAKES_BACK,
    PROMOTION,

    /** Goes where it can be taken at a profit. */
    EN_PRISE,

    /** Moves a piece away that could be taken at a profit. */
    RESCUE,

    /** Moves the piece that has moved last. */
    SAME_PIECE,
    BACKWARDS,
    FAR,
    TO_THE_CENTRE,
    PAWN,
    KNIGHT,
    BISHOP,
    ROOK,
    QUEEN,
    CHECKS(Trait.CHECK),
    TRADES(Trait.TRADE),
    GRABS(Trait.GRAB),
    SACRIFICES(Trait.SACRIFICE),
    ASSAULTS(Trait.ASSAULT),
    STORMS(Trait.STORM),
    PLAYS_SAFE(Trait.SAFETY),
    RESTRICTS(Trait.RESTRICTION),
    TAKES_SPACE(Trait.SPACE),
    THREATENS(Trait.THREAT),
    COUNTERS(Trait.COUNTER),
    KEEPS_TENSION(Trait.TENSION),
    DEVELOPS(Trait.DEVELOPMENT),
    ACTIVATES(Trait.ACTIVITY),
    MENDS_PAWNS(Trait.STRUCTURE),
    WALKS_WITH_THE_KING(Trait.ACTIVE_KING),
    RUNS_WITH_A_PAWN(Trait.PASSED_PAWN),
    CASTLES(Trait.CASTLING),
    QUEEN_OUT_EARLY(Trait.EARLY_QUEEN),
    EDGE_PAWNS(Trait.EDGE_PAWN),
    OPENS_THE_KING(Trait.KING_SHIELD);

    companion object {
        private val byTrait = entries.filter { it.trait != null }
        private val traits = byTrait.mapTo(mutableSetOf()) { it.trait!! }

        /** The cues of all [Choice.moves], in their order. */
        internal fun of(choice: Choice): Array<DoubleArray> {
            val position = choice.position
            val moves = choice.moves
            val look = choice.look
            val last = choice.last
            val own = choice.own
            val scene = Scene(position, traits)
            val threatened = position.passed()?.let(Exchange::looseSquares).orEmpty().toSet()
            val most = moves.indices.maxOf(look::atAGlance)
            val best = moves.indices.maxOf(look::deeper)
            val forward = if (position.sideToMove == Side.WHITE) 1 else -1
            return Array(moves.size) { index ->
                val move = moves[index]
                val piece = position.pieceAt(move.from)!!.type
                val after = position.play(move)
                val at = DoubleArray(entries.size)
                fun put(cue: Cue, value: Double) { at[cue.ordinal] = value }
                fun put(cue: Cue, applies: Boolean) { if (applies) at[cue.ordinal] = 1.0 }
                val lossSeen = most - look.atAGlance(index)
                val lossFound = best - look.deeper(index)
                put(LOSS_AT_A_GLANCE, lossSeen)
                put(LOSS_DEEPER, lossFound)
                put(SMALL_LOSS_AT_A_GLANCE, sqrt(lossSeen))
                put(SMALL_LOSS_DEEPER, sqrt(lossFound))
                put(BEST_AT_A_GLANCE, lossSeen <= EQUAL)
                put(BEST_DEEPER, lossFound <= EQUAL)
                put(CAPTURE, position.isCapture(move))
                put(TAKES_BACK, last != null && move.to == last.to && position.isCapture(move))
                put(PROMOTION, move.promotion == PieceType.QUEEN)
                put(EN_PRISE, !position.isCapture(move) && Exchange.gain(after, move.to) > 0)
                put(RESCUE, move.from in threatened)
                put(SAME_PIECE, own != null && own.to == move.from)
                val steps = maxOf(kotlin.math.abs(move.to.rank - move.from.rank), kotlin.math.abs(move.to.file - move.from.file))
                put(BACKWARDS, (move.to.rank - move.from.rank) * forward < 0)
                put(FAR, (steps - 1) / 6.0)
                put(TO_THE_CENTRE, (move.from.toCentre - move.to.toCentre) / 3.0)
                put(PAWN, piece == PieceType.PAWN)
                put(KNIGHT, piece == PieceType.KNIGHT)
                put(BISHOP, piece == PieceType.BISHOP)
                put(ROOK, piece == PieceType.ROOK)
                put(QUEEN, piece == PieceType.QUEEN)
                val traits = scene.traits(move)
                for (cue in byTrait) traits[cue.trait]?.let { put(cue, it) }
                at
            }
        }

        /** Chances to win that differ by less than this are the same. */
        private const val EQUAL = 0.005
        private val Square.toCentre: Int get() = maxOf(maxOf(3 - file, file - 4), maxOf(3 - rank, rank - 4))
    }
}
