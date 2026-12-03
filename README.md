# SilverGrain — Offline Analog Film Light Meter & Roll Logbook

![SilverGrain Feature Graphic](fastlane/metadata/android/en-US/images/featureGraphic.png)

<!-- SCREENSHOTS:START -->
## Screenshots

| Screen 1 | Screen 2 | Screen 3 | Screen 4 |
| :---: | :---: | :---: | :---: |
| <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/1.png" width="210" alt="silver-grain screenshot 1" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/2.png" width="210" alt="silver-grain screenshot 2" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/3.png" width="210" alt="silver-grain screenshot 3" /> | <img src="fastlane/metadata/android/en-US/images/phoneScreenshots/4.png" width="210" alt="silver-grain screenshot 4" /> |
<!-- SCREENSHOTS:END -->

> **Languages:** English | [Español](docs/i18n/README.es.md) | [Português (Brasil)](docs/i18n/README.pt-BR.md) | [Français](docs/i18n/README.fr.md) | [Deutsch](docs/i18n/README.de.md) | [Italiano](docs/i18n/README.it.md) | [日本語](docs/i18n/README.ja.md) | [한국어](docs/i18n/README.ko.md) | [简体中文](docs/i18n/README.zh-CN.md) | [हिन्दी](docs/i18n/README.hi.md) | [Bahasa Indonesia](docs/i18n/README.id.md) | [Türkçe](docs/i18n/README.tr.md) | [العربية](docs/i18n/README.ar.md)

[![Website](https://img.shields.io/badge/Website-SilverGrain-1f6feb.svg)](https://maansinghsidhu.github.io/northfield-software-ltd/apps/silver-grain.html)
[![GitHub Releases](https://img.shields.io/github/v/release/maansinghsidhu/silver-grain?label=GitHub%20Releases)](https://github.com/maansinghsidhu/silver-grain/releases)
[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) is a precision-crafted, offline analog film photography light meter, Schwarzschild reciprocity failure calculator, and 35mm / 120 medium-format roll logbook. Designed with a Leica-inspired tactile instrument aesthetic and darkroom safelight color palette, SilverGrain works 100% offline with zero advertisements, trackers, or mandatory login walls.

- **Official App Page**: [SilverGrain on Northfield Software](https://maansinghsidhu.github.io/northfield-software-ltd/apps/silver-grain.html)
- **FOSS APK Downloads**: [GitHub Releases](https://github.com/maansinghsidhu/silver-grain/releases)

---

## Feature & Privacy Guarantee

| Feature | Free Tier (FOSS / Offline) | Pro Tier (`Free ↔ Pro` Preview in Settings) |
| :--- | :--- | :--- |
| **Calibrated Offline Light Meter** | Yes (Ambient lux + manual EV) | Yes (Advanced metering presets) |
| **Mechanical Exposure Dial** | Yes (Aperture / Shutter / ISO) | Yes |
| **Film Roll Logbook** | Yes (Local Room DB, unlimited rolls) | Yes (Export PDF contact sheets & EXIF CSV) |
| **Reciprocity Failure Calculator** | Basic compensation table | Precision Schwarzschild curves + live darkroom bulb timer |
| **DoF & Hyperfocal Calculator** | Yes | Yes |
| **AI Darkroom Advisor** | Local sunny-16 & field guides | Gemini-powered AI exposure advisor |
| **Cloud Sync & Backup** | Local SQLite / Room only | Optional Firebase Auth + isolated Firestore (Play build) |
| **Telemetry & Trackers** | **Zero trackers / 100% offline** | **Zero trackers / 100% offline** |

---

## Architecture & Tech Stack
- **Language**: 100% Kotlin
- **UI**: Jetpack Compose & Material 3 with custom Leica rangefinder / darkroom safelight typography (Syne, JetBrains Mono, Instrument Sans) and tactile Canvas mechanical dials.
- **Persistence**: Room DB (offline-first) & JetDataStore.
- **Native Superpowers**: Quick Settings Tile (`InstantMeterTileService`), Glance Widget (`LoadedRollGlanceWidget`), and App Shortcuts.
- **Build Flavors**: 
  - `foss`: 100% open-source, zero analytics/trackers, zero Firebase/Play Services, reproducible APK for F-Droid & GitHub Releases.
  - `play`: Google Play release supporting optional Google Credential Manager auth and isolated Firebase sync when configured, with automatic fallback when unprovisioned.

---

## Build from Source

Requirements: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## License

SilverGrain is open-source software released under the [Apache License 2.0](LICENSE). See also the [Privacy Policy](PRIVACY_POLICY.md).
