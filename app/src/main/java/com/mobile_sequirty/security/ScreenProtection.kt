package com.mobile_sequirty.security

import android.app.Activity
import android.view.WindowManager

/**
 * MASVS-PLATFORM-3: use the user interface securely.
 *
 * - FLAG_SECURE: blocks screenshots, screen recording, screen sharing and the
 *   preview in the "recent apps" screen.
 * - filterTouchesWhenObscured: ignores taps when another app draws on top of ours
 *   (stops "tapjacking" — tricking the user into tapping a hidden button).
 *
 * Call it in onCreate() of every Activity that shows sensitive data.
 */
object ScreenProtection {

    fun protect(activity: Activity) {
        activity.window.setFlags(
            WindowManager.LayoutParams.FLAG_SECURE,
            WindowManager.LayoutParams.FLAG_SECURE
        )
        activity.window.decorView.filterTouchesWhenObscured = true
    }
}
