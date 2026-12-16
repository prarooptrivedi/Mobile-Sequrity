# 6 · Lab Setup — Root, Emulators, Burp on Android 14+, Frida

> Code for this note: [`HttpsProbe.kt`](HttpsProbe.kt), [`FridaTarget.kt`](FridaTarget.kt), [`hook_pin_checker.js`](hook_pin_checker.js)
> Run: lab screen → **3 · HTTPS probe** and **4 · Frida target**
> Deliverable at the end: your one-page **"my lab" checklist**.

⚠️ Use a **dedicated test phone**. Unlocking the bootloader **wipes the phone**. Re-read [05_rules_of_engagement.md](05_rules_of_engagement.md).

---

## Part A — Emulators (no hardware needed)

### Theory
- Android Studio offers three image types: **Google Play** (like a retail phone, `adb root` not allowed), **Google APIs** (`adb root` allowed — use these), and AOSP.
- Emulators are fast and disposable, but RASP SDKs and Play Integrity treat them differently from real phones. That's why you also want a real rooted Pixel.

### Do
1. Android Studio → **Device Manager** → create two virtual devices:
   - **Lab-A34**: Pixel, **Android 14 (API 34), Google APIs** image (arm64 on an Apple Silicon Mac).
   - **Lab-A30**: Pixel, **Android 11 (API 30), Google APIs** image — an older version to compare behaviour.
2. Check root:
   ```bash
   adb root            # "restarting adbd as root"
   adb shell id        # uid=0(root)
   ```
3. Optional: put Magisk on an emulator with the open-source *rootAVD* script, if you want to practise Magisk without a phone.

---

## Part B — Root the Pixel with Magisk

### Theory
- Magisk is **"systemless" root**: it patches the boot image (or `init_boot` image on phones that **launched with Android 13+**, e.g. Pixel 7 and later) instead of changing `/system`.
- It needs an **unlocked bootloader** → verified boot state becomes **orange** (see note 01 §1.5) → the phone fails Play Integrity's strong check. Remember that when you build SecureBank.

### Do (outline — always follow the current official Magisk install guide for your exact model)
1. Settings → About phone → tap *Build number* 7× → Developer options → enable **OEM unlocking** and **USB debugging**.
2. Unlock (⚠️ wipes data):
   ```bash
   adb reboot bootloader
   fastboot flashing unlock
   ```
3. Download the **factory image matching your exact build** from Google, extract `boot.img` (or `init_boot.img` on Pixel 7+).
4. Install the Magisk app → **Install → Select and patch a file** → pick the image.
5. Flash the patched image:
   ```bash
   adb pull /sdcard/Download/magisk_patched-XXXX.img
   adb reboot bootloader
   fastboot flash init_boot magisk_patched-XXXX.img   # Pixel 7+ ; use "boot" on older Pixels
   fastboot reboot
   ```
6. Check: `adb shell su -c id` → `uid=0(root)` (approve the Magisk prompt on the phone).

---

## Part C — Burp intercepting HTTPS on Android 14+

### Theory

**Why can't you just install Burp's certificate?** Android has two certificate stores:
- **System CAs** — shipped with the OS.
- **User CAs** — the ones *you* install in Settings.

Since **Android 7.0 (API 24)**, apps that target API 24+ **trust only system CAs by default**. The default network security config is effectively:
```xml
<base-config cleartextTrafficPermitted="false">
    <trust-anchors>
        <certificates src="system" />   <!-- user certificates are NOT listed -->
    </trust-anchors>
</base-config>
```
So Burp's CA installed as a user certificate is ignored, and the app fails with `SSLHandshakeException: Trust anchor for certification path not found`.

**What changed in Android 14:** system CAs moved from `/system/etc/security/cacerts` into the **Conscrypt APEX module** (`/apex/com.android.conscrypt/cacerts`), which Google can update through Play system updates. The old trick of copying a cert into `/system/...` no longer works. You need a **Magisk module that injects your user certificates into the APEX mount** for every app (for example *AlwaysTrustUserCerts* — check the module's release notes say it supports your Android version).

### Interview answer: user CA on Android 7+
> From Android 7, apps targeting API 24+ trust only the **system** CA store unless their **network security config** explicitly adds `<certificates src="user"/>`. That stops a user — or malware that tricks a user — from installing a CA and silently intercepting every app's TLS traffic. Testers get around it on a rooted device by moving their proxy CA into the system store (on Android 14+, into the Conscrypt APEX with a Magisk module), by repackaging the app with a debug network config (apk-mitm), or by hooking the trust manager with Frida. Certificate **pinning** is a separate, extra layer on top.

### Do
1. **Burp:** Proxy → Proxy settings → edit the listener → bind to **All interfaces**, port **8080**.
2. **Point the phone at Burp** (laptop and phone on the same Wi-Fi):
   ```bash
   adb shell settings put global http_proxy <laptop-ip>:8080
   # remove it later with:
   adb shell settings put global http_proxy :0
   ```
   Emulator alternative: Extended controls (⋯) → Settings → Proxy → manual proxy `127.0.0.1`, port `8080` (here 127.0.0.1 means your laptop, because the emulator's proxy runs on the host).
3. **Get the certificate:** Burp → Proxy settings → *Import / export CA certificate* → **Certificate in DER format** → `burp.der`, then:
   ```bash
   openssl x509 -inform DER -in burp.der -out burp.pem
   adb push burp.pem /sdcard/Download/burp.pem
   ```
4. **Install it as a user CA:** Settings → Security & privacy → More security settings → Encryption & credentials → **Install a certificate → CA certificate** → pick `burp.pem`.
5. **Run the app's HTTPS probe now (before step 6).** It should fail with *Trust anchor … not found* → you have just proven the interview answer.
6. **Promote it to system:** install the Magisk module in the Magisk app → Modules → *Install from storage* → reboot. Check Settings → Encryption & credentials → **Trusted credentials → System** tab shows *PortSwigger CA*.
7. **Run the HTTPS probe again** → `HTTP 200`, server cert issued by `CN=PortSwigger CA…`, and the request appears in Burp → Proxy → HTTP history. ✅

### Code — [`HttpsProbe.kt`](HttpsProbe.kt)
- Makes a normal `HttpsURLConnection` request to `https://example.com/` — **no special trust settings**, exactly like a typical app.
- On success it prints the HTTP code and the **issuer of the server certificate**. Through Burp the issuer is *PortSwigger CA* instead of the real CA — that's the man-in-the-middle, visible.
- On `SSLHandshakeException` it explains which trust step failed.
- Uses the `INTERNET` permission added to `AndroidManifest.xml`.

**Extra exercise (then undo it):** create `res/xml/network_security_config.xml` with the block below, reference it from the manifest with `android:networkSecurityConfig="@xml/network_security_config"`, and see the probe work with only a *user* CA in **debug** builds.
```xml
<network-security-config>
    <debug-overrides>
        <trust-anchors>
            <certificates src="user" />   <!-- debug builds only; never in base-config for release -->
        </trust-anchors>
    </debug-overrides>
</network-security-config>
```
A release build with `<certificates src="user"/>` in `base-config` is a **MASVS-NETWORK-1 finding**.

---

## Part D — Frida: hook a method in your own app

### Theory
- **frida-server** runs as root on the phone. When you attach, it **injects an agent** (a shared library with a JavaScript engine) into the target app's process.
- Your JavaScript runs **inside the app**. The **Java bridge** (`Java.perform`, `Java.use`) talks to the Android runtime (ART) and can **replace a method's implementation** while the app runs. No APK change, no re-signing.
- **Spawn** (`-f <package>`) starts the app with the hook already in place — needed for checks that run at startup (like root detection). **Attach** (`-n <name>` / `-p <pid>`) hooks an app that is already running.
- **Lesson for defenders:** any `true/false` decision made only in the app can be flipped with a few lines of JS. That's why real decisions go to the server, and why Phase 3 teaches Frida *detection* — which also only slows attackers down.

> Frida 17 note: the `frida` command-line REPL still includes the Java bridge, so `Java.perform` works as below. If you later build scripts with `frida-compile` / your own agent, you need to bundle the `frida-java-bridge` package yourself.

### Do
1. Install the tools on the laptop:
   ```bash
   pip install frida-tools
   frida --version                       # e.g. 17.x.y
   ```
2. Download **frida-server with exactly the same version** for your device's CPU (`android-arm64` for real phones and Apple Silicon emulators) from the official GitHub releases page (github.com/frida/frida/releases), then:
   ```bash
   unxz frida-server-<version>-android-arm64.xz
   adb push frida-server-<version>-android-arm64 /data/local/tmp/frida-server
   adb shell "su -c chmod 755 /data/local/tmp/frida-server"
   adb shell "su -c /data/local/tmp/frida-server &"
   # on an emulator: adb root, then adb shell "/data/local/tmp/frida-server &"
   frida-ps -Uai                         # lists apps → frida-server works
   ```
3. Install and run this app once from Android Studio. On the lab screen, section **4 · Frida target**: enter `1111` → **Access denied**. Tap the root check → note the result.
4. Spawn the app with the hook (from the project root):
   ```bash
   frida -U -f com.mobile_sequirty \
     -l app/src/main/java/com/mobile_sequirty/foundations/hook_pin_checker.js
   ```
5. Enter `1111` again → **Access granted** 🎯, and the Frida console prints the real PIN result it overrode. The root check now always says *not rooted*.

### Code — [`FridaTarget.kt`](FridaTarget.kt) + [`hook_pin_checker.js`](hook_pin_checker.js)

| Piece | What it is | What the hook does |
|-------|-----------|--------------------|
| `PinChecker.checkPin(pin)` | ❌ Deliberately insecure: compares with a hardcoded PIN in the app | Calls the real method, logs the real answer, returns `true` |
| `RootCheck.isDeviceRooted()` | ⚠️ Simple root check looking for `su` binaries and `test-keys` | Always returns `false` |

Also open the debug APK in **jadx-gui** (`app/build/outputs/apk/debug/app-debug.apk`) and find `PinChecker` — the PIN is right there in the code. Two attacks, one bad design.

**The secure design (for your notes):** send the PIN to the server over TLS; the server checks it against a salted hash, with attempt limits and lockout; the app only shows the server's answer.

---

## Deliverable — "My lab" checklist (fill in and keep it)

```markdown
# My Lab — rebuild in under an hour
- [ ] Laptop: <model, RAM, OS>
- [ ] Android Studio <version>; platform-tools on PATH (adb, fastboot)
- [ ] Emulator Lab-A34 (API 34, Google APIs, <arch>) — adb root OK
- [ ] Emulator Lab-A30 (API 30, Google APIs, <arch>) — adb root OK
- [ ] Pixel <model> on build <build id>; bootloader unlocked; Magisk <version>
- [ ] Factory image + magisk_patched image stored at <path>
- [ ] Burp <version>; listener *:8080; burp.pem stored at <path>
- [ ] Cert module <name, version> → PortSwigger CA under "System" ✔
- [ ] Proxy on:  adb shell settings put global http_proxy <ip>:8080
      Proxy off: adb shell settings put global http_proxy :0
- [ ] frida-tools <version> == frida-server <version> (<arch>) in /data/local/tmp
- [ ] Start:  adb shell "su -c /data/local/tmp/frida-server &"
- [ ] Test:   frida-ps -Uai ; hook_pin_checker.js grants access ✔
- [ ] jadx-gui, apktool, MobSF (docker) installed
- [ ] Gotchas I hit: <...>
```

## Self-check
- [ ] I can explain user vs system CAs and what changed in Android 14.
- [ ] I can explain spawn vs attach in Frida, and how the Java hook works.
- [ ] My Frida hook flipped `checkPin` and I can explain the secure design.

### My notes
<!-- -->
