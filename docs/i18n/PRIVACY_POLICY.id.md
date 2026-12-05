# SilverGrain — Kebijakan Privasi

**Terakhir Diperbarui:** 2026-12-03 · **ID Paket:** `io.appfactory.silvergrain`

> **Bahasa:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | **Bahasa Indonesia** | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Penyimpanan Offline-First
Pembacaan meter EV, pengaturan kalibrasi, rol film, catatan frame, dan loker perlengkapan Anda disimpan **100% secara lokal** di perangkat menggunakan Room SQLite dan DataStore.

## 2. Bebas Iklan & Pelacak
SilverGrain **tidak mengandung SDK periklanan**, **analitik perilaku**, maupun **pustaka pelacakan pihak ketiga**.

## 3. Mode Luring Sumber Terbuka (Varian `foss`)
Build sumber terbuka `foss` (didistribusikan di F-Droid, IzzyOnDroid, dan GitHub Releases) memiliki **nol Google Play Services**, **nol Firebase SDK**, dan **nol ketergantungan akun cloud**. Semua data dan cadangan JSON tetap di perangkat Anda.

## 4. Sinkronisasi Cloud Opsional (Varian `play`)
Masuk akun dan Cadangan Cloud bersifat **100% opsional**. Jika Anda masuk dengan Google atau Email di build Google Play, salinan buku catatan dan preferensi dikirim melalui TLS dan disimpan dengan enkripsi saat istirahat Google Cloud di basis data Firestore terisolasi milik SilverGrain (`silver-grain`). Anda dapat keluar atau menghapus permanen akun dan data cloud kapan saja melalui **Setelan → Akun → Hapus**.

## 5. Kontrol Data Lokal & Portabilitas
Anda memegang kendali penuh atas data Anda:
- Ekspor rol film, frame, dan perlengkapan sebagai JSON, EXIF CSV, atau PDF langsung dari aplikasi.
- Bersihkan file cache ekspor dengan satu ketukan di **Setelan**.
- Hapus permanen akun cloud langsung di dalam aplikasi.

## 6. Pemberitahuan Panduan Optik
Pembacaan EV, kurva kompensasi resiprositas Schwarzschild, perhitungan hyperfocal, dan saran kamar gelap bersifat informatif. Selalu lakukan bracketing untuk eksposur penting.
