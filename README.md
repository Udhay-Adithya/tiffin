# Tiffin

Android app for ordering a daily tiffin from home kitchens nearby. Free users browse kitchens. Trial and paid users unlock the weekly menu and delivery slots. The app is fully offline: 12 kitchens ship inside the APK, no network permission is requested, and the ₹1 trial purchase is simulated and stored on device.

## What I cut and why

- **Real payment SDK and billing backend.** The brief asks for a fake ₹1 purchase that persists, so the trial and the 24-hour conversion to the ₹249 a month plan are simulated locally. A real billing integration would add SDK setup, product configuration, and server verification without changing the three-screen scope.
- **Backend, accounts, login, and order history.** There is no backend to call and the assignment is scoped to browsing, detail, and paywall. The catalog is a bundled JSON asset and the single local user needs no account.
- **Filters, sorting, and cart.** Beyond client-side search by kitchen name, cuisine, or area, twelve kitchens do not need extra discovery controls yet. The time budget went into real loading, empty, and error states, the paywall disclosure, and lifecycle correctness instead.
- **Remote images and network access.** Kitchen cards, detail heroes, and the hero bowl use locally bundled WebP food photographs in `res/drawable-nodpi/` instead of remote photos. This keeps every state deterministic and offline, and removes the need for the INTERNET permission.
- **Room, Hilt, and KSP.** Durable state is four small preferences (launch count, trial start, paid activation, per-kitchen slot) and dependencies are wired once in `AppContainer`. DataStore and manual constructor injection avoid annotation processing and keep build time down.
- **Navigation 3.** Navigation Compose 2.10.2 with type-safe serializable routes is enough for three destinations and gives predictable back stack restoration.
- **Tablet and foldable layouts, widgets, deep links, release minification, and release signing.** The deliverable is an installable debug APK covering the three screens; these items would broaden scope without strengthening the submission.
- **Localisation beyond English copy and INR formatting.** Device locale and timezone affect only the named date, as specified.
- **Analytics transport.** The brief asks for a single interface and a Logcat implementation, so there is no third-party analytics SDK.

## What the app does

### Screens

- **Kitchens near you (list).** Shows 12 kitchens from the bundled dataset with name, cuisine, price per tiffin, veg or non-veg badge, star rating, area, and distance, plus a local search bar filtering by name, cuisine, or area (with a dedicated no-matches state and Clear search action). Loading shows for about 400 ms in normal mode, then resolves to content. A zero-kitchen dataset resolves to Empty. A missing or malformed dataset resolves to Error. Both states expose Retry. Tapping a card opens Detail.
- **Kitchen detail.** Shows the kitchen header, rating and price cards, plan status, weekly menu, delivery slot picker, and Subscribe action. Free users see a locked weekly menu card with no dishes and a locked delivery slot note. Trial and Paid users see all seven days with today highlighted and can choose Lunch (12:00 to 13:00) or Dinner (19:00 to 20:00); the choice is stored per kitchen. Unknown kitchen ids show an error with a Back to kitchens action.
- **Paywall.** Opens automatically on the third and later cold launches while Free, and on any Subscribe tap while Free. It states in words that ₹1 is charged now and ₹249 is charged on the named date 24 hours later, with the date formatted in the device timezone and locale. Trial and Paid users never see it again.

### Entitlement and lifecycle

- States: `Free` -> `Trial(startedAt, endsAt = startedAt + 24 h)` -> `Paid(activatedAt)`.
- The fake purchase persists `trialStartedAt` before Success is shown. The binding named date is always `trialStartedAt + 24 hours`.
- At or after `endsAt`, the next evaluation persists `activatedAt` and the plan becomes Paid. Persisting activation means moving the clock backward cannot revert Paid to Trial.
- Durability: launch count, trial start, paid activation, and selected delivery slots live in Preferences DataStore. Rotation keeps ViewModel state and saved state. Process death with task restoration restores the back stack, selected slot, and paywall state without counting a new launch. Force-stop and reopen counts a new launch and restores entitlement from DataStore.

### Analytics

`app/src/main/java/com/tiffin/app/analytics/Analytics.kt` declares one `Analytics` interface, a sealed `AnalyticsEvent` class with four events, and `LogcatAnalytics`. Events are emitted from ViewModels only.

| Event | Moment | Parameters |
|---|---|---|
| `app_opened` | Cold launch after launch count and entitlement resolve. Not emitted on rotation, resume, or process-death restore. | `launchNumber`, `entitlement` (`free`, `trial`, `paid`) |
| `kitchen_detail_viewed` | A valid kitchen Detail first shows content. Reopening after back is a new view. | `kitchenId`, `entitlement` |
| `paywall_shown` | A paywall becomes visible for a new trigger. Not repeated on rotation or retry. | `trigger` (`launch_gate`, `subscribe_tap`), `trialEndsOn` (ISO-8601) |
| `purchase_completed` | Once per successfully persisted purchase. | `trigger`, `kitchenId` (when triggered from Subscribe), `trialEndsOn` (ISO-8601) |

Read the events on a connected device:

```
adb logcat -s TiffinAnalytics
```

## Build and run

### Requirements

- JDK 17 or newer (Android Studio's bundled JBR 25 works)
- Android SDK Platform 37.1 (`compileSdk = 37`, `compileSdkMinor = 1`)
- Android SDK Build-Tools 36.0.0 or newer
- Android Studio 2026.1.3 or newer for the IDE; command line builds work with the Gradle wrapper

Verified toolchain: Gradle 9.7.0 wrapper, Android Gradle Plugin 9.5.3, Kotlin 2.5.0 (built-in Kotlin), Compose BOM 2026.12.00, minSdk 24, targetSdk 36.

Set the SDK location in `ANDROID_HOME` or in an untracked `local.properties` file:

```
sdk.dir=/path/to/Android/sdk
```

### Commands

```
./gradlew :app:assembleDebug
./gradlew :app:testDebugUnitTest
./gradlew :app:assembleDebugAndroidTest
./gradlew :app:lintDebug
```

The debug APK is written to `app/build/outputs/apk/debug/app-debug.apk`.

Install it on a connected device:

```
adb install -r app/build/outputs/apk/debug/app-debug.apk
```

Run the Compose screen tests on a connected device:

```
./gradlew :app:connectedDebugAndroidTest
```

## Trying it on a device

1. Fresh install and open the app twice. No paywall appears on launches 1 and 2.
2. Force-stop and reopen a third time. The paywall opens on top of the list with a `Not now` dismiss action.
3. Open a kitchen as Free. The weekly menu is locked and no dishes appear. Tap `Subscribe` and dismiss the paywall to return to Detail.
4. Tap `Subscribe` again and tap `Start my ₹1 trial`. The paywall shows Processing, then Success with the persisted plan start date. Continue returns to Detail with the weekly menu unlocked and the delivery slot picker visible.
5. Rotate on List, Detail, and Paywall. State and scroll position survive and no analytics event repeats.
6. Force-stop and reopen. No paywall appears. Detail shows the ₹1 trial active card with the same named date.
7. Background the app, run `adb shell am kill com.tiffin.app`, then reopen from recents. The back stack, selected kitchen, and slot restore without a new `app_opened` event.
8. Open the overflow menu on List in a debug build:
   - `Load scenario`: `Normal`, `Slow (2 s)`, `Empty`, `Error`. Selecting a scenario reloads the list with that outcome.
   - `Reset onboarding (debug)`: clears launch count, trial start, paid activation, and saved slots.

Debug menu controls are only rendered when `BuildConfig.DEBUG` is true and never emit analytics events.

## Architecture

Single module `:app`, package `com.tiffin.app`, with dependency rules enforced inside the module:

- `domain`: pure Kotlin/JVM models, policies, repository contracts, use cases. No `android.*` or `androidx.*` imports; `ArchitectureTest` fails the build if one appears.
- `data`: DTOs, `KitchenCatalogParser`, asset data source, `AppStateStore` on Preferences DataStore, and repository implementations.
- `analytics`: `Analytics.kt` with the single interface, sealed events, Logcat sink, and a safe tracking extension.
- `di`: `AppContainer` composition root; `TiffinApplication` creates one instance.
- `ui`: Compose screens, ViewModels, sealed UI states, type-safe navigation, theme, shared components, and previews for every screen state.

Coroutines and Flow: main-safe suspend repository calls, one `StateFlow<UiState>` per screen collected with `collectAsStateWithLifecycle()`, a 30-second ticker inside the entitlement flow for automatic trial conversion, injected `Clock`, `ZoneId`, and `Locale` for deterministic tests, and `SavedStateHandle` for launch and paywall restoration in `MainViewModel`.

Design records:

- `constitution.md`: stack, boundaries, Kotlin rules, testing mandate
- `docs/specs/001-tiffin-app.md`: feature specification with acceptance criteria
- `docs/plans/001-tiffin-app-plan.md`: contracts, file map, test plan
- `PRODUCT.md` and `DESIGN.md`: product truth and visual system (crimson hero header, neutral cards, default system font, bundled WebP food photography)

## Data

`app/src/main/assets/kitchens.json` contains 12 kitchens across North Indian, South Indian, Hyderabadi, Bengali, Gujarati, Punjabi, Mangalorean, Jain, Maharashtrian, Awadhi, Malayali, and Rajasthani home kitchens. Six are veg and six are non-veg. Prices range from ₹95 to ₹170 and ratings from 4.2 to 4.8. Every kitchen has seven ordered days from Monday to Sunday with 2 to 4 dishes per day. `KitchenCatalogParser` rejects malformed JSON, duplicate ids, invalid numeric ranges, unknown diets, wrong day order, and invalid dish counts.

## Tests

JVM unit tests cover:

- entitlement boundaries at `endsAt - 1 ms`, `endsAt`, and `endsAt + 1 ms`, clock rollback, and the exact 86,400,000 ms trial duration
- named date formatting in `Asia/Kolkata` and `en-IN`, month end, year end, leap day, and timezone labels
- paywall trigger policy for launches 1 to 4 across Free, Trial, and Paid
- exact paywall disclosure copy and kitchen formatting
- bundled asset parsing and validation, plus repository timing, empty, error, and missing asset mapping
- launch, trial, entitlement, slot, and debug-control repositories, including real DataStore persistence through `PreferencesDataStoreFactory`
- ViewModel state transitions, single-flight retry and purchase, analytics event order and deduplication, analytics failure isolation, and SavedStateHandle restoration for launch and paywall state
- Logcat analytics formatting and a source scan that keeps `domain` free of Android imports and `Analytics.kt` to one interface

Compose screen tests in `app/src/androidTest` verify the list loading, empty, error, and content states, and the paywall disclosure, processing, success, and error states on a physical device.
