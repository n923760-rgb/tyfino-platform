# TYFINO Light Glass Design — Android + Admin

Date: 2026-12-24  
Source base: `main@7694c3c2dfc6065832a72c74e470874f8eba0601`  
Branch: `feature/light-glass-design-20261224`

## Owner request

Review the project and all GitHub branches, clean/organize them, and change the UI/design. The owner selected the Light/Glass direction with turquoise accents for both the Android app and the Admin dashboard.

## Branch cleanup (completed before this branch)

- Audited all 255 remote branches against every PR and `main` reachability.
- Archived all branch refs and commit history in:
  `/home/hermes/engineering/archives/tyfino-branches-20261224.bundle`
- Inventory: `/home/hermes/engineering/archives/tyfino-branches-20261224-inventory.json`
- Deleted 253 merged/stale branches after the archive; retained `main` and the open draft PR #232 branch `docs/release-preparation-20261114`.
- Verified remaining remote heads: `main` (`7694c3c2df`) and `docs/release-preparation-20261114` (`3d90bd37cc`).

## Scope

One coherent presentation-only change across both surfaces:

- Android Material theme and glass product panels, plus system-bar contrast handling for light screens and black playback.
- Admin light-glass stylesheet, preserving all existing classes, RTL layout, dialogs, browser test identifiers, navigation and API behavior.
- Added canonical design contract: `DESIGN.md`.
- Updated `apps/android/README.md` with the current light glass presentation.

No package/application identity, licensing, API, database, provider boundary, navigation ownership, playback behavior, signing or release settings were changed.

## Android changes

- `apps/android/app/src/main/java/dev/tyfino/foundation/ui/theme/Theme.kt`
  - Replaced the dark navy scheme with a light `lightColorScheme`: mint-white background (`#F4FAF9`), white/near-white surfaces, deep ink (`#102427`), turquoise primary (`#0B7A70`), sky/indigo accents, accessible error/status colors.
  - Adjusted shape scale to softer 10/14/18/24/30dp corners.
- `apps/android/app/src/main/java/dev/tyfino/foundation/ui/components/ProductPresentation.kt`
  - `ProductPanel` now renders a translucent 84% white surface, soft border, 8dp elevation and white-to-mint vertical sheen.
- `apps/android/app/src/main/java/dev/tyfino/foundation/MainActivity.kt`
  - Requests light system-bar style for the app's light canvas.
- `apps/android/app/src/main/java/dev/tyfino/foundation/ui/screen/PlaybackScreen.kt`
  - Temporarily switches status/navigation icons to light while the black cinema surface is active and restores light-theme icons on dispose.
- Existing `HomeScreen`, navigation, focus borders, dialogs, content and state owners were reused through Material tokens without behavioral changes.

## Admin changes

- `apps/admin/src/styles.css`
  - Rebuilt visual layer as light glass: mint/aqua ambient canvas, frosted white panels with `backdrop-filter`, luminous borders, teal-to-deep-sky primary actions, darker accessible body/muted text, stronger input borders, compact rounded controls and refresh-safe focus styling.
  - RTL alignment for brand, sidebar, panels, dialogs and mobile layout preserved; sidebar logo aligned to the RTL start.
  - Dashboard grid aligns panels to top with improved gap; status/action/table/modal/toast/timeline styles refreshed without changing DOM/class identifiers.
  - Added `prefers-reduced-motion` handling.
- All Admin API calls, page routes, modal focus containment, launch state and test fixtures remain unchanged.

## Validation (local)

| Check | Result |
| --- | --- |
| Android `:app:testDebugUnitTest` | PASS — 230 tests, 0 failures/errors/skips |
| Android `:app:assembleDebug` | PASS |
| Android `:app:lintDebug` | PASS |
| Android `:app:compileDebugAndroidTestKotlin` | PASS |
| Admin `npm run build` | PASS |
| Admin `tests/modal-dialog.browser.mjs` | PASS — 10/10 mocked Chromium scenarios, no external requests |
| Contrast checks (primary/ink/muted/action tokens) | Key text pairs ≥ 4.5:1; decorative outline not used for body text |
| Screenshot review | Desktop dashboard PASS and 390px mobile login PASS after refinements; no blocking visual defects in Chromium capture |
| Android runtime screenshots / instrumentation | NOT RUN locally (requires managed emulator/device); exact-head CI required |
| Physical TV / TalkBack / real-provider qualification | NOT RUN — still governed by issue #234 |

## Limitations and next gates

- Managed-device instrumentation and exact-head CI must run on this new commit before merge.
- Physical Android TV/Google TV, TalkBack, real-provider/media, performance and release signing/operations gates remain unchanged and open.
- Screenshot review covers Admin Chromium desktop/compact captures only; it is not a screen-reader or cross-browser acceptance claim.
- No merge, release, signing, deployment or branch deletion is performed by this task beyond the separately completed and archived branch cleanup.
