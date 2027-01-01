package com.chessforge.data

import android.content.Context
import androidx.room.AutoMigration
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Upsert
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase
import com.chessforge.chess.Side
import kotlinx.coroutines.flow.Flow

/** Schemas are exported to `core/data/schemas`; every version change needs a migration and a test for it. */
@Database(
    entities = [
        GameEntity::class, ReviewEntity::class, WarningEntity::class, HintEntity::class, FindingEntity::class,
        ObservationEntity::class, PracticeEntity::class, AttemptEntity::class, TopicEntity::class, LessonEntity::class, TryEntity::class,
        NoteEntity::class, RepertoireEntity::class, JournalEntity::class, RatingEntity::class, LooksEntity::class, TwinEntity::class,
        DeletionEntity::class,
    ],
    version = 12,
    autoMigrations = [
        AutoMigration(from = 1, to = 2), AutoMigration(from = 3, to = 4), AutoMigration(from = 4, to = 5), AutoMigration(from = 5, to = 6),
        AutoMigration(from = 6, to = 7), AutoMigration(from = 7, to = 8), AutoMigration(from = 8, to = 9),
        AutoMigration(from = 9, to = 10), AutoMigration(from = 10, to = 11), AutoMigration(from = 11, to = 12),
    ],
)
internal abstract class ChessForgeDatabase : RoomDatabase() {
    abstract fun games(): GameDao
    abstract fun reviews(): ReviewDao
    abstract fun practice(): PracticeDao
    abstract fun topics(): TopicDao
    abstract fun study(): StudyDao
    abstract fun notebook(): NotebookDao
    abstract fun journal(): JournalDao
    abstract fun twin(): TwinDao
    abstract fun deletions(): DeletionDao

    companion object {
        fun open(context: Context): ChessForgeDatabase =
            configure(Room.databaseBuilder(context, ChessForgeDatabase::class.java, "chessforge.db"))

        fun configure(builder: Builder<ChessForgeDatabase>): ChessForgeDatabase = builder.addMigrations(PLAYER_MODEL).build()
    }
}

/** Version 3 keeps the facts apart from what is worked out from them, so that the latter can always be made anew. */
private val PLAYER_MODEL = object : Migration(2, 3) {
    override fun migrate(db: SupportSQLiteDatabase) {
        fun create(table: String, columns: String) = db.execSQL(
            "CREATE TABLE `$table` ($columns, FOREIGN KEY(`game_id`) REFERENCES `games`(`id`) ON UPDATE NO ACTION ON DELETE CASCADE)",
        )
        create(
            "warnings",
            "`game_id` TEXT NOT NULL, `ply` INTEGER NOT NULL, `position` TEXT NOT NULL, `move` TEXT NOT NULL, `reply` TEXT NOT NULL, " +
                "PRIMARY KEY(`game_id`, `ply`, `position`)",
        )
        // Which move was stopped was not kept until now; see WarningEntity.isKnown.
        db.execSQL("INSERT INTO `warnings` SELECT `game_id`, `ply`, '', '', '' FROM `findings` WHERE `warned`")
        db.execSQL("DROP TABLE `findings`")
        create(
            "findings",
            "`game_id` TEXT NOT NULL, `ply` INTEGER NOT NULL, `position` TEXT NOT NULL, `quality` TEXT NOT NULL, `cause` TEXT, " +
                "`cost` REAL NOT NULL, `warned` INTEGER NOT NULL, PRIMARY KEY(`game_id`, `ply`)",
        )
        create(
            "observations",
            "`game_id` TEXT NOT NULL, `ply` INTEGER NOT NULL, `measure` TEXT NOT NULL, `happened` INTEGER NOT NULL, " +
                "PRIMARY KEY(`game_id`, `ply`, `measure`)",
        )
        create(
            "practice",
            "`game_id` TEXT NOT NULL, `ply` INTEGER NOT NULL, `stage` INTEGER NOT NULL, `due_at` INTEGER NOT NULL, PRIMARY KEY(`game_id`, `ply`)",
        )
        create(
            "attempts",
            "`id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL, `game_id` TEXT NOT NULL, `ply` INTEGER NOT NULL, `at` INTEGER NOT NULL, `outcome` TEXT NOT NULL",
        )
        db.execSQL("CREATE INDEX `index_attempts_game_id_ply` ON `attempts` (`game_id`, `ply`)")
        db.execSQL("ALTER TABLE `reviews` ADD COLUMN `read_as` INTEGER NOT NULL DEFAULT 0")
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

    @Query("SELECT moves, winner, end_reason FROM games WHERE human_side = :side AND is_over AND start_fen = :start")
    suspend fun finished(side: Side, start: String): List<PlayedMoves>

    @Query("DELETE FROM games WHERE id = :id")
    suspend fun delete(id: String)
}
