# SilverGrain — プライバシーポリシー

**最終更新:** 2026-12-03 · **パッケージ ID:** `io.appfactory.silvergrain`

> **言語:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | **日本語** | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. オフラインファーストのローカル保存
周囲の EV 測光値、校正設定、フィルムロール、コマメモ、機材ロッカーのデータは、Room SQLite と DataStore によって端末内に **100% ローカル保存**されます。

## 2. 広告ゼロ・トラッカーゼロ
SilverGrain には **広告 SDK**、**行動解析**、**サードパーティ製トラッキングライブラリ**が一切含まれていません。

## 3. オープンソース版オフラインモード (`foss` フレーバー)
F-Droid、IzzyOnDroid、GitHub Releases で配布される `foss` ビルドは、**Google Play 開発者サービス不使用**、**Firebase SDK 不使用**であり、クラウドアカウントへの依存がありません。すべてのデータと JSON バックアップは端末内に留まります。

## 4. 任意のクラウド同期 (`play` フレーバー)
アカウントログインとクラウドバックアップは **100% 任意**です。Google Play 版で Google またはメールでログインした場合のみ、ログスナップショットと設定が TLS で送信され、SilverGrain 専用の分離された Firestore データベース (`silver-grain`) に Google Cloud の保存時暗号化を用いて保存されます。**設定 → アカウント → 削除** からいつでもログアウトや完全削除が可能です。

## 5. ローカルデータ管理とポータビリティ
データは常にユーザー自身の管理下にあります：
- フィルムロール、コマ記録、機材をアプリ内から JSON、EXIF CSV、PDF コンタクトシートとして書き出し可能。
- **設定** からワンタップでキャッシュ済みファイルを削除可能。
- アプリ内からクラウドアカウントと同期データを永久削除可能。

## 6. 光学計算および暗室ガイドに関する注記
EV 値、シュバルツシルト相反則補正、過焦点距離計算、現像アドバイスはアナログ撮影の補助情報です。重要な撮影では必ず段階露出を行ってください。
