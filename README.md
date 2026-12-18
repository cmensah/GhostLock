# GhostLock

**Stealth OLED blackout, decoy screens, and a hardware-encrypted local vault for Android.**

GhostLock is an open-source, privacy-first Android app that helps disguise an active device as powered off, updating, or otherwise uninteresting — while keeping sensitive local data encrypted on the device.

- **Official project page:** [mensahclaude.com/projets/ghostlock](https://mensahclaude.com/projets/ghostlock)
- **Website:** [mensahclaude.com](https://mensahclaude.com) · [English version](https://mensahclaude.com/en)
- **Source code:** [github.com/claude-mensah/GhostLock](https://github.com/claude-mensah/GhostLock)
- **License:** [Apache License 2.0](LICENSE)

## Problem

A standard lock screen still announces that a phone is on. It glows, shows notification previews, reveals the time and battery level, and reacts visibly when physical buttons are pressed. In a public place, during travel, or whenever a device is left unattended for a moment, that visible activity can attract attention and expose private information.

GhostLock addresses the visual and social side of device privacy: reducing the signals that tell a bystander the device is active, unlocked, or worth investigating.

## Philosophy

GhostLock is built around four principles:

- **Privacy first** — the device should reveal as little as possible by default.
- **Local-first** — secrets, settings, and audit information stay on the device.
- **Offline-first** — core protection must work without a network connection or a cloud account.
- **Open source** — the implementation can be inspected, audited, and improved in public.

The goal is not to hide wrongdoing or replace Android's own security model. The goal is to give the owner quieter, more deliberate control over what their own device displays.

## Architecture

GhostLock is a native Android application written in **Kotlin** with **Jetpack Compose**.

Its main building blocks are:

- **Stealth overlays** — pure OLED blackout, system-update, always-on-display-style, and other decoy screens.
- **Invisible unlock methods** — unistroke symbols, rhythmic taps, and secret sequences entered on an apparently inactive screen.
- **Hardware-backed vault** — sensitive local data encrypted with Android Keystore-backed keys.
- **Tamper sensing** — accelerometer-based pickup and motion detection with configurable sensitivity.
- **System integration** — Quick Settings tile and foreground service support so protection can be enabled quickly and reliably.
- **Local settings and audit trail** — configuration and security events stored on-device, without telemetry.

The app supports Android 7.0 and above (API 24+) and is available in English, French, Spanish, German, and Portuguese.

## Scope

GhostLock focuses on:

- optical stealth and decoy screens for Android devices;
- reducing visible reactions to button presses and device pickup;
- an encrypted local vault for secrets and audit logs;
- offline, account-free operation.

GhostLock is **not** a replacement for a strong device passcode, Android's built-in encryption, verified boot, or good physical security. It does not protect a device that is already compromised, and it cannot make data safe if the owner is forced to unlock the device. Use it as one layer in a broader personal-security practice.

## Security

Security-sensitive data is encrypted locally using **AES-256-GCM** with keys protected by the **Android Keystore**. PIN verification uses salted **PBKDF2** hashing, and repeated failed attempts trigger anti-brute-force delays and lockout behaviour.

GhostLock is designed with zero telemetry: it does not require an account, does not sync the vault to a cloud service, and works offline. The only network feature is an opt-in check for new releases on GitHub, which sends no vault data, PINs, gestures, or device identifiers.

Please report security issues responsibly through the repository's security policy: [SECURITY.md](SECURITY.md).

## Installation

### Download a release

Download the latest APK from the [GitHub Releases page](https://github.com/claude-mensah/GhostLock/releases), then install it on your Android device. You may need to allow installation from your browser or file manager, depending on your Android version.

### Build from source

```bash
git clone https://github.com/claude-mensah/GhostLock.git
cd GhostLock
./gradlew assembleDebug
```

Open the project in Android Studio if you prefer a graphical build and debugging environment.

## Roadmap

Planned areas of work include:

- broader automated testing of unlock, lockout, and vault behaviour;
- accessibility improvements for setup and recovery flows;
- clearer in-app explanations of permissions and threat-model limits;
- continued refinement of decoy screens and motion-detection sensitivity;
- documentation for contributors and independent security reviewers.

Roadmap items are directions, not release promises. Issues and pull requests are welcome.

## License

GhostLock is released under the [Apache License 2.0](LICENSE).

---

Official project page: [https://mensahclaude.com/projets/ghostlock](https://mensahclaude.com/projets/ghostlock)
