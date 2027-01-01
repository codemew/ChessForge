package com.chessforge.sync

import java.net.Inet4Address
import java.net.Inet6Address
import java.net.InetAddress
import java.net.NetworkInterface
import java.net.SocketException

/** Where a device may be. Only ever in a private network, at home or through a VPN, and never in the internet. */
internal object Places {

    /**
     * What somebody has typed: `192.168.1` or `10.8.0.0/24` for everybody in that network, `10.8.0.5` for one device.
     * Null if it is no private address. A network has at most 254 devices; whatever is larger would take far too long.
     */
    fun of(text: String): List<String>? {
        val words = text.trim().removeSuffix("/24").removeSuffix(".").split('.')
        val numbers = words.map { it.toIntOrNull()?.takeIf { number -> number in 0..255 && "$number" == it } ?: return null }
        val network = numbers.take(3).joinToString(".")
        if (numbers.size !in 3..4 || !isPrivate(numbers)) return null
        return if (numbers.size == 3 || numbers[3] == 0 || text.trim().endsWith("/24")) (1..254).map { "$network.$it" } else listOf("$network.${numbers[3]}")
    }

    private fun isPrivate(numbers: List<Int>): Boolean = when (numbers[0]) {
        10 -> true
        172 -> numbers[1] in 16..31
        192 -> numbers[1] == 168
        // Behind the router of a provider, and what some VPNs use.
        100 -> numbers[1] in 64..127
        else -> false
    }

    /** Whether we talk to somebody there at all. */
    fun isNear(address: InetAddress): Boolean = when {
        address.isLoopbackAddress || address.isLinkLocalAddress -> true
        address is Inet4Address -> isPrivate(address.address.map { it.toInt() and 0xff })
        address is Inet6Address -> address.address[0].toInt() and 0xfe == 0xfc
        else -> false
    }

    /** The networks this device is in itself, for routers that do not pass on who is there. */
    fun own(): List<String> = try {
        NetworkInterface.getNetworkInterfaces().toList().filter { it.isUp && !it.isLoopback }
            .flatMap { it.inetAddresses.toList() }.filterIsInstance<Inet4Address>().filter(::isNear)
            .map { it.hostAddress!!.substringBeforeLast('.') }.distinct().take(3)
    } catch (_: SocketException) {
        emptyList()
    }
}

/** What both devices have to be told. */
object Username {
    const val LONGEST = 24

    /** As it is kept, or null if it cannot be one. */
    fun of(text: String): String? = text.trim().replace(Regex("\\s+"), " ").takeIf { name -> name.length in 2..LONGEST && name.all { it.isLetterOrDigit() || it in " ._-" } }

    /** What is sent of it. Capitals do not matter. */
    internal fun key(name: String): ByteArray = Secrets.hash("ChessForge username".toByteArray(), name.lowercase(java.util.Locale.ROOT).toByteArray())
}
