# SilverGrain — 오프라인 필름 노출계 & 롤 로그북

> **언어:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | **한국어** | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`)은 정교한 오프라인 아날로그 필름 노출계, 슈바르츠실트 상반칙 불궤 계산기, 35mm / 120 중형 필름 롤 로그북입니다. 라이카 스타일의 촉각적 다이얼 UI와 암실 세이프라이트 팔레트로 설계되었으며 광고, 추적기, 강제 로그인 없이 100% 오프라인으로 작동합니다.

---

## 기능 및 개인정보 보호 보장

| 기능 | 무료 티어 (FOSS / 오프라인) | Pro 티어 (설정에서 `Free ↔ Pro` 미리보기) |
| :--- | :--- | :--- |
| **보정형 오프라인 노출계** | 지원 (주변광 + 수동 EV) | 지원 (고급 측광 프리셋) |
| **기계식 노출 다이얼** | 지원 (조리개 / 셔터 / ISO) | 지원 |
| **필름 롤 로그북** | 지원 (로컬 Room DB, 무제한) | 지원 (PDF 밀착 시트 & EXIF CSV 내보내기) |
| **상반칙 불궤 계산기** | 기본 보정 표 | 정밀 슈바르츠실트 곡선 + 실시간 벌브 타이머 |
| **심도 & 과초점 계산기** | 지원 | 지원 |
| **AI 암실 어드바이저** | 로컬 Sunny-16 & 현장 가이드 | Gemini 기반 AI 노출 어드바이저 |
| **클라우드 동기화 & 백업** | 로컬 SQLite / Room 전용 | 선택적 Firebase Auth + 격리된 Firestore (Play) |
| **원격 분석 & 추적기** | **추적기 제로 / 100% 오프라인** | **추적기 제로 / 100% 오프라인** |

---

## 아키텍처 & 기술 스택
- **언어**: 100% Kotlin
- **UI**: Jetpack Compose & Material 3, 전용 타이포그래피(Syne, JetBrains Mono, Instrument Sans) 및 Canvas 기계식 다이얼.
- **저장소**: Room DB (오프라인 우선) & DataStore.
- **네이티브 Android 기능**: 빠른 설정 타일(`InstantMeterTileService`), Glance 위젯(`LoadedRollGlanceWidget`), 앱 바로가기.
- **빌드 플레이버**:
  - `foss`: 100% 오픈소스, 분석/추적기 제로, Firebase/Play Services 없음, F-Droid & GitHub Releases용 재현 가능 APK.
  - `play`: 선택적 Google Credential Manager 인증 및 격리된 Firebase 동기화를 지원하는 Google Play 릴리스.

---

## 소스에서 빌드하기

요구 사항: Android Studio Ladybug+, JDK 17, Android SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## 라이선스

SilverGrain은 [Apache License 2.0](../../LICENSE)으로 배포되는 오픈소스 소프트웨어입니다. [개인정보 처리방침](PRIVACY_POLICY.ko.md)도 확인하세요.
