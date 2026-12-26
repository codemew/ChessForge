package com.chessforge.player

/**
 * What is usual at each strength, measured in 546 rated Lichess games of ten minutes and more between players of
 * about the same rating. How, and how well it holds up on other games: `docs/PLAYER_MODEL.md`.
 */
internal object Baseline {
    private val norms = mapOf(
        Measure.OVERALL to Norm(-1.63, -0.35, 1.53),
        Measure.OPENING to Norm(-1.38, -0.49, 1.42),
        Measure.TACTICS to Norm(-0.42, -0.15, 1.10),
        Measure.DEFENCE to Norm(-1.53, -0.39, 1.29),
        Measure.FORESIGHT to Norm(-2.30, -0.33, 1.16),
        Measure.ENDGAME to Norm(-1.05, -0.23, 1.86),
        Measure.EARLY_QUEEN to Norm(-1.85, -0.31, 1.00),
        Measure.KING_IN_CENTRE to Norm(-0.25, -0.43, 1.00),
        Measure.EDGE_PAWNS to Norm(-2.87, 0.13, 1.00),
        Measure.KING_SHIELD to Norm(-2.58, -0.03, 1.10),
        Measure.TRADES to Norm(-0.94, -0.12, 1.50),
        Measure.HASTY_CHECK to Norm(-3.31, -0.24, 1.09),
        Measure.LETS_WIN_SLIP to Norm(0.10, -0.44, 1.00),
        Measure.SECOND_MISTAKE to Norm(-0.87, -0.27, 1.00),
        Measure.QUICK_MISTAKE to Norm(-1.64, -0.31, 1.41),
        Measure.SHARP_CHOICE to Norm(0.88, -0.15, 1.03),
        Measure.EARLY_ATTACK to Norm(-3.11, -0.10, 1.00),
        Measure.RETREAT to Norm(-1.98, 0.24, 1.00),
        Measure.IN_OPEN to Norm(-0.43, -0.35, 1.31),
        Measure.IN_CLOSED to Norm(-0.35, -0.18, 1.12),
        Measure.KINGS_APART to Norm(-0.20, -0.21, 1.14),
        Measure.WITHOUT_QUEENS to Norm(-0.72, -0.19, 1.35),
        Measure.GETS_OPEN to Norm(-1.38, -0.18, 1.00),
        Measure.GETS_CLOSED to Norm(-2.80, 0.36, 1.00),
        Measure.GETS_KINGS_APART to Norm(-2.54, 0.18, 1.00),
        Measure.GETS_WITHOUT_QUEENS to Norm(-2.04, -0.09, 1.00),
    )

    fun norm(measure: Measure): Norm = norms.getValue(measure)
}
