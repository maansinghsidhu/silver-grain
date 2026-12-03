# SilverGrain（银粒）— 离线胶片测光表与胶卷记录本

> **语言:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | **简体中文** | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) 是一款精密打造的离线胶片摄影测光表、施瓦茨希尔德倒易律失效计算器以及 35mm / 120 中画幅胶卷记录本。采用旁轴机械仪表美学与暗房安全灯配色，零广告、零追踪、无强制登录，可 100% 离线工作。

---

## 功能与隐私保障

| 功能 | 免费版 (FOSS / 离线) | Pro 版 (设置内支持 `Free ↔ Pro` 预览) |
| :--- | :--- | :--- |
| **可校准离线测光表** | 支持 (环境光 + 手动 EV) | 支持 (高级测光预设) |
| **机械式曝光拨盘** | 支持 (光圈 / 快门 / ISO) | 支持 |
| **胶卷记录本** | 支持 (本地 Room 数据库，无限卷数) | 支持 (导出 PDF 接触印样与 EXIF CSV) |
| **倒易律失效计算器** | 基础补偿表 | 精确施瓦茨希尔德曲线 + 实时 B 门计时 |
| **景深与超焦距计算器** | 支持 | 支持 |
| **AI 暗房顾问** | 本地阳光 16 与拍摄指南 | 基于 Gemini 的 AI 曝光顾问 |
| **云同步与备份** | 仅本地 SQLite / Room | 可选 Firebase Auth + 隔离 Firestore (Play 版) |
| **遥测与追踪器** | **零追踪 / 100% 离线** | **零追踪 / 100% 离线** |

---

## 架构与技术栈
- **语言**: 100% Kotlin
- **界面**: Jetpack Compose 与 Material 3，搭配定制字体 (Syne, JetBrains Mono, Instrument Sans) 与 Canvas 机械拨盘。
- **持久化**: Room DB (离线优先) 与 DataStore。
- **原生 Android 能力**: 快速设置磁贴 (`InstantMeterTileService`)、Glance 桌面微件 (`LoadedRollGlanceWidget`) 与应用快捷方式。
- **构建风味 (Flavors)**:
  - `foss`: 100% 开源，零分析零追踪，不含 Firebase/Play 服务，面向 F-Droid 与 GitHub Releases 的可复现 APK。
  - `play`: Google Play 版本，支持可选的 Google Credential Manager 登录与隔离的 Firebase 云同步。

---

## 从源码构建

环境要求: Android Studio Ladybug+, JDK 17, Android SDK API 35。

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## 许可证

SilverGrain 是基于 [Apache License 2.0](../../LICENSE) 发布的开源软件。另请参阅[隐私政策](PRIVACY_POLICY.zh-CN.md)。
