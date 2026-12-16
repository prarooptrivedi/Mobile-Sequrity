# Security — MobileSequirty

This app is a learning and portfolio project. It follows the **OWASP MASVS** (Mobile Application Security Verification Standard). The table below shows each control, what the app does for it, and where to find the code.

Target profile: **L2 + R** (the level expected for banking apps).

## MASVS checklist

| MASVS control | What the app does | Code | Status |
|---|---|---|---|
| **STORAGE-1** Store sensitive data securely | Token encrypted with a Keystore AES-256-GCM key, saved in the private app folder | `security/SecureStorage.kt` | ✅ |
| **STORAGE-2** Prevent data leaks | `allowBackup=false`, backup + device-transfer excluded, debug logs stripped from release | `AndroidManifest.xml`, `res/xml/data_extraction_rules.xml`, `res/xml/backup_rules.xml`, `proguard-rules.pro` | ✅ |
| **CRYPTO-1** Strong, modern crypto | AES-GCM only — no ECB, no fixed IV, no MD5/SHA-1 for security | `security/SecureStorage.kt` | ✅ |
| **CRYPTO-2** Proper key management | Keys created in Android Keystore (StrongBox demo too), never in code | `security/SecureStorage.kt`, `foundations/KeystoreDemo.kt` | ✅ |
| **AUTH-1** Secure login protocols | Needs a backend: server-side auth, short-lived tokens, refresh rotation | — | ⏳ Planned (SecureBank, Phase 6) |
| **AUTH-2** Secure local authentication | `BiometricPrompt` **with a `CryptoObject`**; key needs biometrics for every use and dies when a new fingerprint is added | `security/BiometricGate.kt` | ✅ |
| **AUTH-3** Extra auth for risky actions | Fingerprint approval before a (demo) payment | `security/BiometricGate.kt`, lab screen button 4 | ✅ (demo) |
| **NETWORK-1** Secure all traffic | HTTPS only, only system CAs trusted | `res/xml/network_security_config.xml` | ✅ |
| **NETWORK-2** Certificate pinning | Template with a backup pin + expiry, ready to enable | `res/xml/network_security_config.xml` | ⏳ Enable when the API exists |
| **PLATFORM-1** Secure IPC | Only the launcher activity is exported | `AndroidManifest.xml` | ✅ |
| **PLATFORM-2** Secure WebViews | JavaScript/file access off by default, https + allow-listed hosts only | `security/SafeWebView.kt` | ✅ (helper ready) |
| **PLATFORM-3** Secure UI | `FLAG_SECURE` + `filterTouchesWhenObscured` in release builds | `security/ScreenProtection.kt`, `MainActivity.kt` | ✅ |
| **CODE-1** Up-to-date platform | `minSdk 24`, `targetSdk 36` | `app/build.gradle.kts` | ⚠️ Raise `minSdk` for a real bank app |
| **CODE-2** Force updates | Minimum-version check helper | `security/UpdatePolicy.kt` | ✅ (needs server value) |
| **CODE-3** No vulnerable libraries | AndroidX libraries via version catalog | `gradle/libs.versions.toml` | ⏳ Add dependency scanning in CI (Phase 8) |
| **CODE-4** Validate input | Account number, IFSC, amount checks; URL allow-list | `security/InputValidator.kt`, `security/SafeWebView.kt` | ✅ (server must re-check) |
| **RESILIENCE-1** Platform integrity | Play Integrity verdict checked on the server | — | ⏳ Planned (Phase 6) |
| **RESILIENCE-2** Anti-tampering | Signing-certificate fingerprint available to send to the server | `security/AppIntegrity.kt` | ⏳ Partial (server check planned) |
| **RESILIENCE-3** Anti-static analysis | R8 shrinking + obfuscation in release | `app/build.gradle.kts` | ✅ |
| **RESILIENCE-4** Anti-dynamic analysis | RASP (e.g. freeRASP) reporting to the server | — | ⏳ Planned (Phase 6) |
| **PRIVACY-1** Minimal data & permissions | Only the `INTERNET` permission | `AndroidManifest.xml` | ✅ |

## How to get a certificate pin (for NETWORK-2)

```bash
openssl s_client -connect api.your-domain.example:443 -servername api.your-domain.example </dev/null \
  | openssl x509 -pubkey -noout \
  | openssl pkey -pubin -outform der \
  | openssl dgst -sha256 -binary \
  | openssl enc -base64
```
Put the result in `network_security_config.xml`. Always add a **backup pin** (a second key you keep ready) and an **expiration** date.

## Reporting a security issue

Please don't open a public issue for security problems. Report them privately to the project owner. You'll get a reply within 7 days.

## Responsible use

This is a learning project. Only test your own installed copy. Don't use anything here to test apps or servers you don't own or have written permission to test.
