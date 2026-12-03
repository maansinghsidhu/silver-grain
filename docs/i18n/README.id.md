# SilverGrain — Pengukur Cahaya Film Analog Luring & Catatan Rol

> **Bahasa:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | **Bahasa Indonesia** | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) adalah pengukur cahaya fotografi film analog luring yang presisi, kalkulator kegagalan resiprositas Schwarzschild, dan buku catatan rol film 35mm / 120. Dirancang dengan estetika instrumen taktil ala Leica dan palet kamar gelap, SilverGrain bekerja 100% luring tanpa iklan, pelacak, atau login wajib.

---

## Jaminan Fitur & Privasi

| Fitur | Paket Gratis (FOSS / Luring) | Paket Pro (Pratinjau `Gratis ↔ Pro` di Setelan) |
| :--- | :--- | :--- |
| **Light Meter EV Luring Terkalibrasi** | Ya (lux sekitar + EV manual) | Ya (preset metering lanjutan) |
| **Dial Eksposur Mekanis** | Ya (Bukaan / Rana / ISO) | Ya |
| **Buku Catatan Rol Film** | Ya (Room DB lokal, rol tak terbatas) | Ya (Ekspor contact sheet PDF & EXIF CSV) |
| **Kalkulator Resiprositas** | Tabel kompensasi dasar | Kurva Schwarzschild presisi + timer bulb langsung |
| **Kalkulator DoF & Hyperfocal** | Ya | Ya |
| **Penasihat Kamar Gelap AI** | Panduan Sunny-16 lokal | Penasihat eksposur bertenaga Gemini |
| **Sinkronisasi & Cadangan Cloud** | Hanya SQLite / Room lokal | Firebase Auth + Firestore terisolasi opsional (Play) |
| **Telemetri & Pelacak** | **Nol pelacak / 100% luring** | **Nol pelacak / 100% luring** |

---

## Arsitektur & Tech Stack
- **Bahasa**: 100% Kotlin
- **UI**: Jetpack Compose & Material 3 dengan tipografi khusus (Syne, JetBrains Mono, Instrument Sans) serta dial Canvas taktil.
- **Persistensi**: Room DB (offline-first) & DataStore.
- **Superpower Native**: Ubin Pengaturan Cepat (`InstantMeterTileService`), Widget Glance (`LoadedRollGlanceWidget`), dan Pintasan Aplikasi.
- **Flavor Build**:
  - `foss`: 100% sumber terbuka, nol analitik/pelacak, nol Firebase/Play Services, APK reprodusibel untuk F-Droid & GitHub Releases.
  - `play`: Rilis Google Play dengan dukungan opsional Google Credential Manager dan sinkronisasi Firebase terisolasi.

---

## Build dari Source

Persyaratan: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Lisensi

SilverGrain adalah perangkat lunak sumber terbuka di bawah [Lisensi Apache 2.0](../../LICENSE). Lihat juga [Kebijakan Privasi](PRIVACY_POLICY.id.md).
