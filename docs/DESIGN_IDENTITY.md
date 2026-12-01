# Design Identity — SilverGrain

## 1. Visual Archetype & Brand Mood
- **Archetype**: *Tactile Instrument* + *Darkroom Studio* ("Leica Rangefinder & Darkroom Safelight")
- **Brand Mood**: Precision brass-and-vulcanite mechanical optical instrument paired with warm silver-gelatin baryta photo paper. Unmistakably analog: engraved numerals, machined knurled tick rings, crimson darkroom safelight status indicators, and zero generic Material purple or flat SaaS cards.

## 2. Color System (`ui/theme/Color.kt`)
Dynamic Material You color is supported as an **optional toggle** in Settings (`dynamicColor = false` by default) so the Leica Vulcanite & Baryta Paper identity is unmistakable on launch.

### Dark Theme — Matte Vulcanite & Darkroom Safelight
- `background`: `#111111` (Vulcanite Black)
- `surface`: `#161616` (Anodized Top Plate)
- `surfaceContainer`: `#1E1E1C` (Rangefinder Housing)
- `surfaceContainerHigh`: `#282724` (Dial Bezel)
- `onSurface`: `#F2EFE9` (Silver Engraving)
- `onSurfaceVariant`: `#ACA69B` (Etched Scale Secondary)
- `primary`: `#E5484D` (Darkroom Safelight Crimson — >= 4.5:1 on dark containers)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#4C1114` (Safelight Glow Well)
- `onPrimaryContainer`: `#FFDAD8`
- `secondary`: `#D4A11E` (Brass Rangefinder Gold)
- `onSecondary`: `#1D1500`
- `secondaryContainer`: `#3D2E05` (Burnished Brass Well)
- `onSecondaryContainer`: `#FBE094`
- `tertiary`: `#7FA89B` (Ilford Emulsion Sage)
- `outline`: `#3D3B36` (Machined Hairline)

### Light Theme — Baryta Photo Paper & Engraved Ink
- `background`: `#F6F4EF` (Baryta Fiber Paper)
- `surface`: `#FBF9F5` (Warm Contact Sheet)
- `surfaceContainer`: `#EFECE4` (Archival Sleeve)
- `surfaceContainerHigh`: `#E6E1D6` (Loupe Rim)
- `onSurface`: `#141413` (Carbon Archival Ink)
- `onSurfaceVariant`: `#57534B` (Pencil Margin Note)
- `primary`: `#B91C1C` (Deep Safelight Crimson — >= 6.4:1 on `#F6F4EF`)
- `onPrimary`: `#FFFFFF`
- `primaryContainer`: `#FEE2E2`
- `onPrimaryContainer`: `#450A0A`
- `secondary`: `#9A6700` (Engraved Brass — >= 4.6:1 on `#F6F4EF`)
- `onSecondary`: `#FFFFFF`
- `secondaryContainer`: `#FEF0C7`
- `onSecondaryContainer`: `#332100`
- `tertiary`: `#2E6658` (Darkroom Stop-Bath Teal)
- `outline`: `#CFC9BC` (Paper Ruled Line)

## 3. Typography Pairing (`ui/theme/Type.kt`, 100% bundled SIL OFL)
- **Display & Headings**: `Syne` (`syne_semibold.ttf`, `syne_bold.ttf`, `syne_extrabold.ttf`) — geometric engraved top-plate presence.
- **Technical Readouts & Scales**: `JetBrains Mono` (`jetbrains_mono_regular.ttf`, `jetbrains_mono_medium.ttf`) with `fontFeatureSettings = "tnum"` for EV readouts, f-stops (`f/2.8`), shutter speeds (`1/250s`), reciprocity timers (`00:42`), and hyperfocal tables.
- **Body & UI Labels**: `Instrument Sans` (`instrument_sans_regular.ttf`, `instrument_sans_medium.ttf`, `instrument_sans_semibold.ttf`) — high legibility across 100%–150% font scales.

## 4. Signature Interactive Canvas & Tactile Haptics
- **Mechanical Exposure-Triangle Dial** (`MechanicalExposureDial.kt`):
  - Custom Compose `Canvas` dual-ring Leica-style exposure dial.
  - Outer knurled ring: full/third-stop Shutter Speed scale (`1/4000s` to `30s`).
  - Inner brass-indexed ring: Aperture scale (`f/1.4` to `f/32`).
  - Center rangefinder window: live EV₁₀₀ & EV readout, coupled lock indicator, and crimson safelight needle.
  - Interactive drag/rotate gesture on the dial + precision `−`/`+` detent stepper buttons with `HapticFeedbackType.TextHandleMove` on every detent stop and `HapticFeedbackType.LongPress` on lock/log frame.
  - Smooth `AnimatedContent` vertical numeric roll on EV/shutter/aperture updates.

## 5. Native Android Superpowers
1. **Quick Settings Tile** (`InstantMeterTileService`): Launches directly into the Instant EV Light Meter with live ambient/manual EV metering.
2. **Glance Home Screen Widget** (`LoadedRollGlanceWidget`): Displays the currently loaded film stock, camera body, ISO/EI, and live frame counter (`Frame 14 / 36`) with a quick deep-link to log the next frame.
3. **Static App Shortcuts** (`shortcuts.xml`): `Meter Scene`, `Log Frame`, and `Reciprocity Timer` deep-linking directly to each destination.

## 6. Layout, Accessibility & Resilience Standards
- **Edge-to-Edge**: `enableEdgeToEdge()`, proper `Scaffold` `contentWindowInsets` and `navigationBarsPadding()` / `imePadding()`.
- **Instant Value**: Opens directly on the live Meter screen with a pre-loaded classic 35mm roll or zero-friction one-tap "Load Roll" prompt and compact dismissible first-run calibration tip (no multi-page onboarding wall, no login gate).
- **150% Font Scale & Rotation Resilience**: All headers/chips/buttons use `maxLines` + `TextOverflow.Ellipsis` or `FlowRow`/adaptive columns; every screen is vertically scrollable; interactive state survives configuration changes via `ViewModel` / `rememberSaveable`.
- **Accessibility**: Minimum `48.dp` touch targets, `contentDescription` on all icon buttons and dial controls, >= 4.5:1 contrast in light and dark modes, and stable `Modifier.testTag(...)` on all primary controls.
