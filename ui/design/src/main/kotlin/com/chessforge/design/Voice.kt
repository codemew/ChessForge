package com.chessforge.design

import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.rememberUpdatedState
import androidx.compose.runtime.saveable.Saver
import androidx.compose.runtime.saveable.rememberSaveable
import com.chessforge.sound.Call
import com.chessforge.sound.LocalSounds
import kotlinx.coroutines.delay

/** What a mood sounds like, if it does. He talks as long as his beak moves, which depends on how many [letters] there are to say. */
internal fun Mood.call(letters: Int): Call? = when (this) {
    Mood.WATCHING -> null
    Mood.THINKING -> Call.THINKING
    Mood.CURIOUS -> Call.CURIOUS
    Mood.SPEAKING -> if (letters < 60) Call.SAYING else if (letters < 125) Call.TELLING else Call.EXPLAINING
    Mood.POINTING -> Call.POINTING
    Mood.PLEASED -> Call.PLEASED
    Mood.DELIGHTED -> Call.DELIGHTED
    Mood.PROUD -> Call.PROUD
    Mood.LAUGHING -> Call.LAUGHING
    Mood.ALERT -> Call.ALERT
    Mood.SNEAKY -> Call.SNEAKY
    Mood.WORRIED -> Call.WORRIED
    Mood.WINCING -> Call.WINCING
    Mood.SHOCKED -> Call.SHOCKED
    Mood.SAD -> Call.SAD
    Mood.COMFORTING -> Call.COMFORTING
    Mood.CELEBRATING -> Call.CELEBRATING
    Mood.WAVING -> Call.WAVING
    Mood.SKEPTICAL -> Call.SKEPTICAL
    Mood.BREATHLESS -> Call.BREATHLESS
    Mood.RELIEVED -> Call.RELIEVED
    Mood.GLEEFUL -> Call.GLEEFUL
    Mood.YAWNING -> Call.YAWNING
    Mood.ASLEEP -> Call.ASLEEP
}

/** With these he begins to talk at once. A laugh belongs at the end. */
private val PLAIN = setOf(Mood.SPEAKING, Mood.LAUGHING, Mood.WATCHING)

/** Milliseconds from the beginning of one call to that of the next, at least. */
private const val BETWEEN_CALLS = 1_000L

/** What he has been heard about last, so that he does not say it again when the phone is turned or unfolded. */
class Heard(internal var last: Int?)

@Composable
fun rememberHeard(): Heard = rememberSaveable(saver = Saver({ listOfNotNull(it.last).toIntArray() }, { Heard(it.firstOrNull()) })) { Heard(null) }

/**
 * Lets Professor Hoot be heard with every mood he goes through on an [occasion], at the time when it shows in his face.
 *
 * @param occasion null if he has nothing to say.
 * @param acts as given to [Hoot]. If he thinks better of it before he opens his beak, that is what is heard.
 * @param letters how much he explains.
 * @param words what he says, asked when he begins. Null if he only hoots, as he also does where the player wants no words or the phone has no voice.
 * @param isBrief of what follows his first mood only strong feelings are heard.
 * @param isSerious he may smile at his own joke, but nobody should be laughed at who has just made a mistake.
 * @param wait milliseconds until he begins.
 */
@Composable
fun HootsVoice(
    occasion: Any?,
    acts: List<Mood>,
    letters: Int = 0,
    isBrief: Boolean = false,
    isSerious: Boolean = false,
    wait: Long = 500,
    heard: Heard = rememberHeard(),
    words: () -> String? = { null },
) {
    val sounds = LocalSounds.current
    val isCalm = isCalm()
    val shown by rememberUpdatedState(acts)
    val said by rememberUpdatedState(words)
    LaunchedEffect(occasion) {
        // After a silence even the same thing is news.
        val now = occasion?.hashCode()
        if (heard.last == now) return@LaunchedEffect
        heard.last = now
        if (now == null) return@LaunchedEffect
        var act = 0
        var passed = wait
        delay(wait)
        // A feeling comes before the words, and a joke is laughed at when it has been told.
        val talks = said()?.let { sounds.say(it, before = shown.firstOrNull()?.takeIf { mood -> mood !in PLAIN }?.call(letters), after = Call.LAUGHING.takeIf { Mood.LAUGHING in shown && !isSerious }) } == true
        if (talks) return@LaunchedEffect
        while (true) {
            val mood = shown.getOrNull(act) ?: break
            val isKept = act > 0 && isBrief && !mood.isStrong || isSerious && mood == Mood.LAUGHING
            if (!isKept) mood.call(letters)?.let(sounds::call)
            // Without animations his first expression is the only one.
            if (isCalm) break
            // Whoever begins late still finishes before going on.
            delay(((mood.lasting * 1000).toLong() - passed).coerceAtLeast(BETWEEN_CALLS))
            passed = 0
            act++
        }
    }
    DisposableEffect(sounds) { onDispose(sounds::hush) }
}

/** All [parts] there are as one text to be said, each a sentence of its own. */
fun sentences(vararg parts: String?): String = parts.filterNotNull().filter { it.isNotBlank() }.joinToString(" ") { if (it.last() in ENDS) it else "$it." }

/** With one of these a sentence is over. */
private const val ENDS = ".!?…:"
