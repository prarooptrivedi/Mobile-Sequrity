# 2 · Keystore & StrongBox — Easy Notes

> 💻 Code: [`KeystoreDemo.kt`](KeystoreDemo.kt)
> 📱 In the app: tap **"2 · Keystore vs StrongBox"**

---

## The problem

If you put a secret key in your code or in a file, **someone will find it**:
- with **jadx** (reads your code), or
- with **root** (reads your files).

So where do we keep keys? 👉 In the **Android Keystore**.

---

## Topic 1 · Android Keystore

**In one line:** a bank locker for your keys — you can *use* the key, but you can never *take it out*.

**How it works**
1. You ask the Keystore: *"make me an AES key called `my_key`"*.
2. The key is created **inside secure hardware**. Your app only gets its **name**.
3. When you want to encrypt, you hand the data to the Keystore. It encrypts and gives the result back.
4. The key bytes **never** come into your app. `key.encoded` returns `null`.

> ⚠️ **Important:** the Keystore stops someone **stealing** the key, but malware or Frida running **inside your app** can still **use** it. 
> That's why, for sensitive actions, the key should also need the user's **fingerprint/face** to unlock (Phase 1 & 6).

---

## Topic 2 · TEE vs StrongBox (where the locker is)

| | **TEE** | **StrongBox** |
|---|---|---|
| Simple meaning | A locked room **inside the main chip** | A **separate safe chip** on the phone |
| Example | Almost every modern phone | Pixel 3 and newer (Titan M chip) |
| Security | Strong | **Strongest** — also resists physical attacks |
| Speed | Fast | Slower |
| Available on | Nearly all phones | Only some phones (Android 9+) |

**Rule:** ask for StrongBox if the phone has it; otherwise use the normal (TEE) key.

---

## Topic 3 · AES-GCM (how we encrypt)

**In one line:** GCM encrypts the data **and** detects if anyone changed it.

- **IV** = a random number used once per encryption. It is **not secret** — save it next to the encrypted data.
- The Keystore creates a new IV for you every time. Never reuse an IV with the same key.
- If even one byte of the encrypted data is changed, decryption **fails** → tampering detected.

**Bad practices you'll find in Phase 1** ❌
- ECB mode (same input always gives the same output — patterns leak)
- A fixed IV
- A key written in the code

---

## What the code does

Open [`KeystoreDemo.kt`](KeystoreDemo.kt). It follows 4 simple steps:

| Step | Function | What happens |
|------|----------|--------------|
| 1 | `hasStrongBox()` | Checks if the phone has a StrongBox chip |
| 2 | `createKey()` | Creates an AES-256 key inside the Keystore (StrongBox if possible) |
| 3 | `encrypt()` / `decrypt()` | Encrypts `"OTP=482913"` and decrypts it back |
| 4 | `whereIsTheKey()` | Asks the Keystore: is the key in secure hardware? |

**What you'll see in the app**

| Check | Emulator | Real phone |
|-------|----------|------------|
| StrongBox? | No | Yes on Pixel 3+, maybe on others |
| Where is the key? | Software / hardware (varies) | Secure hardware ✅ |
| Can the app read the key? | **No ✅** | **No ✅** |
| Encrypt → decrypt | Works ✅ | Works ✅ |

---

## 🎤 Interview answer — "Keystore key vs StrongBox key?"

> Both are Keystore keys: the app can use them but can never read or export them.
> A normal Keystore key lives in the **TEE**, a secure area inside the **main processor**.
> A StrongBox key lives in a **separate secure chip** with its own processor and storage, so it also resists physical attacks. It is slower and supports fewer algorithms.
> In a banking app I use StrongBox for important keys like device binding when the phone has it, fall back to the TEE when it doesn't, and confirm on the **server** where the key really lives using **key attestation**.

---

## Quick quiz ✍️
1. Why does `key.encoded` return `null`?
2. Can Frida use a Keystore key? What stops it?
3. What is the difference between TEE and StrongBox?
4. Is the IV secret? Where do you store it?

### My notes
<!-- Write your answers here -->
