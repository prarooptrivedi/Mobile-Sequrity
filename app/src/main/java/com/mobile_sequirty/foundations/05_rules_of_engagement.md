# 5 · Rules of Engagement — Easy Notes

> ⚖️ Read this before testing **any** app that isn't yours.

---

## Topic 1 · The golden rule

**In one line:** no **written** permission = no testing.

✅ **You may test:**
- Your own apps (like this project)
- The practice apps in the roadmap (DVBA, InsecureBankv2, AndroGoat, DVIA-v2 …)
- Apps where the owner gave you **written** permission
- Bug bounty programs — **only** what their rules allow

❌ **You may NOT test:**
- A real bank's app or website, even if you're their customer
- "Just a quick look" at any app without permission

---

## Topic 2 · The law in India (simple version)

| Law | Simple meaning |
|-----|----------------|
| **IT Act 2000, Section 43** | Getting into someone's system without permission → you can be made to **pay damages** |
| **IT Act 2000, Section 66** | Doing it dishonestly or to cheat → it's a **crime** (jail and/or fine) |
| **DPDP Act 2023** | Personal data you see while testing is still protected — don't copy or keep it |
| **CERT-In rules** | Some cyber incidents must be reported within **6 hours** |

*(This is a learning summary, not legal advice.)*

---

## Topic 3 · What a real job looks like

Before testing, a professional always agrees on these 6 things in writing:

1. **Scope** — exactly which app version and which servers
2. **Permission** — signed by the real owner
3. **Rules** — what's allowed (e.g. no crashing servers, no real money transfers)
4. **Timing** — test dates and hours
5. **Emergency contact** — who to call if something breaks
6. **Data** — how proof is stored and when it's deleted

---

## Topic 4 · Safe lab rules for you

- 📱 Use a **separate test phone** — never your personal phone.
- 🚫 Never put real bank accounts, UPI or personal email on the test phone.
- 🦠 Malware (Phase 5) only in an **isolated** emulator — no home network, no personal accounts.
- 🤐 Found a bug in a real app? Report it privately to the company. Don't post it publicly.

---

## Practice — simple permission template

Fill this in for every practice target (start with DVBA in Phase 1):

```markdown
# Testing permission — <app name>

- Owner / permission: <"My own lab, practice app" or signed letter>
- Date: <yyyy-mm-dd>
- In scope: <app package + version>, <server address>
- Not in scope: real/production servers, other apps, DoS attacks
- Test dates: <from – to>
- Emergency contact: <name, phone>
- Proof stored at: <folder>, deleted after <N> days
```

---

## Quick quiz ✍️
1. A friend says "test my company's app, it's fine". Is that enough?
2. What is the difference between Section 43 and Section 66?
3. Name the 6 things to agree on before a test.

### My notes
<!-- Write your answers here -->
