package com.chessforge.sync

import com.google.common.truth.Truth.assertThat
import com.google.common.truth.Truth.assertWithMessage
import java.net.InetAddress
import org.junit.Test

class PlacesTest {
    @Test
    fun `three numbers are a whole network, and four are one device`() {
        for (text in listOf("10.8.0", " 10.8.0. ", "10.8.0.0", "10.8.0.0/24", "10.8.0.7/24")) {
            assertWithMessage(text).that(Places.of(text)).hasSize(254)
            assertThat(Places.of(text)).containsAtLeast("10.8.0.1", "10.8.0.254")
        }
        assertThat(Places.of("192.168.178.20")).containsExactly("192.168.178.20")
        assertThat(Places.of("100.101.102.103")).containsExactly("100.101.102.103")
    }

    @Test
    fun `nothing outside a private network is ever searched`() {
        for (text in listOf("", "10", "10.8", "8.8.8", "8.8.8.8", "172.32.0", "192.169.1", "100.128.0", "1.2.3.4.5", "10.8.300", "10.8.-1", "10.08.0", "example.com", "10.8.0.0/16")) {
            assertWithMessage(text).that(Places.of(text)).isNull()
        }
        for ((address, isNear) in listOf("192.168.1.5" to true, "172.16.0.1" to true, "127.0.0.1" to true, "fe80::1" to true, "fd00::1" to true, "1.1.1.1" to false, "172.15.0.1" to false, "2001:db8::1" to false)) {
            assertWithMessage(address).that(Places.isNear(InetAddress.getByName(address))).isEqualTo(isNear)
        }
    }

    @Test
    fun `a username is tidied up, and has letters or digits`() {
        assertThat(Username.of("  Ann   B. ")).isEqualTo("Ann B.")
        for (text in listOf("", "a", "Ann\$", "x".repeat(25))) assertWithMessage(text).that(Username.of(text)).isNull()
    }
}
