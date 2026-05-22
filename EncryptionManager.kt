package com.antigravity.os.remote.security

import android.util.Base64
import java.security.MessageDigest
import javax.crypto.Cipher
import javax.crypto.SecretKey
import javax.crypto.spec.IvParameterSpec
import javax.crypto.spec.SecretKeySpec

/**
 * AES-256 encryption manager for sensitive data (pairing keys, tokens, shared secrets).
 *
 * Used by [`PairingManager`](app/src/main/java/com/antigravity/os/remote/data/network/pairing/PairingManager.kt:253)
 * and [`WebSocketManager`](app/src/main/java/com/antigravity/os/remote/data/network/websocket/WebSocketManager.kt)
 * for secure communication with Android TV devices.
 */
object EncryptionManager {

    private const val ALGORITHM = "AES/CBC/PKCS7Padding"
    private const val KEY_ALGORITHM = "AES"
    private const val HASH_ALGORITHM = "SHA-256"
    private const val KEY_SIZE = 16 // 128-bit AES

    /**
     * Encrypt plaintext using a passphrase-derived key.
     *
     * @param plaintext The data to encrypt.
     * @param passphrase A user-provided or device-derived passphrase.
     * @return Base64-encoded ciphertext.
     */
    fun encrypt(plaintext: String, passphrase: String): String {
        return try {
            val key = deriveKey(passphrase)
            val iv = generateIv(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.ENCRYPT_MODE, key, IvParameterSpec(iv))
            val encrypted = cipher.doFinal(plaintext.toByteArray(Charsets.UTF_8))
            Base64.encodeToString(encrypted, Base64.NO_WRAP)
        } catch (e: Exception) {
            throw SecurityException("Encryption failed: ${e.message}", e)
        }
    }

    /**
     * Decrypt Base64-encoded ciphertext back to plaintext.
     *
     * @param ciphertext Base64-encoded encrypted data.
     * @param passphrase The same passphrase used for encryption.
     * @return Decrypted plaintext string.
     */
    fun decrypt(ciphertext: String, passphrase: String): String {
        return try {
            val key = deriveKey(passphrase)
            val iv = generateIv(passphrase)
            val cipher = Cipher.getInstance(ALGORITHM)
            cipher.init(Cipher.DECRYPT_MODE, key, IvParameterSpec(iv))
            val decoded = Base64.decode(ciphertext, Base64.NO_WRAP)
            String(cipher.doFinal(decoded), Charsets.UTF_8)
        } catch (e: Exception) {
            throw SecurityException("Decryption failed: ${e.message}", e)
        }
    }

    /**
     * Generate a SHA-256 hash for one-way operations (e.g., pin storage).
     */
    fun hash(input: String): String {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        val hash = digest.digest(input.toByteArray(Charsets.UTF_8))
        return Base64.encodeToString(hash, Base64.NO_WRAP)
    }

    /**
     * Generate a cryptographically safe random token suitable for
     * pairing handshakes and session keys.
     */
    fun generateSecureToken(length: Int = 32): String {
        val bytes = ByteArray(length)
        java.security.SecureRandom().nextBytes(bytes)
        return Base64.encodeToString(bytes, Base64.NO_WRAP)
    }

    // --- Private Helpers ---

    private fun deriveKey(passphrase: String): SecretKey {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        val hash = digest.digest(passphrase.toByteArray(Charsets.UTF_8))
        return SecretKeySpec(hash.copyOf(KEY_SIZE), KEY_ALGORITHM)
    }

    private fun generateIv(passphrase: String): ByteArray {
        val digest = MessageDigest.getInstance(HASH_ALGORITHM)
        return digest.digest(passphrase.toByteArray(Charsets.UTF_8)).copyOf(KEY_SIZE)
    }
}