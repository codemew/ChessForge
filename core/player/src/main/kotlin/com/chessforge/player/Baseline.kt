package com.chessforge.player

/**
 * What is usual at each strength, measured in 448 rated Lichess games of ten minutes and more between players of
 * about the same rating. How, and how well it holds up on other games: `docs/PLAYER_MODEL.md`.
 */
internal object Baseline {
    private val norms = mapOf(
        Measure.OVERALL to Norm(-1.66, -0.34, 1.56),
        Measure.OPENING to Norm(-1.37, -0.49, 1.39),
        Measure.TACTICS to Norm(-0.47, -0.16, 1.10),
        Measure.DEFENCE to Norm(-1.55, -0.40, 1.28),
        Measure.FORESIGHT to Norm(-2.31, -0.33, 1.15),
        Measure.ENDGAME to Norm(-1.09, -0.19, 1.89),
        Measure.EARLY_QUEEN to Norm(-1.79, -0.26, 1.00),
        Measure.KING_IN_CENTRE to Norm(-0.23, -0.38, 1.00),
        Measure.EDGE_PAWNS to Norm(-2.84, 0.11, 1.00),
        Measure.KING_SHIELD to Norm(-2.63, 0.07, 1.18),
        Measure.TRADES to Norm(-0.97, -0.12, 1.53),
        Measure.HASTY_CHECK to Norm(-3.30, -0.27, 1.14),
        Measure.LETS_WIN_SLIP to Norm(0.08, -0.43, 1.00),
        Measure.SECOND_MISTAKE to Norm(-0.92, -0.28, 1.00),
        Measure.QUICK_MISTAKE to Norm(-1.67, -0.28, 1.44),
    )

    fun norm(measure: Measure): Norm = norms.getValue(measure)
}
