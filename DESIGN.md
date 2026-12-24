# TYFINO Design Contract

Status: ACTIVE — owner-approved Light Glass / Midnight Glass direction (2026-12-24)

## Brand personality

TYFINO is a calm, trustworthy, premium IPTV player and licensing control surface. The interface should feel airy and precise: light mint-white canvases, deep ink typography, turquoise primary actions and restrained sky/indigo accents. Playback remains a focused black cinema surface so video is never competing with light chrome.

## Audiences and surfaces

- **Android client:** phone, tablet, foldable and Android TV / Google TV users; Arabic RTL and English LTR; touch and D-pad/remote input.
- **Admin dashboard:** owner/admin/support operators managing activation codes, trial settings and audit history in Arabic RTL, with compact and desktop layouts.
- **Branding boundary:** keep the approved TYFINO name, logo mark, launcher identity and product terminology. This contract changes presentation only; it does not change package identity, licensing endpoint, signing or navigation destinations.

## Colors

### Android (`apps/android/app/src/main/java/dev/tyfino/foundation/ui/theme/Theme.kt`)

| Token | Light | Dark | Use |
| --- | --- | --- | --- |
| primary | `#0B7A70` | `#7AD9CB` | primary actions, selected states, focus accents |
| onPrimary | `#FFFFFF` | `#003731` | text/icons on primary |
| primaryContainer | `#D3F4EE` | `#0B4F49` | selected tonal surfaces |
| onPrimaryContainer | `#053F3A` | `#C9F6EF` | text on selected tonal surfaces |
| secondary | `#3E5FD8` | `#B9C6FF` | restrained indigo accent |
| background | `#F4FAF9` | `#071615` | app canvas |
| onBackground / onSurface | `#102427` | `#E6F4F1` | primary ink text |
| surface | `#FFFFFF` | `#0E201E` | cards, sheets, dialogs |
| surfaceContainerLow | `#F8FDFC` | `#102422` | nested surfaces |
| surfaceContainerHigh | `#EEF8F6` | `#193430` | tinted supporting surfaces |
| onSurfaceVariant | `#4C6665` | `#B7CFCC` | secondary text |
| outline | `#5E7F7B` | `#8FB0AC` | resting control outlines, fields, interactive card borders (≥3:1) |
| outlineVariant | `#D3E5E1` | `#2D4A46` | decorative hairlines and card edges |
| error | `#BA1A1A` | `#FFB4AB` | error text/actions |

`TyfinoTheme` follows `isSystemInDarkTheme()` and keeps one semantic role set. System bars use `SystemBarStyle.auto`; playback temporarily sets light icons and restores the previous values on dispose.

Overlay tokens in `Theme.kt` (`HeroBadgeContainer` `#B8000000`, `HeroBadgeContent` white, `HeroBadgeBorder` `#4DFFFFFF`) keep media-over-artwork badges above 4.5:1 in both schemes.

Product panels use a translucent `surface` (`alpha 0.90`) with 4dp elevation, a soft border and a `surfaceContainerLowest → surfaceContainerLow` sheen. Playback surfaces remain black; secondary outlined buttons and text-field borders use `outline`.


### Admin (`apps/admin/src/styles.css`)

- Canvas: `#F4FAF9` with soft teal/sky radial ambience.
- Ink: `#102427`; muted: `#405B59`; borders: `#7F9C99` / teal-tinted hairlines.
- Glass surfaces: translucent white with `backdrop-filter: blur(18–22px)`, luminous 1px edge and soft teal shadow.
- Primary action gradient: `#0B7A70 → #0E7490`; white text contrast ≥ 4.5:1.
- Status pills: green `#07614A/#D8F7EE`, blue `#1546A0/#E1EFFF`, amber `#7A4B06/#FFF1D2`, red `#9B1C1C/#FFE4E4`, violet `#3E2CA8/#EBE7FF`.

## Components

- **ProductHeader:** title + optional subtitle, with heading semantics; standalone eyebrow/kicker rows are removed.
- **Catalog controls:** search followed by one compact filter+sort rail; secondary actions stay scrollable instead of adding stacked rows.
- **ProductPanel:** translucent glass container with 24dp corners, 20dp padding, soft 4dp elevation and theme-driven sheen.
- **ProductSectionHeading:** title with teal leading marker; use consistently for section labels.
- **FocusVisibleButton:** filled primary, outlined secondary, and transparent `minimal` tertiary variants; 52dp minimum height, 3dp focus border.
- **FocusIconButton:** 48dp circular control; `bordered = false` for trailing in-field icons.
- **ProductTextField:** `productTextFieldColors()` with explicit `outline` border, `primary` focus, readable labels/placeholders.
- **CatalogTile / HomeBrowseCard:** interactive cards use `contentFocusBorder` resting with `outline` and focused `onSurface` 3dp border.
- **Admin surfaces:** `.panel`, `.stat-card`, `.table-wrap`, `.modal`, `.timeline` share translucent glass tokens from `styles.css`.

## Typography

- Android: Material 3 typography with SemiBold headings and generous body line-height for Arabic and mixed-language text; no external font dependency.
- Admin: `Tajawal`, `SF Arabic`, `Segoe UI`, system-ui fallback; headings stay bold and readable at compact widths.

## Shape and spacing

- Rounded corners: 10–14dp compact controls, 18–24dp panels/dialogs, 30dp hero containers.
- Spacing: 8dp rhythm; card padding 20–24dp; dashboard gutters 16–20dp.
- No fixed-height text containers where Arabic/LTR mixed text or larger system fonts can wrap.

## Interaction and focus

- Keep visible TV/keyboard focus borders (≥2dp) and 48dp touch targets on Android.
- Keep Admin native dialog focus containment, opener restoration, Escape/backdrop/cancel behavior and RTL sidebar geometry unchanged.
- Do not add focus traps, auto-focus loops, background work or network calls for visual effects.
- Respect `prefers-reduced-motion` on Admin; no essential information may depend on animation or color alone.

## Responsive and RTL rules

- Android navigation remains bottom bar (<600dp), compact rail (600–839dp), expanded sidebar (≥840dp), with start-relative RTL layout and scrollable short panes.
- Admin remains RTL-first: sidebar on the right at desktop, mobile header + mobile nav below 760dp, table horizontal scrolling within its wrapper, and no horizontal body overflow at 320/390px.
- Use logical properties (`inline-start/end`, `padding-inline`) where direction could flip.

## Visual acceptance

- Android: compile, JVM tests, lint, debug/release builds and exact-head managed-device CI; physical TV/TalkBack/real-provider/performance acceptance remains a separate gate.
- Admin: production build, 10 mocked Chromium browser scenarios and screenshot review at desktop and 390px mobile; Chromium-only evidence is not a screen-reader or cross-browser claim.
- Record visual findings and fixes in the task report; never claim visual PASS without inspecting rendered pixels.

## Anti-patterns

- No opaque dark navy dashboards or heavy neon/glass noise that hurts text contrast.
- No invented scores, badges, imagery or provider data.
- No removal of loading/empty/error states or accessibility semantics to simplify styling.
- No visual change that alters package/application identity, licensing behavior, navigation ownership or playback correctness.
