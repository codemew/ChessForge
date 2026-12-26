package com.chessforge.update

import android.annotation.SuppressLint
import android.content.Intent
import com.chessforge.data.Settings
import com.chessforge.data.UpdateMode
import java.io.File
import java.io.IOException
import java.security.MessageDigest
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.withContext

enum class UpdateProblem {
    /** GitHub could not be reached, or broke off. */
    OFFLINE,
    NO_SPACE,

    /** The file is not what was announced, or not a newer ChessForge. */
    DAMAGED,

    /** Signed by someone else than the installed version, which Android does not accept. */
    OTHER_KEY,

    /** Android would not install it. */
    REFUSED,
}

sealed interface UpdateState {
    /** Nothing newer is known. [isSure] right after having looked. */
    data class None(val isSure: Boolean = false) : UpdateState

    data object Checking : UpdateState

    /** Published, but not fetched yet. */
    data class Available(val release: Release) : UpdateState

    data class Downloading(val release: Release, val progress: Float) : UpdateState

    /** Here and checked. */
    data class Ready(val release: Release) : UpdateState

    data class Installing(val release: Release) : UpdateState

    data class Failed(val problem: UpdateProblem, val release: Release?) : UpdateState
}

/** What the updater has to know about the device at the moment. */
interface Surroundings {
    /** Whether someone is looking at the app. */
    val isInUse: Boolean

    /** Whether the connection may cost money. */
    val isMetered: Boolean

    /** Opens one of Android's own screens. */
    fun show(screen: Intent)

    /** Calls [Updater.installIfUnused] once the app has been left alone for a while, or no longer. */
    fun installLater(isWanted: Boolean)
}

/**
 * Finds, fetches and installs new versions of the app. An update stops the app, so it is only installed when the player
 * asks for it or has put the app away.
 */
class Updater(
    private val feed: ReleaseFeed,
    private val installer: Installer,
    private val folder: File,
    val installed: Version,
    private val settings: Flow<Settings>,
    private val surroundings: Surroundings,
    private val scope: CoroutineScope,
    private val clock: () -> Long,
) {
    private val current = MutableStateFlow<UpdateState>(UpdateState.None())
    val state: StateFlow<UpdateState> = current.asStateFlow()

    /** Without what Android could clear for us: an update can wait, other apps' caches should not suffer for it. */
    private val freeSpace @SuppressLint("UsableSpace") get() = folder.usableSpace

    /** Whether updates can happen without the player doing anything, once [isAllowed]. */
    val isQuiet: Boolean get() = installer.isQuiet

    private val allowed = MutableStateFlow(installer.isAllowed)

    /** Whether the player has let the app install its updates, which Android asks for once. */
    val isAllowed: StateFlow<Boolean> = allowed.asStateFlow()

    private val work = Mutex()
    private val file = File(folder, "update.apk")
    private val note = File(folder, "update.json")
    private val refused = File(folder, "refused")
    private val lastLook = File(folder, "looked")

    /** Picks up an update fetched earlier, and looks for a newer one if that was a while ago. */
    fun start() {
        scope.launch {
            withWork { withContext(Dispatchers.IO) { restore() } }
            if (clock() - lastLook.lastModified() !in 0..<LOOK_AGAIN_MILLIS) checkQuietly()
        }
    }

    /** Looks as the settings allow, without a word about failures. Installs if nobody is using the app. */
    suspend fun checkQuietly() {
        val wish = settings.first()
        if (wish.updates == UpdateMode.OFF) return
        withWork(isQuiet = true) {
            val release = newest() ?: return@withWork
            val mayFetch = wish.updates == UpdateMode.AUTOMATIC && (wish.updatesOnMobileData || !surroundings.isMetered)
            if (mayFetch) fetch(release)
        }
        installIfUnused()
    }

    /** Looks because the player asked. */
    fun check() {
        scope.launch {
            withWork {
                val release = newest() ?: return@withWork
                if (settings.first().updates == UpdateMode.AUTOMATIC) fetch(release)
            }
        }
    }

    /** Fetches what was found and installs it, because the player asked. */
    fun fetchAndInstall() {
        val release = when (val now = current.value) {
            is UpdateState.Available -> now.release
            is UpdateState.Failed -> now.release ?: return check()
            else -> return
        }
        scope.launch {
            withWork { fetch(release) }
            install()
        }
    }

    /** Stops the app and replaces it, if there is something to replace it with. */
    fun install() {
        scope.launch { installNow() }
    }

    suspend fun installIfUnused() {
        val isWanted = settings.first().updates == UpdateMode.AUTOMATIC && canBeQuiet()
        if (isWanted && !surroundings.isInUse) installNow()
    }

    private suspend fun installNow() = withWork {
        val release = (current.value as? UpdateState.Ready)?.release ?: return@withWork
        current.value = UpdateState.Installing(release)
        try {
            installer.install(file)
        } catch (_: IOException) {
            current.value = UpdateState.Failed(UpdateProblem.REFUSED, release)
        }
    }

    private fun canBeQuiet() = installer.isQuiet && installer.isAllowed

    /** The player has put the app away. */
    fun onLeave() {
        scope.launch {
            val isWanted = current.value is UpdateState.Ready && canBeQuiet() && settings.first().updates == UpdateMode.AUTOMATIC
            surroundings.installLater(isWanted && !surroundings.isInUse)
        }
    }

    fun onReturn() = surroundings.installLater(false)

    /** The app is in front again, perhaps after one of Android's own screens. */
    fun onFront() {
        allowed.value = installer.isAllowed
        // If the player has agreed, the app is about to be stopped. If not, that screen was left without an answer.
        val installing = current.value as? UpdateState.Installing ?: return
        scope.launch {
            delay(PATIENCE_MILLIS)
            current.compareAndSet(installing, UpdateState.Ready(installing.release))
        }
    }

    internal fun onAnswer(answer: InstallAnswer) {
        val release = when (val now = current.value) {
            is UpdateState.Installing -> now.release
            is UpdateState.Ready -> now.release
            else -> return
        }
        when (answer) {
            // Without anyone there to answer, the question waits on the home page instead.
            is InstallAnswer.Confirm -> if (surroundings.isInUse) surroundings.show(answer.screen) else current.value = UpdateState.Ready(release)
            InstallAnswer.Declined -> current.value = UpdateState.Ready(release)
            InstallAnswer.Failed -> current.value = UpdateState.Failed(UpdateProblem.REFUSED, release)
        }
    }

    private suspend fun newest(): Release? {
        val before = current.value
        if (before !is UpdateState.Ready) current.value = UpdateState.Checking
        val release = feed.releases().filter { it.version > installed }.maxByOrNull { it.version }
        withContext(Dispatchers.IO) {
            folder.mkdirs()
            lastLook.writeText("")
            lastLook.setLastModified(clock())
        }
        when {
            release == null -> current.value = UpdateState.None(isSure = true)
            before is UpdateState.Ready && before.release.version >= release.version -> return null
            else -> current.value = UpdateState.Available(release)
        }
        return release
    }

    private suspend fun fetch(release: Release) = withContext(Dispatchers.IO) {
        if (refused.exists() && refused.readText() == "${release.version}") return@withContext reject(UpdateProblem.OTHER_KEY, release)
        val part = File(folder, "${release.version}.part")
        for (old in folder.listFiles().orEmpty()) if (old != part && old != lastLook) old.delete()
        // Android makes a copy of the file and unpacks the engine from it.
        if (freeSpace < release.size * 3) return@withContext reject(UpdateProblem.NO_SPACE, release)
        current.value = UpdateState.Downloading(release, part.length().toFloat() / release.size)
        feed.download(release, part) { current.value = UpdateState.Downloading(release, it) }
        val problem = if (release.sha256 != null && part.sha256() != release.sha256) UpdateProblem.DAMAGED else installer.check(part, installed)
        if (problem != null) {
            part.delete()
            if (problem == UpdateProblem.OTHER_KEY) refused.writeText("${release.version}")
            return@withContext reject(problem, release)
        }
        if (!part.renameTo(file)) throw IOException("The update could not be kept")
        note.writeText(release.toJson())
        current.value = UpdateState.Ready(release)
    }

    private fun reject(problem: UpdateProblem, release: Release) {
        current.value = UpdateState.Failed(problem, release)
    }

    private fun restore() {
        val release = runCatching { Release.fromJson(note.readText()) }.getOrNull()
        if (release != null && release.version > installed && file.length() == release.size) {
            current.value = UpdateState.Ready(release)
        } else {
            // Also cleans up after an update.
            file.delete()
            note.delete()
        }
    }

    private fun File.sha256(): String {
        val digest = MessageDigest.getInstance("SHA-256")
        inputStream().use { input ->
            val buffer = ByteArray(256 * 1024)
            while (true) {
                val read = input.read(buffer)
                if (read < 0) break
                digest.update(buffer, 0, read)
            }
        }
        return digest.digest().joinToString("") { "%02x".format(it) }
    }

    /** Does one thing at a time. What fails leaves a state from which the player can go on. */
    private suspend fun withWork(isQuiet: Boolean = false, block: suspend () -> Unit) {
        if (!work.tryLock()) return
        try {
            block()
        } catch (e: IOException) {
            settle(if (isQuiet) null else if (freeSpace < 1_000_000) UpdateProblem.NO_SPACE else UpdateProblem.OFFLINE)
        } catch (e: CancellationException) {
            settle(null)
            throw e
        } finally {
            work.unlock()
        }
    }

    private fun settle(problem: UpdateProblem?) {
        val release = when (val now = current.value) {
            UpdateState.Checking -> null
            is UpdateState.Available -> now.release
            is UpdateState.Downloading -> now.release
            is UpdateState.Installing -> now.release
            else -> return
        }
        current.value = when {
            problem != null -> UpdateState.Failed(problem, release)
            release == null -> UpdateState.None()
            else -> UpdateState.Available(release)
        }
    }

    private companion object {
        const val PATIENCE_MILLIS = 5_000L
        const val LOOK_AGAIN_MILLIS = 6 * 60 * 60 * 1000L
    }
}
