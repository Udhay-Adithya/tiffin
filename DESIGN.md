# Tiffin Design System

Visual direction for the Tiffin Android app. The interface is a high-energy Indian food-delivery poster translated into Material 3 Compose: ink-black hero blocks, chilli-red actions, warm neutral paper, saffron and herb accents, default system typography, and drawn steel tiffin-carrier artwork instead of stock photography.

## Design Thesis

- **Own-world:** bold flat colour blocking and a hand-built tiffin carrier illustration system. Every screen opens with a dark ink poster panel and returns to a light paper surface with crisp 1 dp borders.
- **What it refuses:** warm cream ground, serif display faces, terracotta accents, pill badges everywhere, eyebrow kickers, and nested rounded cards.
- **Font rule:** default system font only (`FontFamily.Default`), carried by heavy display weights and tight display tracking, never a custom or serif face.

## Color Roles

Tokens live in `app/src/main/java/com/tiffin/app/ui/theme/Color.kt` and are wired through `Theme.kt`.

| Role | Light | Dark | Use |
|---|---|---|---|
| primary | `#CE2B1F` | `#FF8F7A` | Primary CTAs, prices, active highlights |
| onPrimary | `#FFFFFF` | `#4A0D05` | Text and icons on primary |
| primaryContainer | `#FFDAD2` | `#7A1F14` | Count tags, quiet emphasis |
| secondary | `#157A4B` | `#8ADFB2` | Herb green, confirmations |
| inverseSurface | `#151311` | `#F6EDE4` | Locked panels, plan status, disclosure block, Subscribe bar, today menu row |
| inverseOnSurface | `#FFF4E4` | `#2A221D` | Text on inverse surfaces |
| inversePrimary | `#FFB1A1` | `#A32215` | Info icon on inverse disclosure block |
| background | `#F7F4F0` | `#12100E` | Screen ground |
| surface | `#FFFFFF` | `#1A1613` | Kitchen cards, menu table, slot tiles |
| surfaceContainerLow | `#FCFAF7` | `#171311` | Metric strip, price breakdown, error panel |
| onSurfaceVariant | `#5A5048` | `#CFC2B6` | Supporting copy and labels |
| outlineVariant | `#DAD1C8` | `#4A4038` | 1 dp borders and dividers |
| error / errorContainer | `#B3261E` / `#FFDAD6` | `#FFB4AB` / `#93000A` | Retry and error states |

Brand constants always used on ink poster panels: `TiffinInk #151311`, `TiffinCream #FFF4E4`, `TiffinRedBright #FF5138`, `TiffinSaffron #FFB629`.

Accent tokens (`LocalTiffinAccents`): veg `#146C43` (dark `#8ADFB2`), non-veg `#A62B20` (dark `#FFB0A4`), rating star `#B45309` (dark `#FFC24B`). Veg and non-veg are always shown with words, a symbol, and colour, never colour alone.

Contrast checks: white on primary is 5.26:1, primary on background 4.80:1, cream on ink 17.04:1, inverse text on inverse surface above 12:1, veg and non-veg labels above 5.8:1 on surfaces, dark theme body text above 10:1.

## Typography

`app/src/main/java/com/tiffin/app/ui/theme/Type.kt`, `FontFamily.Default` across every role:

| Role | Size / weight | Use |
|---|---|---|
| displaySmall | 32 sp Black, -0.5 sp tracking | List hero and paywall hero headlines |
| headlineLarge | 28 sp Bold | Kitchen name on Detail |
| headlineMedium | 24 sp Bold | Paywall price amounts |
| headlineSmall | 20 sp Bold | Section headings and state panel titles |
| titleLarge | 20 sp Bold | Brand lockup, card names, locked menu heading |
| titleMedium | 16 sp SemiBold | Buttons, menu day labels, metric values |
| bodyLarge / bodyMedium / bodySmall | 16 / 14 / 12 sp Regular | Disclosure, copy, metadata |
| labelLarge / labelMedium / labelSmall | 14 / 12 / 11 sp Bold or SemiBold | Tags, metric labels, slot windows |

Uppercase letter-spaced labels appear only on small tags and metric labels, never as an eyebrow above a headline.

## Shape and Elevation

`Shape.kt`: extraSmall 6 dp, small 10 dp, medium 14 dp, large 22 dp, extraLarge 30 dp.

- Buttons and selection tiles use 14 to 18 dp corners, not fully rounded pills.
- Kitchen cards use 24 dp corners with a 132 dp artwork band and a 1 dp `outlineVariant` border.
- Detail sheet overlaps the 218 dp artwork hero by 26 dp with 28 dp top corners.
- Paywall sheet overlaps the ink hero with 30 dp top corners.
- Depth comes from flat contrasting blocks and tonal surfaces. No soft decorative shadows; borders are 1 dp and dividers are 1 dp.

## Artwork System

`app/src/main/java/com/tiffin/app/ui/components/TiffinDabbaArt.kt` draws a three-tier steel tiffin carrier with handle arch, side clasp, tier rivets, and steam curls on Compose Canvas.

- `KitchenArtwork(kitchenId)` fills a card or detail hero with a bold background, accent disc, dot texture, and the carrier illustration.
- Eight curated palettes (tomato, saffron, herb, ink, plum, teal, pink, mustard) are assigned deterministically by SHA-256 of `kitchenId + "29"` so list cards and detail heroes match. The assignment distributes all eight palettes with no equal neighbours in the bundled dataset.
- `TiffinDabbaIllustration` draws only the carrier on ink panels: list hero, paywall hero.
- `TiffinBowlMark` is the round brand mark in the list hero, startup gate, and empty state.
- Artwork is decorative and hidden from accessibility semantics; every fact lives in real text.

## Screen Patterns

- **Startup gate:** full-bleed ink panel, round red mark, cream wordmark, red progress indicator.
- **List (`KitchenListScreen`):** ink hero with bottom 30 dp corners, brand row, full-width two-line headline, subtitle and 84 dp tiffin carrier; paper content area with section heading and count tag; white kitchen cards with artwork band, name, cuisine and area, rating, diet badge, distance, and red price; centered loading message; empty and error panels with large rounded-square illustration tiles and retry buttons.
- **Detail (`KitchenDetailScreen`):** 218 dp artwork hero with ink circular back button over the status bar; overlapping sheet with diet and location row, name, cuisine, description, one three-column metric strip, inverseSurface plan status card, weekly menu table with inverseSurface today row and red Today tag, inverseSurface locked menu panel for free users, side-by-side slot tiles with inverseSurface selected state, and an inverseSurface sticky Subscribe bar.
- **Paywall (`PaywallScreen`):** ink hero with close button, two-line headline and carrier; rounded paper sheet with benefit rows, bordered price breakdown, and inverseSurface disclosure block carrying the exact trial sentence (`testTag("paywall_disclosure")`); sticky bottom bar; processing, success, and error states share the same poster structure with distinct heroes and sheets. Entitled users are redirected before any content renders.

## Motion and State

- State changes use standard Material 3 ripples and progress indicators; no decorative motion competes with the price disclosure.
- Loading, empty, error, idle, processing, success, and entitled states are explicit sealed states with live-region semantics on status panels.
- System back is honored through the Navigation back stack and `BackHandler`; back is intentionally consumed during purchase processing.

## Accessibility and Platform

- Material 3 color roles resolve light and dark schemes; dark theme is designed explicitly, not inverted.
- Touch targets are at least 48 dp; primary buttons use `heightIn(min)` so 200 percent font scale grows instead of clipping.
- Kitchen cards expose an onClick label with the kitchen name; diet badges, ratings, slot options, cards, and disclosure have semantics or content descriptions.
- Edge-to-edge layout with `statusBarsPadding`, `navigationBarsPadding`, and `systemBarsPadding` on every screen.
- Debug tooling is rendered only when `BuildConfig.DEBUG` is true.

## Source Map

- Tokens: `app/src/main/java/com/tiffin/app/ui/theme/`
- Artwork and components: `app/src/main/java/com/tiffin/app/ui/components/`
- Screens: `app/src/main/java/com/tiffin/app/ui/list/`, `ui/detail/`, `ui/paywall/`, `ui/startup/`
- Previews for every screen state: `app/src/main/java/com/tiffin/app/ui/previews/`
