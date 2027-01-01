package com.chessforge.sync

import java.math.BigInteger
import java.security.AlgorithmParameters
import java.security.KeyFactory
import java.security.KeyPair
import java.security.KeyPairGenerator
import java.security.MessageDigest
import java.security.PublicKey
import java.security.SecureRandom
import java.security.interfaces.ECPublicKey
import java.security.spec.ECFieldFp
import java.security.spec.ECGenParameterSpec
import java.security.spec.ECParameterSpec
import java.security.spec.ECPoint
import java.security.spec.ECPublicKeySpec
import javax.crypto.KeyAgreement
import javax.crypto.Mac
import javax.crypto.spec.SecretKeySpec

/** The arithmetic behind a connection. Nothing of our own: P-256, HKDF and SHA-256 as every Android since 8.0 has them. */
internal object Secrets {
    private const val CURVE = "secp256r1"
    private const val BYTES = 32

    private val curve: ECParameterSpec by lazy {
        AlgorithmParameters.getInstance("EC").apply { init(ECGenParameterSpec(CURVE)) }.getParameterSpec(ECParameterSpec::class.java)
    }

    fun random(bytes: Int, random: SecureRandom): ByteArray = ByteArray(bytes).also(random::nextBytes)

    /** Each part with its length, so that no two lists of parts look the same. */
    fun hash(vararg parts: ByteArray): ByteArray = MessageDigest.getInstance("SHA-256").run {
        for (part in parts) {
            update(byteArrayOf((part.size ushr 24).toByte(), (part.size ushr 16).toByte(), (part.size ushr 8).toByte(), part.size.toByte()))
            update(part)
        }
        digest()
    }

    private fun hmac(key: ByteArray, text: ByteArray): ByteArray = Mac.getInstance("HmacSHA256").run {
        init(SecretKeySpec(key, "HmacSHA256"))
        doFinal(text)
    }

    /** HKDF (RFC 5869) for a single block, which is all that is needed here. */
    fun derive(secret: ByteArray, salt: ByteArray, purpose: String): ByteArray = hmac(hmac(salt, secret), purpose.toByteArray() + 1)

    fun newKeys(random: SecureRandom): KeyPair = KeyPairGenerator.getInstance("EC").run {
        initialize(ECGenParameterSpec(CURVE), random)
        generateKeyPair()
    }

    /** The two coordinates, one after the other. */
    fun encode(key: PublicKey): ByteArray = (key as ECPublicKey).w.run { affineX.toBlock() + affineY.toBlock() }

    private fun BigInteger.toBlock(): ByteArray = toByteArray().let { raw ->
        if (raw.size > BYTES) raw.copyOfRange(raw.size - BYTES, raw.size) else ByteArray(BYTES - raw.size) + raw
    }

    /** @throws IllegalArgumentException for anything that is not a point of the curve, which could give a secret away. */
    fun decode(bytes: ByteArray): PublicKey {
        require(bytes.size == 2 * BYTES)
        val x = BigInteger(1, bytes.copyOf(BYTES))
        val y = BigInteger(1, bytes.copyOfRange(BYTES, 2 * BYTES))
        val p = (curve.curve.field as ECFieldFp).p
        require(x < p && y < p)
        require((y * y - (x * x * x + curve.curve.a * x + curve.curve.b)).mod(p) == BigInteger.ZERO) { "Not on the curve" }
        return KeyFactory.getInstance("EC").generatePublic(ECPublicKeySpec(ECPoint(x, y), curve))
    }

    fun agree(own: KeyPair, other: PublicKey): ByteArray = KeyAgreement.getInstance("ECDH").run {
        init(own.private)
        doPhase(other, true)
        generateSecret()
    }
}
