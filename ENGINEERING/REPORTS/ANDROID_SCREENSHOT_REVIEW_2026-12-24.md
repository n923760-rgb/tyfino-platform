# Android Light Glass Screenshot Review

Date: 2026-12-24  
Source base: `main@bd40db5a79d88f78282a0aea6d76e3e1b0ec3d10`

## Purpose

Capture actual Jetpack Compose renders of TYFINO Android screens without an emulator, using the Android CLI layoutlib preview renderer (`android preview render :app`), and fix concrete visual/accessibility defects found in the rendered pixels.

## Preview coverage

Debug-only fixtures added in `apps/android/app/src/debug/java/dev/tyfino/foundation/ui/preview/LightGlassPreviews.kt`:

- `LicensingChoiceArabicPreview` — 412x915, Arabic RTL
- `LicensingActivationArabicPreview` — 412x915, Arabic RTL
- `XtreamLoginArabicPreview` — 412x915, Arabic RTL
- `SettingsArabicPreview` — 412x1200, Arabic RTL

Fixtures bind the real screens and `TyfinoTheme` with no network, provider credentials, license or durable state. They are compiled into debug builds only; release source is untouched.

## Review findings and fixes

1. **Secondary/outlined controls had too-pale boundaries** (Licensing trial/purchase buttons, Back, Settings management/unselected options, fields):
   - `outline` token darkened from `#7C9B98` to `#5E7F7B` (≈4.15:1 on mint background, ≈4.38:1 on white).
   - Non-prominent `FocusVisibleButton` border now uses `outline` instead of `outlineVariant`.
   - Text-field border/label/placeholder/cursor colors are explicit in `productTextFieldColors()`.
2. **Arabic placeholder was left-aligned in the activation form**:
   - Removed the `LocalLayoutDirection = Ltr` wrapper around the activation `OutlinedTextField`; the field is now RTL like its label and page, while activation input remains ASCII keyboard.
3. **Password visibility icon collided with the outlined field boundary**:
   - `FocusIconButton` gained an optional `bordered` flag; trailing in-field icons on Xtream login and Catalog search render borderless inside the field with a 48dp target.
4. **Card elevation/shadow was heavier than intended**:
   - `ProductPanel` softened from 8dp to 4dp elevation with a slightly more opaque surface/edge light gradient.

## Re-review result

- Activation screen: PASS after fixes.
- Licensing choice screen: PASS on layout/contrast/RTL/overflow; soft matte light cards (translucency is subtle on the uniform preview canvas).
- Xtream login screen: PASS after borderless password toggle; fields, RTL and privacy note clean.
- Settings screen: layout/RTL/overflow clean; outlined control contrast improved by the outline token change.

## Additional previews (Home / Movies / Series / Live)

Added debug-only synthetic previews in `LightGlassCatalogPreviews.kt` using real `HomeShowcase`, `HomeBrowseSections`, `CatalogBrowsePane` and sample categories/items without provider data or artwork:

- `HomeArabicPreview` — 412x1200, Arabic RTL
- `MoviesArabicPreview` — 412x915, Arabic RTL
- `SeriesArabicPreview` — 412x915, Arabic RTL
- `LiveArabicPreview` — 412x915, Arabic RTL

Fixture review observations (not a full interactive app run; `CatalogScreen` provides full-screen padding/filter state that these pane fixtures omit):

- Home featured title is white when artwork is absent against a pale gradient, giving very low contrast in the fallback state. Needs a dark scrim or dark fallback text.
- Catalog pane fixtures show tight header/grid spacing at 412dp; review inside the real `CatalogScreen` wrapper before treating as a product defect.
- Catalog list icon and counter/locale details should be checked inside full RTL screen context; synthetic sample category labels duplicate headings by design.

## Validation

- `android preview render :app` succeeded for all four primary previews and the four synthetic Home/Catalog previews using layoutlib.
- Android `:app:testDebugUnitTest`, `:app:assembleDebug`, `:app:lintDebug`, `:app:compileDebugAndroidTestKotlin`: PASS.
- Exact-head CI and managed-device instrumentation required for merge.
- Layoutlib render is real Compose rendering, not a device screenshot: real-device font rendering, TalkBack, TV D-pad and physical provider flows remain separate gates (#234).
