# SilverGrain — Política de Privacidade

**Última atualização:** 2026-12-03 · **ID do pacote:** `io.appfactory.silvergrain`

> **Idiomas:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | **Português (Brasil)** | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | [한국어](PRIVACY_POLICY.ko.md) | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. Armazenamento offline-first
Suas medições de luz EV, ajustes de calibração, filmes, notas de poses e equipamentos ficam salvos **100% localmente** no dispositivo em Room SQLite e DataStore.

## 2. Zero anúncios e zero rastreadores
O SilverGrain não contém **SDKs de publicidade**, **análises comportamentais** nem **bibliotecas de rastreamento de terceiros**.

## 3. Modo offline de código aberto (variante `foss`)
A compilação `foss` (distribuída no F-Droid, IzzyOnDroid e GitHub Releases) possui **zero Google Play Services**, **zero SDKs do Firebase** e **zero dependência de contas**. Seus dados e backups JSON permanecem exclusivamente no seu aparelho.

## 4. Sincronização opcional na nuvem (variante `play`)
Login e backup na nuvem são **100% opcionais**. Se optar por entrar com Google ou E-mail na versão Google Play, seus filmes e preferências são transmitidos via TLS e armazenados com criptografia em repouso do Google Cloud no banco Firestore isolado do SilverGrain (`silver-grain`) sob seu ID privado. Você pode sair ou excluir sua conta e dados na nuvem a qualquer momento em **Ajustes → Conta → Excluir**.

## 5. Controle local e portabilidade
Você mantém controle total dos seus dados:
- Exporte filmes, poses e equipamentos em JSON, EXIF CSV ou PDF diretamente no app.
- Limpe arquivos em cache com um toque em **Ajustes**.
- Exclua permanentemente sua conta na nuvem dentro do próprio app.

## 6. Aviso sobre orientação óptica
Leituras EV, curvas de reciprocidade de Schwarzschild, cálculos hiperfocais e dicas de laboratório são auxílios informativos. Faça bracketing em exposições críticas.
