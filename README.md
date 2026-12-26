<p align="center">
  <img src="docs/assets/tiffin-logo.svg" width="96" height="96" alt="Tiffin logo" />
</p>

<h1 align="center">Tiffin</h1>

<p align="center">
  Offline daily tiffin ordering app built with Kotlin, Jetpack Compose, and Material 3.
</p>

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

## Task 2: Fix what the agent wrote

Four separate problems in the snippet:

1. **Network I/O runs on the main thread.** `URL(...).readText()` is called inside `LaunchedEffect`, which dispatches on Main. The blocking socket read throws `NetworkOnMainThreadException` or freezes frames, so the list never loads and the screen can crash. Move the call into a repository on `Dispatchers.IO`.
2. **A live secret key is hardcoded in the client.** `sk_live_9f2c41ab` ships inside the APK, is readable after decompilation or from the request URL, and can be lifted by anyone who installs the app. Anyone can spend the account quota, so this is the problem that gets the company the bill. Rotate the key, remove it from the app, and call a backend proxy that holds it; a new hardcoded key in `BuildConfig` is not a fix.
3. **`items` is not Compose state.** A local `mutableListOf` is recreated empty on every recomposition, `addAll` never notifies Compose to redraw, and `LaunchedEffect(items)` keys on a local list instead of moving loading out of the composable (so the screen stays empty or resets on rotation). This is the one-star review: users see a blank or flickering kitchen list. Hold the list in a `StateFlow` owned by a ViewModel and render it from an exhaustive UI state.
4. **No loading, empty, or error handling.** There is no `try`/`catch`, no HTTP status check (`readText()` happily returns a 401 or 500 body), no timeout, no retry, and no empty state. Any network or JSON failure crashes the coroutine or leaves a dead screen, and the snippet also assumes the `INTERNET` permission exists. Return a typed result from the repository and render explicit Loading, Empty, Error with Retry, and Content states.

### Corrected version

```kotlin
sealed interface KitchenListUiState {
    data object Loading : KitchenListUiState
    data class Content(val kitchens: List<Kitchen>) : KitchenListUiState
    data object Empty : KitchenListUiState
    data class Error(val message: String) : KitchenListUiState
}

interface KitchenApi {
    // Retrofit or Ktor implementation with explicit timeouts, treating non-2xx responses as errors.
    // The base URL is public; any live API key stays on the backend.
    suspend fun getKitchens(): List<Kitchen>
}

interface KitchenRepository {
    suspend fun loadKitchens(): Result<List<Kitchen>>
}

class NetworkKitchenRepository(
    private val api: KitchenApi,
) : KitchenRepository {
    override suspend fun loadKitchens(): Result<List<Kitchen>> = withContext(Dispatchers.IO) {
        try {
            Result.success(api.getKitchens())
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}

class KitchenViewModel(
    private val repository: KitchenRepository,
) : ViewModel() {
    private val _state = MutableStateFlow<KitchenListUiState>(KitchenListUiState.Loading)
    val state: StateFlow<KitchenListUiState> = _state.asStateFlow()

    private var loadJob: Job? = null

    init {
        load()
    }

    fun load() {
        if (loadJob?.isActive == true) return
        loadJob = viewModelScope.launch {
            _state.value = KitchenListUiState.Loading
            _state.value = repository.loadKitchens().fold(
                onSuccess = { kitchens ->
                    if (kitchens.isEmpty()) {
                        KitchenListUiState.Empty
                    } else {
                        KitchenListUiState.Content(kitchens)
                    }
                },
                onFailure = {
                    KitchenListUiState.Error("Could not load kitchens. Check your connection and try again.")
                },
            )
        }
    }
}

@Composable
fun KitchenList(
    viewModel: KitchenViewModel,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    when (val current = state) {
        KitchenListUiState.Loading -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            CircularProgressIndicator()
        }

        KitchenListUiState.Empty -> Box(
            modifier = modifier.fillMaxSize(),
            contentAlignment = Alignment.Center,
        ) {
            Text("No kitchens are available right now.")
        }

        is KitchenListUiState.Error -> Column(
            modifier = modifier
                .fillMaxSize()
                .padding(24.dp),
            verticalArrangement = Arrangement.Center,
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Text(current.message)
            Spacer(Modifier.height(12.dp))
            Button(onClick = viewModel::load) {
                Text("Retry")
            }
        }

        is KitchenListUiState.Content -> LazyColumn(
            modifier = modifier.fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp),
        ) {
            items(
                items = current.kitchens,
                key = { kitchen -> kitchen.id },
            ) { kitchen ->
                KitchenRow(kitchen)
            }
        }
    }
}
```

The corrected version keeps the secret on the server, moves I/O off Main with `Dispatchers.IO`, lets the ViewModel survive recomposition and rotation, collects state with `collectAsStateWithLifecycle()`, renders exhaustive Loading, Empty, Error, and Content states with single-flight Retry, and gives `LazyColumn` stable keys. If the client really calls the network directly, declare `android.permission.INTERNET`, use HTTPS, and rotate the exposed key before anything else.

## Task 3: Release note

### What I would test by hand before pressing publish

- **Devices:** Pixel 8 on Android 16 (API 36), a Samsung Galaxy A-series on One UI (Android 15), and a low-end Android Go phone on API 24 as the minSdk floor. Include dark theme, 200 percent font scale, and one non-IST timezone with a 12-hour clock.
- **Launch and paywall:** fresh install opens the list on launches 1 and 2 with no paywall; launch 3 opens the paywall on top of the list; the first tap on `Not now`, `Close`, or Back opens the `Exclusive offer` exit-intent sheet (`I don't want it` or a second dismiss closes the paywall); `Subscribe` from Detail opens the paywall; force-stop and relaunch on launch 4 reopens it while Free.
- **Trial terms and purchase:** exact ₹1 now and ₹249 on the named date wording, Processing locks out back and close, Success shows the persisted date, Error retries, and no paywall ever opens again for Trial or Paid. Remove demo social proof, countdowns, discount badges, and UPI marks before release, or wire them to real billing and real data.
- **Entitlement:** purchase persists before Success; weekly menu and Lunch/Dinner slots unlock only for Trial or Paid; the selected slot survives rotation, process death, and force-stop; trial converts to Paid after 24 hours and does not revert when the clock moves back.
- **Lifecycle and states:** rotate List, Detail, and every Paywall state; background and kill the process with `adb shell am kill com.tiffin.app`, then reopen from recents; check scroll, back stack, and duplicate analytics. Check airplane mode, empty and error load scenarios, slow load, search with no matches and Clear search, and double taps on card, Subscribe, Retry, and Start trial.
- **Analytics:** `adb logcat -s TiffinAnalytics` for `app_opened`, `kitchen_detail_viewed`, `paywall_shown`, and `purchase_completed`, including launch numbers, triggers, ISO trial end instants, and no duplicate events on rotation.

### The one thing most likely to break in production, and how I would find out without a user telling me

Billing and entitlement drift. Once the simulated purchase becomes Play Billing or a UPI autopay mandate, the ₹1 trial can succeed on the phone while the ₹249 subscription fails to activate, or the server can charge on day two while the app still shows Trial. A server-side reconciliation job would compare Play/UPI events with stored entitlements and flag stale trials or paid-without-charge accounts. I would also alert on a drop in the `paywall_shown -> purchase_completed -> trial_to_paid` funnel, a spike in purchase errors, refunds, or chargebacks, crash and ANR regressions in Play Vitals, and a synthetic canary account that runs trial, conversion, and cancellation every hour.

### If it breaks at 11pm, what is the rollback

Halt the staged rollout in Play Console (5 to 20 to 100 percent) so new installs stay on the previous version. Halting a rollout does not downgrade users already on the broken build, so once the server-side billing and feature-flag layer from item 1 is wired, flip a kill switch to stop paywall auto-open and new trial purchases and fall back to the last confirmed entitlement for affected accounts. If billing is charging wrongly, deactivate the trial product and refund or reconcile the affected orders. If the client must change, ship a hotfix AAB with an incremented versionCode and request expedited review; otherwise roll back the server flag and post a short incident note.

### The next three things I would build, in order

1. Real subscription billing with server-side receipt validation, Play RTDN and UPI webhook handling, and a single source of truth for entitlement.
2. The daily ordering flow: delivery address, kitchen cutoff time, slot capacity, pause or skip a day, and live order status.
3. Accounts with order history and one useful notification when the tiffin is out for delivery or the plan is about to renew.

## Task 4: How I used AI

### Tools and share of code

- **OpenCode agent:** wrote the core app under my direction: the constitution, feature spec, technical plan, Kotlin domain and data layers, ViewModels, Compose screens, unit tests, and build setup. The agent also ran the Gradle builds and test suites after each slice.
- **Google Antigravity:** handled the photo-led UI redesign, local search bar, bundled WebP food photography and UPI logos, Prism-style paywall and exit-intent bottom sheet, full codebase audit, on-device `connectedDebugAndroidTest` and `TiffinAnalytics` verification, and README polish.
- **My share:** product decisions, the clarification questions, reviewing diffs and generated code, the spec and visual direction, device QA, and final visual polish. Rough estimate: AI wrote about 90 percent of the final code; the remaining 10 percent is my direction, visual adjustments, fixes, and verification.
- **Guardrail:** commits follow Conventional Commits, land on branches first, and every completed slice was checked with `./gradlew :app:testDebugUnitTest` and `./gradlew :app:assembleDebug`.

### Single best prompt, pasted as sent

The best prompt was the spec-driven setup prompt, with the SOLID guardrail added in the same round. The wording is unchanged from what I sent, apart from one em dash replaced with a colon to match the repository's writing rule.

```text
For now lets only focus on Task 1 the tiffin app,

We are already in the tiffin directory which is empty for now. We need to initilize the project and also git.

We will follow a spec driven development approach.

Lets create a constitution.md,
Tech Stack & Architecture. Specify Kotlin version, Coroutines/Flow patterns, DI framework, and layer boundaries (e.g., Domain layer must have zero Android/framework imports).
Idiomatic Kotlin Rules. Ex: Explicitly ban Java-isms: require when expressions, sealed interfaces for UI/domain states, immutable data class models, and expression bodies where appropriate.
Testing Mandate. Require unit tests to be written and verified before marking a task complete

Draft the Feature Spec (/specify)
Before touching any .kt files, generate a feature specification (e.g., docs/specs/001-offline-sync.md) focused strictly on the what and why
User Scenarios & Acceptance Criteria. Define exact inputs, outputs, and state transitions.
Edge Cases. Specify offline behavior, empty states, concurrency conflicts, and error mapping.

Create a Technical Plan (/plan)(to be done once the spec is approved)
Using the approved spec and your constitution.md to map out the Kotlin implementation
Signatures & Contracts. Define repository interfaces, UseCase signatures, DTOs, and Compose state models upfront.
Dependency & Module Impact. List exact Gradle modules and files to create or modify.

Also if you have targeted questions to resolve ambiguities before planning, clarify them with me

Make sure we are adhering to SOLID and Clean Architecture principles. If we already do you can start implementing it.

Don't create any android emulator now i will connect my physical device through wireless debugging when required. Also strictly follow git conventional commits. Look at my global CLAUDE.md to know how to make commits and how to write commit messages
```

### One thing the agent got wrong in this build

Two concrete examples caught by running tests instead of trusting compilation:

1. **Named-date formatting (`NamedDateFormatter`).** The first version used `DateTimeFormatter.ofPattern("EEE, d MMM yyyy 'at' h:mm a z", locale)` directly. Unit tests caught JDK 25 with CLDR `en-IN` returning lowercase `pm` and `Sept` instead of `PM` and a three-letter month. I switched to `DateTimeFormatterBuilder` with an explicit `AM`/`PM` map (`AM_PM_LABELS`) and moved the month-end test from September to October -> November (`1 Nov`). Later device testing also surfaced Android ICU rendering `GMT+05:30` instead of JVM `IST`.
2. **Compose UI tests compiled, never run.** The first `connectedDebugAndroidTest` run on a physical Vivo V2246 (Android 15) failed 2 of 10 tests: `DietBadge` and `RatingPill` used `clearAndSetSemantics`, hiding `"Veg"` and `"4.8"` from `KitchenListScreenTest`, and `PaywallScreenTest` expected at most one node matching the binding date after the redesigned success card started displaying it twice (sentence + `Plan starts` row). Switching both badges to `semantics(mergeDescendants = true)` and asserting both date nodes brought all 10 device tests to green.

Two smaller gaps found in a final audit are also worth noting: `TiffinNavHost` starts at `KitchenListRoute` for a brief frame before `LaunchedEffect` pushes the launch-gate paywall (~600 ms gap between `app_opened` and `paywall_shown` on device), and `paywallShownTracked` / `detailViewedTracked` / `searchQuery` live in memory instead of `SavedStateHandle` (rotation-safe, though process death resets them).

### One thing I wrote by hand because directing an agent was slower

Device QA and visual polish. I installed the debug APK on a physical Vivo V2246 (Android 15), walked the launch gate, paywall, exit-intent sheet, purchase, search, rotation, process-death, and force-stop flows, and caught layout details immediately (such as wrapped social-proof text alignment and the bottom sheet stopping half-expanded). Reproducing those on real hardware myself was faster than explaining each visual tweak from screenshots alone. No emulator was used.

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
2. Force-stop and reopen a third time. The paywall opens on top of the list. The first tap on `Not now`, `Close`, or Back opens the `Exclusive offer` exit-intent sheet; tapping `I don't want it` (or dismissing a second time) returns to the list.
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
