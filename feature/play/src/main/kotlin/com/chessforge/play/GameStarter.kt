package com.chessforge.play

import com.chessforge.chess.Position
import com.chessforge.data.GameRepository
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import java.util.UUID

/** Creates and stores new games. */
class GameStarter(private val games: GameRepository, private val clock: () -> Long) {

    /** Returns the new game's id. */
    fun start(mode: GameMode, from: Position = Position.START): String {
        val now = clock()
        val record = GameRecord(UUID.randomUUID().toString(), mode, Game.new(from), now, now)
        games.save(record)
        return record.id
    }
}
