# SilverGrain — Politique de Confidentialité

**Dernière mise à jour :** 2026-12-03 · **ID du paquet :** `io.appfactory.silvergrain`

> **Langues:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | **Français** | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Stockage hors ligne d'abord
Vos mesures EV, réglages d'étalonnage, pellicules, notes de vues et boîtiers sont enregistrés **100 % localement** sur votre appareil via Room SQLite et DataStore.

## 2. Zéro publicité et zéro traceur
SilverGrain ne contient **aucun SDK publicitaire**, **aucune analytique comportementale** et **aucune bibliothèque de suivi tierce**.

## 3. Mode hors ligne open source (variante `foss`)
La version `foss` (distribuée sur F-Droid, IzzyOnDroid et GitHub Releases) inclut **zéro Google Play Services**, **zéro SDK Firebase** et **aucune dépendance à un compte cloud**. Vos données et sauvegardes JSON restent sur votre appareil.

## 4. Synchronisation cloud facultative (variante `play`)
La connexion et la sauvegarde cloud sont **100 % optionnelles**. Si vous vous connectez avec Google ou E-mail dans la version Google Play, vos pellicules et réglages sont transmis via TLS et stockés avec le chiffrement au repos de Google Cloud dans la base Firestore isolée de SilverGrain (`silver-grain`) sous votre identifiant privé. Vous pouvez vous déconnecter ou supprimer votre compte dans **Paramètres → Compte → Supprimer**.

## 5. Contrôle local et portabilité
Vous gardez la maîtrise totale de vos données :
- Exportez vos pellicules, vues et matériel en JSON, EXIF CSV ou PDF depuis l'application.
- Videz le cache d'exportation en un geste dans **Paramètres**.
- Supprimez définitivement votre compte cloud directement dans l'application.

## 6. Avis sur les mesures optiques
Les valeurs EV, courbes de réciprocité de Schwarzschild, calculs hyperfocaux et conseils de laboratoire sont fournis à titre indicatif. Effectuez toujours un bracketing pour les prises de vue critiques.
