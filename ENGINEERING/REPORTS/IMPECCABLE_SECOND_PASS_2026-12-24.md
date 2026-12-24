# Impeccable Second Pass — Header, Catalog Controls and Product Truth

Date: 2026-12-24  
Base: `main@d44d6df54d9e612c564d0024fbdc57e2d707a119`

## Scope

Second Impeccable pass selected high-confidence P2/P3 findings from the native critique/audit:

- Remove the craft-floor-banned eyebrow/kicker row from `ProductHeader` and standardize every screen header.
- Consolidate catalog favorites/history and sort chips into one compact filter rail below search, reducing stacked control rows.
- Clarify the "TYFINO Flow" buffering description in Arabic and English.
- Add factual `PRODUCT.md` product truth and update the design contract component notes.
- Remove now-unused eyebrow string resources and update one instrumentation test call to named `favoriteCount`.

## Changes

- `ProductPresentation.kt`: `ProductHeader` now renders title + optional subtitle only; no brand eyebrow/kicker row.
- Screen call sites updated: Home, Licensing, Xtream login, Playback, PlaybackAspect, PlaybackHealthDialog, AppNavigation, previews.
- `CatalogScreen.kt`: search field followed by one row containing `CatalogFilterTabs` and (when applicable) `CatalogSortTabs`; both accept a default `Modifier` and preserve test tags (`catalog-filters`, `catalog-sort`, `catalog-all-filter`, `catalog-favorites-filter`, `catalog-history-filter`, `catalog-sort-*`).
- `strings.xml` / `values-ar/strings.xml`: clarified Flow description; removed unused eyebrow strings.
- `PRODUCT.md`: documented product truth, users, brand commitments, journeys and constraints.
- `DESIGN.md`: documented the standardized header and compact catalog rail.

## Validation

- Android `:app:testDebugUnitTest`: 230 tests, 0 failures/errors/skips.
- `:app:assembleDebug`, `:app:lintDebug`, `:app:compileDebugAndroidTestKotlin`: PASS (lint clean after parameter/resource fixes).
- `:app:compileDebugKotlin`: 0 warnings.
- Android layoutlib previews re-rendered: Licensing choice (light/dark), Xtream login, Settings, Home; Licensing and Settings visual review PASS after header cleanup.

## Remaining

- Catalog full-screen visual review inside the real `CatalogScreen` shell on managed device CI.
- Further media-specific Home identity exploration; physical TV/TalkBack/large-font evidence (#234); performance baseline.
