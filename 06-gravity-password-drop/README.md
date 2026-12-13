# 06. Gravity Password Drop 🔐✨

A playful login micro-interaction where **wrong passwords physically drop out of the input field** under gravity, bouncing off the UI buttons below, while **correct passwords smoothly merge into a single dot** and transition into the dashboard.

<p align="center">
  <img src="./preview.gif" alt="Gravity Password Drop Preview" width="280" />
</p>

## ✨ Features

- **Wrong Password Gravity Drop:** Password mask dots (`●`) detach from the input field, fall under gravity, and collide/bounce off the **Log in**, **Passkey**, **Email link** buttons, and the card's bottom ledge.
- **Correct Password Merge:** All password dots converge toward the center into a single dot as the input border turns emerald green and transitions to the dashboard.
- **Tactile Feedback:** Synthesized bubble/pop bounce sounds on Web (Web Audio API) and haptic feedback on Android (Jetpack Compose).
- **Accessible & Modern:** Semantic `<form>` with autofill attributes (`autocomplete="username"` / `current-password"`), `aria-invalid` sync, polite live region, and `prefers-reduced-motion` support on Web.

## 📂 Files

- **Web:** [`web/index.html`](./web/index.html)
- **Android (Jetpack Compose):** [`android/GravityPasswordLogin.kt`](./android/GravityPasswordLogin.kt)

## 🧪 Demo Credentials

- **Email:** `mina@example.com`
- **Correct Password:** `playful`
- **Any other password:** Triggers the gravity drop!
