package com.chessforge.coach

import android.content.res.Resources
import android.icu.text.ListFormatter
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.platform.LocalResources
import com.chessforge.analysis.Advice
import com.chessforge.analysis.Alternative
import com.chessforge.analysis.Capture
import com.chessforge.analysis.Cause
import com.chessforge.analysis.Evaluated
import com.chessforge.analysis.Ground
import com.chessforge.analysis.Haul
import com.chessforge.analysis.Idea
import com.chessforge.analysis.Lapse
import com.chessforge.analysis.Line
import com.chessforge.analysis.MoveFact
import com.chessforge.analysis.MoveReview
import com.chessforge.analysis.Phase
import com.chessforge.analysis.Quality
import com.chessforge.analysis.Question
import com.chessforge.analysis.Standing
import com.chessforge.analysis.Structure
import com.chessforge.analysis.focus
import com.chessforge.analysis.material
import com.chessforge.analysis.reversed
import com.chessforge.board.BoardMarks
import com.chessforge.board.BoardMarks.Mark
import com.chessforge.board.LocalMoveNotation
import com.chessforge.board.MoveNotation
import com.chessforge.board.write
import com.chessforge.chess.Move
import com.chessforge.chess.PieceType
import com.chessforge.chess.Position
import com.chessforge.chess.San
import com.chessforge.chess.Side
import com.chessforge.chess.Square
import com.chessforge.design.Meaning
import com.chessforge.engine.Score
import com.chessforge.knowledge.Trap
import java.util.Locale
import kotlin.math.abs

/** How much an explanation takes for granted. */
enum class Detail(
    /** Half-moves of a variation to show, unless the point needs more. */
    internal val lineLength: Int,
    internal val alternatives: Int,
    internal val facts: Int,
    internal val ideas: Int,
) {
    /** What is attacked and what is safe, in few words. */
    SIMPLE(3, 1, 1, 1),

    /** Tactics by name, the reply to expect and the other candidate moves. */
    STANDARD(5, 2, 2, 2),

    /** Longer variations, evaluations and pawn structure. */
    ADVANCED(8, 2, 3, 3),

    /** Whole variations with numbers, also for the alternatives, and compensation for material. */
    EXPERT(14, 2, 3, 4),
}

val LocalCoachDetail = staticCompositionLocalOf { Detail.STANDARD }

/** Something the coach says: a headline, some paragraphs, and what to point at on the board. */
@Immutable
data class Remark(
    val title: String,
    /** Sentences that belong together, the most important first. */
    val groups: List<List<String>>,
    val marks: BoardMarks = BoardMarks.None,
    val meaning: Meaning = Meaning.PLAIN,
    /** What to think about next, set apart from what is said about the last move. */
    val next: String? = null,
    /** Says nothing that matters, and is easier to remember than what does. */
    val pun: String? = null,
    /** How many sentences are shown before the player asks for more. */
    private val glance: Int = 2,
) {
    val paragraphs: List<String> get() = groups.map { it.joinToString(" ") }

    /** As much as is read at a glance. */
    val short: String get() = groups.flatten().take(glance).joinToString(" ")

    /** What [short] leaves out. */
    val more: List<String>
        get() {
            var skip = glance
            return groups.mapNotNull { group ->
                val rest = group.drop(skip)
                skip = (skip - group.size).coerceAtLeast(0)
                rest.joinToString(" ").takeIf { it.isNotEmpty() }
            }
        }
}

@Composable
fun rememberCoachWriter(): CoachWriter {
    val resources = LocalResources.current
    val notation = LocalMoveNotation.current
    val detail = LocalCoachDetail.current
    return remember(resources, notation, detail) { CoachWriter(resources, notation, detail) }
}

/**
 * Puts findings into words. It adds nothing of its own: every sentence states something [com.chessforge.analysis]
 * has read off the board or received from the engine.
 */
class CoachWriter(private val resources: Resources, private val notation: MoveNotation, private val detail: Detail) {

    private val puns = Puns(resources)

    // --- While playing ---

    /** @param step 1 asks, 2 points, 3 explains. */
    fun hint(advice: Advice, step: Int): Remark = when (step) {
        1 -> Remark(text(R.string.coach_hint_title), listOf(listOf(text(advice.question.text))))
        2 -> Remark(text(R.string.coach_guide_title), guidance(advice).map(::listOf), pointers(advice))
        else -> Remark(
            text(R.string.coach_best_title, san(advice.position, advice.best.move)),
            paragraphs(
                purpose(advice.line, advice.mateIn, advice.facts, parried(advice)).ifEmpty { listOf(text(R.string.coach_no_reason)) },
                continuation(advice.line, advice.evaluated),
                advice.alternatives.take(detail.alternatives).map { alternative(advice, it) },
                outlook(advice.line, advice.evaluated),
            ),
            BoardMarks(
                rings = advice.line.ideas.firstOrNull()?.takeIf { it.ply == 0 }?.focus.orEmpty().associateWith { Mark.FOCUS },
                arrows = mapOf(advice.best.move to Mark.GOOD),
            ),
            Meaning.GOOD,
        )
    }

    private fun guidance(advice: Advice): List<String> = buildList {
        val position = advice.position
        advice.threat?.let { threat ->
            val move = san(threat.line.start, threat.line.moves.first())
            val mate = threat.mateIn
            add(
                if (mate != null) {
                    if (mate == 1) text(R.string.coach_threat_mate_now, move) else plural(R.plurals.coach_threat_mate, mate, move)
                } else {
                    text(R.string.coach_threat, move, gain(threat.line.haul, R.string.coach_verb_would_win))
                },
            )
        }
        val mate = advice.mateIn
        when {
            mate != null -> add(plural(R.plurals.coach_find_mate, mate))
            advice.line.haul.points > 0 -> add(text(advice.line.ideas.firstOrNull().theme))
            else -> advice.facts.firstNotNullOfOrNull { it.theme }?.let { add(text(it)) }
        }
        if (advice.loose.isNotEmpty() && advice.threat == null) {
            add(text(R.string.coach_unsafe, list(advice.loose.map { piece(position, it) })))
        }
        add(
            if (advice.candidates.size == 1) {
                text(R.string.coach_one_candidate, piece(position, advice.candidates.single()))
            } else {
                text(R.string.coach_candidates, list(advice.candidates.map { piece(position, it) }))
            },
        )
    }

    private fun pointers(advice: Advice): BoardMarks {
        val threat = advice.threat?.line?.moves?.first()
        val rings = advice.candidates.associateWith { Mark.FOCUS } +
            advice.squares.associateWith { if (advice.position.pieceAt(it)?.side == advice.position.sideToMove) Mark.DANGER else Mark.FOCUS } +
            advice.loose.associateWith { Mark.DANGER }
        val arrows = advice.defenders.associateWith { Mark.GOOD } + advice.attackers.associateWith { Mark.DANGER } + listOfNotNull(threat).associateWith { Mark.DANGER }
        return BoardMarks(rings, arrows)
    }

    private fun parried(advice: Advice): String? {
        val threat = advice.threat ?: return null
        val isMated = (advice.best.score as? Score.Mate)?.let { it.moves <= 0 } ?: false
        if (isMated || advice.line.haul.points < 0) return null
        val move = san(threat.line.start, threat.line.moves.first())
        return if (threat.mateIn != null) text(R.string.coach_stops_mate, move) else text(R.string.coach_stops, move, gain(threat.line.haul, R.string.coach_verb_would_win))
    }

    /** @param step 1 asks for a second look, 2 shows what is wrong, 3 explains the better move. */
    fun warning(review: MoveReview, step: Int, trap: Trap? = null, seed: Int = 0): Remark {
        val move = san(review.position, review.move)
        val cause = checkNotNull(review.cause) { "Nothing is wrong with $move" }
        return when (step) {
            1 -> Remark(
                text(R.string.coach_warning_title),
                listOf(listOf(text(R.string.coach_warning_look, move)), listOf(text(cause.question))),
                meaning = Meaning.CAREFUL,
                pun = puns.pick(R.array.coach_pun_second_look, seed + review.ply),
            )
            2 -> Remark(
                text(R.string.coach_warning_title),
                (listOfNotNull(trap?.let { text(R.string.coach_trap_fallen, it.name) }) + hintAt(review, cause)).map(::listOf) + listOfNotNull(trap?.let { listOf(it.tells) }),
                hintMarks(review, cause),
                if (trap != null) Meaning.TRAP else meaning(review),
                pun = trap?.pun ?: puns.about(review, seed),
            )
            else -> Remark(
                text(R.string.coach_better_title, san(review.position, review.better.moves.first())),
                paragraphs(reasons(review), continuation(review.better, review.before), outlook(review.better, review.before)),
                BoardMarks(arrows = mapOf(review.better.moves.first() to Mark.GOOD)),
                Meaning.GOOD,
            )
        }
    }

    /** What is wrong, but for a missed chance only that there was one and where. */
    internal fun hintAt(review: MoveReview, cause: Cause): List<String> = when (cause) {
        Cause.MISSED_MATE -> listOf(plural(R.plurals.coach_missed_mate, (review.betterScore as Score.Mate).moves))
        Cause.MISSED_TACTIC -> listOf(text(R.string.coach_missed_something), text(review.better.ideas.firstOrNull().theme))
        Cause.OPENING_CHOICE, Cause.MIDDLEGAME_CHOICE, Cause.ENDGAME_CHOICE ->
            listOf(problem(review, cause), text(R.string.coach_try_piece, piece(review.position, review.better.moves.first().from)))
        else -> listOf(problem(review, cause)) + ideas(review.reply)
    }

    private fun hintMarks(review: MoveReview, cause: Cause): BoardMarks {
        val now = review.after.position
        fun rings(squares: List<Square>, mark: Mark) = BoardMarks(squares.filter { now.pieceAt(it) != null }.associateWith { mark })
        return when (cause) {
            Cause.MISSED_MATE -> rings(listOf(now.kingSquare(now.sideToMove)), Mark.FOCUS)
            Cause.MISSED_TACTIC -> rings(review.better.ideas.firstOrNull()?.focus.orEmpty(), Mark.FOCUS)
            Cause.OPENING_CHOICE, Cause.MIDDLEGAME_CHOICE, Cause.ENDGAME_CHOICE -> rings(listOf(review.better.moves.first().from), Mark.FOCUS)
            else -> punishment(review)
        }
    }

    internal fun punishment(review: MoveReview): BoardMarks {
        val reply = review.reply.moves.firstOrNull() ?: return BoardMarks.None
        val hit = review.reply.ideas.firstOrNull()?.takeIf { it.ply == 0 }?.focus.orEmpty()
        return BoardMarks(hit.associateWith { Mark.DANGER }, mapOf(reply to Mark.DANGER))
    }

    // --- Afterwards ---

    fun review(review: MoveReview, seed: Int = 0): Remark {
        val move = san(review.position, review.move)
        val cause = review.cause
        if (cause != null) return mistake(review, move, cause).copy(pun = puns.about(review, seed))
        if (review.isForced) return Remark(text(R.string.coach_review_forced, move), emptyList())
        val facts = MoveFact.of(review.position, review.move, review.previous)
        val now = review.after
        return Remark(
            text(review.quality.verdict, move),
            paragraphs(
                purpose(review.played, (review.playedScore as? Score.Mate)?.moves?.takeIf { it > 0 }, facts, null),
                listOf(text(R.string.coach_review_preferred, san(review.position, review.better.moves.first()))).filter { review.quality != Quality.BEST },
                if (now.score is Score.Mate) emptyList() else listOf(standing(now.score, now.position.sideToMove, R.string.coach_now)),
            ),
            meaning = Meaning.GOOD,
        )
    }

    private fun mistake(review: MoveReview, move: String, cause: Cause): Remark {
        val best = review.better.moves.first()
        val isMissedChance = cause == Cause.MISSED_TACTIC || cause == Cause.MISSED_MATE
        val losesSomething = review.played.haul.points < 0 || cause == Cause.ALLOWED_MATE
        val now = review.after.position
        val shown = when {
            losesSomething && !isMissedChance -> punishment(review)
            // What only happens later in the line cannot be pointed at yet.
            else -> BoardMarks(review.lapse?.squares.orEmpty().filter { now.pieceAt(it) != null || review.lapse?.ground == Ground.WEAK_SQUARE }.associateWith { Mark.DANGER })
        }
        return Remark(
            text(review.quality.verdict, move),
            paragraphs(
                listOf(problem(review, cause)) + ideas(if (isMissedChance) review.better else review.reply),
                if (isMissedChance) emptyList() else listOf(text(R.string.coach_better, san(review.position, best))) + reasons(review),
                continuation(review.better, review.before),
                outlook(review.better, review.before),
            ),
            shown.copy(arrows = shown.arrows + (best to Mark.GOOD)),
            meaning(review),
        )
    }

    internal fun meaning(review: MoveReview): Meaning = when {
        // The opponent had set something up, and the move fell for it.
        review.cause == Cause.ALLOWED_TACTIC || review.cause == Cause.OVERLOOKED_THREAT -> Meaning.TRAP
        review.quality == Quality.INACCURACY -> Meaning.CAREFUL
        else -> Meaning.MISTAKE
    }

    /** What speaks for the better move. */
    internal fun reasons(review: MoveReview): List<String> {
        val line = review.better
        val mate = (review.betterScore as? Score.Mate)?.moves?.takeIf { it > 0 }
        return purpose(line, mate, MoveFact.of(review.position, line.moves.first(), review.previous), null)
    }

    /** What the move did wrong, in one sentence. */
    internal fun problem(review: MoveReview, cause: Cause): String {
        val reply = review.reply.moves.firstOrNull()?.let { san(review.after.position, it) }.orEmpty()
        val better = san(review.position, review.better.moves.first())
        return when (cause) {
            Cause.ALLOWED_MATE -> {
                val mate = -(review.playedScore as Score.Mate).moves
                if (mate == 1) text(R.string.coach_allows_mate_now, reply) else plural(R.plurals.coach_allows_mate, mate, reply)
            }
            Cause.MISSED_MATE -> (review.betterScore as Score.Mate).moves.let {
                if (it == 1) text(R.string.coach_misses_mate_now, better) else plural(R.plurals.coach_misses_mate, it, better)
            }
            Cause.LEFT_LOOSE -> {
                val target = review.reply.moves.first().to
                if (target == review.move.to) {
                    text(R.string.coach_walks_into, piece(review.after.position, target), reply)
                } else {
                    text(R.string.coach_leaves_loose, piece(review.after.position, target), reply)
                }
            }
            Cause.OVERLOOKED_THREAT -> text(R.string.coach_overlooks, reply, wins(review.played.haul))
            Cause.ALLOWED_TACTIC -> text(R.string.coach_allows, reply, wins(review.played.haul)) + if (review.isMiscounted) " " + text(R.string.coach_miscounted) else ""
            Cause.MISSED_TACTIC -> text(R.string.coach_misses, better, gain(review.better.haul, R.string.coach_verb_won))
            Cause.OPENING_CHOICE, Cause.MIDDLEGAME_CHOICE, Cause.ENDGAME_CHOICE -> {
                val mover = review.position.sideToMove
                val from = Standing.of(review.betterScore, mover)
                val to = Standing.of(review.playedScore, mover)
                val slip = if (from == to) text(R.string.coach_slips_within) else text(R.string.coach_slips, standing(from), standing(to))
                listOfNotNull(slip, review.lapse?.let { lapse(review, it) }).joinToString(" ")
            }
        }
    }

    /** What a quiet move was careless about. Only what can be seen on the board, in this line. */
    private fun lapse(review: MoveReview, lapse: Lapse): String {
        val square = lapse.squares.first()
        return when (lapse.ground) {
            Ground.CASTLING_LOST -> text(R.string.coach_lapse_castling)
            Ground.KING_SHIELD -> text(R.string.coach_lapse_shield)
            Ground.KING_UNDER_FIRE -> text(R.string.coach_lapse_fire, square)
            Ground.LONELY_PAWN -> text(R.string.coach_lapse_lonely, square)
            Ground.DOUBLED_PAWNS -> text(R.string.coach_lapse_doubled, square.fileLetter)
            Ground.THEIR_PASSED_PAWN -> text(R.string.coach_lapse_passed, square)
            Ground.WEAK_SQUARE -> text(R.string.coach_lapse_weak, square)
            Ground.BISHOP_PAIR -> text(R.string.coach_lapse_bishops)
            Ground.DEVELOPMENT -> text(R.string.coach_lapse_development, list(lapse.squares.map { piece(review.position, it) }))
            Ground.PASSIVE_PIECES -> text(R.string.coach_lapse_passive)
        }
    }

    // --- Shared parts ---

    /** Each group of sentences makes one paragraph. */
    private fun paragraphs(vararg groups: List<String>): List<List<String>> = groups.filter { it.isNotEmpty() }

    /** Why [line] is good: what it wins, how, and otherwise what its first move does. */
    internal fun purpose(line: Line, mateIn: Int?, facts: List<MoveFact>, parried: String?): List<String> = when {
        mateIn == 1 -> listOf(text(R.string.coach_is_mate)) + ideas(line)
        mateIn != null -> listOf(plural(R.plurals.coach_forces_mate, mateIn)) + ideas(line)
        line.haul.points > 0 -> listOf(text(R.string.coach_it_wins, wins(line.haul))) + ideas(line)
        else -> listOfNotNull(parried) + facts.take(if (parried == null) detail.facts else detail.facts - 1).map(::fact)
    }

    private fun ideas(line: Line): List<String> = line.ideas.take(detail.ideas).map { idea ->
        val sentence = sentence(line, idea)
        if (idea.ply == 0) sentence else text(R.string.coach_point, san(line.positions[idea.ply], line.moves[idea.ply]), sentence)
    }

    private fun sentence(line: Line, idea: Idea): String {
        val before = line.positions[idea.ply]
        val after = line.positions[idea.ply + 1]
        return when (idea) {
            is Idea.LoosePiece -> text(
                if (idea.undefended) R.string.coach_idea_undefended else R.string.coach_idea_loose,
                capitalised(if (before.pieceAt(idea.square) == null) text(R.string.coach_the_pawn, idea.square) else piece(before, idea.square)),
            )
            is Idea.Fork -> text(R.string.coach_idea_fork, capitalised(piece(after, idea.by)), list(idea.targets.map { piece(after, it) }))
            is Idea.Pin -> text(R.string.coach_idea_pin, capitalised(piece(after, idea.by)), piece(after, idea.pinned), piece(after, idea.behind))
            is Idea.PinnedDefender -> text(
                R.string.coach_idea_pinned_defender,
                capitalised(piece(after, idea.pinned)),
                idea.guarded,
                piece(after, idea.by),
            )
            is Idea.Skewer -> text(R.string.coach_idea_skewer, capitalised(piece(after, idea.by)), piece(after, idea.front), piece(after, idea.behind))
            is Idea.Discovery -> text(R.string.coach_idea_discovery, idea.opened, piece(after, idea.by), piece(after, idea.target))
            is Idea.DoubleCheck -> text(R.string.coach_idea_double_check)
            is Idea.RemovedDefender -> text(R.string.coach_idea_removed, capitalised(piece(before, idea.defender)), piece(before, idea.target))
            is Idea.TrappedPiece -> text(R.string.coach_idea_trapped, capitalised(piece(after, idea.square)))
            is Idea.Promotion -> text(R.string.coach_idea_promotion, idea.square)
            is Idea.BackRankMate -> text(R.string.coach_idea_back_rank, capitalised(piece(after, idea.king)))
            is Idea.SmotheredMate -> text(R.string.coach_idea_smothered, capitalised(piece(after, idea.king)))
        }
    }

    /** What a move does, in one sentence. Null if that cannot be seen at a glance. */
    fun deed(position: Position, move: Move, previous: Capture? = null): String? = MoveFact.of(position, move, previous).firstOrNull()?.let(::fact)

    internal fun fact(fact: MoveFact): String = when (fact) {
        is MoveFact.Castles -> text(R.string.coach_fact_castles)
        is MoveFact.TakesBack -> text(R.string.coach_fact_takes_back, the(fact.type, fact.square))
        is MoveFact.Takes -> text(R.string.coach_fact_takes, the(fact.type, fact.square))
        MoveFact.GivesCheck -> text(R.string.coach_fact_check)
        is MoveFact.Rescues -> text(R.string.coach_fact_rescues, the(fact.type, fact.from))
        is MoveFact.Protects -> text(R.string.coach_fact_protects, the(fact.type, fact.square))
        is MoveFact.Attacks -> text(R.string.coach_fact_attacks, the(fact.type, fact.square))
        is MoveFact.Develops -> text(R.string.coach_fact_develops, a(fact.type))
        MoveFact.TakesCentre -> text(R.string.coach_fact_centre)
        is MoveFact.OpenFile -> text(R.string.coach_fact_open_file, fact.file)
        is MoveFact.PushesPassedPawn -> text(R.string.coach_fact_passed_pawn, fact.square)
        MoveFact.ActivatesKing -> text(R.string.coach_fact_king)
    }

    /** The variation, and the reply to expect. */
    private fun continuation(line: Line, evaluated: Evaluated): List<String> {
        if (line.moves.size < 2) return emptyList()
        val shown = maxOf(detail.lineLength, line.length.coerceAtMost(MAX_LINE)).coerceAtMost(line.moves.size)
        val variation = variation(line.start, line.moves.take(shown))
        return buildList {
            if (detail >= Detail.STANDARD) add(text(R.string.coach_reply, san(line.positions[1], line.moves[1])))
            add(
                if (detail == Detail.EXPERT) {
                    text(R.string.coach_line_depth, variation, number(evaluated.score, line.side), evaluated.lines.first().depth)
                } else {
                    text(R.string.coach_line, variation)
                },
            )
        }
    }

    private fun alternative(advice: Advice, other: Alternative): String {
        val move = san(advice.position, other.move)
        val mate = (other.score as? Score.Mate)?.moves
        val verdict = when {
            mate != null && mate <= 0 -> text(R.string.coach_alternative_mated, move)
            other.cost < 0.03 -> text(R.string.coach_alternative_equal, move)
            other.line.haul.points < 0 && other.line.haul.points < advice.line.haul.points ->
                text(R.string.coach_alternative_loses, move, gain(other.line.haul, R.string.coach_verb_loses))
            advice.mateIn != null -> text(R.string.coach_alternative_no_mate, move)
            advice.line.haul.points > maxOf(other.line.haul.points, 0) -> text(R.string.coach_alternative_misses, move)
            else -> text(R.string.coach_alternative_less, move)
        }
        if (detail != Detail.EXPERT) return verdict
        return text(R.string.coach_alternative_line, verdict, variation(advice.position, other.line.moves.take(6)), number(other.score, advice.line.side))
    }

    /** Where the line leads: who stands better, and for experienced players what changes for good. */
    private fun outlook(line: Line, evaluated: Evaluated): List<String> = buildList {
        val side = line.side
        if (evaluated.score is Score.Mate) return@buildList
        if (detail >= Detail.ADVANCED) {
            val end = line.positions[maxOf(detail.lineLength, line.length).coerceAtMost(line.moves.size)]
            for (each in listOf(side, side.opposite)) {
                val before = Structure.of(line.start, each)
                val after = Structure.of(end, each)
                gained(before.passed, after.passed)?.let { add(text(R.string.coach_gets_passed, name(each), it)) }
                gained(before.isolated, after.isolated)?.let { add(text(R.string.coach_gets_isolated, name(each), it)) }
                gained(before.doubledFiles, after.doubledFiles)?.let { add(text(R.string.coach_gets_doubled, name(each), it)) }
                if (before.bishopPair && !after.bishopPair && Structure.of(end, each.opposite).bishopPair) {
                    add(text(R.string.coach_loses_bishops, name(each)))
                }
            }
            val behind = end.material(side.opposite) - end.material(side)
            if (detail == Detail.EXPERT && behind > 0 && (evaluated.score as Score.Centipawns).value > -30) {
                add(plural(R.plurals.coach_compensation, behind, name(side)))
            }
        }
        add(standing(evaluated.score, side, R.string.coach_after))
    }

    /** The one entry [after] has more than [before]. A pawn that merely advanced gained nothing. */
    private fun <T> gained(before: List<T>, after: List<T>): T? = (after - before.toSet()).singleOrNull().takeIf { after.size > before.size }

    // --- Words ---

    /**
     * Who stands better, in words and as a number.
     *
     * @param side the side [score] belongs to.
     */
    fun evaluation(score: Score, side: Side): Pair<String, String> = standing(Standing.of(score, side)) to number(score, side)

    /** @param side the side [score] belongs to. */
    private fun standing(score: Score, side: Side, @StringRes frame: Int): String {
        val words = standing(Standing.of(score, side))
        return text(frame, if (detail >= Detail.ADVANCED) text(R.string.coach_standing_number, words, number(score, side)) else words)
    }

    private fun standing(standing: Standing): String {
        val leader = standing.leader?.let(::name) ?: return text(R.string.coach_even)
        return text(
            when (standing.degree) {
                Standing.Degree.EVEN -> R.string.coach_even
                Standing.Degree.SLIGHT -> R.string.coach_slightly_better
                Standing.Degree.CLEAR -> R.string.coach_clearly_better
                Standing.Degree.WINNING -> R.string.coach_winning
                Standing.Degree.MATING -> R.string.coach_mating
            },
            leader,
        )
    }

    /** As chess players write it: from White's side, `+1.3` or `#4`. */
    private fun number(score: Score, side: Side): String = when (val white = if (side == Side.WHITE) score else score.reversed) {
        // Nobody is ahead by minus nothing.
        is Score.Centipawns -> if (white.value in -4..4) "0.0" else String.format(Locale.ROOT, "%+.1f", white.value / 100.0)
        is Score.Mate -> "#${white.moves}"
    }

    /** "wins …", for the side that comes out ahead. Also reads a loss, as what the other side wins. */
    private fun wins(haul: Haul): String = gain(haul, R.string.coach_verb_wins)

    private fun gain(haul: Haul, @StringRes verb: Int): String = text(
        verb,
        when (val what = haul.what) {
            is Haul.What.Piece -> a(what.type)
            is Haul.What.PieceForPawns -> plural(R.plurals.coach_piece_for_pawns, what.pawns, a(what.type))
            is Haul.What.PieceAndPawns -> plural(R.plurals.coach_piece_and_pawns, what.pawns, a(what.type))
            is Haul.What.Pawns -> if (what.count == 1) a(PieceType.PAWN) else plural(R.plurals.coach_pawns, what.count)
            Haul.What.Exchange -> text(R.string.coach_exchange)
            is Haul.What.Promotion -> text(R.string.coach_new_piece, a(what.type))
            Haul.What.Mixed, Haul.What.Nothing -> plural(R.plurals.coach_material, abs(haul.points))
        },
    )

    private fun piece(position: Position, square: Square): String =
        position.pieceAt(square)?.let { the(it.type, square) } ?: square.toString()

    private fun the(type: PieceType, square: Square): String = text(
        when (type) {
            PieceType.PAWN -> R.string.coach_the_pawn
            PieceType.KNIGHT -> R.string.coach_the_knight
            PieceType.BISHOP -> R.string.coach_the_bishop
            PieceType.ROOK -> R.string.coach_the_rook
            PieceType.QUEEN -> R.string.coach_the_queen
            PieceType.KING -> R.string.coach_the_king
        },
        square,
    )

    private fun a(type: PieceType): String = text(
        when (type) {
            PieceType.PAWN -> R.string.coach_a_pawn
            PieceType.KNIGHT -> R.string.coach_a_knight
            PieceType.BISHOP -> R.string.coach_a_bishop
            PieceType.ROOK -> R.string.coach_a_rook
            PieceType.QUEEN, PieceType.KING -> R.string.coach_a_queen
        },
    )

    private fun name(side: Side) = text(if (side == Side.WHITE) R.string.coach_white else R.string.coach_black)

    internal fun san(position: Position, move: Move): String = notation.write(San.format(position, move))

    /** Numbered as on a score sheet: `12. Nf3 Nc6 13. Bb5`. */
    private fun variation(start: Position, moves: List<Move>): String = buildString {
        var position = start
        for ((index, move) in moves.withIndex()) {
            if (index > 0) append(' ')
            if (position.sideToMove == Side.WHITE) append("${position.fullmoveNumber}. ") else if (index == 0) append("${position.fullmoveNumber}… ")
            append(san(position, move))
            position = position.play(move)
        }
    }

    private fun list(items: List<String>): String = ListFormatter.getInstance(locale).format(items)
    private val locale: Locale get() = resources.configuration.locales[0]
    /** In Bengali such a text may begin with a square, and that is never E5. */
    private fun capitalised(text: String) = if (locale.language == "bn") text else text.replaceFirstChar { it.titlecase(locale) }
    internal fun text(@StringRes id: Int, vararg arguments: Any) = resources.getString(id, *arguments.map(::written).toTypedArray())
    private fun plural(id: Int, count: Int, vararg arguments: Any) =
        resources.getQuantityString(id, count, *(arguments.map(::written) + written(count)).toTypedArray())

    /** Numbers in the digits of the language, everything else as it is. */
    private fun written(argument: Any): String = if (argument is Int) "%d".format(locale, argument) else argument.toString()

    private companion object {
        const val MAX_LINE = 14
    }
}

@get:StringRes
private val Question.text: Int
    get() = when (this) {
        Question.IN_CHECK -> R.string.coach_ask_check
        Question.FIND_THE_WIN -> R.string.coach_ask_win
        Question.KING_IN_DANGER -> R.string.coach_ask_king
        Question.THREAT -> R.string.coach_ask_threat
        Question.TAKE_BACK -> R.string.coach_ask_take_back
        Question.CASTLE -> R.string.coach_ask_castle
        Question.DEVELOP -> R.string.coach_ask_develop
        Question.CENTRE -> R.string.coach_ask_centre
        Question.KING_ACTIVITY -> R.string.coach_ask_king_activity
        Question.PAWNS -> R.string.coach_ask_pawns
        Question.WORST_PIECE -> R.string.coach_ask_worst_piece
    }

@get:StringRes
private val Cause.question: Int
    get() = when (this) {
        Cause.ALLOWED_MATE -> R.string.coach_warn_allowed_mate
        Cause.MISSED_MATE -> R.string.coach_warn_missed_mate
        Cause.LEFT_LOOSE -> R.string.coach_warn_loose
        Cause.OVERLOOKED_THREAT -> R.string.coach_warn_threat
        Cause.ALLOWED_TACTIC -> R.string.coach_warn_allowed_tactic
        Cause.MISSED_TACTIC -> R.string.coach_warn_missed_tactic
        Cause.OPENING_CHOICE -> R.string.coach_warn_opening
        Cause.MIDDLEGAME_CHOICE -> R.string.coach_warn_middlegame
        Cause.ENDGAME_CHOICE -> R.string.coach_warn_endgame
    }

/** Names the pattern without saying where it is. */
@get:StringRes
private val Idea?.theme: Int
    get() = when (this) {
        is Idea.LoosePiece -> R.string.coach_theme_loose
        is Idea.Fork -> R.string.coach_theme_fork
        is Idea.Pin, is Idea.PinnedDefender -> R.string.coach_theme_pin
        is Idea.Skewer -> R.string.coach_theme_skewer
        is Idea.Discovery, is Idea.DoubleCheck -> R.string.coach_theme_discovery
        is Idea.RemovedDefender -> R.string.coach_theme_removed
        is Idea.TrappedPiece -> R.string.coach_theme_trapped
        is Idea.Promotion -> R.string.coach_theme_promotion
        is Idea.BackRankMate, is Idea.SmotheredMate, null -> R.string.coach_theme_material
    }

private val MoveFact.theme: Int?
    get() = when (this) {
        is MoveFact.Castles -> R.string.coach_theme_king_safety
        is MoveFact.TakesBack -> R.string.coach_theme_take_back
        is MoveFact.Rescues, is MoveFact.Protects -> R.string.coach_theme_safety
        is MoveFact.Attacks -> R.string.coach_theme_attack
        is MoveFact.Develops -> R.string.coach_theme_develop
        MoveFact.TakesCentre -> R.string.coach_theme_centre
        is MoveFact.OpenFile -> R.string.coach_theme_open_file
        is MoveFact.PushesPassedPawn -> R.string.coach_theme_passed_pawn
        MoveFact.ActivatesKing -> R.string.coach_theme_king
        is MoveFact.Takes -> R.string.coach_theme_trade
        MoveFact.GivesCheck -> null
    }

@get:StringRes
private val Quality.verdict: Int
    get() = when (this) {
        Quality.BEST -> R.string.coach_verdict_best
        Quality.GOOD -> R.string.coach_verdict_good
        Quality.INACCURACY -> R.string.coach_verdict_inaccuracy
        Quality.MISTAKE -> R.string.coach_verdict_mistake
        Quality.BLUNDER -> R.string.coach_verdict_blunder
    }

/** The mark chess books put after a move, or nothing for good moves. */
val Quality.glyph: String
    get() = when (this) {
        Quality.INACCURACY -> "?!"
        Quality.MISTAKE -> "?"
        Quality.BLUNDER -> "??"
        else -> ""
    }

@get:StringRes
val Quality.label: Int
    get() = when (this) {
        Quality.BEST -> R.string.coach_quality_best
        Quality.GOOD -> R.string.coach_quality_good
        Quality.INACCURACY -> R.string.coach_quality_inaccuracy
        Quality.MISTAKE -> R.string.coach_quality_mistake
        Quality.BLUNDER -> R.string.coach_quality_blunder
    }

@get:StringRes
val Cause.label: Int
    get() = when (this) {
        Cause.ALLOWED_MATE -> R.string.coach_cause_allowed_mate
        Cause.MISSED_MATE -> R.string.coach_cause_missed_mate
        Cause.LEFT_LOOSE -> R.string.coach_cause_loose
        Cause.OVERLOOKED_THREAT -> R.string.coach_cause_threat
        Cause.ALLOWED_TACTIC -> R.string.coach_cause_allowed_tactic
        Cause.MISSED_TACTIC -> R.string.coach_cause_missed_tactic
        Cause.OPENING_CHOICE -> R.string.coach_cause_opening
        Cause.MIDDLEGAME_CHOICE -> R.string.coach_cause_middlegame
        Cause.ENDGAME_CHOICE -> R.string.coach_cause_endgame
    }

/** One thing to do differently next time. */
@get:StringRes
val Cause.remedy: Int
    get() = when (this) {
        Cause.ALLOWED_MATE -> R.string.coach_remedy_allowed_mate
        Cause.MISSED_MATE -> R.string.coach_remedy_missed_mate
        Cause.LEFT_LOOSE -> R.string.coach_remedy_loose
        Cause.OVERLOOKED_THREAT -> R.string.coach_remedy_threat
        Cause.ALLOWED_TACTIC -> R.string.coach_remedy_allowed_tactic
        Cause.MISSED_TACTIC -> R.string.coach_remedy_missed_tactic
        Cause.OPENING_CHOICE -> R.string.coach_remedy_opening
        Cause.MIDDLEGAME_CHOICE -> R.string.coach_remedy_middlegame
        Cause.ENDGAME_CHOICE -> R.string.coach_remedy_endgame
    }

@get:StringRes
val Phase.label: Int
    get() = when (this) {
        Phase.OPENING -> R.string.coach_phase_opening
        Phase.MIDDLEGAME -> R.string.coach_phase_middlegame
        Phase.ENDGAME -> R.string.coach_phase_endgame
    }
