package com.mobile_sequirty.security

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyPermanentlyInvalidatedException
import android.security.keystore.KeyProperties
import androidx.biometric.BiometricManager
import androidx.biometric.BiometricManager.Authenticators.BIOMETRIC_STRONG
import androidx.biometric.BiometricPrompt
import androidx.core.content.ContextCompat
import androidx.fragment.app.FragmentActivity
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey

/**
 * Fingerprint / face approval done the RIGHT way.
 *
 * MASVS-AUTH-2 → BiometricPrompt WITH a CryptoObject: the fingerprint unlocks a Keystore key.
 *                There is no true/false inside the app to fake — no real finger, no working key.
 * MASVS-AUTH-3 → use it before risky actions (payments, adding a payee, changing PIN).
 *
 * In a real bank app the unlocked key would SIGN a one-time challenge from the server
 * (see SECURITY.md). Here we encrypt a message to prove the key was unlocked.
 */
class BiometricGate(private val activity: FragmentActivity) {

    /** True if the phone has a strong biometric (fingerprint / face) enrolled. */
    fun isAvailable(): Boolean =
        BiometricManager.from(activity).canAuthenticate(BIOMETRIC_STRONG) ==
            BiometricManager.BIOMETRIC_SUCCESS

    fun confirm(title: String, subtitle: String, message: String, onResult: (String) -> Unit) {
        // 1. Prepare a cipher with a key that ONLY works after a real biometric match
        val cipher = try {
            Cipher.getInstance("AES/GCM/NoPadding").apply {
                init(Cipher.ENCRYPT_MODE, getOrCreateKey())
            }
        } catch (e: KeyPermanentlyInvalidatedException) {
            // A new fingerprint was added → the old key was destroyed (that's the protection!)
            deleteKey()
            onResult("Fingerprints changed on this phone — key reset. Please try again.")
            return
        } catch (e: Exception) {
            onResult("Cannot start: ${e.message}")
            return
        }

        // 2. What happens after the prompt
        val callback = object : BiometricPrompt.AuthenticationCallback() {
            override fun onAuthenticationSucceeded(result: BiometricPrompt.AuthenticationResult) {
                val unlockedCipher = result.cryptoObject?.cipher
                if (unlockedCipher == null) {
                    onResult("No unlocked key returned")
                    return
                }
                val encrypted = unlockedCipher.doFinal(message.toByteArray())
                onResult("Approved ✅ — the unlocked key encrypted ${encrypted.size} bytes")
            }

            override fun onAuthenticationError(errorCode: Int, errString: CharSequence) {
                onResult("Not approved: $errString")
            }
        }

        // 3. Show the prompt. The CryptoObject is what makes it secure.
        val promptInfo = BiometricPrompt.PromptInfo.Builder()
            .setTitle(title)
            .setSubtitle(subtitle)
            .setNegativeButtonText("Cancel")
            .setAllowedAuthenticators(BIOMETRIC_STRONG)
            .build()

        BiometricPrompt(activity, ContextCompat.getMainExecutor(activity), callback)
            .authenticate(promptInfo, BiometricPrompt.CryptoObject(cipher))
    }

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
            .setUserAuthenticationRequired(true)          // needs fingerprint/face for EVERY use
            .setInvalidatedByBiometricEnrollment(true)    // new fingerprint added → key destroyed
            .build()

        val generator = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, KEYSTORE)
        generator.init(spec)
        return generator.generateKey()
    }

    private fun deleteKey() {
        KeyStore.getInstance(KEYSTORE).apply { load(null) }.deleteEntry(KEY_NAME)
    }

    private companion object {
        const val KEY_NAME = "biometric_gate_key"
        const val KEYSTORE = "AndroidKeyStore"
    }
}
