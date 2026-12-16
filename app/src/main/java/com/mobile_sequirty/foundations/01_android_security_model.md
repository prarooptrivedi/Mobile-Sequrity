# 1 · Android Security Model — Easy Notes

> 💻 Code: [`SecurityModelInspector.kt`](SecurityModelInspector.kt)
> 📱 In the app: tap **"1 · Android security model"**

---

## The big picture

Think of an Android phone as an **apartment building**:

| In the building 🏢 | On Android 📱 |
|--------------------|---------------|
| Every flat has its own lock | Every app has its own **sandbox** |
| Visitors must ask before entering | Apps must ask for **permissions** |
| A strict security guard everyone must obey | **SELinux** |
| Every owner has an ID card | Every app has a **signature** |
| The building is inspected every morning | **Verified boot** checks the phone at every start |

Let's go through them one by one.

---

## Topic 1 · App sandbox

**In one line:** every app lives in its own locked room.

**How it works**
- When you install an app, Android gives it its **own user ID (UID)**, for example `10190`.
- The app's private files are kept in `/data/data/<package name>/`.
- Only that UID can open those files.

**Example:** a game you installed can't read your banking app's files.

**When the lock breaks** (you will test these in Phase 1)
- 🔓 The phone is **rooted** → root can open every room.
- 🔓 The app has `debuggable="true"` → anyone with a USB cable can get inside.
- 🔓 The app has `allowBackup="true"` → its data can be copied out with a backup.

> ✅ **Remember:** the sandbox protects apps **from each other**, not from root.

---

## Topic 2 · Permissions

**In one line:** an app must ask before it can use sensitive things.

| Type | Who allows it | Example |
|------|---------------|---------|
| **Normal** | Android, automatically | Internet |
| **Dangerous** | The user, with a pop-up | Camera, SMS, location |
| **Signature** | Only apps signed by the same developer (often Android itself) | Install other apps |
| **Special** | The user, from a Settings screen | Draw over other apps, Accessibility |

> ✅ **Remember:** banking malware tries to get the **special** ones (Accessibility, draw over apps) to steal OTPs and money. You'll study this in Phase 5.

---

## Topic 3 · SELinux

**In one line:** a second, stricter guard that even root must obey.

**How it works**
- Every app gets a **label**. Normal apps get `untrusted_app`.
- A rule book (the *policy*) says what each label may do.
- **Enforcing** mode = rules are applied ✅. **Permissive** mode = rules are only logged ❌.
 
**Try it:**
```bash
adb shell getenforce        # should print: Enforcing
```

> ✅ **Remember:** if a phone shows *Permissive*, treat it as unsafe.

---

## Topic 4 · APK signing

**In one line:** every app is signed by its developer, like a signature on a cheque.

**How it works**
- The developer signs the APK with a private key.
- If anyone changes even one byte, the signature no longer matches.
- Android allows an **update only if it is signed with the same key**.

| Version | Added in | Simple meaning |
|---------|----------|----------------|
| v1 | Android 1 | Old. Signs each file inside the APK. Has known weaknesses |
| v2 | Android 7 | Signs the **whole APK** at once |
| v3 | Android 9 | Like v2, plus lets a developer **change keys** safely |
| v4 | Android 11 | Extra file for fast "install while downloading" |

**Why it matters:** criminals take a real banking app, add malware, and sign it with **their own key** (this is called *repackaging*). The signature changes, so a good banking app checks it — and the **server** confirms it (Phase 6).

**Try it:**
```bash
apksigner verify --verbose --print-certs app-debug.apk
```

> ✅ **Remember:** different signature = different developer = not the real app.

---

## Topic 5 · Verified boot

**In one line:** every time the phone starts, it checks that the system hasn't been tampered with.

| Colour | What it means |
|--------|---------------|
| 🟢 Green | Normal phone, original system |
| 🟡 Yellow | Locked, but with a custom system |
| 🟠 Orange | **Bootloader unlocked** — anything can run (rooted phones) |
| 🔴 Red | Check failed |

**Why it matters:** to root a Pixel you must unlock the bootloader → the phone becomes 🟠 orange → Google's **Play Integrity** check can detect it, and the **server** can block risky actions.

**Try it:**
```bash
adb shell getprop ro.boot.verifiedbootstate
```

> ✅ **Remember:** app-side root checks are easy to fool; a server-side Play Integrity check is much harder.

---

## What the code does

Open [`SecurityModelInspector.kt`](SecurityModelInspector.kt). There is **one small function per topic**:

| Function | Topic | What you'll see in the app |
|----------|-------|----------------------------|
| `checkMyUid()` | 1 Sandbox | Your app's UID, e.g. `10190` |
| `checkMyFolder()` | 1 Sandbox | Your private folder path |
| `checkOtherAppFolder()` | 1 Sandbox | "Blocked ✅" — you can't open another app's folder |
| `checkPermissions()` | 2 Permissions | Internet = allowed automatically, Camera = not allowed |
| `checkSelinuxLabel()` | 3 SELinux | Something like `u:r:untrusted_app:s0:c190,...` |
| `checkSignature()` | 4 Signing | The SHA-256 fingerprint of your debug key |
| `checkBootState()` | 5 Verified boot | `green` on a normal phone, `orange` on a rooted one (some phones hide it) |

---

## Quick quiz ✍️
1. Why can't one app read another app's files?
2. Name the 3 things that break the sandbox.
3. Which permission type does banking malware want most?
4. Why can't a repackaged APK update the real app?
5. What colour is a rooted Pixel's boot state?

### My notes
<!-- Write your answers here -->
