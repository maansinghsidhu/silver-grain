# SilverGrain — Fotómetro Analógico Sin Conexión y Registro de Carretes

> **Idiomas:** [English](../../README.md) | **Español** | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) es un fotómetro de precisión sin conexión para fotografía analógica, calculadora de fallo de reciprocidad de Schwarzschild y registro de carretes de 35mm y 120. Diseñado con una estética táctil inspirada en Leica y paleta de cuarto oscuro, funciona 100 % sin conexión, sin anuncios ni registros obligatorios.

---

## Garantía de Funciones y Privacidad

| Función | Nivel Gratis (FOSS / Sin conexión) | Nivel Pro (Vista previa `Gratis ↔ Pro` en Ajustes) |
| :--- | :--- | :--- |
| **Fotómetro EV calibrado offline** | Sí (luz ambiental + EV manual) | Sí (preajustes avanzados) |
| **Dial mecánico de exposición** | Sí (Apertura / Obturación / ISO) | Sí |
| **Registro de carretes** | Sí (Room DB local, carretes ilimitados) | Sí (exporta hojas PDF y CSV EXIF) |
| **Calculadora de reciprocidad** | Tabla básica de compensación | Curvas Schwarzschild + temporizador bulbo |
| **Calculadora PdC e hiperfocal** | Sí | Sí |
| **Asesor IA de cuarto oscuro** | Guías Sunny-16 locales | Asesor de exposición con Gemini |
| **Copia y sincronización nube** | Solo SQLite / Room local | Firebase Auth + Firestore aislado opcional (Play) |
| **Telemetría y rastreadores** | **Cero rastreadores / 100 % offline** | **Cero rastreadores / 100 % offline** |

---

## Arquitectura y Stack Técnico
- **Lenguaje**: 100 % Kotlin
- **Interfaz**: Jetpack Compose y Material 3 con tipografías personalizadas (Syne, JetBrains Mono, Instrument Sans) y diales mecánicos en Canvas.
- **Persistencia**: Room DB (offline-first) y DataStore.
- **Superpoderes nativos**: Mosaico de Ajustes rápidos (`InstantMeterTileService`), widget Glance (`LoadedRollGlanceWidget`) y accesos directos.
- **Variantes de compilación**:
  - `foss`: 100 % código abierto, cero analíticas, cero Firebase/Play Services, APK reproducible para F-Droid y GitHub Releases.
  - `play`: versión Google Play con autenticación opcional mediante Credential Manager y sincronización Firebase aislada cuando está configurada.

---

## Compilar desde el código fuente

Requisitos: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Licencia

SilverGrain es software de código abierto publicado bajo la [Licencia Apache 2.0](../../LICENSE). Consulta también la [Política de Privacidad](PRIVACY_POLICY.es.md).
