package com.mobile_sequirty

import android.os.Bundle
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.ui.Modifier
import androidx.fragment.app.FragmentActivity
import com.mobile_sequirty.foundations.FoundationsLabScreen
import com.mobile_sequirty.security.AppIntegrity
import com.mobile_sequirty.security.ScreenProtection
import com.mobile_sequirty.ui.theme.MobileSequirtyTheme

// FragmentActivity (instead of ComponentActivity) is needed by BiometricPrompt.
class MainActivity : FragmentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            MobileSequirtyTheme {
                Scaffold(modifier = Modifier.fillMaxSize()) { innerPadding ->
                    FoundationsLabScreen(modifier = Modifier.padding(innerPadding))
                }
            }
        }

        // MASVS-PLATFORM-3: block screenshots + overlay taps in RELEASE builds.
        // (Debug builds stay screenshot-friendly so you can capture your portfolio.)
        if (!AppIntegrity.isDebuggable(this)) {
            ScreenProtection.protect(this)
        }
    }
}
