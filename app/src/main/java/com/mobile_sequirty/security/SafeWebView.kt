package com.mobile_sequirty.security

import android.net.Uri
import android.os.Build
import android.webkit.WebSettings
import android.webkit.WebView

/**
 * MASVS-PLATFORM-2: use WebViews securely.
 *
 * Usage:
 *   SafeWebView.applySafeSettings(webView)
 *   if (SafeWebView.isTrustedUrl(url)) webView.loadUrl(url)
 */
object SafeWebView {

    // Only these hosts may be opened inside the app. Change to your own domains.
    private val TRUSTED_HOSTS = setOf("www.example.com")

    fun applySafeSettings(webView: WebView) {
        webView.settings.apply {
            javaScriptEnabled = false                               // turn on ONLY if your page needs it
            allowFileAccess = false                                 // no reading of local files
            allowContentAccess = false                              // no reading of content:// data
            setGeolocationEnabled(false)
            mixedContentMode = WebSettings.MIXED_CONTENT_NEVER_ALLOW // no http inside https pages
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                safeBrowsingEnabled = true                          // Google warns about bad sites
            }
        }
    }

    /** MASVS-CODE-4: never load a URL that came from outside (deep link, intent) without checking it. */
    fun isTrustedUrl(url: String): Boolean {
        val uri = Uri.parse(url)
        return uri.scheme == "https" && uri.host in TRUSTED_HOSTS
    }
}
