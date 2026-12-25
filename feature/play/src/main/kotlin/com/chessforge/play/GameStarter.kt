package com.chessforge.play

import com.chessforge.data.GameRepository
import com.chessforge.game.Game
import com.chessforge.game.GameMode
import com.chessforge.game.GameRecord
import java.util.UUID

/** Creates and stores new games. */
class GameStarter(private val games: GameRepository, private val clock: () -> Long) {

    /** Returns the new game's id. */
    fun start(mode: GameMode): String {
        val now = clock()
        val record = GameRecord(UUID.randomUUID().toString(), mode, Game.new(), now, now)
        games.save(record)
        return record.id
    }
}
