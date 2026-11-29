<p align="center">
  <img src="./assets/banner.png" alt="PaisaBol — Offline Nepali Payment Speaker" width="100%" />
</p>

<br />

<div align="center">
  <a href="https://github.com/shasantx/payment_speaker/releases/latest">
    <img src="https://img.shields.io/github/v/release/shasantx/payment_speaker?style=flat-square&color=FFD600&labelColor=181818&label=Release" alt="Latest Release" />
  </a>
  <a href="https://github.com/shasantx/payment_speaker/actions/workflows/android-ci.yml">
    <img src="https://img.shields.io/github/actions/workflow/status/shasantx/payment_speaker/android-ci.yml?style=flat-square&labelColor=181818&label=Build" alt="Android CI" />
  </a>
  <a href="./LICENSE">
    <img src="https://img.shields.io/badge/License-MIT-FFD600?style=flat-square&labelColor=181818" alt="MIT License" />
  </a>
  <img src="https://img.shields.io/badge/Android-8.0%2B-181818?style=flat-square&logo=android&logoColor=FFD600" alt="Android 8.0+" />
  <img src="https://img.shields.io/badge/Kotlin-2.0-181818?style=flat-square&logo=kotlin&logoColor=FFFFFF" alt="Kotlin 2.0" />
  <img src="https://img.shields.io/badge/Offline-100%25_No_Internet-4CAF50?style=flat-square&labelColor=181818" alt="100% Offline" />
</div>

<br />

> **Turn any Android phone into a zero-fee Nepali QR payment soundbox.**  
> PaisaBol listens locally to verified incoming payment notifications from **eSewa**, **Khalti**, **IME Pay**, **Fonepay**, **ConnectIPS**, and **25+ Nepali banks**, announcing the exact received amount aloud in Nepali (`"ई-सेवा मार्फत ५०० रुपैयाँ प्राप्त भयो"`) — completely offline, with zero internet permission.

---

### Quick Links

[Install APK](#installation) · [How It Works](#how-it-works) · [Supported Wallets & Banks](#supported-wallets--banks) · [Security & Privacy](#security--privacy) · [Build from Source](#build-from-source) · [Contributing](./CONTRIBUTING.md)

---

## Interface

<div align="center">
  <table>
    <tr>
      <td align="center" width="33%">
        <img src="./assets/screenshots/speaker.png" alt="Speaker Deck" width="100%" />
        <br /><sub><b>Speaker Deck</b> — Live status, Turn on/off & Test voice</sub>
      </td>
      <td align="center" width="33%">
        <img src="./assets/screenshots/payments.png" alt="Payments Ledger" width="100%" />
        <br /><sub><b>Payments Ledger</b> — Search, filter & replay voice</sub>
      </td>
      <td align="center" width="33%">
        <img src="./assets/screenshots/onboarding.png" alt="Guided Setup" width="100%" />
        <br /><sub><b>Guided Setup</b> — 3-step permission verification</sub>
      </td>
    </tr>
  </table>
</div>

---

## Key Capabilities

| Area | Details |
| :--- | :--- |
| **Instant Nepali Voice** | Android `TextToSpeech` running on a dedicated background executor with automatic locale fallback (`ne-NP` → `hi-IN` → `en-IN`), rupees + paisa phrasing, auto volume boost, wake lock, and one-shot recovery if the TTS binder disconnects. |
| **One-Tap Start / Stop** | Explicit **Turn on** / **Turn off** pill controls backed by a `specialUse` foreground service, plus a **Turn off** quick action right inside the persistent notification shade. |
| **Live Acoustic Feedback** | Real-time speaking indicator with animated 3-bar yellow equalizer, active TTS locale badge, and instant **Test voice / Stop** toggle. |
| **Anti-Spoofing Parser** | Parses English & Devanagari (`०-९`) alerts including `InboxStyle` notifications. Strips balance figures, ignores outgoing debits, OTPs, promos, chat/social apps, personal phone numbers, and saved contacts. Suppresses 10-second duplicates. |
| **Local Payment Ledger** | Offline SQLite history grouped by date (`Today`, `Yesterday`, older dates) with instant search, wallet filters, full receipt inspection, and tap-to-replay announcements. |

---

## How It Works

```text
  [eSewa / Khalti / Bank Alert]
               │
               ▼
  NotificationListenerService  ──▶  Rejects chats, OTPs, debits & spoofed SMS
               │
               ▼
        PaymentParser          ──▶  Extracts verified amount, source & sender
               │
        ┌──────┴──────┐
        ▼             ▼
  NepaliSpeech    SQLite Ledger
  (Background)    (100% Local)
```

---

## Supported Wallets & Banks

| Provider | Detection Channel | Spoken Name |
| :--- | :--- | :--- |
| **eSewa** | App notifications & verified SMS | ई-सेवा |
| **Khalti** | App notifications & verified SMS | खल्ती |
| **IME Pay** | App notifications & verified SMS | आइएमई पे |
| **Fonepay** | Merchant & bank alerts | फोनपे |
| **ConnectIPS** | App notifications & verified SMS | कनेक्ट आइपिएस |
| **Nepali Mobile Banking** | Nabil, NIC Asia, Global IME, Siddhartha, Himalayan, Sanima, Prabhu, Kumari, Everest, Citizens, NMB, Laxmi Sunrise, MBL, NIMB, Prime, RBB, ADBL, Nepal Bank, Garima, Muktinath, Jyoti, Shine Resunga, Kamana Sewa, Mahalaxmi, Shangrila, F1Soft BankSmart & verified bank SMS alerts | बैंक |

Want your bank added? [Submit a Bank Support Request](https://github.com/shasantx/payment_speaker/issues/new?template=bank_app_request.md).

---

## Security & Privacy

PaisaBol is engineered for **zero data exfiltration**:

- **No `INTERNET` Permission** — Declared permissions are strictly local (`POST_NOTIFICATIONS`, `FOREGROUND_SERVICE`, `WAKE_LOCK`, `RECEIVE_BOOT_COMPLETED`).
- **No Accounts or Cloud Sync** — Never asks for bank credentials, phone numbers, or cloud backups.
- **Anti-Spoofing Protection** — Blocks messaging apps (WhatsApp, Viber, Messenger, Telegram, etc.) and ignores SMS from personal phone numbers or saved contacts.
- **Sensitive Alert Filtering** — Automatically skips OTP, MPIN, TPIN, and verification code messages.

Read the full policy in [SECURITY.md](./SECURITY.md).

---

## Installation

1. Download the latest **`PaisaBol-*.apk`** from [GitHub Releases](https://github.com/shasantx/payment_speaker/releases/latest).
2. Install on any device running **Android 8.0 (API 26)** or newer.
3. Follow the 3-step onboarding to grant **Notification access** and allow **Unrestricted battery**.
4. Tap **Test voice** to confirm speaker volume and Nepali TTS pronunciation.

---

## Build from Source

**Requirements:** JDK 21 · Android SDK Platform 36 (`compileSdk = 36`, `minSdk = 26`)

```bash
git clone https://github.com/shasantx/payment_speaker.git
cd payment_speaker

# Run unit tests
./gradlew testDebugUnitTest

# Build release APK
./gradlew assembleRelease
```

Output APK: `app/build/outputs/apk/release/app-release.apk`

---

## Project Layout

```text
app/src/main/java/com/paisabol/paymentspeaker/
├── data/        # SQLite PaymentDatabase & SharedPreferences SettingsStore
├── domain/      # PaymentParser, PaymentDeduplicator, NepaliSpeechFormatter
├── model/       # PaymentRecord, PaymentSource, SpeechLanguage, AppSettings
├── service/     # PaymentNotificationListener, ForegroundService, NepaliSpeechEngine, BootReceiver
├── ui/
│   ├── components/  # HeroSpeakerCard, AcousticEqualizerBars, pill controls, bottom dock
│   ├── screens/     # OnboardingScreen, SpeakerHomeScreen, PaymentsListScreen
│   └── theme/       # Obsidian & Electric Yellow (#FFD600) palette & Plus Jakarta Sans typography
└── util/        # PermissionHelper
```

---

## License

Licensed under the **[MIT License](./LICENSE)** — Copyright © 2026 [Shasant (@shasantx)](https://github.com/shasantx).  
Contributions are welcome — see [CONTRIBUTING.md](./CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](./CODE_OF_CONDUCT.md).
