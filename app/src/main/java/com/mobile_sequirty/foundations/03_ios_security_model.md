# 3 · iOS Security Model — Easy Notes

> 📘 Theory only for now (this is an Android project). You'll practise iOS in **Phase 4** with a Mac and an iPhone.
> Tip: for each topic, remember the **Android twin** — interviewers love asking "and how is it done on iOS?"

---

## Topic 1 · App sandbox

**In one line:** like Android, every iOS app lives in its own locked box (called a *container*).

- Each app gets its own folders: `Documents`, `Library`, `tmp`.
- An app can't read another app's container.
- Apps can share only through special doors: App Groups, shared Keychain, links.

🤖 **Android twin:** one Linux user ID per app.

---

## Topic 2 · Code signing & entitlements

**In one line:** iPhone runs **only code that Apple has approved**.

- Every app must be signed with a certificate Apple trusts. Unsigned code simply won't run.
- **Entitlements** = special powers written into the signature (e.g. "can use push notifications", "can open these web links"). They can't be changed without re-signing.
- App Store apps are also **encrypted**. To study one, you first decrypt it on a jailbroken iPhone (Phase 4).

**Why it matters:** this is why iOS needs a **jailbreak** to do things Android does with root.

🤖 **Android twin:** APK signing — but Android lets you install apps signed by anyone.

---

## Topic 3 · Secure Enclave

**In one line:** a separate safe chip inside the iPhone — Apple's version of StrongBox.

- Stores Face ID / Touch ID data.
- Apps can create a key **inside** it. The key never comes out; the chip only *signs* data for you.

🤖 **Android twin:** StrongBox.

---

## Topic 4 · Keychain

**In one line:** iOS's safe for small secrets like tokens and passwords.

You decide **when** a secret can be read:

| Setting | Can be read | Copied to a new phone via backup? |
|---------|-------------|-----------------------------------|
| `WhenUnlocked` | Only when the phone is unlocked | Yes |
| `AfterFirstUnlock` | After the first unlock since restart | Yes |
| `WhenUnlockedThisDeviceOnly` | Only when unlocked | **No** ✅ |
| `WhenPasscodeSetThisDeviceOnly` | Only when unlocked **and** a passcode is set | **No** ✅ |

> ✅ **For a banking token use a `…ThisDeviceOnly` option**, so the token can never move to another phone.

⚠️ Keychain items **stay even after the app is deleted** — clear them on the first launch after reinstall.

🤖 **Android twin:** Keystore + encrypted storage.

---

## Topic 5 · Data Protection (files)

**In one line:** iOS can lock files whenever the phone is locked.

| Class | File can be read |
|-------|------------------|
| `Complete` | Only while the phone is unlocked — **best for banking data** |
| `CompleteUnlessOpen` | Files already open keep working after lock |
| `CompleteUntilFirstUserAuthentication` | After the first unlock since restart (**the default**) |
| `None` | Always — avoid for sensitive data |

---

## Topic 6 · The classic Face ID mistake ⚠️

**Wrong ❌:** the app asks "did Face ID pass?" and gets back `true`/`false`. Frida can simply change `false` to `true`.

**Right ✅:** keep a key or secret in the Keychain / Secure Enclave that **only unlocks after a real Face ID match**. No real face = no key = no access.

🤖 **Android twin:** `BiometricPrompt` **with a `CryptoObject`**.

---

## Small Swift examples (for Phase 4)

### Save a token safely
```swift
let item: [String: Any] = [
    kSecClass as String: kSecClassGenericPassword,
    kSecAttrAccount as String: "refresh_token",
    kSecValueData as String: Data(token.utf8),
    // readable only when unlocked, never copied to another phone
    kSecAttrAccessible as String: kSecAttrAccessibleWhenUnlockedThisDeviceOnly
]
SecItemAdd(item as CFDictionary, nil)
```

### Save a file safely
```swift
try data.write(to: fileURL, options: .completeFileProtection)
```

---

## Android ↔ iOS cheat sheet

| Idea | Android | iOS |
|------|---------|-----|
| Each app in its own box | Sandbox (UID per app) | Container |
| Only trusted code runs | APK signature | Apple code signing |
| Safe chip for keys | StrongBox | Secure Enclave |
| Store secrets | Keystore | Keychain |
| Secure fingerprint/face login | BiometricPrompt + CryptoObject | Keychain item with biometry |
| "Is this phone safe?" check | Play Integrity | App Attest |
| Break the protections | Root (Magisk) | Jailbreak |

---

## Quick quiz ✍️
1. Why can't an iPhone run any app you download from the internet?
2. Which Keychain setting would you pick for a banking token, and why?
3. Why is checking only "Face ID passed = true" unsafe?

### My notes
<!-- Write your answers here -->
