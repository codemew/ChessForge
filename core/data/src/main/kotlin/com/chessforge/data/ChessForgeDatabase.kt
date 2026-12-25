package com.chessforge.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

/** Schemas are exported to `core/data/schemas`; every version change needs a migration and a test for it. */
@Database(
    entities = [GameEntity::class, ReviewEntity::class, FindingEntity::class, HintEntity::class],
    version = 2,
    autoMigrations = [AutoMigration(from = 1, to = 2)],
)
internal abstract class ChessForgeDatabase : RoomDatabase() {
    abstract fun games(): GameDao
    abstract fun reviews(): ReviewDao

    companion object {
        fun open(context: Context): ChessForgeDatabase =
            Room.databaseBuilder(context, ChessForgeDatabase::class.java, "chessforge.db").build()
    }
}

@Dao
internal interface GameDao {
    @Upsert
    suspend fun upsert(game: GameEntity)

    @Query("SELECT * FROM games WHERE id = :id")
    suspend fun find(id: String): GameEntity?

    @Query("SELECT * FROM games ORDER BY updated_at DESC")
    fun observeAll(): Flow<List<GameEntity>>

    @Query("SELECT * FROM games ORDER BY started_at")
    suspend fun all(): List<GameEntity>

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun delete(id: String)
}
