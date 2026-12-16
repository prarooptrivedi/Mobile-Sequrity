package com.mobile_sequirty.security

import android.content.Context
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

/**
 * Saves a secret (e.g. a login token) safely.
 *
 * MASVS-STORAGE-1 → the file is encrypted and kept in the app's private folder (sandbox)
 * MASVS-CRYPTO-1  → AES-256-GCM (encrypts AND detects tampering), random IV every time
 * MASVS-CRYPTO-2  → the key lives in the Android Keystore; the app never sees its bytes
 *
 * Usage:
 *   val storage = SecureStorage(context)
 *   storage.saveToken("eyJhbGciOi...")   // after login
 *   storage.readToken()                 // when calling the API
 *   storage.clear()                     // on logout
 */
class SecureStorage(context: Context) {

    // Private folder: only this app can open it
    private val file = File(context.filesDir, FILE_NAME)

    fun saveToken(token: String) {
        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.ENCRYPT_MODE, getOrCreateKey())   // Keystore picks a random 12-byte IV
        val encrypted = cipher.doFinal(token.toByteArray())
        file.writeBytes(cipher.iv + encrypted)               // save IV + encrypted data together
    }

    fun readToken(): String? {
        if (!file.exists()) return null
        val bytes = file.readBytes()
        val iv = bytes.copyOfRange(0, IV_SIZE)
        val encrypted = bytes.copyOfRange(IV_SIZE, bytes.size)

        val cipher = Cipher.getInstance(TRANSFORMATION)
        cipher.init(Cipher.DECRYPT_MODE, getOrCreateKey(), GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted))             // throws if the file was changed
    }

    fun clear() {
        file.delete()
    }

    /** The key is created ONCE and then reused (not on every call). */
    private fun getOrCreateKey(): SecretKey {
        val keyStore = KeyStore.getInstance(KEYSTORE).apply { load(null) }
        (keyStore.getKey(KEY_NAME, null) as? SecretKey)?.let { return it }

        val spec = KeyGenParameterSpec.Builder(
            KEY_NAME,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(spec)
        return generator.generateKey()
    }

    companion object {
        const val FILE_NAME = "secure_token.bin"
        private const val KEY_NAME = "secure_storage_key"
        private const val KEYSTORE = "AndroidKeyStore"
        private const val TRANSFORMATION = "AES/GCM/NoPadding"
        private const val IV_SIZE = 12
    }
}
