# SilverGrain — Esposimetro Analogico Offline e Registro Rullini

> **Lingue:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | **Italiano** | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) è un esposimetro di precisione offline per fotografia analogica su pellicola, calcolatore di reciprocità Schwarzschild e registro rullini 35mm e medio formato 120. Con un'estetica tattile ispirata a Leica e colori da camera oscura, funziona al 100% offline senza pubblicità, tracker o accessi obbligatori.

---

## Garanzia di Funzionalità e Privacy

| Funzionalità | Piano Gratuito (FOSS / Offline) | Piano Pro (Anteprima `Free ↔ Pro` in Impostazioni) |
| :--- | :--- | :--- |
| **Esposimetro EV calibrato offline** | Sì (lux ambiente + EV manuale) | Sì (preset avanzati) |
| **Ghiera meccanica di esposizione** | Sì (Diaframma / Tempi / ISO) | Sì |
| **Registro rullini** | Sì (Room DB locale, rullini illimitati) | Sì (esporta provini PDF e CSV EXIF) |
| **Calcolatore di reciprocità** | Tabella di compensazione base | Curve Schwarzschild + timer posa B dal vivo |
| **Calcolatore PdC e iperfocale** | Sì | Sì |
| **Consulente IA camera oscura** | Guide Sunny-16 locali | Consulente esposizione con Gemini |
| **Sync e backup cloud** | Solo SQLite / Room locale | Firebase Auth + Firestore isolato opzionale (Play) |
| **Telemetria e tracker** | **Zero tracker / 100% offline** | **Zero tracker / 100% offline** |

---

## Architettura e Stack Tecnico
- **Linguaggio**: 100% Kotlin
- **UI**: Jetpack Compose & Material 3 con tipografia dedicata (Syne, JetBrains Mono, Instrument Sans) e ghiere meccaniche Canvas.
- **Persistenza**: Room DB (offline-first) e DataStore.
- **Funzioni native**: Riquadro Impostazioni rapide (`InstantMeterTileService`), Widget Glance (`LoadedRollGlanceWidget`) e scorciatoie.
- **Varianti di build**:
  - `foss`: 100% open source, zero analisi/tracker, zero Firebase/Play Services, APK riproducibile per F-Droid e GitHub Releases.
  - `play`: versione Google Play con Credential Manager opzionale e sync Firebase isolato.

---

## Compilazione dal sorgente

Requisiti: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Licenza

SilverGrain è software open source rilasciato sotto [Licenza Apache 2.0](../../LICENSE). Vedi anche l'[Informativa sulla privacy](PRIVACY_POLICY.it.md).
