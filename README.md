# Mobile-Sequrity

**Learn mobile app security by building it and by breaking it.**

An Android app (Kotlin + Jetpack Compose) that shows banking-grade security controls in real code, plus a 32-week roadmap for becoming a mobile security engineer: pentesting, reverse engineering, and security architecture for Android and iOS.

![Kotlin](https://img.shields.io/badge/Kotlin-2.2-7F52FF?logo=kotlin&logoColor=white)
![Jetpack Compose](https://img.shields.io/badge/Jetpack%20Compose-Material%203-4285F4?logo=jetpackcompose&logoColor=white)
![Android](https://img.shields.io/badge/Android-7.0%2B%20(API%2024)-3DDC84?logo=android&logoColor=white)
![OWASP MASVS](https://img.shields.io/badge/OWASP%20MASVS-L2%20%2B%20R-000000?logo=owasp&logoColor=white)

---

## The one idea behind this repo

> **Your app runs on the attacker's phone.**
> Anything inside the APK or IPA (code, keys, logic) will be read sooner or later. Protection inside the app only *slows attackers down*. Real security decisions are made on the server.

Every part of this repo comes back to that idea.

---

## What's inside

This repo has two parts.

### 1. The Android app (learning lab)

A small app with **security code you can read, run and copy**. It opens on the **Phase 0 · Foundations Lab** screen. Each button runs a live demo and shows *what happened* and *why it matters*:

| Button in the app | What it shows |
|---|---|
| **1 · Android security model** | Your app's user ID, its private folder, a blocked try at reading another app's folder, permissions, SELinux label, signing certificate and verified boot state |
| **2 · Keystore vs StrongBox** | Checks for a StrongBox chip, shows where the key lives, proves the app can't read the key bytes, then encrypts and decrypts |
| **3 · Secure storage** | Saves a token encrypted with AES-256-GCM, shows the raw file (unreadable), then reads it back |
| **4 · Fingerprint approval** | A demo payment that needs a fingerprint, using `BiometricPrompt` **with a `CryptoObject`** |

Reusable security helpers live in [`app/src/main/java/com/mobile_sequirty/security/`](app/src/main/java/com/mobile_sequirty/security):

| File | What it does |
|---|---|
| `SecureStorage.kt` | Encrypts data with a Keystore AES-256-GCM key (no hard-coded keys, no fixed IV) |
| `BiometricGate.kt` | Fingerprint approval tied to a key; the key stops working when a new fingerprint is added |
| `ScreenProtection.kt` | Blocks screenshots and overlay (tapjacking) attacks in release builds |
| `SafeWebView.kt` | Locks down WebView: JavaScript and file access off, HTTPS and allow-listed hosts only |
| `InputValidator.kt` | Checks account number, IFSC code and amount before they are used |
| `AppIntegrity.kt` | Detects debuggable builds and reads the signing-certificate fingerprint (to send to the server) |
| `UpdatePolicy.kt` | Force-update check against a minimum version from the server |

App-level hardening is also in place: `allowBackup=false`, backup and device-transfer rules, HTTPS-only network config with a certificate-pinning template, only the launcher activity exported, only the `INTERNET` permission, and R8 shrinking + obfuscation in release builds.

👉 Every control is mapped to **OWASP MASVS** (target level **L2 + R**, the level expected for banking apps) in **[SECURITY.md](SECURITY.md)**, with its status: done, partial, or planned.

### 2. The roadmap (study plan)

A step-by-step plan in [`roadmap/`](roadmap): **10 phases, about 32 weeks, at about 10 hours a week.**

| # | Phase | Weeks | You finish with |
|---|-------|-------|-----------------|
| 0 | Lab setup & security foundations | 1 | Working Android lab, Burp + Frida running |
| 1 | Android app pentesting method | 4 | Full VAPT report on a vulnerable banking app |
| 2 | Mobile API & backend attacks | 3 | API findings + "vulnerable vs fixed" Spring Boot repo |
| 3 | Android reverse engineering | 4 | Crackme write-ups, Frida script library |
| 4 | iOS pentesting & RE | 4 | iOS VAPT report |
| 5 | Banking fraud & malware analysis | 3 | Malware analysis report with defenses |
| 6 | Build SecureBank | 5 | SecureBank repo + security architecture document |
| 7 | Attack your own app | 2 | Before/after case study |
| 8 | Compliance, process & architect skills | 2 | RBI control mapping + CI security pipeline |
| 9 | Certification & job readiness | 4 | eMAPT, polished portfolio, interview-ready |

The plan is split into four files:

1. [01 · Foundations & Lab Setup](roadmap/01-foundations-and-lab-setup.md): goals, tools, lab setup, Phase 0
2. [02 · Android Pentesting & API Attacks](roadmap/02-android-pentesting-and-api-attacks.md): Phases 1–2
3. [03 · Reverse Engineering, iOS & Malware](roadmap/03-reverse-engineering-ios-and-malware.md): Phases 3–5
4. [04 · SecureBank, Compliance & Career](roadmap/04-securebank-compliance-and-career.md): Phases 6–9

A short [OWASP Mobile Security Guide (PDF)](roadmap/OWASP_Mobile_Security_Guide.pdf) is also included.

---

## How to learn with this repo

For each topic, follow three steps:

**📘 Read the note → 💻 open the code → 📱 tap the button in the app**

Start here: **[Phase 0 · Foundations: Start Here](app/src/main/java/com/mobile_sequirty/foundations/README.md)**

| # | Note | Code |
|---|------|------|
| 1 | [Android security model](app/src/main/java/com/mobile_sequirty/foundations/01_android_security_model.md) | `SecurityModelInspector.kt` |
| 2 | [Keystore and StrongBox](app/src/main/java/com/mobile_sequirty/foundations/02_keystore_and_strongbox.md) | `KeystoreDemo.kt` |
| 3 | [iOS security model](app/src/main/java/com/mobile_sequirty/foundations/03_ios_security_model.md) | Swift examples in the note |
| 4 | [OWASP MAS (MASVS + MASTG)](app/src/main/java/com/mobile_sequirty/foundations/04_owasp_mas.md) | Practice table in the note |
| 5 | [Rules of engagement](app/src/main/java/com/mobile_sequirty/foundations/05_rules_of_engagement.md) | Permission template in the note |
| 6 | [Lab setup: Burp + Frida](app/src/main/java/com/mobile_sequirty/foundations/06_lab_setup_burp_frida.md) | — |

> The `.md` files next to the code are notes only. They are not built into the app.

---

## Run the app

**You need:**
- Android Studio (latest stable). Gradle uses a JDK 21 toolchain and downloads it if needed.
- An Android device or emulator on **Android 7.0 (API 24) or newer**.
- For the fingerprint demo: a device or emulator with a **fingerprint enrolled**.

**Steps:**

```bash
git clone https://github.com/prarooptrivedi/Mobile-Sequrity.git
```

1. Open the folder in Android Studio and let Gradle sync.
2. Run the `app` configuration on your device or emulator.
3. The app opens on the Foundations Lab screen. Tap the buttons one by one.

> **Note:** Screenshots are blocked in **release** builds (`FLAG_SECURE`). Debug builds allow screenshots, so you can capture results for your notes or portfolio.

---

## Project structure

```
Mobile-Sequrity/
├── app/src/main/java/com/mobile_sequirty/
│   ├── MainActivity.kt          # Opens the lab screen, turns on screen protection in release
│   ├── foundations/             # Phase 0 notes (.md) + demo code + lab screen
│   ├── security/                # Reusable security helpers
│   └── ui/theme/                # Compose theme
├── app/src/main/res/xml/        # Network security config, backup and data-extraction rules
├── roadmap/                     # 32-week mobile security roadmap + OWASP guide (PDF)
├── SECURITY.md                  # OWASP MASVS checklist + how to report a security issue
└── README.md
```

---

## Tech stack

Kotlin · Jetpack Compose (Material 3) · Android Keystore / StrongBox · AES-256-GCM · AndroidX Biometric · Network Security Config · R8 · OWASP MASVS / MASTG

---

## ⚠️ Responsible use

This is a **learning and portfolio project**.

- Only test **your own** installed copy of this app, or apps that are built to be hacked for practice.
- Don't use anything here against apps, devices or servers you don't own or don't have **written permission** to test.

See [Rules of engagement](app/src/main/java/com/mobile_sequirty/foundations/05_rules_of_engagement.md) for a permission template.

## Reporting a security issue

Please **don't** open a public issue for security problems. Follow the steps in [SECURITY.md](SECURITY.md) to report privately.

## Feedback

Found a mistake in a note, or have an idea? Open an issue. Suggestions are welcome.
