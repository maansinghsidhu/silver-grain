# SilverGrain — Privacy Policy

**Last Updated:** 2026-12-03 · **Package IDs:** `com.silvergrain` (Google Play) · `io.appfactory.silvergrain` (FOSS)

> **Languages:** English | [Español](docs/i18n/PRIVACY_POLICY.es.md) | [Português (Brasil)](docs/i18n/PRIVACY_POLICY.pt-BR.md) | [Français](docs/i18n/PRIVACY_POLICY.fr.md) | [Deutsch](docs/i18n/PRIVACY_POLICY.de.md) | [Italiano](docs/i18n/PRIVACY_POLICY.it.md) | [日本語](docs/i18n/PRIVACY_POLICY.ja.md) | [한국어](docs/i18n/PRIVACY_POLICY.ko.md) | [简体中文](docs/i18n/PRIVACY_POLICY.zh-CN.md) | [हिन्दी](docs/i18n/PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](docs/i18n/PRIVACY_POLICY.id.md) | [Türkçe](docs/i18n/PRIVACY_POLICY.tr.md) | [العربية](docs/i18n/PRIVACY_POLICY.ar.md)

## 1. Offline-First Storage
Your ambient EV meter readings, calibration settings, film rolls, frame notes, and camera gear locker are stored **100% locally** on your device in Room SQLite and DataStore.

## 2. Zero Ads & Zero Trackers
SilverGrain contains **no advertising SDKs**, **no behavioral analytics**, and **no third-party tracking libraries**.

## 3. Open-Source Offline Mode (`foss` Flavor)
The open-source `foss` build (distributed on F-Droid, IzzyOnDroid, and GitHub Releases) includes **zero Google Play Services**, **zero Firebase SDKs**, and **zero cloud account dependencies**. All data and JSON backups stay exclusively on your device.

## 4. Optional Cloud Sync (`play` Flavor)
Account sign-in and Cloud Backup are **100% optional**. If you choose to sign in with Google or Email in the Google Play build, your roll logbook snapshot and meter preferences are transmitted over TLS and stored with Google Cloud server-side encryption at rest in SilverGrain's isolated Firestore database (`silver-grain`) under your private user ID. You can log out with one tap or permanently delete your cloud account and synced cloud data anytime from **Settings → Account → Delete** or via our [Account Deletion page](https://maansinghsidhu.github.io/northfield-software-ltd/delete-account.html#silver-grain).

## 5. Local Data Control & Portability
You retain full ownership of your data at all times:
- Export your film rolls, frames, and gear as JSON, EXIF CSV, or PDF contact sheets directly from the app.
- Clear cached export files with one tap in **Settings**.
- Permanently delete your cloud account and synced cloud backup directly inside the app.

## 6. Optical & Darkroom Guidance Notice
EV readings, Schwarzschild reciprocity compensation curves, hyperfocal Depth-of-Field calculations, and darkroom recommendations are informational aids for analog photography. Always bracket critical exposures.
