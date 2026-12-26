package com.chessforge.opponent

import com.chessforge.analysis.Phase
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import java.io.DataInputStream
import java.io.DataOutputStream

/** When a move counts as the same one again, from the loosest sense to the strictest. */
internal enum class Situation(
    /** How many times something has to happen on top of what was expected before half of it is put down to habit. */
    val doubt: Double,
) {
    /** The same piece goes to the same square in the same phase of a game, as in a set-up played against everything. */
    PHASE(2.0),

    /** The same, after the same move of one's own, as in a plan. */
    PLAN(2.0),

    /** The same move answers the same move. */
    REPLY(2.0),

    /** The same move after the same two moves. */
    EXCHANGE(1.0),

    /** The same move in the same position, as in an opening somebody knows. */
    POSITION(0.5);

    /** A number for every move here, the same for whatever counts as the same move. */
    fun keys(choice: Choice): (Move) -> Long {
        val position = choice.position
        val kind = when (this) {
            PHASE -> Phase.of(position).ordinal.toLong()
            PLAN -> position.after(choice.own)
            REPLY -> position.after(choice.last)
            EXCHANGE -> position.after(choice.own) * 1_000 + position.after(choice.last)
            POSITION -> position.repetitionKey.fold(1125899906842597L) { hash, letter -> 31 * hash + letter.code }
        }
        val isLoose = this == PHASE || this == PLAN
        val side = position.sideToMove.ordinal
        return { move ->
            val piece = position.pieceAt(move.from)!!.type.ordinal
            (((kind * 2 + side) * 8 + piece) * 64 + if (isLoose) 0 else move.from.index) * 64 + move.to.index
        }
    }

    /** Which piece has just gone where. It may have been taken since. */
    private fun Position.after(move: Move?): Long = if (move == null) 999 else 64L * (pieceAt(move.to)?.type?.ordinal ?: 7) + move.to.index
}

/**
 * What somebody keeps doing beyond what their strength and leanings explain. For every kind of [Situation] it knows how many
 * times more often than expected a move was played, or less often. Each kind only corrects what the ones before still get wrong.
 */
internal class Habits private constructor(private val surplus: Map<Situation, Map<Long, Float>>) {

    /** Corrects [chances], which are in the order of [Choice.moves]. */
    fun applyTo(chances: DoubleArray, choice: Choice): DoubleArray {
        for ((situation, known) in surplus) correct(chances, choice.moves, situation.keys(choice), known)
        return chances
    }

    fun write(out: DataOutputStream) {
        for (situation in Situation.entries) {
            val known = surplus.getValue(situation)
            out.writeInt(known.size)
            for ((key, times) in known) {
                out.writeLong(key)
                out.writeFloat(times)
            }
        }
    }

    companion object {
        val NONE = Habits(emptyMap())

        fun read(from: DataInputStream) = Habits(Situation.entries.associateWith { buildMap { repeat(from.readInt()) { put(from.readLong(), from.readFloat()) } } })

        /** @param expected the chances of the moves of each of [choices] without any habits. */
        fun learn(choices: List<Choice>, expected: List<DoubleArray>): Habits {
            val chances = expected.map(DoubleArray::copyOf)
            return Habits(
                Situation.entries.associateWith { situation ->
                    val keys = choices.map(situation::keys)
                    val hoped = HashMap<Long, Double>()
                    val played = HashMap<Long, Int>()
                    for ((index, choice) in choices.withIndex()) {
                        choice.moves.forEachIndexed { place, move -> hoped.merge(keys[index](move), chances[index][place], Double::plus) }
                        played.merge(keys[index](choice.moves[choice.chosen]), 1, Int::plus)
                    }
                    val known = hoped.mapValues { (key, times) -> (((played[key] ?: 0) + situation.doubt) / (times + situation.doubt)).toFloat() }
                        // What happens about as often as expected needs no remembering. This leaves a third, which does as well.
                        .filterValues { it !in 0.85f..1.03f }
                    for ((index, choice) in choices.withIndex()) correct(chances[index], choice.moves, keys[index], known)
                    known
                },
            )
        }

        private fun correct(chances: DoubleArray, moves: List<Move>, key: (Move) -> Long, known: Map<Long, Float>) {
            if (known.isEmpty()) return
            for (index in chances.indices) known[key(moves[index])]?.let { chances[index] *= it.toDouble() }
            chances.normalise()
        }
    }
}
