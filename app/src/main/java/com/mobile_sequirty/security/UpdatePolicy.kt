package com.mobile_sequirty.security

import android.content.Context
import androidx.core.content.pm.PackageInfoCompat

/**
 * MASVS-CODE-2: the app can force users to update.
 *
 * How it works in a real app:
 *  1. On start, the app asks the server: "what is the minimum allowed version?"
 *  2. If this app is older, show "Please update" and stop (send the user to the Play Store).
 * This lets the bank switch off old versions that have known security bugs.
 */
object UpdatePolicy {

    fun currentVersionCode(context: Context): Long {
        val info = context.packageManager.getPackageInfo(context.packageName, 0)
        return PackageInfoCompat.getLongVersionCode(info)
    }

    fun isUpdateRequired(context: Context, minimumVersionFromServer: Long): Boolean =
        currentVersionCode(context) < minimumVersionFromServer
}
