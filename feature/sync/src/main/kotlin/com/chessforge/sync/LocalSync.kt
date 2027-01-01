package com.chessforge.sync

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.provider.Settings.Global
import com.chessforge.data.BackupException
import com.chessforge.data.Backups
import com.chessforge.data.MergeResult
import java.io.BufferedInputStream
import java.io.BufferedOutputStream
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ServerSocket
import java.net.Socket
import java.net.SocketException
import java.security.SecureRandom
import java.util.concurrent.atomic.AtomicInteger
import kotlin.time.Duration
import kotlin.time.Duration.Companion.minutes
import kotlin.time.Duration.Companion.seconds
import kotlinx.coroutines.CompletableDeferred
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.Job
import kotlinx.coroutines.async
import kotlinx.coroutines.awaitAll
import kotlinx.coroutines.coroutineScope
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.Semaphore
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.sync.withPermit
import kotlinx.coroutines.withTimeoutOrNull

enum class PartnerStatus {
    /** Not seen since the app was opened. */
    AWAY, NEAR, SYNCING,

    /** The connection broke off. Nothing is lost by that; the next time goes on from there. */
    FAILED,

    /** One of the two has an older version of the app, and could not read what the other has. */
    OLDER_HERE, OLDER_THERE,

    /** The other one no longer knows this device. */
    FORGOTTEN,
}

/** A device that has been confirmed. */
data class PartnerUi(val id: String, val name: String, val status: PartnerStatus, val syncedAtMillis: Long?, val last: MergeResult? = null)

/** A device with the same username that has not been confirmed yet. */
data class StrangerUi(val id: String, val name: String)

/** Two devices that are about to be confirmed: both show [code]. */
data class PairingUi(val name: String, val code: String, val hasAgreed: Boolean = false)

enum class SearchProblem {
    /** What was typed is no address in a private network. */
    NO_PLACE,

    /** Nobody with this username has answered. */
    NOBODY,

    /** The other one said no, or did not answer in time. */
    NOT_CONFIRMED,
}

data class SyncState(
    /** Null as long as it is not known. */
    val hasAnswered: Boolean? = null,
    val username: String? = null,
    val partners: List<PartnerUi> = emptyList(),
    val strangers: List<StrangerUi> = emptyList(),
    val pairing: PairingUi? = null,
    val isSearching: Boolean = false,
    /** The network that was last searched. */
    val place: String = "",
    val problem: SearchProblem? = null,
    /** Android has not allowed the app to talk to other devices. */
    val isBlocked: Boolean = false,
)

/**
 * Keeps the player's devices alike, without a server and without an account: devices in the same Wi-Fi, or in a network they
 * both reach through a VPN, that have been given the same username and have been confirmed once.
 *
 * It listens and looks only while the app is open. Both then send each other everything, encrypted, and each takes what is newer.
 */
class LocalSync internal constructor(
    private val store: SyncStore,
    private val backups: Backups,
    private val finder: Finder,
    private val name: () -> String,
    private val scope: CoroutineScope,
    private val clock: () -> Long,
    private val isAllowed: () -> Boolean,
    private val random: SecureRandom = SecureRandom(),
    private val usualPort: Int = PORT,
    private val patience: Duration = 20.seconds,
    /** Whether to do only what the player asks for, and what is worth it when the app is opened. */
    private val isSaving: () -> Boolean = { false },
    /** Something has come from another device. */
    private val onMerged: (MergeResult) -> Unit,
) {
    constructor(context: Context, backups: Backups, scope: CoroutineScope, clock: () -> Long, isSaving: () -> Boolean, onMerged: (MergeResult) -> Unit) : this(
        SyncStore(context), backups, NetworkFinder(context),
        { Global.getString(context.contentResolver, Global.DEVICE_NAME)?.ifBlank { null } ?: Build.MODEL },
        scope, clock,
        { Build.VERSION.SDK_INT < 37 || context.checkSelfPermission(PERMISSION) == PackageManager.PERMISSION_GRANTED },
        isSaving = isSaving,
        onMerged = onMerged,
    )

    private val mutableState = MutableStateFlow(SyncState())
    val state: StateFlow<SyncState> = mutableState.asStateFlow()

    private val handshake = Handshake(random)
    private val changing = Mutex()
    private var known: Known? = null
    private val addresses = MutableStateFlow<Map<String, Address>>(emptyMap())

    /** Only one exchange at a time. */
    private val working = Mutex()
    private val holds = AtomicInteger()

    @Volatile private var hasSkipped = false
    private var isVisible = false
    private var open: Job? = null
    private var server: ServerSocket? = null
    private var answer: CompletableDeferred<Boolean>? = null

    /** Whoever has just been turned away does not get to ask again at once. */
    @Volatile private var quietUntil = 0L

    private val ready = scope.launch(Dispatchers.IO) { change { it } }

    private suspend fun change(edit: (Known) -> Known): Known = changing.withLock {
        val before = known ?: store.read()
        val after = edit(before)
        if (after != before) store.write(after)
        known = after
        mutableState.update { state ->
            val old = state.partners.associateBy { it.id }
            state.copy(
                hasAnswered = after.hasAnswered, username = after.username, place = after.place,
                partners = after.partners.map { PartnerUi(it.id, it.name, old[it.id]?.status ?: PartnerStatus.AWAY, it.syncedAtMillis, old[it.id]?.last) },
                strangers = state.strangers.filter { stranger -> after.partners.none { it.id == stranger.id } },
            )
        }
        after
    }

    /** Call when the app comes to the front or goes away. */
    fun setVisible(visible: Boolean) {
        isVisible = visible
        restart()
    }

    /** Chooses the name by which the player's own devices know each other. Returns false if it cannot be one. */
    fun choose(text: String): Boolean {
        val username = Username.of(text) ?: return false
        scope.launch(Dispatchers.IO) {
            change { it.copy(username = username, hasAnswered = true) }
            restart()
        }
        return true
    }

    /** Not now, and not asked again. It stays in the settings. */
    fun decline() {
        scope.launch(Dispatchers.IO) { change { it.copy(hasAnswered = true) } }
    }

    /** Stops all of it, and forgets every device. */
    fun turnOff() {
        scope.launch(Dispatchers.IO) {
            change { it.copy(username = null, hasAnswered = true, partners = emptyList()) }
            restart()
        }
    }

    /** The player no longer wants to share anything with this device. What it has already stays there. */
    fun forget(id: String) {
        scope.launch(Dispatchers.IO) { change { known -> known.copy(partners = known.partners.filter { it.id != id }) } }
    }

    /** Android has been asked again whether the app may do this. */
    fun noteAllowed() = restart()

    /** While the result is open, nothing that comes is taken over: a game that is being played must not change underneath. */
    fun hold(): AutoCloseable {
        holds.incrementAndGet()
        return AutoCloseable {
            if (holds.decrementAndGet() == 0 && hasSkipped) {
                hasSkipped = false
                syncAll()
            }
        }
    }

    // --- While the app is open ---

    @Synchronized
    private fun restart() {
        open?.cancel()
        server?.close()
        server = null
        addresses.value = emptyMap()
        if (!isVisible) return
        open = scope.launch(Dispatchers.IO) {
            ready.join()
            val me = known?.takeIf { it.username != null } ?: return@launch mutableState.update { it.copy(strangers = emptyList()) }
            val allowed = isAllowed()
            mutableState.update { it.copy(isBlocked = !allowed, strangers = emptyList(), problem = null) }
            if (!allowed) return@launch
            val server = listen() ?: return@launch
            handshake.port = server.localPort
            launch { serve(server) }
            // A device at the other end of a VPN cannot be found by asking around, but it is mostly where it was.
            val places = MutableStateFlow(me.partners.mapNotNull { it.address }.toSet())
            places.value.forEach { launch { look(it) } }
            launch {
                finder.search(me.id, server.localPort).collect { place ->
                    places.update { it + place }
                    look(place)
                }
            }
            // Whoever did not answer may have opened the app or chosen the username only now.
            launch {
                var wait = patience
                while (isActive) {
                    delay(wait)
                    // Whoever has not come by now will hardly come in the next seconds.
                    wait = (wait * 2).coerceAtMost(AGAIN)
                    if (!isSaving()) for (place in places.value - addresses.value.values.toSet()) look(place)
                }
            }
            while (isActive) {
                delay(AGAIN)
                if (!isSaving()) syncAll()
            }
        }
    }

    private fun listen(): ServerSocket? {
        for (port in listOf(usualPort, 0)) try {
            return ServerSocket().apply { reuseAddress = true; bind(InetSocketAddress(port)) }.also { server = it }
        } catch (_: IOException) {
            // Somebody else is there. In the same Wi-Fi any other will do.
        }
        return null
    }

    private suspend fun serve(server: ServerSocket) = coroutineScope {
        while (isActive) {
            val socket = try {
                server.accept()
            } catch (_: SocketException) {
                return@coroutineScope
            }
            // What has begun is brought to an end, even if the app is left meanwhile.
            scope.launch(Dispatchers.IO) { socket.use { runCatching { welcome(it) } } }
        }
    }

    private suspend fun welcome(socket: Socket) {
        val known = known ?: return
        val username = known.username ?: return
        if (!Places.isNear(socket.inetAddress)) return
        var isLocked = false
        try {
            val (input, output) = socket.streams()
            val call = handshake.answer(
                input, output, Device(known.id, name()), Username.key(username), { id -> known.partners.find { it.id == id }?.secret },
            ) { purpose, _ ->
                when (purpose) {
                    Purpose.LOOK -> Answer.HERE
                    Purpose.PAIR -> if (answer != null || clock() < quietUntil) Answer.BUSY else Answer.HERE
                    Purpose.SYNC -> if (working.tryLock().also { isLocked = it }) Answer.HERE else Answer.BUSY
                }
            } ?: return
            val address = Address(socket.inetAddress.hostAddress!!, call.port)
            val connection = call.connection
            when {
                // Whoever was there first has not seen the other one yet.
                connection == null -> if (call.purpose == Purpose.LOOK && call.port > 0 && address !in addresses.value.values) scope.launch(Dispatchers.IO) { look(address) }
                call.purpose == Purpose.PAIR -> introduce(connection, socket, address)
                else -> exchange(connection, address, isCaller = false)
            }
        } finally {
            if (isLocked) working.unlock()
        }
    }

    private fun Socket.streams(): Pair<DataInputStream, DataOutputStream> {
        soTimeout = TIMEOUT_MILLIS
        return DataInputStream(BufferedInputStream(getInputStream())) to DataOutputStream(BufferedOutputStream(getOutputStream()))
    }

    private fun connect(address: Address, timeout: Int): Socket {
        val host = InetAddress.getByName(address.host)
        if (!Places.isNear(host)) throw IOException("Not in a private network")
        return Socket().apply {
            try {
                connect(InetSocketAddress(host, address.port), timeout)
            } catch (problem: IOException) {
                close()
                throw problem
            }
        }
    }

    // --- Finding each other ---

    /** Asks whoever is at [address] who they are, and syncs with them if they are known. Returns whether anybody with the same username was there. */
    private suspend fun look(address: Address): Boolean {
        val known = known ?: return false
        val username = known.username ?: return false
        var seen: Device? = null
        try {
            connect(address, CONNECT_MILLIS).use { socket ->
                val (input, output) = socket.streams()
                // Nobody has to know who is asking.
                handshake.call(input, output, Device("", ""), Username.key(username), Purpose.LOOK, { null }) { seen = it }
            }
        } catch (_: IOException) {
            return false
        }
        val device = seen?.takeIf { it.id != known.id } ?: return false
        addresses.update { it + (device.id to address) }
        if (known.partners.any { it.id == device.id }) {
            change { all -> all.copy(partners = all.partners.map { if (it.id == device.id) it.with(name = device.name, address = address) else it }) }
            mark(device.id) { if (it.status == PartnerStatus.SYNCING) it else it.copy(status = PartnerStatus.NEAR) }
            // Both have just found each other. One of them begins.
            scope.launch(Dispatchers.IO) {
                if (known.id > device.id) delay(SECOND_MILLIS)
                val syncedAt = this@LocalSync.known?.partners?.find { it.id == device.id }?.syncedAtMillis ?: 0
                if (clock() - syncedAt > JUST_NOW_MILLIS) sync(device.id)
            }
        } else {
            mutableState.update { state -> state.copy(strangers = state.strangers.filter { it.id != device.id } + StrangerUi(device.id, device.name)) }
        }
        return true
    }

    /** Looks for devices by their addresses: in the network that was typed, or in the one this device is in. */
    fun search(place: String) {
        val typed = place.trim()
        val hosts = if (typed.isEmpty()) Places.own().flatMap { Places.of(it).orEmpty() } else Places.of(typed)
        if (hosts == null) return mutableState.update { it.copy(problem = SearchProblem.NO_PLACE) }
        scope.launch(Dispatchers.IO) {
            change { it.copy(place = typed) }
            mutableState.update { it.copy(isSearching = true, problem = null) }
            val few = Semaphore(AT_ONCE)
            val found = coroutineScope { hosts.map { host -> async { few.withPermit { look(Address(host, usualPort)) } } }.awaitAll() }
            mutableState.update { it.copy(isSearching = false, problem = if (found.any { it } || it.strangers.isNotEmpty() || it.partners.any { one -> one.status != PartnerStatus.AWAY }) null else SearchProblem.NOBODY) }
        }
    }

    // --- Becoming known to each other ---

    /** Asks a device that was found to become a partner. Both then show the same code. */
    fun pair(id: String) {
        val address = addresses.value[id] ?: return
        scope.launch(Dispatchers.IO) {
            val known = known ?: return@launch
            val username = known.username ?: return@launch
            val isPaired = try {
                connect(address, TIMEOUT_MILLIS).use { socket ->
                    val (input, output) = socket.streams()
                    val connection = checkNotNull(handshake.call(input, output, Device(known.id, name()), Username.key(username), Purpose.PAIR, { null }))
                    introduce(connection, socket, address)
                }
            } catch (_: IOException) {
                false
            }
            if (isPaired) sync(id) else mutableState.update { it.copy(problem = SearchProblem.NOT_CONFIRMED) }
        }
    }

    /** What the player says when asked whether both devices show the same code. */
    fun confirm(isSame: Boolean) {
        answer?.complete(isSame)
    }

    private suspend fun introduce(connection: Connection, socket: Socket, address: Address): Boolean {
        val own = CompletableDeferred<Boolean>()
        synchronized(this) {
            if (answer != null) return false
            answer = own
        }
        mutableState.update { it.copy(pairing = PairingUi(connection.other.name, connection.code), problem = null) }
        socket.soTimeout = CONFIRM.inWholeMilliseconds.toInt()
        try {
            val agreed = coroutineScope {
                val theirs = async(Dispatchers.IO) {
                    runCatching { connection.link.receive() == YES }.getOrDefault(false).also { if (!it) own.complete(false) }
                }
                val mine = withTimeoutOrNull(CONFIRM) { own.await() } ?: false
                runCatching { connection.link.send(if (mine) YES else NO) }
                if (!mine) {
                    quietUntil = clock() + QUIET_MILLIS
                    // Ends the waiting for an answer that no longer matters.
                    socket.close()
                }
                mutableState.update { it.copy(pairing = it.pairing?.copy(hasAgreed = mine)) }
                theirs.await() && mine
            }
            if (agreed) {
                change { known -> known.copy(partners = known.partners.filter { it.id != connection.other.id } + Partner(connection.other.id, connection.other.name, connection.secret, addresses.value[connection.other.id] ?: address, null)) }
                mark(connection.other.id) { it.copy(status = PartnerStatus.NEAR) }
                // Whoever goes on at once would otherwise be a stranger to a device that is still writing this down.
                runCatching {
                    socket.soTimeout = TIMEOUT_MILLIS
                    connection.link.send(KEPT)
                    connection.link.receive()
                }
            }
            return agreed
        } finally {
            answer = null
            mutableState.update { it.copy(pairing = null) }
        }
    }

    // --- Exchanging what is new ---

    /** With everybody who is near. */
    fun syncAll() {
        for (partner in state.value.partners) if (partner.id in addresses.value) scope.launch(Dispatchers.IO) { sync(partner.id) }
    }

    fun syncNow(id: String) {
        scope.launch(Dispatchers.IO) {
            val address = addresses.value[id] ?: known?.partners?.find { it.id == id }?.address
            if (address != null && id !in addresses.value) look(address)
            if (id in addresses.value) sync(id) else mark(id) { it.copy(status = PartnerStatus.AWAY) }
        }
    }

    private suspend fun sync(id: String) {
        repeat(TRIES) { attempt ->
            val known = known ?: return
            val username = known.username ?: return
            val partner = known.partners.find { it.id == id } ?: return
            val address = addresses.value[id] ?: partner.address ?: return
            val answer = working.withLock {
                try {
                    connect(address, TIMEOUT_MILLIS).use { socket ->
                        val (input, output) = socket.streams()
                        val connection = checkNotNull(handshake.call(input, output, Device(known.id, name()), Username.key(username), Purpose.SYNC, { other -> partner.secret.takeIf { other == id } }))
                        exchange(connection, address, isCaller = true)
                    }
                    return
                } catch (declined: Declined) {
                    declined.answer
                } catch (_: IOException) {
                    addresses.update { it - id }
                    return mark(id) { it.copy(status = PartnerStatus.AWAY) }
                }
            }
            if (answer == Answer.STRANGER) return mark(id) { it.copy(status = PartnerStatus.FORGOTTEN) }
            // Most likely it was calling too. The two wait for differently long, so that it does not happen again.
            delay((if (known.id < id) 400L else 1_500L) * (attempt + 1))
        }
    }

    private class Shape(val schema: Int, val fingerprint: String) {
        fun write() = "$schema $fingerprint"
    }

    private fun shape(text: String): Shape = text.split(' ').let { Shape(it[0].toIntOrNull() ?: throw IOException("No version"), it.getOrElse(1) { "" }) }

    private suspend fun exchange(connection: Connection, address: Address, isCaller: Boolean) {
        val id = connection.other.id
        val link = connection.link
        mark(id) { it.copy(status = PartnerStatus.SYNCING) }
        try {
            val own = Shape(backups.schema(), backups.fingerprint())
            val other: Shape
            if (isCaller) {
                link.send(own.write())
                other = shape(link.receive())
            } else {
                other = shape(link.receive())
                link.send(own.write())
            }
            if (own.schema != other.schema) return mark(id) { it.copy(status = if (own.schema < other.schema) PartnerStatus.OLDER_HERE else PartnerStatus.OLDER_THERE) }
            var result = MergeResult.NOTHING
            if (own.fingerprint != other.fingerprint) {
                if (isCaller) link.send { backups.save(it) }
                link.receive { backups.open(it) }.use { theirs ->
                    if (!isCaller) link.send { backups.save(it) }
                    if (holds.get() > 0) hasSkipped = true else result = theirs.merge()
                }
            }
            val now = clock()
            change { known ->
                known.copy(partners = known.partners.map { if (it.id == id) it.with(name = connection.other.name, address = addresses.value[id] ?: address, syncedAtMillis = now) else it })
            }
            mark(id) { it.copy(status = PartnerStatus.NEAR, last = result) }
            if (!result.isNothing) onMerged(result)
        } catch (problem: IOException) {
            // Whoever does not know the secret any more cannot read a word, and a damaged file is not taken.
            mark(id) { it.copy(status = if (problem is NotTheSameSecret) PartnerStatus.FORGOTTEN else PartnerStatus.FAILED) }
            if (problem is BackupException && problem.problem == BackupException.Problem.NEWER) mark(id) { it.copy(status = PartnerStatus.OLDER_HERE) }
        }
    }

    private fun mark(id: String, change: (PartnerUi) -> PartnerUi) =
        mutableState.update { state -> state.copy(partners = state.partners.map { if (it.id == id) change(it) else it }) }

    companion object {
        /** Since Android 17 the player is asked before an app may talk to devices nearby. */
        const val PERMISSION = "android.permission.ACCESS_LOCAL_NETWORK"

        /** In the range that nobody hands out. Also the one to open in a firewall between two networks. */
        const val PORT = 47_317

        private const val YES = "yes"
        private const val NO = "no"
        private const val KEPT = "kept"
        private const val AT_ONCE = 32
        private const val TRIES = 4
        private const val CONNECT_MILLIS = 800
        private const val TIMEOUT_MILLIS = 20_000
        private const val SECOND_MILLIS = 3_000L
        private const val JUST_NOW_MILLIS = 30_000L
        private const val QUIET_MILLIS = 60_000L
        private val CONFIRM = 2.minutes
        private val AGAIN = 5.minutes
    }
}
