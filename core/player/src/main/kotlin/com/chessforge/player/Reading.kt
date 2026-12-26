package com.chessforge.player

import com.chessforge.analysis.Exchange
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Phase
import com.chessforge.analysis.Quality
import com.chessforge.analysis.WinChance
import com.chessforge.analysis.captured
import com.chessforge.analysis.isMated
import com.chessforge.analysis.isMating
import com.chessforge.analysis.points
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Side
import com.chessforge.chess.Square

/**
 * One of the player's own decisions, as it was first made: a mistake that was taken back still counts.
 *
 * @property wasStopped the coach pointed out the mistake as soon as it was made.
 */
class Decision(val review: MoveReview, val thinkTimeMillis: Long?, val wasStopped: Boolean = false)

/**
 * Reads one side's decisions in a game, in order, and notes every occasion for every [Measure].
 *
 * @param decisions all of the player's moves; anything after a gap would be misread.
 */
fun readGame(decisions: List<Decision>): List<Observation> {
    val views = decisions.map(::View)
    return views.flatMap(::readMove) + readSequence(views)
}

/** What the player faced, worked out once for all measures. */
private class View(val decision: Decision) {
    val review = decision.review
    val position = review.position
    val side: Side = position.sideToMove
    val chance = WinChance.of(review.betterScore)

    /** Neither side has won yet, so that a mistake still costs something. */
    val isOpen = chance in 0.10..0.90
    val isMistake = review.quality >= Quality.MISTAKE
    val isSlip = review.quality >= Quality.INACCURACY
    val isRecapture = review.previous != null && review.better.moves.first().to == review.previous!!.square
    val canWin = isMating(review.betterScore) || review.better.haul.points > 0
    val isOnlyMove = review.before.lines.size > 1 && chance - WinChance.of(review.before.lines[1].score) >= 0.10
    val isThreatened = position.isCheck || position.passed()?.let(Exchange::looseSquares).orEmpty().isNotEmpty()
    val isQuiet = !canWin && !isThreatened
    val piece = checkNotNull(position.pieceAt(review.move.from)).type
    val ownMove = position.fullmoveNumber
}

private fun readMove(view: View): List<Observation> = buildList {
    val review = view.review
    fun note(measure: Measure, happened: Boolean) = add(Observation(review.ply, measure, happened))
    if (review.isForced) return@buildList

    if (view.canWin && view.isOnlyMove && !view.isRecapture && view.chance >= 0.15) note(Measure.TACTICS, view.isMistake)
    if (!view.isOpen) return@buildList

    note(Measure.OVERALL, view.isMistake)
    if (review.phase == Phase.OPENING) note(Measure.OPENING, view.isSlip)
    if (review.phase == Phase.ENDGAME) note(Measure.ENDGAME, view.isSlip)
    val losesSomething = view.isSlip && (review.played.haul.points < 0 || isMated(review.playedScore))
    if (!view.isThreatened) note(Measure.FORESIGHT, losesSomething) else if (!view.canWin) note(Measure.DEFENCE, losesSomething)

    val quietMove = !view.position.isCapture(review.move) && !view.position.isCastling(review.move)
    if (review.phase == Phase.OPENING && view.isQuiet) {
        note(Measure.EDGE_PAWNS, view.piece == PieceType.PAWN && quietMove && review.move.from.file.let { it == 0 || it == 7 })
    }
    if (review.phase == Phase.MIDDLEGAME && view.isQuiet && view.hasShieldedKing()) {
        note(Measure.KING_SHIELD, view.piece == PieceType.PAWN && review.move.from in view.shield())
    }
    if (!view.canWin && !view.isRecapture) {
        val trades = view.position.legalMoves.filter(view::isEvenTrade)
        if (trades.isNotEmpty()) note(Measure.TRADES, review.move in trades)
    }
    val checks = view.position.legalMoves.any { view.position.play(it).isCheck }
    if (checks) note(Measure.HASTY_CHECK, view.isSlip && review.after.position.isCheck)

    if (view.isOpen && review.phase == Phase.MIDDLEGAME) for (terrain in view.terrains()) note(terrain, view.isSlip)

    // Two moves of the same worth say more about taste than a good and a bad one.
    val lines = review.before.lines
    if (lines.size > 1 && !view.isRecapture && !view.position.isCheck && view.chance - WinChance.of(lines[1].score) < EQUAL) {
        val (first, second) = lines.take(2).map { it.moves.first() }
        val forcing = listOf(first, second).filter(view::isForcing)
        if (forcing.size == 1 && (review.move == first || review.move == second)) note(Measure.SHARP_CHOICE, review.move == forcing.single())
    }
    if (review.phase == Phase.OPENING && view.isQuiet && view.minorsAtHome() >= 3) {
        note(Measure.EARLY_ATTACK, quietMove && view.piece != PieceType.PAWN && view.piece != PieceType.KING && view.advanced(review.move.to) >= 4)
    }
    if (review.phase == Phase.MIDDLEGAME && view.isQuiet && quietMove && view.piece != PieceType.PAWN && view.piece != PieceType.KING) {
        note(Measure.RETREAT, view.advanced(review.move.to) < view.advanced(review.move.from))
    }

    val time = view.decision.thinkTimeMillis
    if (time != null && time < Measure.QUICK_MILLIS && review.phase != Phase.OPENING && !view.isRecapture) {
        note(Measure.QUICK_MISTAKE, view.isMistake)
    }
}

private fun View.isForcing(move: Move): Boolean = position.isCapture(move) || position.play(move).isCheck

/** 0 on the side's own first rank, 7 on the last. */
private fun View.advanced(square: Square): Int = if (side == Side.WHITE) square.rank else 7 - square.rank

private fun View.minorsAtHome(): Int = position.pieces.count { (square, piece) ->
    piece.side == side && square.rank == homeRank && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP)
}

/** What kind of position this is; most are none of these. */
private fun View.terrains(): List<Measure> = buildList {
    val pawns = position.pieces.filterValues { it.type == PieceType.PAWN }
    val middle = pawns.filterKeys { it.file in 2..5 }
    val rams = middle.count { (square, piece) -> piece.side == Side.WHITE && square.rank < 7 && position.pieceAt(Square.of(square.file, square.rank + 1)).let { it?.type == PieceType.PAWN && it.side == Side.BLACK } }
    val queens = position.pieces.values.count { it.type == PieceType.QUEEN }
    if (rams >= 2) add(Measure.IN_CLOSED) else if (rams == 0 && middle.count { it.key.file in 3..4 } <= 1) add(Measure.IN_OPEN)
    if (queens == 0) add(Measure.WITHOUT_QUEENS)
    val (own, other) = position.kingSquare(side).file to position.kingSquare(side.opposite).file
    if (queens == 2 && (own <= 2 && other >= 5 || own >= 5 && other <= 2)) add(Measure.KINGS_APART)
}

private fun View.isEvenTrade(move: Move): Boolean {
    val taken = position.captured(move) ?: return false
    return taken != PieceType.PAWN && taken.points == piece(move).points && Exchange.gain(position, move) == 0
}

private fun View.piece(move: Move): PieceType = position.pieceAt(move.from)!!.type

/** The king stands on its home rank, off the centre files, with the enemy queen still about. */
private fun View.hasShieldedKing(): Boolean {
    val king = position.kingSquare(side)
    return king.rank == homeRank && king.file !in 3..4 &&
        position.pieces.values.any { it.side != side && it.type == PieceType.QUEEN } && shield().isNotEmpty()
}

private val View.homeRank: Int get() = if (side == Side.WHITE) 0 else 7

private fun View.shield(): List<Square> {
    val king = position.kingSquare(side)
    val rank = if (side == Side.WHITE) 1 else 6
    return position.pieces.filter { (square, piece) ->
        piece.side == side && piece.type == PieceType.PAWN && square.rank == rank && square.file in king.file - 1..king.file + 1
    }.keys.toList()
}

/** What only shows over several moves. */
private fun readSequence(views: List<View>): List<Observation> = buildList {
    if (views.isEmpty()) return@buildList
    earlyQueen(views)?.let(::add)
    kingInCentre(views)?.let(::add)
    winSlips(views)?.let(::add)
    addAll(tastes(views))
    for ((before, now) in views.zipWithNext()) {
        if (before.isMistake && now.isOpen && !now.review.isForced) add(Observation(now.review.ply, Measure.SECOND_MISTAKE, now.isMistake))
    }
}

private fun earlyQueen(views: List<View>): Observation? {
    if (views.first().ownMove != 1) return null
    val opening = views.take(8).takeIf { it.size == 8 } ?: return null
    val sortie = opening.firstOrNull { view ->
        val home = view.homeRank
        val atHome = view.position.pieces.count { (square, piece) ->
            piece.side == view.side && square.rank == home && (piece.type == PieceType.KNIGHT || piece.type == PieceType.BISHOP)
        }
        view.piece == PieceType.QUEEN && atHome > 2 && view.review.previous?.square != view.review.move.to
    }
    return Observation((sortie ?: opening.last()).review.ply, Measure.EARLY_QUEEN, sortie != null)
}

private fun kingInCentre(views: List<View>): Observation? {
    if (views.first().ownMove != 1) return null
    val opening = views.take(12).takeIf { it.size == 12 } ?: return null
    val last = opening.last()
    val queens = last.position.pieces.values.count { it.type == PieceType.QUEEN }
    if (queens < 2) return null
    return Observation(last.review.ply, Measure.KING_IN_CENTRE, opening.none { it.position.isCastling(it.review.move) })
}

/** Where the opening has led to. */
private fun tastes(views: List<View>): List<Observation> {
    val settled = views.firstOrNull { it.ownMove == Measure.SETTLED } ?: return emptyList()
    val found = settled.terrains()
    return listOf(
        Measure.IN_OPEN to Measure.GETS_OPEN, Measure.IN_CLOSED to Measure.GETS_CLOSED, Measure.KINGS_APART to Measure.GETS_KINGS_APART, Measure.WITHOUT_QUEENS to Measure.GETS_WITHOUT_QUEENS,
    ).map { (terrain, taste) -> Observation(settled.review.ply, taste, terrain in found) }
}

/** Chances to win that differ by less than this are the same. */
private const val EQUAL = 0.02

private fun winSlips(views: List<View>): Observation? {
    val winning = views.indexOfFirst { it.chance >= 0.80 }.takeIf { it >= 0 } ?: return null
    val rest = views.drop(winning)
    val isWorse = rest.any { 1 - WinChance.of(it.review.after.score) < 0.5 || it.chance < 0.5 }
    val telling = if (isWorse) rest.maxBy { it.review.cost } else rest.first()
    return Observation(telling.review.ply, Measure.LETS_WIN_SLIP, isWorse)
}
