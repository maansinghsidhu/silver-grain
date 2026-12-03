# SilverGrain — オフライン・アナログフィルム露出計＆撮影ログ帳

> **言語:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | **日本語** | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) は、高精度なオフライン・アナログフィルム露出計、シュバルツシルト相反則不軌計算機、および 35mm / 120 中判フィルムの撮影ログ帳です。ライカ着想の触覚的な計器UIと暗室セーフライト配色を備え、広告・トラッカー・ログイン強制なしで100%オフライン動作します。

---

## 機能とプライバシーの保証

| 機能 | 無料プラン (FOSS / オフライン) | Pro プラン (設定の `Free ↔ Pro` プレビュー) |
| :--- | :--- | :--- |
| **校正済みオフライン露出計** | 対応 (照度センサー + 手動 EV) | 対応 (高度な測光プリセット) |
| **機械式露出ダイヤル** | 対応 (絞り / シャッター / ISO) | 対応 |
| **フィルムログ帳** | 対応 (ローカル Room DB・無制限) | 対応 (PDFコンタクトシート & EXIF CSV) |
| **相反則不軌計算機** | 基本補正テーブル | シュバルツシルト曲線 + ライブバルブタイマー |
| **被写界深度＆過焦点計算** | 対応 | 対応 |
| **AI 暗室アドバイザー** | ローカル Sunny-16 ガイド | Gemini 搭載 AI 露出アドバイザー |
| **クラウド同期＆バックアップ** | ローカル SQLite / Room のみ | 任意の Firebase Auth + 専用 Firestore (Play版) |
| **テレメトリー＆トラッカー** | **トラッカーゼロ / 100% オフライン** | **トラッカーゼロ / 100% オフライン** |

---

## アーキテクチャ＆技術スタック
- **言語**: 100% Kotlin
- **UI**: Jetpack Compose & Material 3、カスタムタイポグラフィ (Syne, JetBrains Mono, Instrument Sans) および Canvas 機械式ダイヤル。
- **永続化**: Room DB (オフラインファースト) & DataStore。
- **Android ネイティブ機能**: クイック設定タイル (`InstantMeterTileService`)、Glance ウィジェット (`LoadedRollGlanceWidget`)、アプリアイコンのショートカット。
- **ビルドフレーバー**:
  - `foss`: 100% オープンソース、解析・トラッカーゼロ、Firebase/Play Services 不使用、F-Droid & GitHub Releases 向け再現可能 APK。
  - `play`: 任意の Google Credential Manager 認証および分離された Firebase 同期に対応した Google Play 版。

---

## ソースからのビルド

要件: Android Studio Ladybug+、JDK 17、Android SDK API 35。

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## ライセンス

SilverGrain は [Apache License 2.0](../../LICENSE) の下で公開されているオープンソースソフトウェアです。[プライバシーポリシー](PRIVACY_POLICY.ja.md)もご参照ください。
