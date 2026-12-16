# 04 · SecureBank, Compliance & Career (Weeks 20–32)

> Part 4 of 4 · Pillar: **Banking defense architecture** — *How do we stop it, and at what cost?*
> ← [03 · RE, iOS & Malware](03-reverse-engineering-ios-and-malware.md) · [01 · Foundations (start)](01-foundations-and-lab-setup.md)

| Phase | Topic | Weeks | You finish with |
|-------|-------|-------|-----------------|
| 6 | Build SecureBank (banking-grade defense) | 20–24 | SecureBank repo + security architecture document |
| 7 | Attack your own app | 25–26 | Before/after case study |
| 8 | Compliance, process & architect skills | 27–28 | RBI control mapping + CI security pipeline |
| 9 | Certification & job readiness | 29–32 | eMAPT, polished portfolio, interview-ready |

---

## PHASE 6 — Build SecureBank: banking-grade defense
**Duration:** 5 weeks · **Weeks 20–24**

**Goal:** Design and build a demo banking app with every major control. This is your **main portfolio piece**.

**Stack:** Kotlin + Jetpack Compose + Hilt (Clean MVVM) · Spring Boot + Spring Security · PostgreSQL in Docker

### Build: access
- [ ] **Threat model first (STRIDE):** assets, attackers, entry points, data-flow diagram
- [ ] **Registration & device binding:** SIM binding by sending an SMS from the device (as UPI apps do); key pair generated in Keystore (StrongBox if available); public key registered on the server
- [ ] **Login & session:** OAuth2 / OIDC with PKCE, short-lived access tokens, refresh-token rotation, server-side session revoke, idle timeout, re-authentication for sensitive actions
- [ ] **Transaction signing:** server sends challenge → device signs with hardware-backed key unlocked via **BiometricPrompt (CryptoObject)** → server verifies → transfer runs. Each challenge **single-use** to stop replays

```
App                              Server
 |  1. request transfer  ------->  |
 |  <------- 2. challenge (nonce)  |
 |  3. BiometricPrompt unlocks     |
 |     Keystore key, signs nonce   |
 |  4. signature + payload ------> |  5. verify w/ registered public key
 |                                 |     mark nonce used, run fraud rules
 |  <------------- 6. result       |
```

### Build: protection
- [ ] **App & device integrity:** Play Integrity API standard requests, verdict checked **on the server** and bound to the transaction; use the app-access-risk verdict to spot apps that can capture the screen or control the device
- [ ] **RASP:** root, hooking/Frida, emulator, debugger and repackaging (signature) checks + app-version check before transactions. freeRASP or own checks; **the server makes the final decision**
- [ ] **Network:** TLS 1.2+, certificate pinning with backup pins and a rotation plan, request signing for payments
- [ ] **Anti-malware UX:** `FLAG_SECURE`, `filterTouchesWhenObscured`, `accessibilityDataSensitive` (Android 14+), shuffled PIN pad, warn/block when untrusted accessibility services or screen-sharing apps are active, check for an active phone call during a transfer (support-call scams)

### Build: data & response
- [ ] **Data:** store the minimum; tokens encrypted with Keystore keys; no sensitive logs; backups excluded for sensitive files
- [ ] **Server-side fraud rules:** new device + high amount, velocity limits, cooling period for new beneficiaries, unusual time or location
- [ ] **Response controls:** force update, kill switch, remote logout

### Deliverable
- [ ] **SecureBank on GitHub**
- [ ] **Security Architecture Document:** threat model, data-flow diagram, controls table mapped to **RBI DPSC** and **OWASP MASVS**, and the risks you accepted

### Interview check
- [ ] Design device binding for a UPI-style app.
- [ ] Should root detection decisions be made on the client or the server? Why?
- [ ] How do you stop someone replaying a signed transaction?

### My notes
<!-- -->

---

## PHASE 7 — Attack your own app
**Duration:** 2 weeks · **Weeks 25–26**

**Goal:** Prove your defenses work by attacking them with everything from phases 1–5.

### Do
- [ ] Bypass RASP with Frida
- [ ] Repackage the APK
- [ ] MITM the traffic
- [ ] Tamper with APIs
- [ ] Replay transactions
- [ ] Run race conditions
- [ ] Simulate an accessibility trojan
- [ ] Record which controls held and which broke → fix → test again

| Attack | Control targeted | Before (held / broke) | Fix applied | After |
|--------|------------------|-----------------------|-------------|-------|
| | | | | |

### Deliverable
- [ ] Case study — **"I built a banking app and then tried to hack it"** — with a before/after table. Strong blog post and best interview story.

### Interview check
- [ ] Tell me about a control you designed, how you bypassed it yourself, and how you fixed it.

### My notes
<!-- -->

---

## PHASE 8 — Compliance, process & architect skills
**Duration:** 2 weeks · **Weeks 27–28**

**Goal:** Speak the language of bank CISOs, auditors and regulators.

### Learn
- [ ] **RBI Master Direction on Digital Payment Security Controls (Feb 2021)** — esp. Chapter IV on mobile apps: device binding, obfuscation, session re-authentication, blocking remote access, app version checks
- [ ] **RBI Authentication Mechanisms for Digital Payment Transactions Directions, 2025** (compliance due 1 Apr 2026): at least two distinct factors per payment, SMS OTP still allowed, device biometrics encouraged, extra checks for risky payments
- [ ] **RBI Master Direction on IT Governance, Risk, Controls and Assurance Practices (2023):** what banks expect from VAPT and audits
- [ ] **CERT-In:** empanelled auditors and the 6-hour incident reporting rule
- [ ] **DPDP Act 2023 + DPDP Rules 2025:** notified Nov 2025, phased in over 18 months (full effect by May 2027)
- [ ] **Secure SDLC:** security requirements per feature, threat model per release, review checklist, SAST, secret + dependency scanning in CI, SBOM, signing-key protection
- [ ] **Risk language:** CVSS v4.0, risk acceptance, choosing controls by app risk level

### Do
- [ ] Write an **RBI control mapping** for SecureBank
- [ ] Add a **security pipeline** to SecureBank's CI (e.g. MobSF scan, dependency check, gitleaks)

### Deliverable
- [ ] Compliance mapping sheet + working CI security pipeline

### Interview check
- [ ] What does RBI expect from a mobile banking app?
- [ ] How would you set up a secure development process for a team of 15 developers?

### My notes
<!-- -->

---

## PHASE 9 — Certification & job readiness
**Duration:** 4 weeks · **Weeks 29–32**

**Goal:** Turn your work into proof that gets past HR filters and wins technical rounds.

### Do
- [ ] **eMAPT (INE):** prepare and take the exam
- [ ] **Portfolio:** clean up GitHub (SecureBank, vulnerable/fixed API, Frida scripts), 6–10 write-ups, one malware report, the case study
- [ ] **Bug bounty:** start on fintech programs on HackerOne or Bugcrowd, **strictly within published scope**
- [ ] **Resume:** new headline, projects section, keywords — VAPT, MASVS, MASTG, Frida, Burp Suite, reverse engineering, RASP, Play Integrity, RBI DPSC, device binding
- [ ] **Mock interviews:** use every "Interview check" in files 01–04 as your question bank

### Deliverable
- [ ] Certification, updated profiles, and a portfolio link you can send to any banking recruiter

---

## Certifications

| Certification | Why / when |
|---------------|------------|
| **eMAPT (INE)** — main target | Refreshed July 2025: Android + iOS with equal depth, reverse engineering and malware analysis, mapped to OWASP MASVS / MASTG. Theory + practical exam. |
| 8kSec CMSE — optional | Hands-on mobile exploitation exam tied to 8kSec's Practical Mobile Application Exploitation course. Good second credential later. |
| CEH — only if needed | Some Indian HR filters ask for it, but it doesn't prove mobile skills. Only if a target employer requires it. |

---

## Portfolio checklist (all phases)

| Item | From phase | Done |
|------|-----------|------|
| DVBA VAPT report (Android + API) | 1, 2 | ☐ |
| Vulnerable vs fixed Spring Boot API repo | 2 | ☐ |
| UnCrackable L1–L4 write-ups + Frida script library | 3 | ☐ |
| iOS VAPT report (DVIA-v2 / iGoat-Swift) | 4 | ☐ |
| Banking malware analysis report | 5 | ☐ |
| SecureBank repo + Security Architecture Document | 6 | ☐ |
| "Built it, then hacked it" case study | 7 | ☐ |
| RBI control mapping + CI security pipeline | 8 | ☐ |
| eMAPT certificate, updated Naukri / LinkedIn | 9 | ☐ |

---

## Resources and references

### Free learning resources
- **OWASP MAS** — MASVS, MASTG, MAS Crackmes: https://mas.owasp.org
- **OWASP Mobile Top 10** and **OWASP API Security Top 10**: https://owasp.org
- **Hextree free Android app hacking course** (with Google Mobile VRP): linked from https://bughunters.google.com
- **8kSec free mobile security labs**: https://8ksec.io/battle
- **Frida documentation**: https://frida.re/docs
- **Android developer docs**: Play Integrity API, Keystore, BiometricPrompt, network security config
- **Threat research blogs (banking malware):** ThreatFabric, Zimperium zLabs, Group-IB, ESET, Cleafy

**Paid, when ready:** INE eMAPT learning path + exam · 8kSec Practical Mobile Application Exploitation (CMSE) · Burp Suite Professional (once doing paid / bug bounty work).

### References used in the plan
1. RBI Master Direction on Digital Payment Security Controls (18 Feb 2021) — rbi.org.in/Scripts/NotificationUser.aspx?Id=12032
2. RBI (Authentication mechanisms for digital payment transactions) Directions, 2025 (25 Sep 2025; compliance by 1 Apr 2026) — rbi.org.in/Scripts/BS_ViewMasDirections.aspx?id=12898
3. Protectt.ai, "RBI DPSC Guidelines Explained" (Chapter IV mobile controls) — protectt.ai/blog
4. PIB, "DPDP Rules, 2025 Notified" (17 Nov 2025) — static.pib.gov.in
5. Google, Play Integrity API overview — developer.android.com/google/play/integrity
6. INE Security, enhanced eMAPT certification (July 2025) — ine.com/newsroom
7. 8kSec free Mobile Security Labs (June 2025) — 8ksec.io/battle
8. Google Bug Hunters, "Researching Android app security" (Hextree) — bughunters.google.com
9. palera1n — github.com/palera1n/palera1n; iClarified jailbreak status charts (2026)
10. Malwarebytes / BleepingComputer on WindRelay + SpyNote NFC relay (Aug 2026); Malwarebytes on RatHat (Sep 2026); Notebookcheck on ThreatFabric's Manic report (Aug 2026)

---

🎯 **Done with all 4 files?** Go back to the [portfolio checklist](#portfolio-checklist-all-phases) — every ☐ ticked means you're ready to send your portfolio link to banking recruiters.
