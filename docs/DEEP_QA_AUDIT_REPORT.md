# SilverGrain — Deep QA, Button E2E & 13-Language Visual Audit Report

- **Repository**: [maansinghsidhu/silver-grain](https://github.com/maansinghsidhu/silver-grain)
- **Branch / PR**: `feat/deep-qa-button-i18n-audit` ([PR #6](https://github.com/maansinghsidhu/silver-grain/pull/6))
- **Verified CI Run**: [GitHub Actions Run #47669037889](https://github.com/maansinghsidhu/silver-grain/actions/runs/47669037889) (`status: completed`, `conclusion: success`)
- **Packages Audited**: FOSS Debug/Release (`io.appfactory.silvergrain`), Play Release (`com.silvergrain`)

---

## 1. CI Gate & Automated Test Verification

| Gate / Check | Scope | Result |
|---|---|---|
| `python scripts/validate_i18n.py silver-grain` | All 13 locale `strings.xml` key parity, format specifiers, RTL & manifest checks | ✅ `[PASS] silver-grain: all i18n checks passed` |
| Stage 1 (`spotlessCheck detekt lintFossDebug testFossDebugUnitTest testPlayDebugUnitTest`) | Code formatting (`ktlint_official`), static analysis, Android Lint, all unit tests (FOSS + Play) | ✅ `success` |
| Dual-Flavor R8 Builds + FOSS Purity + 16 KB Alignment | `assembleFossRelease`, `assemblePlayRelease`, zero GMS/Firebase in FOSS APK, ELF 16 KB page alignment | ✅ `success` |
| Stage 2 KVM API 33 Emulator + Maestro Button Flows | Real compiled FOSS APK on KVM `pixel_6` API 33, 4 Maestro suites (`01`..`04`) | ✅ `4/4` `SUCCESS` (`failures="0"`, `290.905s`) |
| 13-Language Emulator Sweep & Logcat Gate | Cold launch of Home (`Meter`) + `Settings` across all 13 locales (`adb shell cmd locale set-app-locales`) | ✅ `26/26` screenshots captured, `0` crashes (`PASS: Logcat 0-crash assertion verified`) |

---

## 2. Functional Button E2E & Screenshot Verification (KVM API 33 Emulator)

Every interactive control inventoried in [BUTTON_AUDIT_MATRIX.md](./BUTTON_AUDIT_MATRIX.md) was exercised against the compiled APK via `.maestro/01-meter-all-buttons.yaml`, `02-logbook-all-buttons.yaml`, `03-darkroom-pro-all-buttons.yaml`, and `04-settings-subscription-legal-all-buttons.yaml` and visually verified in `maestro-artifacts/buttons/` and `buttons_contact_sheet.png`:

| Screenshot | Flow / Screen | Controls Verified | Observed Functional & Visual Result |
|---|---|---|---|
| `btn_01_meter_launch.png` | `01-meter` / Meter | Cold launch, bottom nav (`Meter`, `Logbook`, `Darkroom`, `Settings`), initial dial | Dial rendered at `EV 12.0 • EI 400`, `f/5.6`, `1/500s`, `Ilford HP5 Plus 400`, `Log Frame #2` enabled |
| `btn_02_meter_tip_dismissed.png` | `01-meter` / Meter | `btn_dismiss_tip` | Onboarding calibration banner dismissed and persisted cleanly |
| `btn_03_meter_dial_stepped.png` | `01-meter` / Meter | `dial_step_plus`, `dial_step_minus` | Aperture dial stepped up and down cleanly back to `f/5.6` (`1/500s`) |
| `btn_04_meter_tv_lock.png` | `01-meter` / Meter | `lock_mode_toggle` | Switched from `Av Lock` to `Tv Lock` (`SHUTTER RING (1/250s)`, `f/8`) |
| `btn_05_meter_push_plus1.png` | `01-meter` / Meter | `chip_push_pull` | Push compensation stepped to `Push +1`, updating effective speed to `EI 800` and `1/1000s` |
| `btn_06_meter_stock_portra400.png` | `01-meter` / Stock Dialog | `btn_stock_picker`, `stock_filter_c41`, `stock_search_input`, `stock_item_kodak_portra_400` | Switched stock to `Kodak Portra 400 • EI 800` with updated dial readout |
| `btn_07_meter_frame_logged.png` | `01-meter` / Meter | `btn_log_frame` | Logged frame `#2` into Room (`Roll #01 — Street Study`), button incremented to `Log Frame #3`, snackbar confirmed |
| `btn_08_meter_ev5_r25_reciprocity.png` | `01-meter` / Meter | `ev_preset_5`, `filter_chip_y8`, `filter_chip_r25`, `dial_step_plus` | Selected `EV 5.0` + `Red #25` filter + `f/8` -> `2.5s`, triggering `Reciprocity Active: 2s -> 2.5s` (`Schwarzschild t' = t^1.35`) and `Timer` button |
| `btn_09_logbook_free.png` | `02-logbook` / Logbook | `tab_logbook` | Verified Free tier view showing `Roll #01 — Street Study (1/36)`, logged frames, and `Explore SilverGrain Pro` upsell banner |
| `btn_10_subscription_pro_unlocked.png` | `02-logbook` / Plans | `btn_pro_preview_banner`, `btn_subscribe_pro` | Opened Subscription screen and unlocked Pro (`SilverGrain Pro Active`, `Pro Unlocked • Switch to Free Plan`) |
| `btn_11_logbook_new_roll_kyoto.png` | `02-logbook` / New Roll Dialog | `btn_new_roll`, `dialog_roll_title`, `dialog_save_roll` | Created and selected `Kyoto Dusk (1/12)` (`Ilford HP5 Plus 400 • EI 800 • Leica M6 TTL`) |
| `btn_12_logbook_frame_logged.png` | `02-logbook` / Logbook | `btn_quick_log_frame` | Logged `#1 f/5.6 • 1/1000s • EV 12.0` (`Saved Frame #1` snackbar visible) |
| `btn_13_logbook_frame_deleted.png` | `02-logbook` / Logbook | `btn_delete_frame_1` | Deleted frame `#1`, frame list updated immediately to `Frame Exposures (0)` |
| `btn_14_logbook_gear_added.png` | `02-logbook` / Gear Dialog | `btn_add_gear`, `dialog_gear_name`, `dialog_save_gear` | Added `Nikon FM2n (50mm f/1.4 • Nikon F)` to Camera Gear Locker (`Added Nikon FM2n to Gear Locker` snackbar) |
| `btn_15_logbook_roll_archived.png` | `02-logbook` / Archive Dialog | `btn_archive_roll`, `dialog_archive_confirm` | Archived active roll with lab notes (`Roll archived with C-41 lab notes` snackbar) |
| `btn_16_logbook_export_csv.png` | `02-logbook` / Logbook | `btn_export_csv` | Generated real CSV export (`Exported Kyoto_Dusk_r2_6615da48_exif.csv`) |
| `btn_17_logbook_export_pdf.png` | `02-logbook` / Logbook | `btn_export_pdf` | Generated real PDF contact sheet (`Exported Kyoto_Dusk_r2_6615da48_contact_sheet.pdf`) |
| `btn_18_darkroom_free_locked.png` | `03-darkroom` / Darkroom | `tab_darkroom` | Verified Free tier lock state showing `SilverGrain Pro Suite` + `Explore SilverGrain Pro Plans` CTA |
| `btn_19_darkroom_reciprocity_fomapan.png` | `03-darkroom` / Darkroom | `btn_darkroom_reciprocity_stock`, `slider_reciprocity_seconds` | Switched reciprocity stock to `Foma Fomapan 100 Classic` (`Metered 8s -> Corrected 25s (+1.7 EV)`, `Schwarzschild t' = t^1.55`) |
| `btn_20_darkroom_timer_running.png` | `03-darkroom` / Darkroom | `btn_timer_start` | Started live countdown bulb timer (`25s BULB TIMER`, `Pause` & `Reset` controls active) |
| `btn_21_darkroom_dof_6x6.png` | `03-darkroom` / Darkroom | `darkroom_tab_OPTICS`, `dof_format_MEDIUM_6X6`, `dof_aperture_*` | Calculated `Hyperfocal: 13.94m • Near: 2.48m • Far: 3.81m` for `120 (6x6)`, `50mm`, `3.0m`, `f/4` + Sunny-16 chart visible |
| `btn_22_darkroom_sunny16_applied.png` | `03-darkroom` / Meter | `btn_sunny16_ev_15` | Applied `EV 15` Sunny-16 preset and navigated cleanly back to Meter at `EV 15.0` (`1/4000s`) |
| `btn_23_darkroom_ai_advisor.png` | `03-darkroom` / Darkroom | `darkroom_tab_ADVISOR`, `ai_scene_notes`, `btn_ai_advise` | Generated offline darkroom plan (`Offline Darkroom Heuristic Engine (FOSS)`) incorporating `Foma Fomapan 100 Classic`, `EV 15.0`, and `"Rainy dusk alley"` |
| `btn_24_settings_top.png` | `04-settings` / Settings | `tab_settings` | Rendered Offline Privacy & Vault (`FOSS (F-Droid / GitHub)`), Subscription, Optical Meter Calibration sliders, Appearance card |
| `btn_25_settings_light_theme.png` | `04-settings` / Settings | `theme_mode_LIGHT` | Switched cleanly to `Baryta Paper` light theme with high contrast across all cards and controls |
| `btn_26_settings_language_dialog.png` | `04-settings` / Settings | `btn_language_picker` | Rendered in-app language picker listing System Default + all 13 target locales cleanly |
| `btn_27_settings_privacy_dialog.png` | `04-settings` / Settings | `btn_privacy_policy` | Rendered complete Privacy Policy dialog (`View Online Privacy Policy`, `Close`) |
| `btn_28_settings_cache_cleared.png` | `04-settings` / Settings | `switch_dynamic_color`, `btn_clear_cache`, `btn_confirm_clear_cache` | Cleared export cache (`Cleared 0 cached export file(s).` snackbar) and toggled Material You dynamic color |
| `btn_29_settings_pro_preview.png` | `04-settings` / Settings | `dev_preview_toggle`, `switch_pro_preview` | Toggled runtime Pro preview (`Active Plan: PRO`), confirmed Material You switch state |
| `btn_30_subscription_free_restored.png` | `04-settings` / Plans | `btn_open_subscription`, `btn_restore_purchases`, `btn_switch_free` | Restored entitlement status (`Refreshed your current SilverGrain plan status.`) and switched cleanly back to Free plan |

---

## 3. 13-Language Visual, RTL & Overflow Audit (`i18n_contact_sheet.png` + Full-Res PNGs)

| Locale | Home (`_01_home.png`) | Settings (`_02_settings.png`) | Visual, RTL & Overflow Verdict |
|---|---|---|---|
| `en` | `en_01_home.png` | `en_02_settings.png` | ✅ Crisp baseline, zero clipping, dial & presets aligned |
| `es` | `es_01_home.png` | `es_02_settings.png` | ✅ Bottom nav (`Fotómetro`, `Registro`, `Cuarto oscuro`, `Ajustes`) & cards fit without ellipsis |
| `pt-BR` | `pt-BR_01_home.png` | `pt-BR_02_settings.png` | ✅ `Aparência e retorno tátil` theme chips wrap cleanly to 2nd row (`Sistema`), zero clipping |
| `fr` | `fr_01_home.png` | `fr_02_settings.png` | ✅ Top pill displays full `Ilford HP5 Plus 400 • EI 400` beside `Pousser +0` cleanly |
| `de` | `de_01_home.png` | `de_02_settings.png` | ✅ Long German labels (`Einstellungen`, `Offline-Datenschutz & Tresor`) render cleanly with zero ellipsis |
| `it` | `it_01_home.png` | `it_02_settings.png` | ✅ `Camera oscura`, `Impostazioni`, and settings cards fit cleanly |
| `ja` | `ja_01_home.png` | `ja_02_settings.png` | ✅ Japanese typography crisp; `システム` theme chip wraps cleanly onto row 2 inside card |
| `ko` | `ko_01_home.png` | `ko_02_settings.png` | ✅ Korean strings, bottom nav, sliders, and headers render cleanly |
| `zh-CN` | `zh-CN_01_home.png` | `zh-CN_02_settings.png` | ✅ Simplified Chinese layout balanced with zero truncation |
| `hi` | `hi_01_home.png` | `hi_02_settings.png` | ✅ Devanagari glyph rendering crisp with zero vertical ascender/matra clipping |
| `id` | `id_01_home.png` | `id_02_settings.png` | ✅ Indonesian EV presets (`Malam 5`..`Terik 15`) and Settings cards wrap cleanly |
| `tr` | `tr_01_home.png` | `tr_02_settings.png` | ✅ Turkish diacritics (`İ`, `Ş`, `Ğ`, `Ü`, `Ö`) and cards render cleanly |
| `ar` | `ar_01_home.png` | `ar_02_settings.png` | ✅ Full RTL mirroring (nav bar, dial `+/-`, switches, cards) + BiDi-isolated `EV 12.0 • EI ٤٠٠` center dial readout |

---

## 4. Defects Found & Fixed During This Audit

1. **Hardcoded English Domain/AI Advisor Output (`OpticalExposureEngine.kt`, `FilmStockCatalog.kt`, `OfflineDarkroomHeuristicEngine.kt`, `PlatformAiAdvisorRepository.kt`, `ExposureUiHelpers.kt`)**:
   - *Finding*: Reciprocity curve formula descriptions, film stock developer tips, and Offline Darkroom AI Advisor plans returned hardcoded English strings in non-English locales.
   - *Fix*: Extracted `ReciprocityFormulaKind` + `localizedReciprocityFormula(...)`, `developerTipRes` mapping on `FilmStock`, and 51 localized resource keys across all 13 `values*/strings.xml` files with `adviseLocalized(context, request, engineBadge)`. Verified via `validate_i18n.py` and expanded 13-locale unit tests (`LocalizationTest.kt`).
2. **Stale Roll Frames on Roll Switch (`LogbookViewModel.kt`)**:
   - *Finding*: Switching or creating a roll left previous roll frames briefly visible until the Room collector emitted.
   - *Fix*: Cleared `frames = emptyList()` eagerly on roll change and verified via `ViewModelsIntegrationTest.kt` and Maestro `02-logbook-all-buttons`.
3. **Long-Locale Layout Clipping (`AppRoot.kt`, `SettingsAccountCards.kt`, `SettingsScreen.kt`, `MeterScreen.kt`)**:
   - *Finding*: Visual inspection of the first 13-language screenshot sweep caught bottom-nav ellipsis in `de`/`es`/`it`, single-line truncation of `AccountAndSyncCard` header next to the `FOSS (F-Droid / GitHub)` badge, right-edge clipping of the 4th EV preset chip on narrow widths, right-border clipping of `システム`/`Sistema` theme chips in `SettingsScreen.kt`, and `"EI 400"` truncation beside French `"Pousser +0"`.
   - *Fix*: Adjusted `NavigationBarItem` label typography (`11.sp`, `letterSpacing = 0.sp`, `maxLines = 2`), allowed `AccountAndSyncCard` title wrapping (`maxLines = 3`), converted Meter EV presets and Settings theme selector rows to `FlowRow`, and compacted `MeterTopBar` stock button padding. Verified in run #47669037889 screenshots.
4. **Arabic BiDi Reordering of Dial EV/EI Tokens (`MechanicalExposureDial.kt`, `values-ar/strings.xml`)**:
   - *Finding*: `EV 12.0 • EI ٤٠٠` reordered visually in RTL paragraph context (`٤٠٠ EV 12.0 • EI`).
   - *Fix*: Wrapped `EV` / `EI` strings with Unicode LTR Isolates (`\u2066...\u2069`) so `ar_01_home.png` displays `EV 12.0 • EI ٤٠٠` cleanly.
5. **UI Testability & Maestro E2E Screenshot Pipeline (`FilmStockPickerDialog.kt`, `LogbookDialogs.kt`, `DarkroomScreen.kt`, `.maestro/*.yaml`, `.github/scripts/run-maestro-e2e.sh`)**:
   - *Finding*: Missing Compose `testTagsAsResourceId` semantics on dialogs/pickers, unreached `ReciprocityAlertCard` threshold (`< 1.0s`) in `01-meter-all-buttons`, and `btn_*.png` screenshots written outside the repo workspace were missed by `run-maestro-e2e.sh`.
   - *Fix*: Added Compose semantics/testTags, updated `01-meter-all-buttons` to step aperture to `f/8.0` (`2.5s >= 1.0s`), collected `btn_*.png` across `.` and `$HOME/.maestro`, cleared app data before the 13-locale sweep, and installed Pillow prior to generating contact sheets.
