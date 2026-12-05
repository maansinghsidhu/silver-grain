# SilverGrain — Informativa sulla Privacy

**Ultimo aggiornamento:** 2026-12-03 · **ID pacchetto:** `io.appfactory.silvergrain`

> **Lingue:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | **Italiano** | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Archiviazione offline-first
Letture EV, calibrazioni, rullini, note di scatto e corredo fotografico vengono salvati al **100% localmente** sul tuo dispositivo tramite Room SQLite e DataStore.

## 2. Zero pubblicità e zero tracker
SilverGrain non contiene **SDK pubblicitari**, **analisi comportamentali** né **librerie di tracciamento di terze parti**.

## 3. Modalità offline open source (variante `foss`)
La build open source `foss` (su F-Droid, IzzyOnDroid e GitHub Releases) include **zero Google Play Services**, **zero SDK Firebase** e **nessuna dipendenza da account cloud**. Tutti i dati e i backup JSON restano sul tuo dispositivo.

## 4. Sincronizzazione cloud opzionale (variante `play`)
Accesso e backup cloud sono al **100% opzionali**. Se accedi con Google o Email su Google Play, i tuoi rullini e le preferenze vengono trasmessi tramite TLS e salvati con crittografia a riposo di Google Cloud nel database Firestore isolato di SilverGrain (`silver-grain`) sotto il tuo ID privato. Puoi uscire o eliminare l'account e i dati cloud in qualsiasi momento da **Impostazioni → Account → Elimina**.

## 5. Controllo locale e portabilità dei dati
Mantieni sempre il pieno controllo:
- Esporta rullini, scatti e corredo in JSON, CSV EXIF o PDF direttamente dall'app.
- Svuota i file temporanei con un tocco in **Impostazioni**.
- Elimina definitivamente il tuo account cloud direttamente dentro l'app.

## 6. Avviso sulle stime ottiche
Valori EV, curve di reciprocità Schwarzschild, calcoli iperfocali e suggerimenti di sviluppo sono ausili informativi. Esegui sempre il bracketing negli scatti critici.
