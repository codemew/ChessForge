package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import com.chessforge.data.GameRepository
import com.chessforge.game.GameRecord
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.FileNotFoundException
import java.io.IOException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/** Sends games out of the app in PGN, the format every chess program reads. */
class GameFiles(private val context: Context, private val games: GameRepository) {

    fun share(record: GameRecord) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, record.pgn())
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_title)))
    }

    suspend fun share(gameId: String) {
        games.load(gameId)?.let(::share)
    }

    /** Writes every game to [destination] and returns how many there were. */
    @Throws(IOException::class)
    suspend fun export(destination: Uri): Int {
        val played = games.loadAll().filter { it.game.plies.isNotEmpty() }
        withContext(Dispatchers.IO) {
            // "wt" also shortens a longer file that is being replaced.
            val stream = context.contentResolver.openOutputStream(destination, "wt") ?: throw FileNotFoundException(destination.toString())
            stream.bufferedWriter().use { writer -> for (record in played) writer.append(record.pgn()).append('\n') }
        }
        return played.size
    }

    private fun GameRecord.pgn(): String =
        toPgn(PGN_DATE.format(Instant.ofEpochMilli(startedAtMillis).atZone(ZoneId.systemDefault())))

    private companion object {
        val PGN_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.ROOT)
    }
}
