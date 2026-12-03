# SilverGrain — Offline-Belichtungsmesser & Filmtagebuch

> **Sprachen:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | **Deutsch** | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) ist ein präziser Offline-Belichtungsmesser für die analoge Filmfotografie, Schwarzschild-Rechner und ein Filmtagebuch für 35mm- und 120-Mittelformatfilme. Im taktilen Leica-Instrumentendesign mit Dunkelkammer-Farben arbeitet SilverGrain zu 100 % offline — ohne Werbung, Tracker oder Anmeldezwang.

---

## Funktions- & Datenschutzgarantie

| Funktion | Free-Tarif (FOSS / Offline) | Pro-Tarif (`Free ↔ Pro`-Vorschau in Einstellungen) |
| :--- | :--- | :--- |
| **Kalibrierter Offline-Belichtungsmesser** | Ja (Umgebungs-Lux + manueller EV) | Ja (erweiterte Mess-Presets) |
| **Mechanisches Belichtungsrad** | Ja (Blende / Zeit / ISO) | Ja |
| **Filmtagebuch** | Ja (lokale Room-DB, unbegrenzte Filme) | Ja (PDF-Kontaktbogen & EXIF-CSV-Export) |
| **Schwarzschild-Rechner** | Basis-Kompensationstabelle | Präzise Schwarzschild-Kurven + Live-Bulb-Timer |
| **Schärfentiefe- & Hyperfokalrechner** | Ja | Ja |
| **KI-Dunkelkammer-Berater** | Lokale Sunny-16- & Praxishilfen | Gemini-gestützter Belichtungsberater |
| **Cloud-Sync & Backup** | Nur lokales SQLite / Room | Optionale Firebase Auth + isoliertes Firestore (Play) |
| **Telemetrie & Tracker** | **Null Tracker / 100 % offline** | **Null Tracker / 100 % offline** |

---

## Architektur & Tech-Stack
- **Sprache**: 100 % Kotlin
- **UI**: Jetpack Compose & Material 3 mit eigener Typografie (Syne, JetBrains Mono, Instrument Sans) und taktilen Canvas-Einstellrädern.
- **Persistenz**: Room DB (offline-first) & DataStore.
- **Native Android-Funktionen**: Schnelleinstellungs-Kachel (`InstantMeterTileService`), Glance-Widget (`LoadedRollGlanceWidget`) & App-Shortcuts.
- **Build-Flavors**:
  - `foss`: 100 % Open Source, null Analyse/Tracker, kein Firebase/Play Services, reproduzierbare APK für F-Droid & GitHub Releases.
  - `play`: Google-Play-Release mit optionaler Credential-Manager-Anmeldung und isoliertem Firebase-Sync.

---

## Aus dem Quellcode kompilieren

Voraussetzungen: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Lizenz

SilverGrain ist Open-Source-Software unter der [Apache License 2.0](../../LICENSE). Siehe auch die [Datenschutzerklärung](PRIVACY_POLICY.de.md).
