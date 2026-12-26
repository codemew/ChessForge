package com.chessforge.player

/**
 * Something that can be counted about a player. Each has occasions, decided by the position alone, and on
 * each occasion it happens or it does not. [readGame] defines both.
 *
 * Quiet middlegame decisions are left out on purpose: in rated games they go wrong equally often at 800 and at
 * 2200, so counting them says nothing about anybody. See `docs/PLAYER_MODEL.md`.
 *
 * Stored by name: renaming one means reading all games again, see [READING_VERSION].
 */
enum class Measure(val kind: Kind) {
    // What a skill counts is always the failure, so less is better.

    /** Any decision in a game that is still open; happens when the move is a mistake. */
    OVERALL(Kind.SKILL),
    OPENING(Kind.SKILL),

    /** There was something to win, and only one move won it. */
    TACTICS(Kind.SKILL),

    /** The opponent already threatened something; happens when it is lost. */
    DEFENCE(Kind.SKILL),

    /** Nothing was threatened; happens when the move itself lets the opponent win something. */
    FORESIGHT(Kind.SKILL),

    ENDGAME(Kind.SKILL),

    /** The queen comes out before two knights or bishops have. */
    EARLY_QUEEN(Kind.HABIT),

    /** Twelve moves without castling. */
    KING_IN_CENTRE(Kind.HABIT),

    /** Moves a pawn on the edge of the board in the opening, although nothing calls for it. */
    EDGE_PAWNS(Kind.HABIT),

    /** Moves a pawn from in front of the castled king while the queens are on. */
    KING_SHIELD(Kind.HABIT),

    /** Takes when a piece could be traded evenly. */
    TRADES(Kind.HABIT),

    /** Gives a check that helps the opponent more. */
    HASTY_CHECK(Kind.HABIT),

    /** Lets a winning position turn into a worse one. */
    LETS_WIN_SLIP(Kind.HABIT),

    /** Makes another mistake straight after one. */
    SECOND_MISTAKE(Kind.HABIT),

    /** A mistake after less than [QUICK_MILLIS] of thought. */
    QUICK_MISTAKE(Kind.HABIT),

    /** Of two moves that are equally good, one of them a capture or a check, takes the forcing one. */
    SHARP_CHOICE(Kind.HABIT),

    /** A piece goes over the middle of the board while three others still wait at home. */
    EARLY_ATTACK(Kind.HABIT),

    /** Moves a piece backwards although nothing threatens it. Strong players do it more often than others, so it is no fault. */
    RETREAT(Kind.HABIT),

    // How decisions go in different kinds of positions. As with skills, what counts is what goes wrong.

    /** Hardly any pawns in the middle. */
    IN_OPEN(Kind.TERRAIN),

    /** The pawns in the middle block each other. */
    IN_CLOSED(Kind.TERRAIN),

    /** The kings live on opposite wings, with queens about. */
    KINGS_APART(Kind.TERRAIN),

    /** The queens are gone, and the endgame has not begun. */
    WITHOUT_QUEENS(Kind.TERRAIN),

    // What kinds of positions the player's games lead to by move [SETTLED].
    GETS_OPEN(Kind.TASTE),
    GETS_CLOSED(Kind.TASTE),
    GETS_KINGS_APART(Kind.TASTE),
    GETS_WITHOUT_QUEENS(Kind.TASTE);

    enum class Kind { SKILL, HABIT, TERRAIN, TASTE }

    /** Whether doing it more than others is something to get rid of, rather than a matter of taste. */
    val isBad: Boolean get() = kind == Kind.HABIT && this != TRADES && this != SHARP_CHOICE && this != RETREAT

    val isOncePerGame: Boolean get() = this == EARLY_QUEEN || this == KING_IN_CENTRE || this == LETS_WIN_SLIP || kind == Kind.TASTE

    companion object {
        const val QUICK_MILLIS = 5_000L

        /** By this move a game has found its character. */
        const val SETTLED = 15
        val skills: List<Measure> = entries.filter { it.kind == Kind.SKILL && it != OVERALL }
        val habits: List<Measure> = entries.filter { it.kind == Kind.HABIT }
        val terrains: List<Measure> = entries.filter { it.kind == Kind.TERRAIN }
        val tastes: List<Measure> = entries.filter { it.kind == Kind.TASTE }
    }
}

/** Raise whenever [readGame] would read a game differently, so that stored games are read again. */
const val READING_VERSION = 2

/** One occasion for a [measure], at the player's move number [ply] of the game. */
data class Observation(val ply: Int, val measure: Measure, val happened: Boolean)
