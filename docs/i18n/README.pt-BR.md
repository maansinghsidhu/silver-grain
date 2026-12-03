# SilverGrain — Fotômetro Analógico Offline e Diário de Filmes

> **Idiomas:** [English](../../README.md) | [Español](README.es.md) | **Português (Brasil)** | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) é um fotômetro de precisão offline para fotografia analógica em filme, calculadora de falha de reciprocidade de Schwarzschild e diário de filmes 35mm e médio formato 120. Projetado com estética tátil inspirada na Leica e paleta de câmara escura, funciona 100% offline sem anúncios, rastreadores ou login obrigatório.

---

## Garantia de Recursos e Privacidade

| Recurso | Plano Gratuito (FOSS / Offline) | Plano Pro (Prévia `Gratuito ↔ Pro` em Ajustes) |
| :--- | :--- | :--- |
| **Fotômetro EV calibrado offline** | Sim (lux ambiente + EV manual) | Sim (predefinições avançadas) |
| **Dial mecânico de exposição** | Sim (Abertura / Obturador / ISO) | Sim |
| **Diário de filmes** | Sim (Room DB local, filmes ilimitados) | Sim (exporta PDF e CSV EXIF) |
| **Calculadora de reciprocidade** | Tabela básica de compensação | Curvas Schwarzschild + timer bulbo ao vivo |
| **Calculadora PdC e hiperfocal** | Sim | Sim |
| **Consultor IA de laboratório** | Guias locais Sunny-16 | Consultor de exposição com Gemini |
| **Sincronização e backup na nuvem** | Apenas SQLite / Room local | Firebase Auth + Firestore isolado opcional (Play) |
| **Telemetria e rastreadores** | **Zero rastreadores / 100% offline** | **Zero rastreadores / 100% offline** |

---

## Arquitetura e Stack
- **Linguagem**: 100% Kotlin
- **Interface**: Jetpack Compose e Material 3 com tipografia dedicada (Syne, JetBrains Mono, Instrument Sans) e mostradores táteis em Canvas.
- **Persistência**: Room DB (offline-first) e DataStore.
- **Recursos nativos**: Bloco de Configurações rápidas (`InstantMeterTileService`), widget Glance (`LoadedRollGlanceWidget`) e atalhos do app.
- **Sabores de compilação**:
  - `foss`: 100% código aberto, zero análises, zero Firebase/Play Services, APK reproduzível para F-Droid e GitHub Releases.
  - `play`: versão Google Play com login opcional via Google Credential Manager e sincronização Firebase isolada quando configurada.

---

## Compilar a partir do código-fonte

Requisitos: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## Licença

SilverGrain é software de código aberto sob a [Licença Apache 2.0](../../LICENSE). Veja também a [Política de Privacidade](PRIVACY_POLICY.pt-BR.md).
