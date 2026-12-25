# Tiffin Design System

Clean consumer food-delivery UI built with Material 3 Compose: one vibrant crimson header block, calm neutral surfaces, real locally bundled food photography (zero network calls), and the default system font (`FontFamily.Default`).

## Design Principles

- **Simple and appetizing:** one brand header with soft bottom-rounded corners leads directly into clean white cards and real food photography.
- **No poster clutter:** avoid dark ink slabs stamped across every screen, avoid drawn geometric clipart replacing real photos, and keep borders hairline and quiet.
- **Offline by design:** all 12 kitchen photos and the hero bowl photo ship as optimized WebP drawables inside `app/src/main/res/drawable-nodpi/`. Zero `INTERNET` permission and zero image-loading libraries.
- **Default font only:** `FontFamily.Default` (Roboto on Android) across every role, carried by clear size and weight steps (`Bold` / `SemiBold` / `Medium` / `Regular`) and tabular numerals (`tnum`) on prices, ratings, and slot times.

## Color Roles

Tokens live in `app/src/main/java/com/tiffin/app/ui/theme/Color.kt` and are wired through `Theme.kt`.

| Role | Light | Dark | Use |
|---|---|---|---|
| heroBackground (`LocalTiffinAccents`) | `#D62839` | `#8F1626` | List hero, Paywall offer hero, Startup gate |
| primary | `#D62839` | `#FF6B78` | Primary CTAs, prices, active states |
| onPrimary | `#FFFFFF` | `#3B080E` | Text and icons on primary |
| primaryContainer | `#FFF1F3` | `#3A161C` | Today menu row tint, selected slot fill, subtle badges |
| onPrimaryContainer | `#8C1322` | `#FFD6DA` | Text on primaryContainer |
| secondary | `#146C43` | `#6EE7A8` | Active plan confirmations, paywall checkmarks, success header |
| secondaryContainer | `#ECFDF3` | `#112A1F` | Trial/Paid status card, paywall success body |
| background | `#F6F6F7` | `#0F0F11` | Screen ground |
| surface | `#FFFFFF` | `#1A1A1E` | Kitchen cards, menu card, detail sheet, sticky bottom bars |
| surfaceVariant | `#F4F4F6` | `#232328` | Metric strip, locked menu card, locked slot note |
| onSurface | `#18181B` | `#F4F4F5` | Primary copy |
| onSurfaceVariant | `#5E5E66` | `#A6A6B0` | Supporting copy and metadata |
| outlineVariant | `#EAEAEF` | `#2E2E35` | 1 dp hairline borders and dividers |
| error / errorContainer | `#B42318` / `#FEF3F2` | `#FF8A80` / `#381614` | Error states and retry panels |

Diet and rating accents (`LocalTiffinAccents`): veg `#157347` (dark `#6EE7A8`), non-veg `#B42318` (dark `#FF8A80`), star `#B45309` (dark `#FBBF24`). Veg and non-veg are always communicated with words, the Indian square-dot symbol, and colour.

## Typography

`app/src/main/java/com/tiffin/app/ui/theme/Type.kt`, `FontFamily.Default` throughout:

- `displaySmall` 28 sp Bold: List and Paywall hero headlines.
- `headlineLarge` 26 sp Bold: Kitchen name on Detail.
- `headlineMedium` 22 sp Bold: Paywall price timeline amounts.
- `headlineSmall` 19 sp SemiBold: Section headings and state panel titles.
- `titleLarge` 18 sp SemiBold: Brand wordmark, card kitchen names.
- `titleMedium` / `titleSmall` 16 / 14 sp SemiBold: Buttons, slot titles, prices, menu days.
- `bodyLarge` / `bodyMedium` / `bodySmall` 16 / 14 / 12 sp Regular: Disclosure, descriptions, dishes, metadata.
- `labelLarge` / `labelMedium` / `labelSmall` 14 / 12 / 11 sp SemiBold/Medium: Ratings, diet badges, tags.

## Shape and Surfaces

`Shape.kt`: extraSmall 6 dp, small 10 dp, medium 14 dp, large 18 dp, extraLarge 24 dp.

- Hero blocks use 28 dp bottom corners.
- Kitchen cards use 18 dp corners, 176 dp edge-to-edge food photo, top-end rating badge pill, and 1 dp `outlineVariant` hairline border.
- Detail sheet rises 22 dp over the 252 dp food photo hero with 24 dp top corners.
- Buttons and selection tiles use 14 dp corners; state panel retry buttons use 12 dp.
- Bottom sticky bars sit on `surface` with a single 1 dp top hairline divider.

## Food Photography Assets

`app/src/main/java/com/tiffin/app/ui/components/KitchenPhoto.kt` maps each kitchen ID to a bundled `800×520` WebP drawable (`res/drawable-nodpi/kitchen_*.webp`) plus `hero_tiffin_bowl.webp` (`512×512`) for the List and Paywall circular hero thumbnails. Images are purely decorative and excluded from accessibility semantics.

Total bundled size: ~964 KB.

## Screens

- **Startup gate (`StartupGateScreen`):** crimson brand screen with translucent white bowl mark, wordmark, tagline, and progress indicator.
- **Kitchen list (`KitchenListScreen`):** crimson hero header with translucent bowl mark, `Tiffin` wordmark and tagline, optional debug overflow icon in a circular frosted button, pill search bar filtering kitchens by name/cuisine/area, and a headline + circular hero food photo row that collapses while searching; neutral `#F6F6F7` feed with `Kitchens near you`, quiet count label, and photo-forward `KitchenCard`s; calm loading, empty, search-empty, and error states.
- **Kitchen detail (`KitchenDetailScreen`):** 252 dp full-bleed food photo with top gradient scrim and circular back button; overlapping white sheet with diet badge, area and distance, name, cuisine, description, soft-tinted 3-column metric strip, green `PlanStatusCard` when entitled, clean `WeeklyMenu` with soft brand-tinted `Today` row (or calm `LockedWeeklyMenuPanel` when free), clean side-by-side `SlotPicker`, and white sticky `SubscribeBar`.
- **Paywall (`PaywallScreen`):** dark slate-navy offer screen (`#0D1520`) modeled on the Prism reference (without the video block): banner tagline flanked by emerald lines, rotating simulated social-proof pill with centered wrapped text, `"Start your FREE trial with"` + giant emerald `₹1`, 5-star rating strip, quiet muted renewal disclosure line (`testTag("paywall_disclosure")` keeping the exact spec sentence), 4-column feature icon strip, selectable UPI apps strip with bundled logos (`upi_gpay.png`, `upi_phonepe.png`, `upi_paytm.png`, `upi_whatsapp.png`, `+10`), and elevated sticky payment bar (`GPay · Change`, emerald `Start my ₹1 trial` CTA, `100% Secure Payments`). Attempting to leave `Idle` opens a fully expanded once-per-visit Material 3 `ModalBottomSheet` (`Exclusive offer` heading, drawn `%` seal badge, `Flat ₹248 off`, 3-minute countdown timer, `Claim now`, `I don't want it`). Success keeps the centered herb-green confirmation hero, plan summary card, and `Unlocked now` feature card.

## Source Map

- Tokens: `app/src/main/java/com/tiffin/app/ui/theme/`
- Food photos: `app/src/main/res/drawable-nodpi/`
- Components: `app/src/main/java/com/tiffin/app/ui/components/`
- Screens: `app/src/main/java/com/tiffin/app/ui/list/`, `ui/detail/`, `ui/paywall/`, `ui/startup/`
- Previews: `app/src/main/java/com/tiffin/app/ui/previews/`
