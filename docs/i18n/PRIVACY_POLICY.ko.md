# SilverGrain — 개인정보 처리방침

**최종 업데이트:** 2026-12-03 · **패키지 ID:** `io.appfactory.silvergrain`

> **언어:** [English](../../PRIVACY_POLICY.md) | [Español](PRIVACY_POLICY.es.md) | [Português (Brasil)](PRIVACY_POLICY.pt-BR.md) | [Français](PRIVACY_POLICY.fr.md) | [Deutsch](PRIVACY_POLICY.de.md) | [Italiano](PRIVACY_POLICY.it.md) | [日本語](PRIVACY_POLICY.ja.md) | **한국어** | [简体中文](PRIVACY_POLICY.zh-CN.md) | [हिन्दी](PRIVACY_POLICY.hi.md) | [Bahasa Indonesia](PRIVACY_POLICY.id.md) | [Türkçe](PRIVACY_POLICY.tr.md) | [العربية](PRIVACY_POLICY.ar.md)

## 1. 오프라인 우선 로컬 저장
주변 광량 EV 측정값, 보정 설정, 필름 롤, 컷 메모, 카메라 장비함 데이터는 Room SQLite와 DataStore를 통해 기기에 **100% 로컬 저장**됩니다.

## 2. 광고 제로 & 추적기 제로
SilverGrain에는 **광고 SDK**, **행동 분석**, **서드파티 추적 라이브러리**가 전혀 포함되어 있지 않습니다.

## 3. 오픈소스 오프라인 모드 (`foss` 플레이버)
F-Droid, IzzyOnDroid, GitHub Releases에 배포되는 `foss` 빌드는 **Google Play 서비스 제로**, **Firebase SDK 제로**이며 클라우드 계정 의존성이 전혀 없습니다. 모든 데이터와 JSON 백업은 기기에만 보관됩니다.

## 4. 선택적 클라우드 동기화 (`play` 플레이버)
계정 로그인과 클라우드 백업은 **100% 선택 사항**입니다. Google Play 버전에서 Google 또는 이메일로 로그인한 경우에만 로그북 스냅샷과 설정이 TLS로 전송되어 SilverGrain 전용 격리 Firestore 데이터베이스(`silver-grain`)에 Google Cloud 저장 시 암호화로 저장됩니다. **설정 → 계정 → 삭제**에서 언제든 로그아웃하거나 클라우드 데이터를 영구 삭제할 수 있습니다.

## 5. 로컬 데이터 제어 및 이동성
사용자는 언제나 데이터에 대한 완전한 소유권을 가집니다:
- 앱에서 필름 롤, 컷 기록, 장비를 JSON, EXIF CSV 또는 PDF 밀착 시트로 직접 내보낼 수 있습니다.
- **설정**에서 한 번의 탭으로 임시 내보내기 캐시를 지울 수 있습니다.
- 앱 내부에서 클라우드 계정과 백업 데이터를 영구 삭제할 수 있습니다.

## 6. 광학 및 암실 안내 고지
EV 측정치, 슈바르츠실트 상반칙 보정 곡선, 과초점 심도 계산 및 암실 조언은 아날로그 사진 작업을 돕는 참고 도구입니다. 중요한 촬영에서는 브라케팅을 권장합니다.
