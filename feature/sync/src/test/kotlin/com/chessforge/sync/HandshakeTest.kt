package com.chessforge.sync

import com.google.common.truth.Truth.assertThat
import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.io.PipedInputStream
import java.io.PipedOutputStream
import java.security.SecureRandom
import kotlin.random.Random
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.async
import kotlinx.coroutines.runBlocking
import org.junit.Assert.assertThrows
import org.junit.Test

class HandshakeTest {
    private val handshake = Handshake(SecureRandom())
    private val phone = Device("phone", "Ann’s phone")
    private val tablet = Device("tablet", "Ann’s tablet")
    private val ann = Username.key("Ann")
    private val secret = ByteArray(32) { it.toByte() }

    private class Side(val input: DataInputStream, val output: DataOutputStream)

    private fun wire(): Pair<Side, Side> {
        val (toB, toA) = PipedOutputStream() to PipedOutputStream()
        val (atB, atA) = PipedInputStream(toB, 1 shl 20) to PipedInputStream(toA, 1 shl 20)
        return Side(DataInputStream(atA), DataOutputStream(toB)) to Side(DataInputStream(atB), DataOutputStream(toA))
    }

    private fun meet(
        purpose: Purpose, called: ByteArray = ann, callersSecret: ByteArray? = secret, calledsSecret: ByteArray? = secret, answer: Answer = Answer.HERE, seen: (Device) -> Unit = {},
    ): Pair<Result<Connection?>, Result<Call?>> = runBlocking(Dispatchers.IO) {
        val (a, b) = wire()
        val there = async { runCatching { handshake.answer(b.input, b.output, tablet, called, { calledsSecret }) { _, _ -> answer } }.also { b.output.close() } }
        val here = async { runCatching { handshake.call(a.input, a.output, phone, ann, purpose, { callersSecret }, seen) }.also { a.output.close() } }
        here.await() to there.await()
    }

    @Test
    fun `whoever has the same username is told who is there, and nobody else`() {
        var seen: Device? = null
        meet(Purpose.LOOK) { seen = it }
        assertThat(seen).isEqualTo(tablet)
        seen = null
        val (here, there) = meet(Purpose.LOOK, called = Username.key("Ben")) { seen = it }
        assertThat(seen).isNull()
        assertThat(here.exceptionOrNull()).isInstanceOf(IOException::class.java)
        assertThat(there.getOrNull()).isNull()
        assertThat(Username.key("ANN")).isEqualTo(ann)
    }

    @Test
    fun `two that do not know each other get the same code and the same secret, a new one each time`() {
        val (here, there) = meet(Purpose.PAIR)
        val (own, other) = here.getOrThrow()!! to there.getOrThrow()!!.connection!!
        assertThat(own.code).matches("[0-9]{6}")
        assertThat(other.code).isEqualTo(own.code)
        assertThat(other.secret).isEqualTo(own.secret)
        assertThat(other.other).isEqualTo(phone)
        assertThat(meet(Purpose.PAIR).first.getOrThrow()!!.secret).isNotEqualTo(own.secret)
    }

    @Test
    fun `somebody in between cannot make both show the same code`() {
        // Whoever sits in between talks to each side by themselves, which are two different conversations.
        val codes = List(6) { meet(Purpose.PAIR).first.getOrThrow()!!.code to meet(Purpose.PAIR).second.getOrThrow()!!.connection!!.code }
        assertThat(codes.count { (phones, tablets) -> phones == tablets }).isEqualTo(0)
        // And cannot choose their key after having seen the other's, for they have promised it before.
        val (a, b) = wire()
        val result = runBlocking(Dispatchers.IO) {
            val here = async { runCatching { handshake.call(a.input, a.output, phone, ann, Purpose.PAIR, { null }) } }
            b.input.readBlock()
            b.output.writeBlock(byteArrayOf(0) + "\u0000\u0001x\u0000\u0001y".toByteArray() + ByteArray(32))
            b.input.readBlock()
            b.output.writeBlock(Secrets.encode(Secrets.newKeys(SecureRandom()).public) + ByteArray(32))
            here.await()
        }
        assertThat(result.exceptionOrNull()).hasMessageThat().isEqualTo("Another key than promised")
    }

    private fun DataInputStream.readBlock() = ByteArray(readUnsignedShort()).also(::readFully)
    private fun DataOutputStream.writeBlock(bytes: ByteArray) {
        writeShort(bytes.size)
        write(bytes)
        flush()
    }

    @Test
    fun `messages arrive whole, and cannot be read or changed without the secret`() {
        val (a, b) = wire()
        val keys = List(2) { Random(it).nextBytes(32) }
        val sending = Link(a.input, a.output, keys[0], keys[1])
        val receiving = Link(b.input, b.output, keys[1], keys[0])
        runBlocking(Dispatchers.IO) {
            for (size in listOf(0, 1, 32 * 1024, 32 * 1024 + 1, 200_000)) {
                val letter = Random(size).nextBytes(size)
                sending.send { it.write(letter) }
                assertThat(receiving.receive { it.readBytes() }).isEqualTo(letter)
            }
            // Nobody has to read to the end.
            sending.send { it.write(ByteArray(100_000)) }
            sending.send("next")
            assertThat(receiving.receive { it.read() }).isEqualTo(0)
            assertThat(receiving.receive()).isEqualTo("next")
            sending.send("for somebody else")
            val stranger = Link(b.input, b.output, keys[1], keys[1])
            assertThat(runCatching { stranger.receive() }.exceptionOrNull()).isInstanceOf(NotTheSameSecret::class.java)
        }
    }

    @Test
    fun `whoever has another secret, or none, gets no further`() {
        val (here, there) = meet(Purpose.SYNC, calledsSecret = ByteArray(32))
        // Both only notice with the first message: their keys differ.
        assertThat(here.getOrThrow()!!.secret).isNotEqualTo(there.getOrThrow()!!.connection!!.secret)
        assertThat((meet(Purpose.SYNC, calledsSecret = null).first.exceptionOrNull() as Declined).answer).isEqualTo(Answer.STRANGER)
        assertThat((meet(Purpose.SYNC, answer = Answer.BUSY).first.exceptionOrNull() as Declined).answer).isEqualTo(Answer.BUSY)
    }

    @Test
    fun `a key that is no point of the curve is refused`() {
        val key = Secrets.encode(Secrets.newKeys(SecureRandom()).public)
        assertThat(Secrets.encode(Secrets.decode(key))).isEqualTo(key)
        key[63] = (key[63] + 1).toByte()
        assertThrows(IllegalArgumentException::class.java) { Secrets.decode(key) }
        assertThrows(IllegalArgumentException::class.java) { Secrets.decode(ByteArray(64) { -1 }) }
    }

    @Test
    fun `secrets are derived as RFC 5869 says`() {
        // Test case 1, whose information is one of bytes; the first block is made the same way from any text.
        val ikm = ByteArray(22) { 0x0b }
        val salt = ByteArray(13) { it.toByte() }
        val info = String(ByteArray(10) { (0x70 + it).toByte() })
        val expected = javax.crypto.Mac.getInstance("HmacSHA256").run {
            init(javax.crypto.spec.SecretKeySpec(salt, "HmacSHA256"))
            val prk = doFinal(ikm)
            assertThat(prk.joinToString("") { "%02x".format(it) }).isEqualTo("077709362c2e32df0ddc3f0dc47bba6390b6c73bb50f9c3122ec844ad7c2b3e5")
            init(javax.crypto.spec.SecretKeySpec(prk, "HmacSHA256"))
            doFinal(info.toByteArray() + 1)
        }
        assertThat(Secrets.derive(ikm, salt, info)).isEqualTo(expected)
    }
}
