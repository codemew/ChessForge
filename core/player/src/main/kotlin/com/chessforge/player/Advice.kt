package com.chessforge.player

/** Something that would help the player now, with the numbers that speak for it. */
sealed interface Advice {
    /** Too much of what was learned is gone a week later: revise before learning more. */
    data class Revise(val kept: Count) : Advice

    /** Certain, and wrong too often. */
    data class LookTwice(val certain: Count) : Advice

    /** Guesses that are nearly always right. */
    data class TrustYourself(val guesses: Count) : Advice

    /** Many moves were made after a hint. [helped] counts all moves, and those with help. */
    data class LessHelp(val helped: Count) : Advice

    /** Mistakes after a few seconds of thought, more than usual. */
    data class SlowDown(val habit: Habit) : Advice

    /** What the other side will answer is seldom foreseen. */
    data class LookAhead(val foreseen: Count) : Advice

    /** The skill that lags behind the others. */
    data class Strengthen(val skill: Skill) : Advice
}

/**
 * What would help most, the most pressing first. Each of them needs enough evidence, so there may be none.
 *
 * @param kept see [Diary.kept].
 */
fun advise(player: PlayerModel, tries: List<Try>, kept: Count): List<Advice> = buildList {
    val counts = calibration(tries.takeLast(RECENT_TRIES))
    if (kept.occasions >= ENOUGH && kept.share < 0.6) add(Advice.Revise(kept))
    val moves = Count(player.decisions + player.helpedMoves, player.helpedMoves)
    if (moves.occasions >= 4 * ENOUGH && moves.share > 0.25) add(Advice.LessHelp(moves))
    player.habits.firstOrNull { it.measure == Measure.QUICK_MISTAKE && it.isMore }?.let { add(Advice.SlowDown(it)) }
    player.weakest?.let { add(Advice.Strengthen(it)) }
    counts[Confidence.CERTAIN]?.takeIf { it.occasions >= ENOUGH && it.share < 0.7 }?.let { add(Advice.LookTwice(it)) }
    accuracy(tries) { it.topic == Topic.PREDICTION }?.takeIf { it.occasions >= ENOUGH && it.share < 0.5 }?.let { add(Advice.LookAhead(it)) }
    counts[Confidence.GUESSING]?.takeIf { it.occasions >= ENOUGH && it.share > 0.6 }?.let { add(Advice.TrustYourself(it)) }
}

private const val ENOUGH = 10

/** Judgement can be trained, so only the latest answers count. */
private const val RECENT_TRIES = 200
