package com.mobile_sequirty.security

import android.content.Context
import android.content.pm.ApplicationInfo
import android.content.pm.PackageManager
import java.security.MessageDigest

/**
 * MASVS-RESILIENCE-2: basic building blocks for tamper detection.
 *
 * ⚠️ Checks inside the app only SLOW attackers down — they can be patched out.
 * The real decision must be made on the SERVER (e.g. Play Integrity verdict, which
 * includes the app's signing certificate). Send these values to your server; don't
 * just trust them in the app.
 */
object AppIntegrity {

    /** Release builds must never be debuggable (MASVS-CODE / Top 10 M8). */
    fun isDebuggable(context: Context): Boolean =
        (context.applicationInfo.flags and ApplicationInfo.FLAG_DEBUGGABLE) != 0

    /**
     * SHA-256 fingerprint of the certificate this app was signed with.
     * A repackaged (modified) app has a different fingerprint.
     */
    @Suppress("DEPRECATION") // simplest way that works on every Android version
    fun signingCertSha256(context: Context): String? {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNATURES
        )
        val certificate = info.signatures?.firstOrNull()?.toByteArray() ?: return null
        return MessageDigest.getInstance("SHA-256")
            .digest(certificate)
            .joinToString(":") { "%02X".format(it) }
    }
}
