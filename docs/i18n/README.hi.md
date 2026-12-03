# SilverGrain — ऑफ़लाइन एनालॉग फिल्म लाइट मीटर और रोल लॉगबुक

> **भाषाएँ:** [English](../../README.md) | [Español](README.es.md) | [Português (Brasil)](README.pt-BR.md) | [Français](README.fr.md) | [Deutsch](README.de.md) | [Italiano](README.it.md) | [日本語](README.ja.md) | [한국어](README.ko.md) | [简体中文](README.zh-CN.md) | **हिन्दी** | [Bahasa Indonesia](README.id.md) | [Türkçe](README.tr.md) | [العربية](README.ar.md)

[![F-Droid](https://img.shields.io/badge/F-Droid-blue.svg)](https://f-droid.org)
[![IzzyOnDroid](https://img.shields.io/badge/IzzyOnDroid-orange.svg)](https://apt.izzysoft.de/)
[![Google Play](https://img.shields.io/badge/Google%20Play-Store-green.svg)](https://play.google.com/store/apps/details?id=io.appfactory.silvergrain)
[![License](https://img.shields.io/badge/License-Apache%202.0-yellow.svg)](../../LICENSE)

**SilverGrain** (`io.appfactory.silvergrain`) एक सटीक, ऑफ़लाइन एनालॉग फिल्म फ़ोटोग्राफ़ी लाइट मीटर, श्वार्ज़शिल्ड रेसिप्रोसिटी कैलकुलेटर और 35mm / 120 मध्यम-फ़ॉर्मेट रोल लॉगबुक है। लीका-प्रेरित मैकेनिकल डिज़ाइन और डार्करूम सेफ़लाइट रंग पैलेट के साथ, यह बिना विज्ञापन, ट्रैकर या लॉगिन के 100% ऑफ़लाइन काम करता है।

---

## फ़ीचर और गोपनीयता गारंटी

| फ़ीचर | मुफ़्त स्तर (FOSS / ऑफ़लाइन) | Pro स्तर (सेटिंग्स में `Free ↔ Pro` पूर्वावलोकन) |
| :--- | :--- | :--- |
| **कैलिब्रेटेड ऑफ़लाइन लाइट मीटर** | हाँ (एंबिएंट लक्स + मैन्युअल EV) | हाँ (उन्नत मीटरिंग प्रीसेट) |
| **मैकेनिकल एक्सपोज़र डायल** | हाँ (अपर्चर / शटर / ISO) | हाँ |
| **फिल्म रोल लॉगबुक** | हाँ (स्थानीय Room DB, असीमित रोल) | हाँ (PDF कॉन्टैक्ट शीट और EXIF CSV निर्यात) |
| **रेसिप्रोसिटी कैलकुलेटर** | बुनियादी क्षतिपूर्ति तालिका | सटीक श्वार्ज़शिल्ड कर्व + लाइव बल्ब टाइमर |
| **DoF और हाइपरफोकल कैलकुलेटर** | हाँ | हाँ |
| **AI डार्करूम सलाहकार** | स्थानीय Sunny-16 और फ़ील्ड गाइड | Gemini-संचालित AI एक्सपोज़र सलाहकार |
| **क्लाउड सिंक और बैकअप** | केवल स्थानीय SQLite / Room | वैकल्पिक Firebase Auth + पृथक Firestore (Play) |
| **टेलीमेट्री और ट्रैकर** | **शून्य ट्रैकर / 100% ऑफ़लाइन** | **शून्य ट्रैकर / 100% ऑफ़लाइन** |

---

## आर्किटेक्चर और टेक स्टैक
- **भाषा**: 100% Kotlin
- **UI**: Jetpack Compose और Material 3, कस्टम टाइपोग्राफी (Syne, JetBrains Mono, Instrument Sans) और Canvas मैकेनिकल डायल के साथ।
- **डेटा संग्रहण**: Room DB (ऑफ़लाइन-प्रथम) और DataStore।
- **नेटिव Android क्षमताएं**: क्विक सेटिंग्स टाइल (`InstantMeterTileService`), Glance विजेट (`LoadedRollGlanceWidget`) और ऐप शॉर्टकट।
- **बिल्ड फ़्लेवर**:
  - `foss`: 100% ओपन-सोर्स, शून्य एनालिटिक्स/ट्रैकर, शून्य Firebase/Play सेवाएं, F-Droid और GitHub Releases के लिए पुनरुत्पादनीय APK।
  - `play`: वैकल्पिक Google Credential Manager साइन-इन और पृथक Firebase सिंक वाला Google Play रिलीज़।

---

## सोर्स से बिल्ड करें

आवश्यकताएँ: Android Studio Ladybug+, JDK 17, Android SDK API 35।

```bash
git clone https://github.com/maansinghsidhu/silver-grain.git
cd silver-grain
./gradlew assembleFossDebug
```

---

## लाइसेंस

SilverGrain [Apache License 2.0](../../LICENSE) के तहत जारी ओपन-सोर्स सॉफ़्टवेयर है। [गोपनीयता नीति](PRIVACY_POLICY.hi.md) भी देखें।
