# 01 · Foundations & Lab Setup (Week 1)

> Part 1 of 4 of the **Mobile Security Expert Roadmap** — banking-grade pentesting, reverse engineering and security architecture for Android & iOS.

| # | File | Phases | Weeks |
|---|------|--------|-------|
| **1** | **01-foundations-and-lab-setup.md** (this file) | Overview + Phase 0 | 1 |
| 2 | [02-android-pentesting-and-api-attacks.md](02-android-pentesting-and-api-attacks.md) | Phases 1–2 | 2–8 |
| 3 | [03-reverse-engineering-ios-and-malware.md](03-reverse-engineering-ios-and-malware.md) | Phases 3–5 | 9–19 |
| 4 | [04-securebank-compliance-and-career.md](04-securebank-compliance-and-career.md) | Phases 6–9 | 20–32 |

---

## The one idea everything rests on

> **Your app runs on the attacker's phone.** Anything inside the APK or IPA — code, keys, logic — will be read sooner or later. Protection inside the app only *slows attackers down*. Real security decisions are made on the server. Every phase comes back to this idea.

---

## 1. Goal and positioning

| | |
|---|---|
| **Goal** | Become the person banks and fintech companies call for mobile pentesting, reverse engineering and banking-grade app security. |
| **Identity** | **Mobile Security Architect who can break apps** — find the hole, explain the risk, design the fix in Kotlin / Spring Boot. |
| **Duration** | 10 phases, ~**32 weeks** at ~10 hrs/week (1–1.5 hrs weekdays + 3 hrs weekend). |
| **Main proof** | VAPT reports, RE write-ups, a malware analysis report, the **SecureBank** app + security architecture document, and **eMAPT**. |

### Why the profile is strong
- **Most pentesters can find a bug but cannot fix it in production code.** You can show the exact Kotlin / Spring Boot fix.
- **Most developers cannot attack.** Head start already: Frida, JADX, Ghidra, MASTG, SSL pinning bypass, Keystore/AES-GCM, FluBot case study.
- **You understand the full path** — phone → network → API → database. Most real bank breaches happen across that path.
- **You have led delivery at scale** (1.5M+ users), so you can talk about security as a team process.

### Target roles

| Role | Where | What they expect |
|------|-------|------------------|
| Mobile Application Security Engineer / Lead | Banks, fintech, UPI/payment apps, NBFCs | Test every release, guide developers, own mobile security controls |
| Mobile Pentester (VAPT) | Security firms, CERT-In empanelled auditors, Big-4 | Android + iOS + API testing, strong reports, client communication |
| Mobile Security Architect | Banks, large fintech, RASP vendors | Threat models, control design, RBI mapping, vendor evaluation, team process |

**Headline (Naukri / LinkedIn):**
`Mobile Security Architect | Android & iOS Pentesting | Reverse Engineering | Banking-Grade App Security (RBI DPSC, OWASP MASVS) | 12 yrs Android`

---

## 2. The three skill pillars

| Pillar | What it means | Main question | Proof |
|--------|---------------|---------------|-------|
| **Pentesting** | Test the app and its APIs, find holes, prove impact, write the VAPT report | *Can I break it?* | VAPT reports on practice apps |
| **Reverse engineering** | Read compiled code (APK, IPA, native `.so`), beat protections, analyse malware | *How does it really work?* | Crackme + malware write-ups |
| **Banking defense architecture** | Design layered controls, map to RBI + OWASP MASVS, understand fraud | *How do we stop it, and at what cost?* | SecureBank + architecture doc |

### How a security architect thinks
- **What are we protecting?** Money, credentials, personal data, the bank's reputation.
- **From whom?** Fraud gangs with malware, insiders, curious users, competitors, bots.
- **How much damage, and how likely?**
- **Which layers make the attack not worth the effort** — without blocking genuine users? (Strict root detection can lock out lakhs of real users on cheap / custom-ROM phones.)

---

## 3. The plan at a glance

```
W0   W4   W8   W12  W16  W20  W24  W28  W32
█                                            0 Lab & foundations
 ████                                        1 Android pentesting
     ███                                     2 API & backend attacks
        ████                                 3 Android reverse engineering
            ████                             4 iOS pentest & RE
                ███                          5 Banking fraud & malware
                   █████                     6 Build SecureBank
                        ██                   7 Attack your own app
                          ██                 8 Compliance & architect skills
                            ████             9 Certification & job readiness
```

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
| | **Total** | **32** | |

---

## 4. Lab setup

### Hardware

| Item | Recommendation | Why |
|------|----------------|-----|
| Laptop | 16 GB+ RAM; Linux/macOS easiest (Windows + WSL OK for Android) | Emulators + Burp + Ghidra + Frida need memory |
| Rooted Android phone | Used Google Pixel (easy bootloader unlock), rooted with Magisk | Real-device behaviour; RASP & Play Integrity behave differently on emulators |
| Android emulators | Android Studio emulator, **Google APIs** image (rootable) | Fast, disposable devices for every Android version |
| Mac | Any Mac running a recent Xcode | iOS tooling and re-signing |
| Jailbreakable iPhone | iPhone 8 / X with palera1n (max iOS 16), or iPhone 11 / SE 2 on a Dopamine-supported iOS | Jailbreaks depend on exact iOS version — check before buying, **never update** |

> **No Mac or iPhone yet?** Start phases 0–3 on Android. Buy iOS gear before phase 4 (~week 12).

### Software tools

| Area | Tools |
|------|-------|
| Static analysis | jadx-gui, apktool, MobSF, Ghidra (IDA Free optional) |
| Dynamic / instrumentation | Frida, objection, Medusa; r2frida (optional) |
| Root & hiding (to test detection) | Magisk, Zygisk, LSPosed, root-hiding modules |
| Traffic interception | Burp Suite (Community → Pro later), mitmproxy, apk-mitm |
| Android IPC testing | adb, drozer |
| Cross-platform apps | React Native: hermes-dec · Flutter: reFlutter, blutter |
| iOS | Frida, objection, bagbak / frida-ios-dump, class-dump, Hopper/Ghidra, Keychain-Dumper, SSL Kill Switch |
| Defense (SecureBank) | Play Integrity API, Keystore / StrongBox, BiometricPrompt, freeRASP (Talsec), Spring Security |

### Legal practice targets

| Platform | Practice apps and labs |
|----------|------------------------|
| Android | OWASP MAS Crackmes (UnCrackable L1–L4+), InsecureBankv2, AndroGoat, OVAA, DVBA, InjuredAndroid, Allsafe |
| iOS | DVIA-v2, iGoat-Swift |
| Free labs & courses | 8kSec free labs (iOS, Android, ARM); Hextree free Android app hacking course (with Google Mobile VRP) |

---

## PHASE 0 — Lab setup & security foundations
**Duration:** 1 week · **Week 1**

**Goal:** A working lab and a clear picture of how Android and iOS protect apps.

### Learn
- [ ] **Android security model:** app sandbox (one Linux user per app), permissions, SELinux, APK signing schemes v1–v4, verified boot, Keystore and StrongBox.
- [ ] **iOS security model:** sandbox, code signing & entitlements, Secure Enclave, Keychain, Data Protection classes.
- [ ] **OWASP MAS:** MASVS (what to check), MASTG (how to test), Mobile Top 10.
- [ ] **Rules of engagement:** scope, written permission, what is legal (see below).

### Do
- [ ] Root the Pixel with Magisk; set up two emulators.
- [ ] Make Burp intercept HTTPS on Android 14+ (install Burp CA as a **system** cert via a Magisk module).
- [ ] Run `frida-server` on the device and hook a simple method in your own test app.

### Deliverable
- [ ] A one-page **"my lab" checklist** you can rebuild from in an hour.

### Interview check
- [ ] Why does a user-installed CA certificate not work for app traffic on Android 7+?
- [ ] What is the difference between a Keystore key and a StrongBox key?

### My notes
<!-- Write answers, commands that worked, and gotchas here -->

---

## 6. Weekly rhythm (applies to every phase)

| When | What |
|------|------|
| Weekdays (1–1.5 hrs) | 30 min learning + 45 min hands-on in the lab |
| Weekend (~3 hrs) | Finish the week's lab and write it up |
| End of each phase | Publish the deliverable (report, write-up, repo or post) |
| Once a month | Re-solve one old crackme from scratch, without notes |

- **Writing it up is what makes it stick.** If you can't explain a bypass in a write-up, you haven't fully understood it.
- **Keep two personal libraries:** a Frida script library and a findings library (title, impact, fix, MASVS mapping). Reuse both in every test.
- **One project that keeps growing beats separate notes.** SecureBank and your reports connect every phase.
- **Learn in public:** one LinkedIn post or blog per phase.

---

## 7. Rules of engagement (legal and safe testing)

> **Only test what you are allowed to test.**
> - Your own apps, the practice apps in this plan, apps with **written permission**, and bug bounty programs **within their published scope**.
> - Never test a real bank's app or API without written authorization — unauthorized access can be an offence under India's IT Act, 2000.
> - Handle malware only inside an isolated lab — never on your personal phone/laptop OS, never with real accounts.
> - Don't publish details of unfixed bugs in real apps — use the vendor's disclosure process.

---

**Next:** once Burp and Frida run on your rooted device → [02 · Android Pentesting & API Attacks](02-android-pentesting-and-api-attacks.md)
