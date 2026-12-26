package com.chessforge.coach

import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.produceState
import androidx.compose.runtime.staticCompositionLocalOf
import com.chessforge.chess.Position
import kotlin.coroutines.cancellation.CancellationException
import kotlinx.coroutines.withTimeoutOrNull

/**
 * Someone who can say the coach's findings in more natural words, for example a language model on the device or behind a
 * server of our own. The app never needs one: the coach's own words are always there, and stay if anything goes wrong.
 *
 * Whoever implements this must not hold a key to somebody else's service in the app.
 */
interface Storyteller {
    /** The same in other words, or null if nothing better comes to mind. */
    suspend fun retell(findings: Findings): String?
}

/** All that a storyteller gets to know: no name, no journal, no other game. It is also all that it may talk about. */
data class Findings(val position: String, val sentences: List<String>)

/** Null as long as there is none, which is how the app is delivered. */
val LocalStoryteller = staticCompositionLocalOf<Storyteller?> { null }

/** [remark], and as soon as there is one a retelling of it that has been checked. */
@Composable
fun retold(remark: Remark?, position: Position): Remark? {
    val storyteller = LocalStoryteller.current
    if (storyteller == null || remark == null) return remark
    val words by produceState<String?>(null, storyteller, remark, position) { value = storyteller.tell(Findings(position.fen, remark.paragraphs)) }
    return words?.let { remark.copy(groups = listOf(listOf(it))) } ?: remark
}

/** What the storyteller makes of it, if it is quick enough and true to what was found. */
internal suspend fun Storyteller.tell(findings: Findings): String? = try {
    withTimeoutOrNull(PATIENCE_MILLIS) { retell(findings) }?.trim()?.takeIf { isFaithful(it, findings.sentences) }
} catch (e: CancellationException) {
    throw e
} catch (_: Exception) {
    null
}

/**
 * Whether [retelling] claims nothing that is not in [original]: no other move, square or number, and no other chess word
 * that says what a move does or how the game stands. It is strict on purpose. A good retelling that is turned down costs
 * nothing, and an invented one would cost trust.
 */
internal fun isFaithful(retelling: String, original: List<String>): Boolean {
    val source = original.joinToString(" ")
    if (retelling.isBlank() || retelling.length > maxOf(MOST_LETTERS, source.length * 3 / 2) || LINK.containsMatchIn(retelling)) return false
    fun mentions(pattern: Regex, text: String) = pattern.findAll(text).map { it.value.trimEnd('+', '#', '!', '?', '.') }.toSet()
    if (!mentions(MOVE, source).let { known -> mentions(MOVE, retelling).all { it in known } }) return false
    // The numbers of the moves count nothing.
    if (!mentions(NUMBER, COUNTING.replace(source, " ")).let { known -> mentions(NUMBER, COUNTING.replace(retelling, " ")).all { it in known } }) return false
    val known = claims(source)
    return claims(retelling).all { it in known }
}

private fun claims(text: String): Set<Int> {
    val words = text.lowercase().split(Regex("[^a-z]+"))
    return CLAIMS.indices.filterTo(mutableSetOf()) { index -> words.any { word -> CLAIMS[index].any(word::startsWith) } }
}

/** Beginnings of words that claim something about a position. Those in one group mean the same. */
private val CLAIMS = listOf(
    listOf("fork", "double attack"), listOf("pin", "pins", "pinned"), listOf("skewer"), listOf("discover"), listOf("mate", "mating", "checkmat"), listOf("stalemat"),
    listOf("win", "won"), listOf("los", "lost"), listOf("draw", "drawn"), listOf("equal", "even", "balanced", "level"), listOf("better", "stronger", "superior", "ahead"),
    listOf("worse", "weaker", "inferior", "behind"), listOf("trap"), listOf("sacrific", "gambit"), listOf("promot"), listOf("threat", "threaten"), listOf("attack"), listOf("protect", "defend", "guard"),
    listOf("castl"), listOf("passed"), listOf("isolat", "lonely"), listOf("doubled"), listOf("zugzwang"), listOf("best"), listOf("blunder", "mistake"), listOf("brilliant"),
    listOf("king"), listOf("queen"), listOf("rook"), listOf("bishop"), listOf("knight"), listOf("pawn"), listOf("white"), listOf("black"),
)

/** Moves and squares in the usual notation. */
private val MOVE = Regex("""\bO-O(?:-O)?[+#]?|\b[KQRBN]?[a-h]?[1-8]?x?[a-h][1-8](?:=[QRBN])?[+#]?""")
private val NUMBER = Regex("""(?<![a-hA-Z\d])[+−-]?\d+(?:[.,]\d+)?%?""")
private val COUNTING = Regex("""\b\d+\.(?:\.\.)?\s*(?=[KQRBNOa-h])""")
private val LINK = Regex("""https?:|www\.|[<>{}]""")
private const val MOST_LETTERS = 160
private const val PATIENCE_MILLIS = 4_000L
