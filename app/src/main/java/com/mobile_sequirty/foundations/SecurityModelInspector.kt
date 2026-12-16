package com.mobile_sequirty.foundations

import android.Manifest
import android.content.Context
import android.content.pm.PackageManager
import android.os.Process
import java.io.File
import java.security.MessageDigest

/**
 * Phase 0 · Part 1 — Android security model.
 * 📘 Read first: 01_android_security_model.md
 *
 * One small function per topic. Each one only READS information.
 */
object SecurityModelInspector {

    fun runAll(context: Context): List<LabResult> = listOf(
        checkMyUid(),
        checkMyFolder(context),
        checkOtherAppFolder(),
        checkPermissions(context),
        checkSelinuxLabel(),
        checkSignature(context),
        checkBootState(),
    )

    // ── Topic 1 · Sandbox ───────────────────────────────────

    /** Every app gets its own Linux user ID (UID). */
    private fun checkMyUid(): LabResult {
        val uid = Process.myUid()
        return LabResult(
            title = "My app's user ID (UID)",
            result = "UID = $uid",
            meaning = "No other app on this phone has this ID."
        )
    }

    /** The app's private folder. Only our UID can open it. */
    private fun checkMyFolder(context: Context): LabResult {
        val folder = context.applicationInfo.dataDir
        return LabResult(
            title = "My private folder",
            result = folder,
            meaning = "Only my app can open this folder (unless the phone is rooted)."
        )
    }

    /** Try to open another app's folder. This should FAIL. */
    private fun checkOtherAppFolder(): LabResult {
        val files = File("/data/data/com.android.settings").listFiles()
        val result = if (files == null) "Blocked ✅" else "Opened ❌ — sandbox is broken!"
        return LabResult(
            title = "Open the Settings app's folder",
            result = result,
            meaning = "The sandbox stops apps from reading each other's files."
        )
    }

    // ── Topic 2 · Permissions ───────────────────────────────

    /** INTERNET is "normal" (auto-allowed). CAMERA is "dangerous" (user must allow). */
    private fun checkPermissions(context: Context): LabResult {
        fun isAllowed(permission: String) =
            context.checkSelfPermission(permission) == PackageManager.PERMISSION_GRANTED

        val internet = if (isAllowed(Manifest.permission.INTERNET)) "allowed" else "not allowed"
        val camera = if (isAllowed(Manifest.permission.CAMERA)) "allowed" else "not allowed"
        return LabResult(
            title = "Permissions",
            result = "Internet: $internet\nCamera: $camera",
            meaning = "Normal permissions are given automatically. Dangerous ones need the user to say yes."
        )
    }

    // ── Topic 3 · SELinux ───────────────────────────────────

    /** Every process has a SELinux label. Normal apps get "untrusted_app". */
    private fun checkSelinuxLabel(): LabResult {
        val label = try {
            File("/proc/self/attr/current").readText().trim('\u0000', '\n', ' ')
        } catch (e: Exception) {
            "Could not read"
        }
        return LabResult(
            title = "My SELinux label",
            result = label,
            meaning = "'untrusted_app' = a normal app with the strictest rules."
        )
    }

    // ── Topic 4 · APK signing ───────────────────────────────

    /** The fingerprint of the certificate this app was signed with. */
    @Suppress("DEPRECATION") // simplest way to read the certificate on every Android version
    private fun checkSignature(context: Context): LabResult {
        val info = context.packageManager.getPackageInfo(
            context.packageName,
            PackageManager.GET_SIGNATURES
        )
        val certificate = info.signatures?.firstOrNull()?.toByteArray()
        val fingerprint = if (certificate == null) "Not found" else sha256(certificate)
        return LabResult(
            title = "My signing certificate (SHA-256)",
            result = fingerprint,
            meaning = "A modified (repackaged) app would show a different fingerprint."
        )
    }

    private fun sha256(bytes: ByteArray): String =
        MessageDigest.getInstance("SHA-256")
            .digest(bytes)
            .joinToString(":") { "%02X".format(it) }

    // ── Topic 5 · Verified boot ─────────────────────────────

    /** green = normal phone, orange = bootloader unlocked (rooted). */
    private fun checkBootState(): LabResult {
        val state = try {
            Runtime.getRuntime()
                .exec(arrayOf("getprop", "ro.boot.verifiedbootstate"))
                .inputStream.bufferedReader().readText().trim()
        } catch (e: Exception) {
            ""
        }
        return LabResult(
            title = "Verified boot state",
            result = state.ifEmpty { "Hidden on this phone" },
            meaning = "orange = bootloader unlocked. Play Integrity reports this to the server."
        )
    }
}
