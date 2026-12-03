# SilverGrain — Posemètre Argentique Hors Ligne & Carnet de Pellicules

> **Langues:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | **Français** | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) est un posemètre de précision hors ligne pour la photographie argentique, un calculateur d'écart de réciprocité de Schwarzschild et un carnet de pellicules 35mm et 120. Doté d'une esthétique tactile inspirée de Leica et d'une palette de chambre noire, il fonctionne 100 % hors ligne sans publicité, sans traceur ni inscription obligatoire.

---

## Garantie de Fonctionnalités & Confidentialité

| Fonctionnalité | Offre Gratuite (FOSS / Hors ligne) | Offre Pro (Aperçu `Gratuit ↔ Pro` dans Paramètres) |
| :--- | :--- | :--- |
| **Posemètre EV étalonné hors ligne** | Oui (lux ambiant + EV manuel) | Oui (préréglages avancés) |
| **Cadran mécanique d'exposition** | Oui (Ouverture / Vitesse / ISO) | Oui |
| **Carnet de pellicules** | Oui (Room DB locale, films illimités) | Oui (export planches PDF & CSV EXIF) |
| **Calculateur de réciprocité** | Table de correction de base | Courbes Schwarzschild + minuteur Pose B |
| **Calculateur PdC & hyperfocale** | Oui | Oui |
| **Conseiller IA de laboratoire** | Guides Sunny-16 locaux | Conseiller d'exposition propulsé par Gemini |
| **Sauvegarde & synchro cloud** | SQLite / Room local uniquement | Firebase Auth + Firestore isolé optionnel (Play) |
| **Télémétrie & traceurs** | **Zéro traceur / 100 % hors ligne** | **Zéro traceur / 100 % hors ligne** |

---

## Architecture & Stack Technique
- **Langage** : 100 % Kotlin
- **Interface** : Jetpack Compose & Material 3 avec typographies dédiées (Syne, JetBrains Mono, Instrument Sans) et cadrans mécaniques Canvas.
- **Persistance** : Room DB (offline-first) & DataStore.
- **Atouts natifs** : Tuile Paramètres rapides (`InstantMeterTileService`), widget Glance (`LoadedRollGlanceWidget`) et raccourcis.
- **Variantes de build** :
  - `foss` : 100 % open source, zéro analytique, zéro Firebase/Play Services, APK reproductible pour F-Droid et GitHub Releases.
  - `play` : version Google Play avec Google Credential Manager et synchro Firebase isolée en option.

---

## Compiler depuis les sources

Prérequis : Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Licence

SilverGrain est un logiciel open source sous [Licence Apache 2.0](../../LICENSE). Voir aussi la [Politique de confidentialité](PRIVACY_POLICY.fr.md).
