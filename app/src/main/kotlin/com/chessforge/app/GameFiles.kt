package com.chessforge.app

import android.content.Context
import android.content.Intent
import android.net.Uri
import androidx.core.content.IntentCompat
import com.chessforge.chess.MoveTree
import com.chessforge.chess.Pgn
import com.chessforge.data.GameRepository
import com.chessforge.game.GameRecord
import java.io.ByteArrayOutputStream
import java.io.FileNotFoundException
import java.io.IOException
import java.io.InputStream
import java.nio.ByteBuffer
import java.nio.charset.CharacterCodingException
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/** Sends games out of the app in PGN, the format every chess program reads. */
class GameFiles(private val context: Context, private val games: GameRepository) {

    fun share(record: GameRecord) {
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, record.pgn())
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_title)))
    }

    /** Sends variations from the laboratory. */
    fun share(name: String?, tree: MoveTree) {
        val pgn = Pgn.write(listOf("Event" to (name ?: "ChessForge laboratory")), tree)
        val send = Intent(Intent.ACTION_SEND).setType("text/plain").putExtra(Intent.EXTRA_TEXT, pgn)
        context.startActivity(Intent.createChooser(send, context.getString(R.string.share_title)))
    }

    /** A game as text, or null if it is gone. */
    suspend fun text(gameId: String): String? = games.load(gameId)?.pgn()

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

    /** The text of a file, or null if it cannot be read or is too large to be a collection of games. */
    suspend fun read(source: Uri): String? = withContext(Dispatchers.IO) {
        try {
            val bytes = context.contentResolver.openInputStream(source)?.use { it.readNBytesCompat(MOST_BYTES + 1) } ?: return@withContext null
            if (bytes.size > MOST_BYTES) null else decode(bytes)
        } catch (_: IOException) {
            null
        } catch (_: SecurityException) {
            // The other app has not allowed it after all.
            null
        }
    }

    /** What another app has sent: a file, or the game itself as text. */
    suspend fun read(intent: Intent): String? {
        val file = if (intent.action == Intent.ACTION_VIEW) intent.data else IntentCompat.getParcelableExtra(intent, Intent.EXTRA_STREAM, Uri::class.java)
        return if (file != null) read(file) else intent.getStringExtra(Intent.EXTRA_TEXT)
    }

    private fun InputStream.readNBytesCompat(most: Int): ByteArray {
        val buffer = ByteArrayOutputStream()
        val chunk = ByteArray(64 * 1024)
        while (buffer.size() < most) {
            val count = read(chunk, 0, minOf(chunk.size, most - buffer.size()))
            if (count < 0) break
            buffer.write(chunk, 0, count)
        }
        return buffer.toByteArray()
    }

    /** Old programs write PGN in Latin-1, as the standard once asked them to. */
    private fun decode(bytes: ByteArray): String = try {
        Charsets.UTF_8.newDecoder().decode(ByteBuffer.wrap(bytes)).toString()
    } catch (_: CharacterCodingException) {
        String(bytes, Charsets.ISO_8859_1)
    }

    private fun GameRecord.pgn(): String =
        toPgn(PGN_DATE.format(Instant.ofEpochMilli(startedAtMillis).atZone(ZoneId.systemDefault())))

    private companion object {
        const val MOST_BYTES = 20_000_000
        val PGN_DATE: DateTimeFormatter = DateTimeFormatter.ofPattern("yyyy.MM.dd", Locale.ROOT)
    }
}
