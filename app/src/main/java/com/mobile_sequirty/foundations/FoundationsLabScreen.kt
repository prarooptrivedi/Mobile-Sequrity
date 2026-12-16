package com.mobile_sequirty.foundations

import android.content.Context
import androidx.fragment.app.FragmentActivity
import com.mobile_sequirty.security.BiometricGate
import com.mobile_sequirty.security.SecureStorage
import java.io.File
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.unit.dp
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

/**
 * Phase 0 lab screen: one button per topic, results shown below.
 */
@Composable
fun FoundationsLabScreen(modifier: Modifier = Modifier) {
    val context = LocalContext.current.applicationContext
    val activity = LocalContext.current as? FragmentActivity
    val scope = rememberCoroutineScope()
    var results by remember { mutableStateOf<List<LabResult>>(emptyList()) }

    // Runs a demo in the background, then shows its results
    fun runDemo(demo: () -> List<LabResult>) {
        scope.launch {
            results = withContext(Dispatchers.IO) { demo() }
        }
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Text("Phase 0 · Foundations Lab", style = MaterialTheme.typography.headlineSmall)

        Button(
            onClick = { runDemo { SecurityModelInspector.runAll(context) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("1 · Android security model") }

        Button(
            onClick = { runDemo { KeystoreDemo.runAll(context) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("2 · Keystore vs StrongBox") }

        // Real app pattern: security/SecureStorage.kt (MASVS-STORAGE-1, CRYPTO-1, CRYPTO-2)
        Button(
            onClick = { runDemo { secureStorageDemo(context) } },
            modifier = Modifier.fillMaxWidth()
        ) { Text("3 · Secure storage (save a token)") }

        // Real app pattern: security/BiometricGate.kt (MASVS-AUTH-2, AUTH-3)
        Button(
            onClick = {
                val gate = activity?.let { BiometricGate(it) }
                if (gate == null || !gate.isAvailable()) {
                    results = listOf(
                        LabResult(
                            title = "Fingerprint approval",
                            result = "No fingerprint / face set up on this device",
                            meaning = "Add one in Settings. Emulator: ⋯ Extended controls → Fingerprint."
                        )
                    )
                } else {
                    gate.confirm(
                        title = "Confirm payment",
                        subtitle = "₹10,000 to Ramesh Kumar (demo)",
                        message = "transfer:10000:RAMESH"
                    ) { message ->
                        results = listOf(
                            LabResult(
                                title = "Fingerprint approval",
                                result = message,
                                meaning = "The fingerprint unlocked a Keystore key (CryptoObject). No true/false to fake."
                            )
                        )
                    }
                }
            },
            modifier = Modifier.fillMaxWidth()
        ) { Text("4 · Fingerprint approval (payment)") }

        results.forEach { ResultCard(it) }
    }
}

/** Saves a demo token with SecureStorage, shows what the file looks like, then reads it back. */
private fun secureStorageDemo(context: Context): List<LabResult> {
    val storage = SecureStorage(context)
    storage.saveToken("demo-refresh-token-123")

    val fileBytes = File(context.filesDir, SecureStorage.FILE_NAME).readBytes()
    val preview = fileBytes.take(16).joinToString(" ") { "%02X".format(it) }

    return listOf(
        LabResult(
            title = "What is inside the file?",
            result = "$preview …  (${fileBytes.size} bytes)",
            meaning = "Only random-looking bytes: 12-byte IV + encrypted token + 16-byte GCM tag."
        ),
        LabResult(
            title = "Read the token back",
            result = storage.readToken() ?: "nothing saved",
            meaning = "Only this app, with its Keystore key, can turn the file back into the token."
        ),
    )
}

@Composable
private fun ResultCard(item: LabResult) {
    Card(modifier = Modifier.fillMaxWidth()) {
        Column(modifier = Modifier.padding(12.dp)) {
            Text(item.title, style = MaterialTheme.typography.titleSmall)
            Text(item.result, fontFamily = FontFamily.Monospace)
            Text(item.meaning, style = MaterialTheme.typography.bodySmall)
        }
    }
}
