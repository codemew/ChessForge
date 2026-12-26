package com.chessforge.opponent

import com.chessforge.analysis.Phase
import com.chessforge.engine.ChessEngine
import com.chessforge.game.ComputerDecision
import com.chessforge.game.Game
import java.io.ByteArrayInputStream
import java.io.ByteArrayOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import kotlin.math.pow
import kotlin.random.Random

/**
 * Plays like the person whose games it has learned from: as well and as badly, with the same leanings and the same habits.
 *
 * It does not copy a style on top of a level. For every legal move it works out how likely this person is to play it, from
 * three things: how people of their strength choose ([Usual]), what counts more or less for them than for others
 * ([leanings]), and what they keep doing in the same situation ([Habits]). Then it draws one of the moves by these chances.
 *
 * @property rating the strength at which their moves are the likeliest, on the scale of Lichess.
 * @property games it has learned from, and [moves] in them.
 * @property agreement how often it would have made the very same move in the latest games, had it only known those before.
 */
class Twin internal constructor(
    val rating: Int,
    val games: Int,
    val moves: Int,
    val agreement: Double,
    private val leanings: DoubleArray,
    private val habits: Habits,
) {
    private val weights = Phase.entries.associateWith { phase -> Usual.weights(rating, phase).also { for (k in it.indices) it[k] += leanings[k] } }

    /** How likely each move of [choice] is, in their order. */
    internal fun chances(choice: Choice, lesson: Lesson = Lesson(choice)): DoubleArray =
        habits.applyTo(chances(lesson.cues, weights.getValue(lesson.phase)), choice)

    /** Does what the player might do here: every move is as likely as they are to play it. */
    suspend fun decide(engine: ChessEngine, game: Game, random: Random): ComputerDecision {
        val moves = game.moves
        val look = Look.at(engine, game.start, moves, game.position)
        // Whether to claim a draw is a matter of who stands better, not of taste.
        if (game.claimableDraw != null && (0..<look.size).maxOf(look::deeper) <= 0.5) return ComputerDecision.ClaimDraw
        val choice = Choice(game.position, look, moves.lastOrNull(), moves.getOrNull(moves.size - 2), chosen = -1)
        val chances = draw(chances(choice))
        var rest = random.nextDouble()
        val chosen = chances.indices.firstOrNull { rest -= chances[it]; rest <= 0 } ?: chances.indices.maxBy(chances::get)
        return ComputerDecision.Play(choice.moves[chosen])
    }

    /**
     * The chances by which a move is drawn. For strong players the unlikely moves are a little less likely than [chances] says:
     * they see things wrong with them that a short look misses. Without this their Twins would err more than they do.
     */
    internal fun draw(chances: DoubleArray): DoubleArray {
        val care = 1 + MOST_CARE * ((rating - CARE_FROM) / (CARE_UNTIL - CARE_FROM)).coerceIn(0.0, 1.0)
        return DoubleArray(chances.size) { chances[it].pow(care) }.normalise()
    }

    fun encode(): ByteArray = ByteArrayOutputStream().also { bytes ->
        DataOutputStream(bytes).use { out ->
            out.writeInt(rating)
            out.writeInt(games)
            out.writeInt(moves)
            out.writeDouble(agreement)
            leanings.forEach(out::writeDouble)
            habits.write(out)
        }
    }.toByteArray()

    companion object {
        /** Changes whenever the same games would teach something else. */
        const val VERSION = 1

        /** The latest games, because people change. */
        const val GAMES = 60

        /** Below this it plays like anybody of that strength; `docs/PLAYER_MODEL.md` has the measurements. */
        const val GAMES_NEEDED = 10
        const val MOVES_NEEDED = 250

        /** Null if [bytes] are not what [encode] makes. */
        fun decode(bytes: ByteArray): Twin? = try {
            DataInputStream(ByteArrayInputStream(bytes)).use { from ->
                Twin(from.readInt(), from.readInt(), from.readInt(), from.readDouble(), DoubleArray(Cue.entries.size) { from.readDouble() }, Habits.read(from))
            }
        } catch (_: IOException) {
            null
        }

        /** Learns from what somebody chose in each of their [games], oldest first. Takes a few seconds. */
        fun learn(games: List<List<Choice>>): Twin = learnFrom(games.map { choices -> choices.map { it to Lesson(it) } })

        internal fun learnFrom(known: List<List<Pair<Choice, Lesson>>>): Twin {
            // How good it is can only be told from games it has not learned from.
            val tested = (known.size / TESTED).coerceAtLeast(1)
            val before = of(known.dropLast(tested), 0.0)
            val agreement = known.takeLast(tested).flatten().map { (choice, lesson) -> before.draw(before.chances(choice, lesson))[choice.chosen] }.average()
            return of(known, if (agreement.isNaN()) 0.0 else agreement)
        }

        private fun of(games: List<List<Pair<Choice, Lesson>>>, agreement: Double): Twin {
            val known = games.flatten()
            val lessons = known.map { it.second }
            val rating = ratingOf(lessons)
            val leanings = leanings(lessons, rating)
            fun twin(habits: Habits) = Twin(rating, games.count { it.isNotEmpty() }, known.size, agreement, leanings, habits)
            val plain = twin(Habits.NONE)
            return twin(Habits.learn(known.map { it.first }, known.map { (choice, lesson) -> plain.chances(choice, lesson) }))
        }

        /** With this, people of every strength and their Twins give away about the same when Stockfish looks properly; see `docs/PLAYER_MODEL.md`. */
        private const val MOST_CARE = 0.15
        private const val CARE_FROM = 1_200.0
        private const val CARE_UNTIL = 1_700.0

        /** Every so many games, one is kept to test with. */
        private const val TESTED = 5
    }
}
