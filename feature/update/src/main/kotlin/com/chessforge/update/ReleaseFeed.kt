package com.chessforge.update

import java.io.File
import java.io.FileOutputStream
import java.io.IOException
import java.io.InputStream
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.coroutineContext
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ensureActive
import kotlinx.coroutines.withContext

/** Where new versions come from. */
interface ReleaseFeed {
    /** What has been published, in any order. */
    @Throws(IOException::class)
    suspend fun releases(): List<Release>

    /** Fetches a release's file into [target], going on where an earlier attempt stopped. */
    @Throws(IOException::class)
    suspend fun download(release: Release, target: File, onProgress: (Float) -> Unit)
}

/**
 * The releases of a public repository on GitHub. No account and nothing about the player or the device is sent:
 * the request is the same from every copy of the app.
 */
class GitHubReleases(
    repository: String,
    private val abis: List<String>,
    api: String = "https://api.github.com",
    web: String = "https://github.com",
    private val dispatcher: CoroutineDispatcher = Dispatchers.IO,
) : ReleaseFeed {
    private val list = "$api/repos/$repository/releases?per_page=10"
    private val home = "$web/$repository"

    override suspend fun releases(): List<Release> = withContext(dispatcher) {
        open(list, "Accept" to "application/vnd.github+json").useBody(HttpURLConnection.HTTP_OK) { body ->
            readReleases(body.reader().readText(), abis, home)
        }
    }

    override suspend fun download(release: Release, target: File, onProgress: (Float) -> Unit) = withContext(dispatcher) {
        if (target.length() > release.size) target.delete()
        val done = target.length()
        if (done == release.size) return@withContext
        val connection = if (done > 0) open(release.file, "Range" to "bytes=$done-") else open(release.file)
        connection.useBody(HttpURLConnection.HTTP_OK, HttpURLConnection.HTTP_PARTIAL) { body ->
            // A server that does not know ranges sends the whole file again.
            val goesOn = connection.responseCode == HttpURLConnection.HTTP_PARTIAL
            var length = if (goesOn) done else 0
            FileOutputStream(target, goesOn).use { file ->
                val buffer = ByteArray(64 * 1024)
                while (true) {
                    coroutineContext.ensureActive()
                    val read = body.read(buffer)
                    if (read < 0) break
                    length += read
                    if (length > release.size) throw IOException("More than the ${release.size} bytes announced")
                    file.write(buffer, 0, read)
                    onProgress(length.toFloat() / release.size)
                }
            }
            if (length < release.size) throw IOException("Stopped after $length of ${release.size} bytes")
        }
    }

    private fun open(address: String, vararg headers: Pair<String, String>) = (URL(address).openConnection() as HttpURLConnection).apply {
        connectTimeout = 15_000
        readTimeout = 30_000
        setRequestProperty("User-Agent", "ChessForge")
        for ((name, value) in headers) setRequestProperty(name, value)
    }

    private inline fun <T> HttpURLConnection.useBody(vararg expected: Int, read: (InputStream) -> T): T = try {
        if (responseCode !in expected) throw IOException("The server answered $responseCode")
        inputStream.use(read)
    } finally {
        disconnect()
    }
}
