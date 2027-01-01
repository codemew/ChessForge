package com.chessforge.sync

import android.content.Context
import android.net.nsd.NsdManager
import android.net.nsd.NsdServiceInfo
import kotlin.coroutines.resume
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.launch
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull

/** Finds devices in the same Wi-Fi, and lets itself be found while it does. */
internal fun interface Finder {
    /** Where there may be one. @param port where this device listens. */
    fun search(id: String, port: Int): Flow<Address>
}

/** Through the service discovery of Android (DNS-SD). What is announced says only that somebody has ChessForge, not who. */
internal class NetworkFinder(context: Context) : Finder {
    private val manager = context.getSystemService(NsdManager::class.java)

    override fun search(id: String, port: Int): Flow<Address> = callbackFlow {
        val manager = manager ?: return@callbackFlow awaitClose()
        val announcing = object : NsdManager.RegistrationListener {
            override fun onServiceRegistered(info: NsdServiceInfo) = Unit
            override fun onRegistrationFailed(info: NsdServiceInfo, error: Int) = Unit
            override fun onServiceUnregistered(info: NsdServiceInfo) = Unit
            override fun onUnregistrationFailed(info: NsdServiceInfo, error: Int) = Unit
        }
        val found = Channel<NsdServiceInfo>(Channel.BUFFERED)
        val looking = object : NsdManager.DiscoveryListener {
            override fun onServiceFound(info: NsdServiceInfo) {
                found.trySend(info)
            }

            override fun onServiceLost(info: NsdServiceInfo) = Unit
            override fun onDiscoveryStarted(type: String) = Unit
            override fun onDiscoveryStopped(type: String) = Unit
            override fun onStartDiscoveryFailed(type: String, error: Int) = Unit
            override fun onStopDiscoveryFailed(type: String, error: Int) = Unit
        }
        // Without permission, or on a device without this service, there is still the search by address.
        runCatching {
            manager.registerService(NsdServiceInfo().apply { serviceName = PREFIX + id.take(8); serviceType = TYPE; setPort(port) }, NsdManager.PROTOCOL_DNS_SD, announcing)
        }
        runCatching { manager.discoverServices(TYPE, NsdManager.PROTOCOL_DNS_SD, looking) }
        // Android resolves only one at a time.
        launch { for (info in found) if (!info.serviceName.endsWith(id.take(8))) withTimeoutOrNull(RESOLVE_MILLIS) { manager.resolve(info) }?.let { send(it) } }
        // To ask around keeps the radio awake. Whoever comes later asks themselves, and is then looked at in return.
        launch {
            delay(LOOK_MILLIS)
            runCatching { manager.stopServiceDiscovery(looking) }
        }
        awaitClose {
            runCatching { manager.stopServiceDiscovery(looking) }
            runCatching { manager.unregisterService(announcing) }
        }
    }

    // What replaces it only exists since Android 14, and this still works there.
    @Suppress("DEPRECATION")
    private suspend fun NsdManager.resolve(info: NsdServiceInfo): Address? = suspendCancellableCoroutine { waiting ->
        val listener = object : NsdManager.ResolveListener {
            override fun onResolveFailed(info: NsdServiceInfo, error: Int) = if (waiting.isActive) waiting.resume(null) else Unit
            override fun onServiceResolved(info: NsdServiceInfo) = if (waiting.isActive) waiting.resume(info.host?.hostAddress?.let { Address(it, info.port) }) else Unit
        }
        try {
            resolveService(info, listener)
        } catch (_: IllegalArgumentException) {
            if (waiting.isActive) waiting.resume(null)
        }
    }

    private companion object {
        const val TYPE = "_chessforge._tcp"
        const val PREFIX = "ChessForge-"
        const val RESOLVE_MILLIS = 8_000L
        const val LOOK_MILLIS = 60_000L
    }
}
