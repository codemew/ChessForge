package com.chessforge.game

import com.chessforge.chess.Pgn
import com.chessforge.chess.Side

/** How two people share one screen. */
enum class Seating {
    /** The board stays put; either player may flip it by hand. */
    FIXED,

    /** The board turns so that the side to move is always at the bottom. */
    TURNS,

    /** The device lies between the players, and Black's pieces and controls face the far side. */
    FACE_TO_FACE,
}

/** How much the coach says while a game against the computer is being played. */
enum class Coaching {
    /** Nothing until the game is over. */
    OFF,

    /** Only when asked. */
    HINTS,

    /** Also speaks up when a move is a mistake. */
    MISTAKES,

    /** Also has a word now and then: about openings, traps, plans and good finds. Never which move to play. */
    LIVELY,

    /** Has something to think about for every move, and speaks up about small slips. */
    EVERYTHING,
}

sealed interface GameMode {
    /** The side whose moves say something about the player. Between two people on one device that is nobody. */
    val ownSide: Side?
        get() = when (this) {
            is VersusComputer -> humanSide
            is Imported -> side
            is TwoPlayers -> null
        }

    /** Null for a game without clocks. */
    val timeControl: TimeControl? get() = null

    /** Whether the engine may look at the game once it is over. Two people keep theirs to themselves. */
    val isReviewable: Boolean get() = this !is TwoPlayers

    /** The same game once more. An opening that was taught has been seen. */
    fun again(): GameMode = if (this is VersusComputer) copy(lesson = null) else this

    data class VersusComputer(
        val humanSide: Side,
        val level: ComputerLevel,
        /** Training games allow moves to be taken back; serious games do not. */
        val takebacksAllowed: Boolean,
        /** Only for training games: a warning is no use when the move cannot be taken back. */
        val coaching: Coaching = Coaching.OFF,
        /** The opening the coach teaches in this game, while both sides play along; see `OpeningGuide.id`. */
        val lesson: String? = null,
        val style: Style = Style.UNIVERSAL,
        /** The opening the computer heads for, whoever plays it; see `OpeningGuide.id`. The player is free to avoid it. */
        val opening: String? = null,
        override val timeControl: TimeControl? = null,
    ) : GameMode {
        init {
            require(takebacksAllowed || coaching == Coaching.OFF && lesson == null) { "A serious game has no coach" }
            require(timeControl == null || !takebacksAllowed) { "Time that has been spent cannot be given back" }
        }
    }

    /**
     * A game from somewhere else. One from a file is over, whether or not its record says how. One that [isRecorded] is written down
     * move by move while it is played on a real board; until it is over, nothing may help with it.
     */
    data class Imported(
        val whiteName: String,
        val blackName: String,
        /** Which of the two is the player, or null if neither is. */
        val side: Side?,
        /** What the player calls a game they have written down themselves. Null for a game from a file. */
        val title: String? = null,
    ) : GameMode {
        val isRecorded: Boolean get() = title != null
    }

    /** Deliberately has no engine-related settings: nothing here can produce advice. */
    data class TwoPlayers(
        val whiteName: String,
        val blackName: String,
        val seating: Seating,
        override val timeControl: TimeControl? = null,
    ) : GameMode
}

/** A game together with its identity and setup; the unit that is stored and listed. */
data class GameRecord(
    val id: String,
    val mode: GameMode,
    val game: Game,
    val startedAtMillis: Long,
    val updatedAtMillis: Long,
    /** Time already spent on the next move, if the game was left in the middle of a turn. */
    val turnMillis: Long = 0,
) {
    fun nameOf(side: Side, you: String, computer: String): String = when (mode) {
        is GameMode.VersusComputer -> if (side == mode.humanSide) you else computer
        is GameMode.TwoPlayers -> if (side == Side.WHITE) mode.whiteName else mode.blackName
        is GameMode.Imported -> (if (side == Side.WHITE) mode.whiteName else mode.blackName).ifBlank { if (side == mode.side) you else "?" }
    }

    /** [date] uses the PGN form `YYYY.MM.DD`. */
    fun toPgn(date: String, you: String = "Player", computer: String = "Stockfish"): String {
        val computerName = when ((mode as? GameMode.VersusComputer)?.style) {
            null -> computer
            Style.UNIVERSAL -> "$computer (level ${mode.level.number})"
            Style.TWIN -> "$computer (twin)"
            else -> "$computer (level ${mode.level.number}, ${mode.style.name.lowercase()})"
        }
        val result = game.result
        val tags = buildList {
            add(
                "Event" to when (mode) {
                    is GameMode.VersusComputer -> "ChessForge training game"
                    is GameMode.TwoPlayers -> "ChessForge two-player game"
                    is GameMode.Imported -> mode.title?.ifBlank { null } ?: "?"
                },
            )
            add("Site" to "?")
            add("Date" to date)
            add("Round" to "-")
            add("White" to nameOf(Side.WHITE, you, computerName))
            add("Black" to nameOf(Side.BLACK, you, computerName))
            add("Result" to (result?.score ?: "*"))
            mode.timeControl?.let { add("TimeControl" to "${it.minutes * 60}+${it.increment}") }
            result?.takeIf { it.isTold }?.let { add("Termination" to it.reason.name.lowercase().replace('_', ' ')) }
        }
        return Pgn.write(tags, game.start, game.moves, result?.score ?: "*")
    }
}

/** What is to be known about a game that was written down, apart from its moves. */
data class GameDetails(
    val title: String,
    val whiteName: String,
    val blackName: String,
    /** Which of the two is the player, or null if neither is. */
    val side: Side?,
    val playedAtMillis: Long,
    /** Null while it goes on. A mate on the board counts more than what is said here. */
    val result: GameResult?,
)
