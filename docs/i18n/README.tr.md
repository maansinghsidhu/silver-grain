# SilverGrain — Çevrimdışı Analog Film Pozometresi ve Rulo Günlüğü

> **Diller:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | **Türkçe** | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`), hassas bir çevrimdışı analog film fotoğrafçılığı pozometresi, Schwarzschild resiprosite hesaplayıcısı ve 35mm / 120 orta format rulo günlüğüdür. Leica esintili dokunsal kadran estetiği ve karanlık oda renk paletiyle SilverGrain reklam, izleyici veya zorunlu giriş olmadan %100 çevrimdışı çalışır.

---

## Özellik ve Gizlilik Garantisi

| Özellik | Ücretsiz Katman (FOSS / Çevrimdışı) | Pro Katmanı (Ayarlar'da `Ücretsiz ↔ Pro` Önizleme) |
| :--- | :--- | :--- |
| **Kalibre Çevrimdışı Pozometre** | Evet (ortam lux + manuel EV) | Evet (gelişmiş ölçüm önayarları) |
| **Mekanik Pozlama Kadranı** | Evet (Diyafram / Enstantane / ISO) | Evet |
| **Film Rulo Günlüğü** | Evet (yerel Room DB, sınırsız rulo) | Evet (PDF kontak baskı ve EXIF CSV dışa aktarma) |
| **Resiprosite Hesaplayıcı** | Temel telafi tablosu | Hassas Schwarzschild eğrileri + canlı bulb sayacı |
| **DoF ve Hiperfokal Hesaplayıcı** | Evet | Evet |
| **YZ Karanlık Oda Danışmanı** | Yerel Sunny-16 ve saha rehberleri | Gemini destekli YZ pozlama danışmanı |
| **Bulut Eşitleme ve Yedekleme** | Yalnızca yerel SQLite / Room | İsteğe bağlı Firebase Auth + yalıtılmış Firestore (Play) |
| **Telemetri ve İzleyiciler** | **Sıfır izleyici / %100 çevrimdışı** | **Sıfır izleyici / %100 çevrimdışı** |

---

## Mimari ve Teknoloji Yığını
- **Dil**: %100 Kotlin
- **Arayüz**: Jetpack Compose & Material 3, özel tipografi (Syne, JetBrains Mono, Instrument Sans) ve dokunsal Canvas mekanik kadranlar.
- **Veri Saklama**: Room DB (offline-first) & DataStore.
- **Yerel Android Yetenekleri**: Hızlı Ayarlar Karesi (`InstantMeterTileService`), Glance Widget (`LoadedRollGlanceWidget`) ve Uygulama Kısayolları.
- **Derleme Çeşitleri**:
  - `foss`: %100 açık kaynak, sıfır analiz/izleyici, Firebase/Play Hizmetleri yok, F-Droid & GitHub Releases için yeniden üretilebilir APK.
  - `play`: İsteğe bağlı Google Credential Manager girişi ve yapılandırıldığında yalıtılmış Firebase eşitlemesi sunan Google Play sürümü.

---

## Kaynaktan Derleme

Gereksinimler: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Lisans

SilverGrain, [Apache Lisansı 2.0](../../LICENSE) altında yayımlanan açık kaynaklı bir yazılımdır. Ayrıca [Gizlilik Politikası](PRIVACY_POLICY.tr.md) belgesine bakın.
