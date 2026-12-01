# SilverGrain (`io.appfactory.silvergrain`) — Product & Engineering Spec

- **Slug**: `silver-grain`
- **Cluster**: Analog Film Photography & Optical Metering
- **Tagline**: Offline analog film light meter, Schwarzschild reciprocity calculator & 35mm/medium-format roll logbook.
- **Primary ASO Keyword**: `film photography light meter offline`
- **Secondary ASO Keywords**: `analog camera exposure meter android`, `film roll logbook exif tracker`, `reciprocity failure calculator ilford kodak`, `35mm medium format light meter no ads`

## Design Archetype & Visual Identity
Leica Rangefinder & Darkroom Safelight — matte vulcanite black (#111111) / baryta photo-paper (#F6F4EF) surfaces, darkroom-safelight crimson (#DC2626) & brass rangefinder gold (#CA8A04), Syne engraved display headings + JetBrains Mono f-stop/shutter tables, and an interactive Canvas Mechanical Exposure-Triangle Dial with coupled aperture/shutter rings and tactile haptic detent clicks.

## Native Android Superpower
Quick Settings Tile ('Instant EV Light Meter') + Glance Widget ('Loaded Film Roll & Frame 14/36') + App Shortcuts ('Meter Scene', 'Log Frame', 'Reciprocity Timer').

## Core Hardware / Algorithmic Engine
Pure-Kotlin Optical Exposure Engine (EV100 = log2(N^2 / t) + log2(ISO/100), ambient TYPE_LIGHT lux-to-EV conversion with calibration constant C=250 & EV offset +/-3 stops, Schwarzschild reciprocity-failure power-law curves for 20+ bundled film stocks: HP5+, Tri-X, Portra 400, Gold 200, Ektar, Delta 100, Acros II, Cinestill 800T, bellows/filter factor compensation) + deterministic simulated EV mode for emulator/CI, Room DB (exportSchema = true).

## Free Tier Features (Generous, 100% Offline, Zero Ads)
- Calibrated Offline EV Light Meter (ambient sensor + manual EV override) with coupled mechanical Aperture / Shutter / ISO dial
- 20+ bundled classic 35mm & 120 film stock profiles with box ISO, push/pull stops, and reciprocity parameters
- Film Roll Logbook: track loaded camera body, lens, film stock, and per-frame shutter/aperture/notes (zero ads or account)
- Filter Factor & Exposure Compensation (+/- 3 EV) quick-adjust toggles
- Glance Home Screen Widget showing your currently loaded film stock and frame counter

## Pro Tier Features (Local `Free <-> Pro Preview` Toggle via `EntitlementRepository`)
- Precision Schwarzschild Reciprocity Failure Calculator & Live Long-Exposure Darkroom/Bulb Countdown Timer
- Sunny-16 Visual Reference & Depth-of-Field / Hyperfocal Distance Calculator by focal length & format (35mm, 6x6, 6x7, 4x5)
- Multi-Camera Body & Lens Gear Locker with automatic roll archive & development-lab notes (C-41 / B&W / E-6)
- Exportable Film-Roll Contact Sheet PDF & EXIF-Compatible CSV Metadata for post-scan tagging
- AI Darkroom & Exposure Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): recommends push/pull development stops, filter compensation, and metering strategy per film stock.

## PRO Tier AI Feature (Firebase AI Logic / Gemini in `src/play/`, Offline Heuristic in `src/foss/`)
AI Darkroom & Exposure Advisor (Gemini via Firebase AI Logic in src/play/, offline rule engine in src/foss/): recommends push/pull development stops, filter compensation, and metering strategy per film stock.

## Required Maestro E2E Flows
- `.maestro/launch-and-meter-dial.yaml`
- `.maestro/log-film-roll-and-frame.yaml`
- `.maestro/pro-preview-and-reciprocity-timer.yaml`
