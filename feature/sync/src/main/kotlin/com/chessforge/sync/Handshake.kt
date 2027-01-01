package com.chessforge.sync

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.security.MessageDigest
import java.security.SecureRandom

/** What a device wants when it calls another. */
internal enum class Purpose {
    /** To know who is there. */
    LOOK,

    /** To become known to each other, with a code that both people see. */
    PAIR,

    /** To exchange what is new. Only for those who know each other. */
    SYNC,
}

internal enum class Answer { HERE, STRANGER, BUSY }

/** The device on the other side. [name] is what its owner calls it. */
internal data class Device(val id: String, val name: String)

/** A connection on which both sides have proved that they share a secret, or, for [Purpose.PAIR], show the same [code]. */
internal class Connection(val other: Device, val link: Link, val code: String, val secret: ByteArray)

/** Somebody with the same username has called, and listens at [port]. [connection] is null if that was all. */
internal class Call(val purpose: Purpose, val port: Int, val connection: Connection?)

/** The other device has answered, but not with what was asked for. */
internal class Declined(val answer: Answer) : IOException("$answer")

/**
 * How two devices begin to talk.
 *
 * Whoever is called answers only those who name the same username, and only ever sees a hash of it. Both then make keys for this one
 * connection. Devices that know each other mix in the secret they share, and without it nobody can read a word. Devices that do not
 * yet know each other work out a code of six digits from everything that was said; whoever sits in between would have to guess it, for
 * the one who is called has to commit to their key before seeing the caller's.
 */
internal class Handshake(private val random: SecureRandom) {
    /** Where this device can be called itself. */
    @Volatile var port = 0


    /** Calls a device. Returns null for [Purpose.LOOK], which is over when [onSeen] has been told who is there. */
    fun call(input: DataInputStream, output: DataOutputStream, me: Device, username: ByteArray, purpose: Purpose, secretOf: (String) -> ByteArray?, onSeen: (Device) -> Unit = {}): Connection? {
        val hello = message { writeInt(MAGIC); writeByte(purpose.ordinal); writeShort(port); write(username); writeUTF(me.id); writeUTF(me.name) }
        output.writeBlock(hello)
        val reply = input.readBlock()
        val (answer, other, commitment) = DataInputStream(reply.inputStream()).run {
            val answer = Answer.entries.getOrNull(readByte().toInt()) ?: throw IOException("No answer")
            Triple(answer, Device(readUTF().take(MOST_ID), readUTF().take(MOST_NAME)), ByteArray(HASH).also(::readFully))
        }
        onSeen(other)
        if (purpose == Purpose.LOOK) return null
        if (answer != Answer.HERE) throw Declined(answer)
        val secret = if (purpose == Purpose.SYNC) secretOf(other.id) ?: throw Declined(Answer.STRANGER) else ByteArray(0)
        val keys = Secrets.newKeys(random)
        val mine = Secrets.encode(keys.public) + Secrets.random(HASH, random)
        output.writeBlock(mine)
        val theirs = input.readBlock()
        if (!MessageDigest.isEqual(Secrets.hash(theirs), commitment)) throw IOException("Another key than promised")
        return connect(input, output, other, Secrets.agree(keys, theirs.key()), secret, Secrets.hash(hello, reply, mine, theirs), isCaller = true)
    }

    /**
     * Answers a call. Returns null if it was for somebody else.
     *
     * @param answerTo what to say to a device with this id that wants this.
     */
    fun answer(
        input: DataInputStream,
        output: DataOutputStream,
        me: Device,
        username: ByteArray,
        secretOf: (String) -> ByteArray?,
        answerTo: (Purpose, String) -> Answer,
    ): Call? {
        val hello = input.readBlock()
        val (purpose, port, other) = DataInputStream(hello.inputStream()).run {
            if (readInt() != MAGIC) throw IOException("Not for us")
            val purpose = Purpose.entries.getOrNull(readByte().toInt()) ?: throw IOException("Nothing we know")
            val port = readUnsignedShort()
            // Whoever does not know the name does not even learn who is here.
            if (!MessageDigest.isEqual(ByteArray(HASH).also(::readFully), username)) return null
            Triple(purpose, port, Device(readUTF().take(MOST_ID), readUTF().take(MOST_NAME)))
        }
        val secret = if (purpose == Purpose.SYNC) secretOf(other.id) else ByteArray(0)
        val answer = if (purpose == Purpose.LOOK) Answer.HERE else if (secret == null) Answer.STRANGER else answerTo(purpose, other.id)
        val keys = Secrets.newKeys(random)
        val mine = Secrets.encode(keys.public) + Secrets.random(HASH, random)
        val reply = message { writeByte(answer.ordinal); writeUTF(me.id); writeUTF(me.name); write(Secrets.hash(mine)) }
        output.writeBlock(reply)
        if (purpose == Purpose.LOOK || answer != Answer.HERE || secret == null) return Call(purpose, port, null)
        val theirs = input.readBlock()
        output.writeBlock(mine)
        return Call(purpose, port, connect(input, output, other, Secrets.agree(keys, theirs.key()), secret, Secrets.hash(hello, reply, theirs, mine), isCaller = false))
    }

    private fun connect(input: DataInputStream, output: DataOutputStream, other: Device, agreed: ByteArray, secret: ByteArray, said: ByteArray, isCaller: Boolean): Connection {
        val shared = Secrets.hash(agreed, secret)
        val caller = Secrets.derive(shared, said, "caller")
        val called = Secrets.derive(shared, said, "called")
        val number = Secrets.derive(shared, said, "code").take(4).fold(0L) { sum, byte -> sum * 256 + (byte.toInt() and 0xff) } % 1_000_000
        return Connection(
            other,
            Link(input, output, if (isCaller) caller else called, if (isCaller) called else caller),
            "$number".padStart(6, '0'),
            Secrets.derive(shared, said, "from now on"),
        )
    }

    private fun ByteArray.key() = try {
        require(size == KEY + HASH)
        Secrets.decode(copyOf(KEY))
    } catch (problem: IllegalArgumentException) {
        throw IOException("No key", problem)
    }

    private fun message(write: DataOutputStream.() -> Unit): ByteArray = java.io.ByteArrayOutputStream().also { DataOutputStream(it).write() }.toByteArray()

    private fun DataOutputStream.writeBlock(bytes: ByteArray) {
        writeShort(bytes.size)
        write(bytes)
        flush()
    }

    private fun DataInputStream.readBlock(): ByteArray {
        val size = readUnsignedShort()
        if (size > MOST_BLOCK) throw IOException("Too much for a greeting")
        return ByteArray(size).also(::readFully)
    }

    companion object {
        private const val MAGIC = 0x43465331 // "CFS1": a change to the protocol needs another one.
        private const val HASH = 32
        private const val KEY = 64
        private const val MOST_BLOCK = 2_048
        private const val MOST_ID = 64
        private const val MOST_NAME = 64
    }
}
