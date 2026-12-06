# SilverGrain — Complete Button, Feature & Screen Audit Matrix

- **Package ID (FOSS)**: `io.appfactory.silvergrain`
- **Package ID (Play)**: `com.silvergrain`
- **Architecture**: Native Kotlin + Jetpack Compose + Material 3 (`foss` & `play` dual flavors)
- **Audit Scope**: Every navigation tab, screen, dialog, button, toggle, chip, slider, gesture, and native Android superpower.

---

## 1. Bottom Navigation Bar (`AppRoot.kt`)

| Control / Tag | Screen | Expected Real Function | Code Status |
|---|---|---|---|
| `tab_meter` | All Main Tabs | Navigates to Meter & Exposure Dial screen with saved state | ✅ Wired & Real |
| `tab_logbook` | All Main Tabs | Navigates to Film Roll Logbook screen with saved state | ✅ Wired & Real |
| `tab_darkroom` | All Main Tabs | Navigates to Darkroom & Pro Optics screen with saved state | ✅ Wired & Real |
| `tab_settings` | All Main Tabs | Navigates to Calibration & Settings screen with saved state | ✅ Wired & Real |

---

## 2. Meter Screen (`MeterScreen.kt`, `MechanicalExposureDial.kt`, `FilmStockPickerDialog.kt`)

| Control / Tag | Expected Real Function | Code Status |
|---|---|---|
| `btn_stock_picker` | Opens `FilmStockPickerDialog` showing all 24 film stocks | ✅ Wired & Real |
| `stock_search_input` | Filters film stocks live by name, ISO, or process | ✅ Wired & Real |
| `stock_filter_all` / `stock_filter_bw` / `stock_filter_c41` | Filters film stock catalog by film type (`All`, `B&W`, `C-41`) | ✅ Wired & Real (testTags added) |
| `stock_item_<id>` | Selects film stock, updates dial EI & exposure calculation, closes dialog | ✅ Wired & Real |
| `btn_stock_picker_close` | Closes `FilmStockPickerDialog` without changing stock | ✅ Wired & Real (testTag added) |
| `chip_push_pull` | Cycles push/pull compensation (`0 -> +1 -> +2 -> -1 -> 0`) & recalculates EI | ✅ Wired & Real |
| `btn_dismiss_tip` | Dismisses onboarding tip banner & persists `onboardingDismissed=true` in DataStore | ✅ Wired & Real (testTag added) |
| `exposure_dial` (horizontal drag) | Steps aperture (Av Lock) or shutter (Tv Lock) with RTL direction awareness & haptics | ✅ Wired & Real |
| `dial_step_minus` / `dial_step_plus` | Steps aperture or shutter down/up 1/3–1/2 stop detent & updates dial readout | ✅ Wired & Real |
| `lock_mode_toggle` | Toggles `APERTURE_PRIORITY` (`Av Lock`) ↔ `SHUTTER_PRIORITY` (`Tv Lock`) | ✅ Wired & Real |
| `btn_log_frame` | Appends solved frame to active Room roll, updates Glance widget, shows snackbar | ✅ Wired & Real |
| `btn_open_reciprocity` | Appears when `reciprocity.requiresCorrection`, syncs stock/time & navigates to Darkroom timer | ✅ Wired & Real (formula localized) |
| `ev_mode_manual` / `ev_mode_sensor` | Switches between Manual EV slider and hardware `Sensor.TYPE_LIGHT` stream | ✅ Wired & Real |
| `slider_manual_ev` | Adjusts `manualEv100` (`0..17` EV in 0.5 steps) & persists to DataStore | ✅ Wired & Real |
| `ev_preset_5` / `ev_preset_8` / `ev_preset_12` / `ev_preset_15` | Applies quick scene EV presets (`Night 5`, `Indoor 8`, `Shade 12`, `Sun 15`) | ✅ Wired & Real (testTags added) |
| `slider_ev_comp` | Applies `-3.0..+3.0` EV exposure compensation to exposure calculation | ✅ Wired & Real |
| `filter_chip_<id>` | Applies filter factor stops (`NONE`, `UV`, `Y8`, `O21`, `R25`, `G11`, `CPL`, `85B`, `ND8`, `ND64`, `ND1000`) | ✅ Wired & Real |

---

## 3. Logbook Screen & Dialogs (`LogbookScreen.kt`, `LogbookDialogs.kt`)

| Control / Tag | Expected Real Function | Code Status |
|---|---|---|
| `btn_new_roll` / `btn_empty_new_roll` | Opens `NewFilmRollDialog` prefilled with primary gear body & lens | ✅ Wired & Real |
| `dialog_roll_title` | Edits roll title (bounded to 80 chars) | ✅ Wired & Real |
| `dialog_pick_stock` | Opens nested `FilmStockPickerDialog` inside New Roll dialog | ✅ Wired & Real |
| `roll_format_<enum>` | Selects film format (`35mm`, `120 6x4.5`, `6x6`, `6x7`, `4x5`) | ✅ Wired & Real (testTags added) |
| `roll_push_<stop>` | Selects roll rated push/pull (`-1`, `Box`, `+1`, `+2`) | ✅ Wired & Real (testTags added) |
| `dialog_save_roll` / `dialog_roll_cancel` | Saves new active roll to Room DB + refreshes Glance widget, or cancels | ✅ Wired & Real |
| `roll_chip_<id>` | Switches selected roll & loads its logged frames | ✅ Wired & Real |
| `btn_quick_log_frame` | Logs current Meter exposure as next frame on selected roll | ✅ Wired & Real |
| `btn_delete_frame_<n>` | Deletes frame from Room DB & refreshes Glance widget | ✅ Wired & Real (testTag added) |
| `btn_archive_roll` (Pro) | Opens `ArchiveRollDialog` (`archive_process_*`, `dialog_archive_notes`, `dialog_archive_confirm`, `dialog_archive_cancel`) & archives roll | ✅ Wired & Real (testTags added) |
| `btn_export_csv` (Pro) | Exports EXIF CSV to `cacheDir/exports/` & launches share sheet after snackbar | ✅ Wired & Real (ellipsis added) |
| `btn_export_pdf` (Pro) | Renders PDF Contact Sheet via `PdfDocument` & launches share sheet after snackbar | ✅ Wired & Real (ellipsis added) |
| `btn_pro_preview_banner` / `btn_gear_explore_pro` (Free) | Navigates to Subscription / Pro Plans screen | ✅ Wired & Real |
| `btn_add_gear` (Pro) | Opens `AddGearBodyDialog` (`dialog_gear_name`, `dialog_save_gear`, `dialog_gear_cancel`) | ✅ Wired & Real |
| `btn_delete_gear_<id>` (Pro) | Deletes camera gear body from Room DB | ✅ Wired & Real (testTag added) |

---

## 4. Darkroom & Pro Optics Screen (`DarkroomScreen.kt`)

| Control / Tag | Expected Real Function | Code Status |
|---|---|---|
| `darkroom_tab_RECIPROCITY` / `OPTICS` / `ADVISOR` | Switches between Reciprocity Timer, DoF & Sunny-16, and AI Advisor tabs | ✅ Wired & Real |
| `btn_unlock_pro_preview` (Free) | Navigates to Subscription / Pro Plans screen | ✅ Wired & Real |
| `btn_darkroom_reciprocity_stock` (Pro) | Opens `FilmStockPickerDialog` to select stock curve (PowerLaw / Acros II) | ✅ Wired & Real (testTag added) |
| `slider_reciprocity_seconds` (Pro) | Sets metered exposure (`1..240s`) & computes Schwarzschild corrected duration | ✅ Wired & Real (formula localized) |
| `btn_timer_start` / `btn_timer_reset` (Pro) | Starts/pauses live 1Hz countdown bulb timer or resets to corrected seconds | ✅ Wired & Real |
| `dof_format_<enum>` (Pro) | Selects CoC film format & recalculates hyperfocal, near, and far DoF limits | ✅ Wired & Real (testTags added) |
| `slider_dof_focal` / `slider_dof_focus` (Pro) | Adjusts focal length (`24..200mm`) & focus distance (`0.5..25m`) live | ✅ Wired & Real (testTags added) |
| `dof_aperture_<f>` (Pro) | Selects aperture (`f/1.4..f/22`) & updates `dof_readout` | ✅ Wired & Real (testTags added) |
| `btn_sunny16_ev_<ev>` (Pro) | Applies Sunny-16 EV preset to Meter & navigates back to Meter screen | ✅ Wired & Real (testTags added) |
| `btn_darkroom_advisor_stock` (Pro) | Opens `FilmStockPickerDialog` for AI Darkroom Advisor | ✅ Wired & Real (testTag added) |
| `ai_scene_notes` (Pro) | Captures scene lighting/mood notes (up to 500 chars) | ✅ Wired & Real |
| `btn_ai_advise` (Pro) | Executes localized `OfflineDarkroomHeuristicEngine` (FOSS) or Gemini 2.5 Flash (Play) | ✅ Wired & Real (100% localized across all 13 locales) |

---

## 5. Settings, Subscription & Auth Screens (`SettingsScreen.kt`, `SubscriptionScreen.kt`, `AuthScreen.kt`)

| Control / Tag | Screen | Expected Real Function | Code Status |
|---|---|---|---|
| `btn_foss_local_backup` (FOSS) | Settings | Exports bounded JSON backup snapshot & opens Android share chooser | ✅ Wired & Real |
| `btn_account_signin` / `btn_account_delete_web` (Play) | Settings | Navigates to `AuthScreen` or opens web deletion instructions URL | ✅ Wired & Real |
| `btn_sync_now` / `btn_logout` / `btn_delete_account` (Play signed-in) | Settings | Runs Firestore cloud sync, confirms logout, or executes 2-step + reauth deletion | ✅ Wired & Real |
| `btn_open_subscription` | Settings | Navigates to `SubscriptionScreen` | ✅ Wired & Real |
| `slider_calibration_c` / `slider_ev_offset` | Settings | Persists ISO 2720 incident constant (`200..350`) and EV offset (`-3..+3`) to DataStore | ✅ Wired & Real (testTags added) |
| `theme_mode_DARK` / `LIGHT` / `SYSTEM` | Settings | Switches theme live & persists to DataStore | ✅ Wired & Real |
| `switch_dynamic_color` / `switch_haptics` | Settings | Toggles Material You dynamic color and mechanical detent haptics | ✅ Wired & Real |
| `btn_language_picker` | Settings | Opens `LanguagePickerDialog` (`language_option_*`, `btn_language_cancel`) across all 13 locales | ✅ Wired & Real (testTags added) |
| `btn_export_backup` / `btn_clear_cache` | Settings | Exports JSON backup or opens `ClearCacheConfirmDialog` (`btn_confirm_clear_cache`) | ✅ Wired & Real |
| `btn_privacy_policy` / `btn_terms_of_service` / `btn_settings_privacy_web` | Settings | Opens in-app legal dialogs (`btn_legal_close`) or external studio privacy policy URL | ✅ Wired & Real |
| `btn_rate_app` / `btn_share_app` / `btn_send_feedback` / `btn_open_licenses` | Settings | Opens GitHub/Play rating URL, share sheet, mailto feedback, or OSS licenses dialog | ✅ Wired & Real |
| `dev_preview_toggle` / `switch_pro_preview` | Settings | Expands Developer & Tier Preview card & toggles `AppTier.FREE` ↔ `AppTier.PRO` | ✅ Wired & Real |
| `btn_subscription_back` | Subscription | Pops back to previous screen | ✅ Wired & Real |
| `plan_card_monthly` / `yearly` / `lifetime` | Subscription | Selects plan tier option | ✅ Wired & Real |
| `btn_subscribe_pro` / `btn_switch_free` | Subscription | Enables/disables Pro Preview (`AppTier.PRO` ↔ `AppTier.FREE`) | ✅ Wired & Real |
| `btn_restore_purchases` / `btn_manage_subscription` | Subscription | Refreshes entitlements or opens Google Play subscriptions (Play only) | ✅ Wired & Real |
| `btn_sub_privacy` / `btn_sub_terms` | Subscription | Opens Privacy Policy or Terms of Service dialog | ✅ Wired & Real (testTags added) |
| `btn_auth_back` / `btn_auth_continue_offline` / `btn_auth_skip` | Auth | Returns to Settings without requiring sign-in | ✅ Wired & Real |
| `auth_mode_signin` / `signup` / `btn_google_signin` / `btn_email_auth_submit` / `btn_forgot_password` | Auth (Play) | Switches Sign In / Sign Up, triggers Credential Manager Google Sign-In, Email auth, or Password Reset | ✅ Wired & Real |

---

## 6. Native Android Superpowers

| Superpower | Component | Expected Real Function | Code Status |
|---|---|---|---|
| Home Screen Glance Widget | `LoadedRollGlanceWidget.kt` + `LoadedRollWidgetReceiver` | Displays active roll stock, EI, camera & frame count; refreshes on frame/roll changes; tap opens Logbook | ✅ Wired & Real |
| Quick Settings Tile | `InstantMeterTileService.kt` | Displays `EV Light Meter` active tile; tap launches `MainActivity` directly to `ROUTE_METER` | ✅ Wired & Real |
| App Icon Shortcuts | `res/xml/shortcuts.xml` + `play/res/xml/shortcuts.xml` | 3 shortcuts (`Meter Scene`, `Log Frame`, `Reciprocity`) deep-linking via `EXTRA_START_ROUTE` | ✅ Wired & Real |
| Per-App Language Picker | `res/xml/locales_config.xml` + `AppLocaleManager.kt` | Supports all 13 locales via Android 13+ `LocaleManager` & pre-API 33 `Configuration` wrapper | ✅ Wired & Real |
