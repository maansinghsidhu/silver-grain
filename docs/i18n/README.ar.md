# SilverGrain (سيلفر غرين) — مقياس إضاءة أفلام أنالوج وسجل لفات بدون إنترنت

> **اللغات:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | [हिन्दी](README.hi.md) | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | **العربية**

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) هو مقياس إضاءة دقيق يعمل بدون إنترنت للتصوير الفوتوغرافي التناظري بالأفلام، وحاسبة فشل التبادلية لشفارتزشيلد، وسجل لفات أفلام 35mm و120 المتوسطة. صُمم بجمالية آلات لايكا الميكانيكية ولوحة ألوان الغرفة المظلمة، ويعمل 100% بدون اتصال أو إعلانات أو متتبعات أو تسجيل دخول إجباري.

---

## ضمان الميزات والخصوصية

| الميزة | الفئة المجانية (FOSS / بدون إنترنت) | فئة Pro (معاينة `مجاني ↔ Pro` في الإعدادات) |
| :--- | :--- | :--- |
| **مقياس إضاءة EV معاير بدون نت** | نعم (إضاءة محيطة + EV يدوي) | نعم (إعدادات قياس متقدمة) |
| **قرص التعريض الميكانيكي** | نعم (فتحة العدسة / الغالق / ISO) | نعم |
| **سجل لفات الأفلام** | نعم (Room DB محلي، لفات غير محدودة) | نعم (تصدير PDF وEXIF CSV) |
| **حاسبة فشل التبادلية** | جدول تعويض أساسي | منحنيات شفارتزشيلد دقيقة + مؤقت Bulb مباشر |
| **حاسبة عمق الميدان والمسافة الفائقة** | نعم | نعم |
| **مستشار الغرفة المظلمة الذكي** | أدلة Sunny-16 محلية | مستشار تعريض مدعوم بـ Gemini |
| **المزامنة والنسخ الاحتياطي السحابي** | SQLite / Room محلي فقط | Firebase Auth + Firestore معزول اختياري (Play) |
| **القياس عن بُعد والمتتبعات** | **صفر متتبعات / 100% بدون نت** | **صفر متتبعات / 100% بدون نت** |

---

## البنية والتقنيات المستخدمة
- **اللغة**: 100% Kotlin
- **الواجهة**: Jetpack Compose وMaterial 3 مع خطوط مخصصة (Syne وJetBrains Mono وInstrument Sans) وأقراص Canvas ميكانيكية.
- **التخزين**: Room DB (أولوية العمل بدون اتصال) وDataStore.
- **قدرات أندرويد الأصلية**: بلاطة الإعدادات السريعة (`InstantMeterTileService`)، وأداة Glance (`LoadedRollGlanceWidget`)، واختصارات التطبيق.
- **نكهات البناء**:
  - `foss`: مفتوح المصدر 100%، صفر تحليلات أو متتبعات، بدون Firebase أو خدمات Google Play، وحزمة APK قابلة لإعادة الإنتاج لـ F-Droid وGitHub Releases.
  - `play`: إصدار Google Play يدعم اختيارياً تسجيل دخول Google Credential Manager ومزامنة Firebase المعزولة.

---

## البناء من المصدر

المتطلبات: Android Studio Ladybug+، وJDK 17، وAndroid SDK API 35.

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## الرخصة

تطبيق SilverGrain برنامج مفتوح المصدر منشور بموجب [رخصة Apache 2.0](../../LICENSE). راجع أيضاً [سياسة الخصوصية](PRIVACY_POLICY.ar.md).
