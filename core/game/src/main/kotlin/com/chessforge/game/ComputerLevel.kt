package com.chessforge.game

import com.chessforge.engine.EngineStrength
import com.chessforge.engine.SearchLimits

/**
 * Opponent strengths, weakest first.
 *
 * Stockfish's own limiter bottoms out at 1320 Elo, far above a beginner. The first levels therefore let
 * Stockfish evaluate many candidate moves at a shallow depth and then pick among them by chance, leaning
 * towards the better ones. The evaluations are real; only the choice is relaxed.
 */
enum class ComputerLevel(internal val play: Play) {
    LEVEL_1(Play.Sampled(depth = 1, temperature = 350.0, maxLoss = 1_500)),
    LEVEL_2(Play.Sampled(depth = 1, temperature = 220.0, maxLoss = 900)),
    LEVEL_3(Play.Sampled(depth = 1, temperature = 150.0, maxLoss = 600)),
    LEVEL_4(Play.Sampled(depth = 2, temperature = 115.0, maxLoss = 450)),
    LEVEL_5(limited(elo = 1400, depth = 2)),
    LEVEL_6(limited(elo = 1650, depth = 4)),
    LEVEL_7(limited(elo = 1900, depth = 5)),
    LEVEL_8(limited(elo = 2200, depth = 7)),
    LEVEL_9(limited(elo = 2600, depth = 9)),
    LEVEL_10(Play.Engine(EngineStrength.Full, SearchLimits(moveTimeMillis = 1_500)));

    val number: Int get() = ordinal + 1

    /** Stockfish's own calibrated rating for this level; null where no calibration exists. */
    val engineElo: Int? get() = ((play as? Play.Engine)?.strength as? EngineStrength.Limited)?.elo

    internal sealed interface Play {
        /** [temperature] and [maxLoss] are in centipawns: how readily, and how far, it strays from the best move. */
        data class Sampled(val depth: Int, val temperature: Double, val maxLoss: Int) : Play
        data class Engine(val strength: EngineStrength, val limits: SearchLimits) : Play
    }
}

/**
 * With its limiter on, Stockfish settles on a move at a depth that follows from the requested Elo (depth 8
 * for 2600) and ignores anything found later. [depth] stays one above that, since searching further would
 * only cost battery.
 */
private fun limited(elo: Int, depth: Int) =
    ComputerLevel.Play.Engine(EngineStrength.Limited(elo), SearchLimits(depth = depth, moveTimeMillis = 2_000))
