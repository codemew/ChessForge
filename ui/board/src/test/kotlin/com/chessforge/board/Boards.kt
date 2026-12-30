package com.chessforge.board

/** Every board one can choose, by name. */
internal val AllBoards: Map<String, BoardPalette> = with(BoardPalette) {
    mapOf(
        "boxwood" to Boxwood, "walnut" to Walnut, "rosewood" to Rosewood, "dune" to Dune, "tournament" to Tournament,
        "sage" to Sage, "ocean" to Ocean, "slate" to Slate, "heather" to Heather, "marble" to Marble,
        "midnight" to Midnight, "high contrast" to HighContrast, "royal" to Royal, "candy" to Candy,
        "granite" to Granite, "jade" to Jade, "porcelain" to Porcelain, "silver" to Silver, "gold" to Gold,
        "glass" to Glass, "frosted glass" to Frost,
    )
}
