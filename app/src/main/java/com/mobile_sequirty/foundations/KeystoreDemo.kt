package com.mobile_sequirty.foundations

import android.content.Context
import android.content.pm.PackageManager
import android.os.Build
import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyInfo
import android.security.keystore.KeyProperties
import android.util.Base64
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.SecretKeyFactory
import javax.crypto.spec.GCMParameterSpec

/**
 * Phase 0 · Part 2 — Android Keystore & StrongBox.
 * 📘 Read first: 02_keystore_and_strongbox.md
 *
 * 4 simple steps:
 *   1. Does the phone have StrongBox?
 *   2. Create a key inside the Keystore
 *   3. Encrypt and decrypt a secret
 *   4. Ask where the key lives
 */
object KeystoreDemo {

    private const val KEY_NAME = "phase0_demo_key"

    fun runAll(context: Context): List<LabResult> {
        // Step 1
        val strongBox = hasStrongBox(context)

        // Step 2 — try StrongBox first, fall back to a normal key if it fails
        val key = try {
            createKey(useStrongBox = strongBox)
        } catch (e: Exception) {
            createKey(useStrongBox = false)
        }

        // Step 3
        val secret = "OTP=482913"
        val (iv, encrypted) = encrypt(key, secret)
        val decrypted = decrypt(key, iv, encrypted)

        // Step 4
        return listOf(
            LabResult(
                title = "Does this phone have StrongBox?",
                result = if (strongBox) "Yes ✅" else "No — using the normal Keystore",
                meaning = "StrongBox = a separate safe chip. Not every phone has one."
            ),
            LabResult(
                title = "Where does the key live?",
                result = whereIsTheKey(key),
                meaning = "Secure hardware means the key can't be copied off the phone."
            ),
            LabResult(
                title = "Can my app read the key bytes?",
                result = if (key.encoded == null) "No ✅ (key.encoded is null)" else "Yes ❌",
                meaning = "We can USE the key, but we can never SEE or export it."
            ),
            LabResult(
                title = "Encrypt → decrypt",
                result = "Original:  $secret\n" +
                    "Encrypted: ${Base64.encodeToString(encrypted, Base64.NO_WRAP)}\n" +
                    "Decrypted: $decrypted",
                meaning = "AES-GCM hides the data AND detects if anyone changes it."
            ),
        )
    }

    /** Step 1 — StrongBox needs Android 9+ and a phone with the chip. */
    private fun hasStrongBox(context: Context): Boolean =
        Build.VERSION.SDK_INT >= Build.VERSION_CODES.P &&
            context.packageManager.hasSystemFeature(PackageManager.FEATURE_STRONGBOX_KEYSTORE)

    /** Step 2 — create an AES-256 key INSIDE the Keystore. Our app only gets its name. */
    private fun createKey(useStrongBox: Boolean): SecretKey {
        val builder = KeyGenParameterSpec.Builder(
            KEY_NAME,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)

        if (useStrongBox && Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            builder.setIsStrongBoxBacked(true)
        }

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore")
        generator.init(builder.build())
        return generator.generateKey()
    }

    /** Step 3a — the Keystore picks a random IV for us. We keep the IV with the encrypted data. */
    private fun encrypt(key: SecretKey, text: String): Pair<ByteArray, ByteArray> {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, key)
        val encrypted = cipher.doFinal(text.toByteArray())
        return Pair(cipher.iv, encrypted)
    }

    /** Step 3b — decrypt using the same key and the saved IV. */
    private fun decrypt(key: SecretKey, iv: ByteArray, encrypted: ByteArray): String {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.DECRYPT_MODE, key, GCMParameterSpec(128, iv))
        return String(cipher.doFinal(encrypted))
    }

    /** Step 4 — ask the Keystore if the key is in secure hardware. */
    @Suppress("DEPRECATION") // isInsideSecureHardware works on every Android version
    private fun whereIsTheKey(key: SecretKey): String {
        val factory = SecretKeyFactory.getInstance(key.algorithm, "AndroidKeyStore")
        val info = factory.getKeySpec(key, KeyInfo::class.java) as KeyInfo
        return if (info.isInsideSecureHardware) "Secure hardware ✅" else "Software only ⚠️"
    }
}
