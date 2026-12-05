# SilverGrain — 隐私政策

**最后更新：** 2026-12-03 · **包名：** `io.appfactory.silvergrain`

> **语言:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | **简体中文** | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 离线优先的本地存储
您的环境光 EV 测光读数、校准参数、胶卷、单帧笔记以及相机器材柜数据均通过 Room SQLite 与 DataStore **100% 存储在设备本地**。

## 2. 零广告与零追踪
SilverGrain 不包含任何**广告 SDK**、任何**行为分析**或任何**第三方追踪库**。

## 3. 开源离线模式 (`foss` 变体)
发布在 F-Droid、IzzyOnDroid 和 GitHub Releases 上的开源 `foss` 版本**完全不含 Google Play 服务**、**不含 Firebase SDK**，也**不依赖任何云端账号**。所有数据与 JSON 备份仅保留在您的手机本地。

## 4. 可选的云端同步 (`play` 变体)
账号登录与云备份 **100% 可选**。如果您在 Google Play 版本中选择使用 Google 或邮箱登录，胶卷记录与测光设置将通过 TLS 传输并使用 Google Cloud 静态加密存储于 SilverGrain 专属的隔离 Firestore 数据库 (`silver-grain`)。您可以随时在 **设置 → 账号 → 删除** 中退出或永久删除云端账号与同步数据。

## 5. 本地数据控制与可移植性
您始终拥有数据的完全控制权：
- 直接在应用内将胶卷、拍摄帧与器材导出为 JSON、EXIF CSV 或 PDF 接触印样。
- 在 **设置** 中一键清理导出缓存文件。
- 直接在应用内永久删除您的云端账号及同步备份。

## 6. 光学与暗房参考说明
EV 读数、施瓦茨希尔德倒易律曲线、超焦距计算与暗房建议均为辅助胶片摄影的参考信息。重要画面请务必进行包围曝光。
