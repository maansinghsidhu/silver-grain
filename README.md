# SilverGrain — Offline Analog Film Light Meter & Roll Logbook

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) is a precision-crafted, offline analog film photography light meter, Schwarzschild reciprocity failure calculator, and 35mm / 120 medium-format roll logbook. Designed with a Leica-inspired tactile instrument aesthetic and darkroom safelight color palette, SilverGrain works 100% offline with zero advertisements, trackers, or mandatory login walls.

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

SilverGrain is open-source software released under the [Apache License 2.0](LICENSE).
