<div align="center">

# 👻 GhostLock
### Stealth OLED Blackout, Decoy Screens & Hardware-Encrypted Anti-Tamper Lock for Android

[![Version](https://img.shields.io/badge/Version-1.1.0-00E5FF.svg)](#whats-new-in-v11)
[![License](https://img.shields.io/badge/License-Apache%202.0-blue.svg)](LICENSE)
[![Platform](https://img.shields.io/badge/Platform-Android%207.0%2B%20(API%2024%2B)-green.svg)](https://android.com)
[![Kotlin](https://img.shields.io/badge/Kotlin-2.0-purple.svg)](https://kotlinlang.org)
[![Jetpack Compose](https://img.shields.io/badge/UI-Jetpack%20Compose%20M3-4285F4.svg)](https://developer.android.com/jetpack/compose)
[![Privacy](https://img.shields.io/badge/Privacy-Zero%20Telemetry%20%7C%20AES--256--GCM-success.svg)](#privacy--threat-model)
[![Languages](https://img.shields.io/badge/Languages-EN%20%7C%20FR%20%7C%20ES%20%7C%20DE%20%7C%20PT-informational.svg)](#multi-language-support)
[![GitHub Actions CI](https://img.shields.io/badge/GitHub%20Actions-Automated%20APK%20Release-orange.svg)](.github/workflows/release.yml)

<p align="center">
  <b>GhostLock disguises your active Android device as a powered-off phone, an OS update in progress, or a dim minimalist AOD.</b><br>
  No backlight bleed, no volume sliders, no lockscreen notifications—protected by hardware-backed encryption, accelerometer tamper sensing, and invisible unlock gestures.
</p>

[What's New in v1.1](#-whats-new-in-v11) •
[Key Features](#-key-features) •
[How It Works](#-how-it-works) •
[GitHub Update Alerts](#-in-app-github-release-updates) •
[Download APK](#-download--installation) •
[Privacy Model](#-privacy--threat-model) •
[License](#-license)

</div>

---

## 🌟 Why GhostLock?

Standard lock screens **announce your phone is on**: they glow, display notification previews, show biometric icons, and reveal system volume sliders when physical buttons are pressed.

**GhostLock eliminates visual, acoustic, and physical traces of device activity:**
- **Zero Backlight Bleed & Realistic Decoys**: Choose between pure **OLED `#000000` blackout**, a convincing **Android System Update** screen, or a dim **Minimalist Always-On Display (AOD)** with burn-in pixel shifting.
- **Physical Hardware Button Suppression**: Intercepts `Volume Up`, `Volume Down`, `Mute`, and `Back` buttons at the window layer so accidental presses never reveal system overlays.
- **Accelerometer Motion Defense**: Monitors real hardware linear acceleration / accelerometer sensors while locked to detect unauthorized pickup or movement, logging tamper events and triggering the deceptive reaction.
- **Deceptive 🪫 0% Battery Reaction**: When unauthorized bystanders press physical buttons, pick up the device, or enter wrong gestures, GhostLock briefly flashes a realistic **0% Depleted Battery indicator** before returning to stealth mode.
- **Invisible Unlocking**: Unlock silently using continuous unistroke symbols, rhythmic tap counts, or an invisible 4-quadrant touch pattern—with zero on-screen stroke feedback.
- **Hardware-Backed Local Vault**: All secrets and audit logs are encrypted on-device with **Android Keystore (`AES-256-GCM`)**, emergency PINs are hashed with salted **`PBKDF2-HMAC-SHA256`**, and zero telemetry is ever collected.

---

## ✨ What's New in v1.1

- **Hardware-Encrypted Vault & Anti-Brute-Force PIN**: Upgraded local storage to `AndroidKeyStore` AES-256-GCM, migrated emergency PINs to salted `PBKDF2-HMAC-SHA256` (zero plaintext storage), added progressive lockout timers (`5s → 15s → 30s → 60s`), and disabled cloud auto-backups (`android:allowBackup="false"`).
- **Guided First-Launch Onboarding**: A 3-step setup wizard introduces GhostLock, lets you pick/train your invisible unlock method, and requires replacing the legacy default PIN (`1234`) with a personal 4–8 digit code.
- **Liquid-Fill Launch Animation**: A brief ~1.3s cold-start splash where the GhostLock shield smoothly fills with dual animated cyan fluid waves (automatically bypassed when quick-arming from the Quick Settings Tile).
- **New Stealth Decoy Modes**: Added **System Update** and **Minimalist AOD** overlays alongside **Pitch-Black OLED**, all safely previewable from the Practice & Settings screens.
- **Accelerometer Pickup & Motion Defense**: Real hardware sensor monitoring with configurable Low / Medium / High sensitivity, a 3-second settle grace period, and cooldown throttling.
- **Quick Settings Tile & Discreet Launcher Icons**: Arm stealth mode in 1 tap from the Android Quick Settings shade, and camouflage GhostLock's launcher icon and name as **Calculator**, **Notes**, or **Clock**.
- **Opt-In GitHub Release Update Checker**: Check your configured GitHub repository (`owner/repo`) for newer releases, receive an in-app banner and clickable Android notification, and open the verified GitHub Release page directly in one tap.
- **Complete 5-Language Localization & Adaptive M3 UI**: Full translation across English, French, Spanish, German, and Portuguese (including dialogs, sandbox feedback, and audit logs), bundled custom typography (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`), and an adaptive `NavigationRail` on tablets and foldables (`>= 600dp`).

---

## 🛡️ Key Features

| Capability | Technical Mechanism | Stealth & Security Advantage |
| :--- | :--- | :--- |
| **Pitch-Black OLED** | `#000000` Compose canvas + minimum brightness override | Zero illumination; screen looks 100% powered off. |
| **System Update Decoy** | Simulated dark Android OS update progress screen | Discourages snoops from touching or restarting the device. |
| **Minimalist AOD Decoy** | Dim OLED clock, date & battery with subtle pixel shift | Blends naturally as an idle Always-On Display while protecting OLED screens. |
| **Accelerometer Guard** | `SensorManager` (`TYPE_LINEAR_ACCELERATION` / fallback) | Detects physical pickup/movement after a 3s settle period (Low / Medium / High). |
| **Hardware Key Lock** | Native `onKeyDown` / `onKeyUp` interception | Pressing volume or back keys produces no sound or UI overlay. |
| **Home Button Lockdown** | Android Lock Task Mode (`startLockTask()`) | OS-level screen pinning freezes Home, Recents, and status bar. |
| **Lifecycle Anti-Home** | `onUserLeaveHint()` & `onWindowFocusChanged()` recapture | Immediately reclaims foreground focus if an exit gesture is attempted. |
| **Deceptive Shutdown** | Simulated Android low-battery power-off animation | Authentically fakes a 1% battery shutdown before engaging the decoy. |
| **🪫 0% Tamper Flash** | Depleted battery warning overlay (1.8s) | Convinces snoops the battery is dead on invalid input, button press, or pickup. |
| **Continuous Symbol** | Resampling + centroid normalization & angle-vector scoring | Draw a secret unistroke shape anywhere on the dark screen. |
| **Rhythmic Tap Cadence** | Timestamp-windowed consecutive tap accumulator | Unlock by tapping a secret number of times (2–10 taps). |
| **Quadrant Pattern** | 4-zone spatial matrix ($Q1 \to Q2 \to Q4 \to Q3$) | Invisible quadrant sequence with real-time prefix validation. |
| **Encrypted Vault & PIN** | `AndroidKeyStore` AES-256-GCM + `PBKDF2-HMAC-SHA256` | Protects secrets & audit logs at rest; progressive PIN lockout prevents brute-force. |
| **Emergency Fail-Safe** | 3-second sustained hold in your chosen secret corner | Summons the encrypted master PIN keypad if you forget your gesture. |
| **Quick Settings Tile** | `GhostLockTileService` (`TileService`) | Instant 1-tap stealth arming directly from Android Quick Settings. |
| **Discreet App Icon** | Dynamic `activity-alias` switching | Disguise GhostLock in your launcher as *Calculator*, *Notes*, or *Clock*. |
| **GitHub Update Alerts** | Read-only HTTPS GET to GitHub Releases API | Optional notification & banner that opens the verified GitHub release page on tap. |

---

## 📱 Real-World Use Cases

### 1. 🚆 Commuting & Public Transit
Keep downloads, navigation, audio feeds, or hotspot tethering running while resting your phone on a seat or table. Onlookers see only a powered-off phone or an idle update screen.

### 2. 👥 Anti-Shoulder-Surfing in Crowded Spaces
In cafes, flights, elevators, or libraries, bystanders often watch lock screens for PINs or patterns. GhostLock reveals no keypad, no pattern dots, and no stroke trails.

### 3. 🚨 Grab-and-Snoop Defense
If someone picks up your phone or mashes the volume buttons to inspect notifications, the accelerometer guard and hardware key interceptor log the tamper attempt and flash the **🪫 0% Battery** decoy.

### 4. 💼 Meetings, Classrooms & Discreet Presence
Camouflage the launcher icon as *Calculator* or *Notes*, arm stealth mode from Quick Settings in a single tap, and keep your device silent and dark without ambient notification flashes.

### 5. 🧘 Tamper-Resistant Digital Detox
Engage stealth mode with an arming delay or System Update decoy to remove visual distractions and break compulsive phone checking.

---

## ⚙️ How It Works

```
                        ┌──────────────────────────────────────────────┐
                        │  Launch App (Liquid Splash) or QS Tile (1-Tap)│
                        └───────────────────────┬──────────────────────┘
                                                │
                                                ▼
                               ┌──────────────────────────────────┐
                               │  Optional: Simulated Shutdown    │
                               │  • "Shutting down... Battery 1%" │
                               └────────────────┬─────────────────┘
                                                │
                                                ▼
                         ┌──────────────────────────────────────────────┐
                         │   LockScreenOverlay (Active Stealth Decoy)   │
                         │  • Pitch-Black OLED / System Update / AOD    │
                         │  • Sticky Immersive Mode & 0% OLED Dimming   │
                         │  • Lock Task Mode + Accelerometer Guard      │
                         └──────────────────────┬───────────────────────┘
                                                │
                  ┌─────────────────────────────┼─────────────────────────────┐
                  │ (Tamper / Motion / Wrong)   │ (Valid Secret Unlock)       │ (Emergency Recovery)
                  ▼                             ▼                             ▼
    ┌───────────────────────────┐ ┌───────────────────────────┐ ┌───────────────────────────┐
    │  🪫 0% Dead Battery Flash │ │     Haptic Confirmation   │ │   3s Corner Long-Press    │
    │  • Displays for 1.8s      │ │  • Subtle silent buzz     │ │  • Master PIN Keypad      │
    │  • Encrypted audit log    │ │  • Dashboard restored     │ │  • PBKDF2 + Lockout Guard │
    └───────────────────────────┘ └───────────────────────────┘ └───────────────────────────┘
```

---

## 🔔 In-App GitHub Release Updates

GhostLock includes an optional, privacy-preserving release notifier pinned exclusively to the official **[cmensah/GhostLock](https://github.com/cmensah/GhostLock/releases)** repository:
1. Open **Settings & Safety → GitHub Release Updates**.
2. Enable **Notify When New Release Is Available** (on Android 13+, grant notification permission when prompted) or tap **Check Now** anytime.
3. When a newer tag is detected compared to your installed version (`BuildConfig.VERSION_NAME`), GhostLock shows an in-app banner and a system notification—tapping either opens the verified `https://github.com/cmensah/GhostLock/...` release page in your browser so you can inspect and download the APK.

---

## 🌍 Multi-Language Support

GhostLock automatically adapts to your Android system language and also supports instant in-app switching under **Settings & Safety → App Language** (and during onboarding):
- **System Default** (follows Android language settings)
- **English** (`en`)
- **Français** (`fr`)
- **Español** (`es`)
- **Deutsch** (`de`)
- **Português** (`pt`)

All screens, trainer dialogs, practice feedback messages, decoy overlays, and structured security audit logs update live without restarting the app.

---

## 📥 Download & Installation

### Option 1: GitHub Releases (Pre-built APK)
Every push to `main` automatically runs the Robolectric test suite, reads `versionName` directly from `app/build.gradle.kts`, verifies the APK signature, and publishes a clean versioned release via GitHub Actions:
1. Open the **[Releases](https://github.com/cmensah/GhostLock/releases)** page in this repository.
2. Download the latest `GhostLock-v<version>.apk` (e.g. `GhostLock-v1.1.0.apk`) and optionally verify its `.sha256` checksum.
3. On your Android device, tap the downloaded APK and choose **Install**.

### Option 2: Build from Source
Clone the repository and build locally with Gradle:

```bash
# Clone the repository
git clone https://github.com/cmensah/GhostLock.git
cd GhostLock

# Run JVM & Robolectric unit tests
./gradlew :app:testDebugUnitTest

# Build signed release APK
./gradlew :app:assembleRelease

# Output APK location:
# app/build/outputs/apk/release/app-release.apk
```

### GitHub Actions CI/CD Signing
The workflow at `.github/workflows/release.yml` automatically extracts the exact `versionName` and `versionCode` from `app/build.gradle.kts`, runs unit tests, signs and verifies only `GhostLock-v<version>.apk` (plus its `.sha256` file), and publishes the matching `v<version>` GitHub Release. To sign release APKs with your own upload keystore, configure these GitHub Actions Secrets in your repository settings:
- `RELEASE_KEYSTORE_BASE64`: Base64-encoded `.jks` file (`base64 -w 0 your-key.jks`)
- `STORE_PASSWORD`: Keystore store password
- `KEY_PASSWORD`: Key alias password

---

## 🔒 Privacy & Threat Model

GhostLock is built with a strict privacy-first posture:
- **Hardware-Backed Encryption**: Secret gestures, unlock configurations, and security audit logs are encrypted at rest using Android Keystore (`AES-256-GCM`). Emergency PINs are salted and hashed with `PBKDF2-HMAC-SHA256` (never stored in plaintext) and protected by progressive anti-brute-force lockouts.
- **No Cloud Backups (`allowBackup="false"`)**: Private local data is explicitly excluded from Android cloud auto-backup.
- **Opt-In Read-Only Official GitHub Checks**: `android.permission.INTERNET` is used exclusively for read-only checks against the pinned official endpoint `https://api.github.com/repos/cmensah/GhostLock/releases/latest`. Opened release URLs are strictly validated against `https://github.com/cmensah/GhostLock/`, and zero analytics, ads, crash reporters, or tracking headers are sent.

---

## 🛠️ Tech Stack & Architecture

- **Language**: Kotlin 2.0
- **UI Toolkit**: Jetpack Compose with Material Design 3, bundled Google Fonts (`Space Grotesk`, `Plus Jakarta Sans`, `JetBrains Mono`), and adaptive `NavigationRail` for large screens (`>= 600dp`)
- **Architecture**: MVVM + Unidirectional Data Flow (`StateFlow` & `collectAsStateWithLifecycle`)
- **Android Platform Integrations**:
  - `AndroidKeyStore` (`AES/GCM/NoPadding`) & `PBKDF2WithHmacSHA256` cryptographic vault
  - `WindowInsetsControllerCompat` (Sticky immersive system bars)
  - `Activity.startLockTask()` (OS-level App Pinning) & lifecycle anti-home recapture
  - `SensorManager` (`TYPE_LINEAR_ACCELERATION` / `TYPE_ACCELEROMETER` tamper defense)
  - `TileService` (Quick Settings 1-tap arming) & `PackageManager` `activity-alias` launcher camouflage
- **Testing**: Robolectric JVM unit test suite covering AES-GCM encryption, PBKDF2 PIN verification, progressive lockout timing, gesture matching, motion thresholds, SemVer release comparison, URL validation, encrypted repository persistence, and localization.

---

## 🤝 Contributing

Contributions, bug reports, and feature suggestions are welcome!
1. Fork the repository.
2. Create your feature branch (`git checkout -b feature/AmazingFeature`).
3. Commit your changes (`git commit -m 'Add some AmazingFeature'`).
4. Push to the branch (`git push origin feature/AmazingFeature`).
5. Open a Pull Request.

Please review [CONTRIBUTING.md](CONTRIBUTING.md) and [CODE_OF_CONDUCT.md](CODE_OF_CONDUCT.md) before submitting.

---

## 📄 License

GhostLock is open-source software licensed under the **[Apache License, Version 2.0](LICENSE)**.

```
Copyright 2026 GhostLock Contributors

Licensed under the Apache License, Version 2.0 (the "License");
you may not use this file except in compliance with the License.
You may obtain a copy of the License at

    http://www.apache.org/licenses/LICENSE-2.0
```
