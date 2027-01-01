package com.chessforge.data

import androidx.room.ColumnInfo
import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.chessforge.chess.Fen
import com.chessforge.chess.Move
import com.chessforge.chess.Position
import com.chessforge.chess.Side
import com.chessforge.game.Coaching
import com.chessforge.game.ComputerLevel
import com.chessforge.game.EndReason
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import com.chessforge.game.GameResult
import com.chessforge.game.Seating
import com.chessforge.game.Style
import com.chessforge.game.TimeControl

/**
 * One stored game. The moves are the truth; [currentFen], [plyCount] and [isOver] repeat what they imply
 * so that lists can be shown without replaying every game.
 */
@Entity(tableName = "games", indices = [Index("updated_at")])
internal data class GameEntity(
    @PrimaryKey val id: String,
    /** Whose moves are the player's own. Null in a two-player game, and in an imported game of others. */
    @ColumnInfo(name = "human_side") val humanSide: Side?,
    /** Only in a game against the computer. */
    val level: ComputerLevel?,
    @ColumnInfo(name = "takebacks_allowed") val takebacksAllowed: Boolean?,
    /** Null in a two-player game and in games from before there was a coach. */
    val coaching: Coaching?,
    /** The opening being taught in this game, or null. */
    val lesson: String?,
    /** Null in a two-player game and in games from before there were styles. */
    val style: Style?,
    /** The opening the computer heads for, or null. */
    val opening: String?,
    /** Only in a game that was written down: what the player calls it. */
    val title: String?,
    /** Null in a computer game. */
    @ColumnInfo(name = "white_name") val whiteName: String?,
    @ColumnInfo(name = "black_name") val blackName: String?,
    /** Only in a game between two people on this device. */
    val seating: Seating?,
    /** Null in a game without clocks. */
    @ColumnInfo(name = "clock_minutes") val clockMinutes: Int?,
    @ColumnInfo(name = "clock_increment") val clockIncrement: Int?,
    @ColumnInfo(name = "turn_millis", defaultValue = "0") val turnMillis: Long,
    @ColumnInfo(name = "start_fen") val startFen: String,
    /** Space-separated UCI moves. */
    val moves: String,
    /** Milliseconds for each of [moves] and then each of [undone], with `-` where not measured. */
    @ColumnInfo(name = "think_times") val thinkTimes: String,
    /** Moves taken back that can still be redone, next one first. */
    val undone: String,
    val winner: Side?,
    @ColumnInfo(name = "end_reason") val endReason: EndReason?,
    @ColumnInfo(name = "started_at") val startedAt: Long,
    @ColumnInfo(name = "updated_at") val updatedAt: Long,
    @ColumnInfo(name = "current_fen") val currentFen: String,
    @ColumnInfo(name = "ply_count") val plyCount: Int,
    @ColumnInfo(name = "is_over") val isOver: Boolean,
)

/** What it takes to know how a finished game began and ended. */
internal data class PlayedMoves(val moves: String, val winner: Side?, @ColumnInfo(name = "end_reason") val endReason: EndReason)

/** The game after its first [plies] moves, with the result it had in the end. Null if it is damaged. */
internal fun PlayedMoves.beginning(plies: Int): Game? = try {
    val first = words(moves).take(plies).map(Move::parseUci)
    Game.restore(Position.START, first, List(first.size) { null }, emptyList(), GameResult(winner, endReason))
} catch (_: IllegalArgumentException) {
    null
}

internal fun GameRecord.toEntity(): GameEntity {
    val computer = mode as? GameMode.VersusComputer
    val local = mode as? GameMode.TwoPlayers
    val imported = mode as? GameMode.Imported
    return GameEntity(
        id = id,
        humanSide = mode.ownSide,
        level = computer?.level,
        takebacksAllowed = computer?.takebacksAllowed,
        coaching = computer?.coaching,
        lesson = computer?.lesson,
        style = computer?.style,
        opening = computer?.opening,
        title = imported?.title,
        whiteName = local?.whiteName ?: imported?.whiteName,
        blackName = local?.blackName ?: imported?.blackName,
        seating = local?.seating,
        clockMinutes = mode.timeControl?.minutes,
        clockIncrement = mode.timeControl?.increment,
        turnMillis = turnMillis,
        startFen = game.start.fen,
        moves = game.moves.joinToString(" "),
        thinkTimes = (game.plies + game.undone).joinToString(" ") { it.thinkTimeMillis?.toString() ?: "-" },
        undone = game.undone.joinToString(" ") { it.move.uci },
        winner = game.result?.winner,
        endReason = game.result?.reason,
        startedAt = startedAtMillis,
        updatedAt = updatedAtMillis,
        currentFen = game.position.fen,
        plyCount = game.plies.size,
        isOver = game.isOver,
    )
}

/** @throws IllegalArgumentException if the stored game does not replay. */
internal fun GameEntity.toRecord(): GameRecord = GameRecord(
    id = id,
    mode = mode(),
    game = Game.restore(
        start = Fen.parse(startFen),
        moves = words(moves).map(Move::parseUci),
        thinkTimes = words(thinkTimes).map { it.toLongOrNull() },
        undone = words(undone).map(Move::parseUci),
        result = result(),
    ),
    startedAtMillis = startedAt,
    updatedAtMillis = updatedAt,
    turnMillis = turnMillis,
)

internal fun GameEntity.toSummary() = GameSummary(id, mode(), Fen.parse(currentFen), plyCount, result(), updatedAt, startedAt)

private fun GameEntity.mode(): GameMode = when {
    level != null -> GameMode.VersusComputer(
        requireNotNull(humanSide), level, requireNotNull(takebacksAllowed), coaching ?: Coaching.OFF, lesson, style ?: Style.UNIVERSAL, opening, timeControl(),
    )
    seating != null -> GameMode.TwoPlayers(requireNotNull(whiteName), requireNotNull(blackName), seating, timeControl())
    else -> GameMode.Imported(requireNotNull(whiteName), requireNotNull(blackName), humanSide, title)
}

private fun GameEntity.timeControl(): TimeControl? = clockMinutes?.let { TimeControl(it, clockIncrement ?: 0) }

private fun GameEntity.result(): GameResult? = endReason?.let { GameResult(winner, it) }

private fun words(text: String): List<String> = text.split(' ').filter { it.isNotEmpty() }
