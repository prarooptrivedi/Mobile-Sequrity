# 4 · OWASP MAS — Easy Notes

> 🌐 Website: https://mas.owasp.org
> Every bug you report in your VAPT reports will point to a **MASVS** control. Learn these names well.

---

## The big picture

OWASP MAS is a free set of guides for mobile app security. Think of it as an **exam paper**:

| Part | Simple meaning | Like… |
|------|----------------|-------|
| **MASVS** | *What* a secure app must do | The **questions** |
| **MASTG** | *How* to test each point | The **marking guide** |
| **MASWE** | The common *mistakes* | A list of **wrong answers** |
| **MAS Crackmes** | Practice apps to hack | **Practice papers** (Phase 3) |

---

## Topic 1 · MASVS — the 8 areas

| Area | Simple question | Bad example |
|------|-----------------|-------------|
| **STORAGE** | Is sensitive data stored safely? | Token saved in plain text |
| **CRYPTO** | Is encryption done properly? | Key written in the code |
| **AUTH** | Is login done properly? | PIN checked only inside the app |
| **NETWORK** | Is network traffic safe? | App trusts any certificate |
| **PLATFORM** | Are Android features used safely? | Screen open to other apps |
| **CODE** | Is the code up to date and careful? | Old library with known bugs |
| **RESILIENCE** | Is the app hard to hack and change? | Root check removed in 1 minute |
| **PRIVACY** | Does it collect only what it needs? | Collects contacts for no reason |

Each area has numbered rules, e.g. **MASVS-STORAGE-1** = "store sensitive data safely".

---

## Topic 2 · Which level for banking?

| Profile | Meaning | Banking app? |
|---------|---------|--------------|
| **L1** | Basic security for every app | ✅ |
| **L2** | Extra security for sensitive apps | ✅ |
| **R** | Hard to reverse-engineer and tamper with | ✅ |
| **P** | Privacy | ✅ |

> ✅ **Remember:** banking app = **L2 + R**.

---

## Topic 3 · OWASP Mobile Top 10 (2024)

The 10 most common mobile risks — good for managers and report summaries:

| # | Risk | Simple example |
|---|------|----------------|
| M1 | Wrong use of credentials | API key inside the app |
| M2 | Unsafe third-party code | A bad SDK inside the app |
| M3 | Weak login / access control | Change an account ID and see someone else's balance |
| M4 | No input checking | A link opens any web page inside the app |
| M5 | Unsafe network | No certificate pinning |
| M6 | Poor privacy | Card number in logs |
| M7 | Weak app protection | No obfuscation, root check easy to bypass |
| M8 | Wrong settings | `debuggable` or `allowBackup` left on |
| M9 | Unsafe storage | Passwords in plain files |
| M10 | Weak encryption | MD5, ECB mode, hardcoded keys |

> ✅ **MASVS** = for engineers and testers. **Top 10** = for managers.

---

## Practice — find the problems in THIS folder's code

| Code | Safe? | MASVS area | Why |
|------|-------|------------|-----|
| `KeystoreDemo.kt` | ✅ Safe | CRYPTO | Key is in secure hardware and can't be read |
| `AndroidManifest.xml` → `allowBackup="true"` | ❌ For banking | STORAGE | App data can be copied out by backup |
| Debug build → `debuggable` is on | ❌ For release | PLATFORM / CODE (Top 10: M8) | Anyone with a USB cable can get into the app's folder |

**Exercise:** write the `allowBackup` problem as your first finding:
- **Title:** App data can be copied out through backup
- **MASVS:** MASVS-STORAGE-2
- **Fix:** set `android:allowBackup="false"` (or exclude sensitive files with backup rules).

---

## Quick quiz ✍️
1. What's the difference between MASVS and MASTG?
2. Name all 8 MASVS areas.
3. Which profiles apply to a banking app?

### My notes
<!-- Write your answers here -->
