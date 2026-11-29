<p align="center">
  <img src="./assets/banner.png" alt="PaisaBol — Open-Source Nepali Payment Speaker" width="100%" />
</p>

<h1 align="center">PaisaBol</h1>

<p align="center">
  <strong>Free, open-source, 100% offline Android payment speaker for Nepal.</strong><br />
  Instant Nepali voice alerts for <strong>eSewa</strong> · <strong>Khalti</strong> · <strong>IME Pay</strong> · <strong>Fonepay</strong> · <strong>ConnectIPS</strong> · <strong>Nepali Mobile Banking</strong>
</p>

<p align="center">
  <em>"ई-सेवा मार्फत ५०० रुपैयाँ प्राप्त भयो"</em>
</p>

<p align="center">
  <a href="https://github.com/shasantx/Payment-Speaker/releases/latest"><img src="https://img.shields.io/github/v/release/shasantx/Payment-Speaker?style=for-the-badge&color=FFD600&labelColor=181818&label=Release" alt="Latest Release" /></a>
  <a href="https://github.com/shasantx/Payment-Speaker/actions/workflows/android-ci.yml"><img src="https://img.shields.io/github/actions/workflow/status/shasantx/Payment-Speaker/android-ci.yml?style=for-the-badge&labelColor=181818&label=CI" alt="Android CI" /></a>
  <a href="./LICENSE"><img src="https://img.shields.io/badge/License-MIT-FFD600?style=for-the-badge&labelColor=181818" alt="MIT License" /></a>
  <a href="https://github.com/shasantx/Payment-Speaker/releases/latest"><img src="https://img.shields.io/badge/Android-8.0%2B-181818?style=for-the-badge&logo=android&logoColor=FFD600" alt="Android 8.0+" /></a>
  <a href="https://kotlinlang.org/"><img src="https://img.shields.io/badge/Kotlin-2.0-181818?style=for-the-badge&logo=kotlin&logoColor=white" alt="Kotlin 2.0" /></a>
  <a href="https://developer.android.com/compose"><img src="https://img.shields.io/badge/Jetpack_Compose-Material_3-181818?style=for-the-badge&logo=jetpackcompose&logoColor=FFD600" alt="Jetpack Compose" /></a>
</p>

<p align="center">
  <a href="https://github.com/shasantx/Payment-Speaker/releases/latest">Download APK</a> •
  <a href="#screenshots">Screenshots</a> •
  <a href="#features">Features</a> •
  <a href="#supported-nepali-payment-apps">Supported Apps</a> •
  <a href="#privacy--security">Privacy</a> •
  <a href="#building-from-source">Build from Source</a> •
  <a href="./CONTRIBUTING.md">Contributing</a>
</p>

---

## Screenshots

<table>
  <tr>
    <td width="33%" valign="top">
      <p align="center"><strong>Speaker Studio</strong></p>
      <img src="./assets/screenshots/speaker.png" alt="PaisaBol Speaker Home Screen" width="100%" />
    </td>
    <td width="33%" valign="top">
      <p align="center"><strong>Payments Ledger</strong></p>
      <img src="./assets/screenshots/payments.png" alt="PaisaBol Payments History Screen" width="100%" />
    </td>
    <td width="33%" valign="top">
      <p align="center"><strong>Guided Onboarding</strong></p>
      <img src="./assets/screenshots/onboarding.png" alt="PaisaBol Onboarding Screen" width="100%" />
    </td>
  </tr>
</table>

---

## Why PaisaBol?

Shopkeepers and businesses across Nepal rely on QR payments every day, yet physical soundbox hardware costs recurring monthly fees and locks you into a single provider. **PaisaBol** turns any Android phone into a free, open-source, 100% offline multi-wallet **Nepali Payment Speaker** with a clean Sangeet-inspired obsidian & Electric Yellow interface and zero clutter.

## Features

- **Sangeet-Inspired Obsidian & Electric Yellow UI**:
  - Deep obsidian surfaces (`#0F0F0F` / `#141414` / `#181818`), crisp `1px` hairlines, Electric Yellow (`#FFD600`) pill controls, bundled `Plus Jakarta Sans` typography with tabular figures (`tnum`), and a floating pill bottom dock.
  - Matching Android 12+ dark splash screen and adaptive studio icon.
- **Reliable One-Tap Start / Stop Speaker Controls**:
  - Explicit **Turn on** and **Turn off** pill buttons backed by a foreground service (`specialUse`) with an instant **Turn off** action right inside the persistent notification.
  - Live status pill (`Listening`, `Speaking` with animated 3-bar yellow equalizer, `Paused`, or `Needs access`) plus active TTS locale indicator (`ne-NP` / `hi-IN` / `en-IN`).
- **Background-Safe Nepali Voice Engine (`NepaliSpeechEngine`)**:
  - Runs all Android `TextToSpeech` calls on a dedicated single-thread executor so the UI never stalls.
  - Smart locale fallback (`ne-NP` → `hi-IN` → `en-IN`), accurate rupees + paisa phrasing, automatic one-shot recovery if the system TTS binder disconnects, and clean audio focus + wake lock + volume boost management.
  - Instant **Test voice / Stop** control directly on the home screen.
- **Hardened Nepali Payment Parser**:
  - Parses both English and Devanagari (`०-९`) payment alerts, including `InboxStyle` notifications.
  - Ignores balance figures when a transaction amount is present and strips currency tokens from sender names.
  - Rejects outgoing debits, OTPs, failed transactions, promotional offers, personal phone-number SMS spoofing, and chat/social apps.
  - Suppresses duplicate alerts within a 10-second window.

## Supported Nepali Payment Apps

| App / Network | Detection | Voice Name |
| :--- | :--- | :--- |
| **eSewa** | App notifications & verified SMS | ई-सेवा |
| **Khalti** | App notifications & verified SMS | खल्ती |
| **IME Pay** | App notifications & verified SMS | आइएमई पे |
| **Fonepay** | Merchant & bank alerts | फोनपे |
| **ConnectIPS** | App notifications & verified SMS | कनेक्ट आइपिएस |
| **Nepali Mobile Banking** | Nabil, NIC Asia, Global IME, Siddhartha, Himalayan, Sanima, Prabhu, Kumari, Everest, Citizens, NMB, Laxmi Sunrise, MBL, NIMB, Prime, RBB, ADBL, Nepal Bank, Garima, Muktinath, Jyoti, Shine Resunga, Kamana Sewa, Mahalaxmi, Shangrila, F1Soft BankSmart & verified bank SMS alerts | बैंक |

Missing your bank's notification format? [Open a Bank Support Request](https://github.com/shasantx/Payment-Speaker/issues/new?template=bank_app_request.md).

## Privacy & Security

PaisaBol is built to be **100% private and offline**:

- **Zero Internet Permission**: Does not request `android.permission.INTERNET`. Nothing ever leaves your phone.
- **No Bank Login or Cloud Sync**: Uses Android's standard `NotificationListenerService` with local SQLite storage only.
- **Strict Anti-Spoofing**: Blocks chat/social apps (WhatsApp, Viber, Messenger, Telegram, etc.) and rejects personal phone numbers and saved contact names over SMS.
- **Ignores Sensitive Codes**: Explicitly skips OTP, MPIN, TPIN, and verification code notifications.

See [SECURITY.md](./SECURITY.md) for full details.

## Download & Install

1. Go to [**GitHub Releases**](https://github.com/shasantx/Payment-Speaker/releases/latest) and download the latest **`PaisaBol-*.apk`**.
2. Install the APK on your Android phone (Android 8.0 / API 26 or newer).
3. Complete the 3-step setup to grant **Notification access** and disable battery restrictions.
4. Tap **Test voice** to verify volume and Nepali TTS clarity — incoming payments will be spoken and logged automatically.

## Architecture

```text
app/src/main/java/com/paisabol/paymentspeaker/
├── data/        # SQLite PaymentDatabase & SharedPreferences SettingsStore
├── domain/      # PaymentParser, PaymentDeduplicator, NepaliSpeechFormatter
├── model/       # PaymentRecord, PaymentSource, SpeechLanguage, AppSettings
├── service/     # PaymentNotificationListener, ForegroundService, NepaliSpeechEngine, BootReceiver
├── ui/
│   ├── components/  # HeroSpeakerCard, SangeetEqualizerBars, pill CTAs, floating pill dock
│   ├── screens/     # OnboardingScreen, SpeakerHomeScreen, PaymentsListScreen
│   └── theme/       # Sangeet Obsidian & Electric Yellow (#FFD600) color/typography system
└── util/        # PermissionHelper
```

## Building from Source

### Prerequisites
- JDK 21 (or Android Studio Ladybug / newer)
- Android SDK Platform 36 (`compileSdk = 36`, `minSdk = 26`)

### Commands
```bash
# Clone the repository
git clone https://github.com/shasantx/Payment-Speaker.git
cd Payment-Speaker

# Run unit tests
./gradlew testDebugUnitTest

# Build release APK
./gradlew assembleRelease
```

The compiled APK is generated at `app/build/outputs/apk/release/app-release.apk`.

## Contributing

Contributions are welcome — especially new Nepali bank notification patterns, parser test cases, and Nepali voice improvements.  
Please read [CONTRIBUTING.md](./CONTRIBUTING.md) and our [Code of Conduct](./CODE_OF_CONDUCT.md) before opening a pull request.

## License

Released under the **MIT License** — see [LICENSE](./LICENSE) for details. Built by [Shasant (@shasantx)](https://github.com/shasantx).
