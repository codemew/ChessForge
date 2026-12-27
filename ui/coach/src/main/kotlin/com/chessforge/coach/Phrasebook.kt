package com.chessforge.coach

import android.content.res.Resources
import androidx.annotation.ArrayRes
import kotlin.random.Random

/**
 * Picks the professor's words so that he says nothing twice before he has said everything else there is for the same occasion.
 * Keep one for every game. The [seed] makes the order another one in the next game.
 */
class Phrasebook(private val seed: Int) {

    /** The sentences of one list: what each turn got, and what is left of this round. */
    private class Deck(val random: Random) {
        val given = HashMap<Int, Int>()
        val left = ArrayDeque<Int>()
        var last = -1
    }

    private val decks = HashMap<Int, Deck>()

    /** The same [turn] always gets the same words, however often it is asked for. */
    fun pick(resources: Resources, @ArrayRes list: Int, turn: Int): String {
        val sentences = resources.getStringArray(list)
        return sentences[place(list, sentences.size, turn)]
    }

    internal fun place(list: Int, size: Int, turn: Int): Int = synchronized(decks) {
        val deck = decks.getOrPut(list) { Deck(Random(seed * 31 + list)) }
        deck.given.getOrPut(turn) {
            if (deck.left.isEmpty()) {
                deck.left += (0 until size).shuffled(deck.random)
                // Nor the last one of a round again as the first of the next.
                if (size > 1 && deck.left.first() == deck.last) deck.left += deck.left.removeFirst()
            }
            deck.left.removeFirst().also { deck.last = it }
        }
    }
}
