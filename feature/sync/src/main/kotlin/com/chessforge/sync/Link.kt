package com.chessforge.sync

import java.io.DataInputStream
import java.io.DataOutputStream
import java.io.IOException
import java.io.InputStream
import java.io.OutputStream
import java.security.GeneralSecurityException
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** What the other side sent was not made with the same secret, or was changed on the way. */
internal class NotTheSameSecret(cause: Throwable) : IOException("The other device does not know the secret", cause)

/**
 * Messages between two devices that share two keys, one for each direction (AES-256-GCM). A message goes in pieces, each
 * with its number and a mark on the last one, so nothing can be left out, repeated, cut short or swapped unnoticed.
 */
internal class Link(private val input: DataInputStream, private val output: DataOutputStream, sending: ByteArray, receiving: ByteArray) {
    private val sendKey = SecretKeySpec(sending, "AES")
    private val receiveKey = SecretKeySpec(receiving, "AES")
    private var sent = 0L
    private var received = 0L

    private fun cipher(mode: Int, key: SecretKeySpec, number: Long) = Cipher.getInstance("AES/GCM/NoPadding").apply {
        init(mode, key, GCMParameterSpec(128, ByteArray(12) { if (it < 4) 0 else (number ushr (8 * (11 - it))).toByte() }))
    }

    /** Sends one message of any length. */
    suspend fun send(write: suspend (OutputStream) -> Unit) {
        val pieces = Pieces()
        write(pieces)
        pieces.finish()
    }

    suspend fun send(text: String) = send { it.write(text.toByteArray()) }

    /** Reads one message. What [read] leaves over is skipped. */
    suspend fun <T> receive(read: suspend (InputStream) -> T): T {
        val message = Message()
        return read(message).also { message.skipRest() }
    }

    suspend fun receive(): String = receive { stream ->
        val bytes = ByteArray(MOST_TEXT)
        var size = 0
        while (true) {
            val count = stream.read(bytes, size, bytes.size - size)
            if (count <= 0) break
            size += count
        }
        String(bytes, 0, size)
    }

    private inner class Pieces : OutputStream() {
        private val piece = ByteArray(PIECE + 1)
        private var size = 1

        override fun write(byte: Int) = write(byteArrayOf(byte.toByte()), 0, 1)

        override fun write(bytes: ByteArray, offset: Int, length: Int) {
            var from = offset
            while (from < offset + length) {
                if (size == piece.size) flushPiece(isLast = false)
                val count = minOf(piece.size - size, offset + length - from)
                bytes.copyInto(piece, size, from, from + count)
                size += count
                from += count
            }
        }

        fun finish() {
            flushPiece(isLast = true)
            output.flush()
        }

        private fun flushPiece(isLast: Boolean) {
            piece[0] = if (isLast) 1 else 0
            val closed = cipher(Cipher.ENCRYPT_MODE, sendKey, sent++).doFinal(piece, 0, size)
            output.writeInt(closed.size)
            output.write(closed)
            size = 1
        }
    }

    private inner class Message : InputStream() {
        private var piece = ByteArray(0)
        private var at = 0
        private var isLast = false

        override fun read(): Int = ByteArray(1).let { if (read(it, 0, 1) < 0) -1 else it[0].toInt() and 0xff }

        override fun read(bytes: ByteArray, offset: Int, length: Int): Int {
            if (length == 0) return 0
            while (at == piece.size) {
                if (isLast) return -1
                next()
            }
            val count = minOf(length, piece.size - at)
            piece.copyInto(bytes, offset, at, at + count)
            at += count
            return count
        }

        fun skipRest() {
            while (!isLast) next()
        }

        private fun next() {
            val size = input.readInt()
            if (size !in 17..PIECE + 17) throw IOException("A piece of $size bytes")
            val closed = ByteArray(size).also(input::readFully)
            piece = try {
                cipher(Cipher.DECRYPT_MODE, receiveKey, received++).doFinal(closed)
            } catch (problem: GeneralSecurityException) {
                throw NotTheSameSecret(problem)
            }
            isLast = piece[0] == 1.toByte()
            at = 1
        }
    }

    private companion object {
        const val PIECE = 32 * 1024
        const val MOST_TEXT = 4_096
    }
}
