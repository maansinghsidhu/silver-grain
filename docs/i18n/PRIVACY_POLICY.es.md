# SilverGrain — Política de Privacidad

**Última actualización:** 2026-12-03 · **ID de paquete:** `io.appfactory.silvergrain`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | **Español** | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Almacenamiento offline primero
Tus lecturas de luz ambiental EV, ajustes de calibración, carretes, notas de fotogramas y equipo se guardan **100 % localmente** en tu dispositivo mediante Room SQLite y DataStore.

## 2. Cero anuncios y cero rastreadores
SilverGrain no contiene **ningún SDK publicitario**, **ninguna analítica de comportamiento** ni **ninguna biblioteca de rastreo de terceros**.

## 3. Modo offline de código abierto (variante `foss`)
La compilación `foss` (distribuida en F-Droid, IzzyOnDroid y GitHub Releases) incluye **cero Google Play Services**, **cero SDK de Firebase** y **cero dependencias de cuentas en la nube**. Todos tus datos y respaldos JSON permanecen en tu teléfono.

## 4. Sincronización opcional en la nube (variante `play`)
El inicio de sesión y la copia en la nube son **100 % opcionales**. Si eliges iniciar sesión con Google o Correo en Google Play, tus carretes y ajustes se transmiten mediante TLS y se guardan con cifrado en reposo de Google Cloud en la base de datos Firestore aislada de SilverGrain (`silver-grain`) bajo tu ID de usuario privado. Puedes cerrar sesión o eliminar tu cuenta y datos en la nube desde **Ajustes → Cuenta → Eliminar**.

## 5. Control local y portabilidad de datos
Mantienes el control total en todo momento:
- Exporta carretes, tomas y equipo en JSON, EXIF CSV o PDF directamente desde la app.
- Borra archivos temporales de exportación en un toque desde **Ajustes**.
- Elimina permanentemente tu cuenta en la nube desde la propia app.

## 6. Aviso sobre guía óptica y de cuarto oscuro
Las lecturas EV, curvas de reciprocidad de Schwarzschild, cálculos hiperfocales y recomendaciones de laboratorio son ayudas informativas. Realiza siempre horquillado en exposiciones críticas.
