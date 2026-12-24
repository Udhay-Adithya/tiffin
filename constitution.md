# Tiffin Project Constitution

Version: 1.0.0
Ratified: 2026-12-24
Scope: Tiffin Android app (Task 1) and every change that follows unless this document is amended.

This constitution is the highest authority for technical decisions in this repository. A spec defines what to build and why. A plan defines how it maps to code. When a plan, task, or pull request conflicts with this document, this document wins.

## 1. Core Principles

1. **Spec before code.** No Kotlin source is written until a feature spec and an approved technical plan exist for it.
2. **Tests before done.** A task is complete only when its unit tests are written and passing and its acceptance criteria are verified.
3. **Offline by design.** The app reads a bundled local dataset and stores durable state on device. It performs no network calls and requests no network permission.
4. **Boring, reliable choices.** Prefer stable libraries and explicit code over clever abstractions, preview features, or annotation processing.
5. **Small, traceable changes.** Every commit maps to one logical change and follows Conventional Commits.

## 2. Tech Stack and Architecture

### 2.1 Platform and toolchain

| Item | Version / choice |
|---|---|
| Language | Kotlin 2.5.0 (KGP resolved through AGP built-in Kotlin) |
| Android Gradle Plugin | 9.5.3 |
| Gradle | 9.7.0 (pinned through the wrapper) |
| Compose BOM | 2026.12.00 (Compose UI, Foundation, Runtime 1.13.1; Material 3 1.5.0) |
| compileSdk | 37 with `compileSdkMinor = 1` (Compose 1.13.x requires API 37.1) |
| targetSdk | 36 |
| minSdk | 24 |
| Java bytecode target | 17 |
| JDK for Gradle | 17 or newer (verified with Android Studio JBR 25) |
| Serialization | kotlinx.serialization 1.13.0 |
| Coroutines | kotlinx.coroutines 1.11.0 |
| Durable state | DataStore Preferences 1.3.0 |
| Navigation | Navigation Compose 2.10.2 with type-safe routes |
| Lifecycle | 2.11.1 (`lifecycle-runtime-compose`, `lifecycle-viewmodel-compose`) |
| Activity | activity-compose 1.13.1 |
| Core | core-ktx 1.20.0 |
| Date and time | `java.time` with core library desugaring 2.1.5 |
| Tests | JUnit 4.13.2, kotlinx-coroutines-test 1.11.0, Turbine 1.2.1, Compose UI test (from BOM) |
| Module layout | Single Gradle module `:app`, application id and namespace `com.tiffin.app` |

Rules:

- AGP 9 built-in Kotlin is enabled. The `org.jetbrains.kotlin.android` plugin must not be applied.
- The Compose compiler plugin and the serialization plugin are declared at Kotlin 2.5.0, which aligns KGP to 2.5.0.
- No Hilt, Dagger, KSP, kapt, Room, Coil, or other annotation processors. Data is a bundled asset; persistence is DataStore; dependency injection is manual.
- Versions are declared once in `gradle/libs.versions.toml` and referenced through type-safe accessors.

### 2.2 Layer boundaries

Packages under `com.tiffin.app`:

| Layer | Responsibility | Allowed dependencies | Forbidden |
|---|---|---|---|
| `domain` | Models, entitlement and paywall policy, date formatting, repository contracts, analytics contract, slot rules | Kotlin standard library, `java.time`, `java.*` value types | Every `android.*` and `androidx.*` import, `Context`, resources, Compose, DataStore, asset or file APIs |
| `data` | Repository implementations, local dataset parsing and DTO mapping, DataStore persistence, error mapping | `domain`, Android and AndroidX APIs, serialization, DataStore | Leaking DTOs or storage types into `ui` or `domain` |
| `ui` | Compose screens, ViewModels, UI state, navigation, theme, previews | `domain`, Compose, lifecycle, navigation, activity | Concrete `data` implementations, DataStore, asset readers, `android.content.Context` in ViewModels |
| `di` | Composition root (`AppContainer`) and ViewModel factory wiring | All layers | Business logic |
| `analytics` | Single `Analytics` interface, sealed event types, `LogcatAnalytics` implementation | Android `Log` in the Logcat implementation only | Analytics calls from composables |

Dependency direction:

- `ui` -> `domain`
- `data` -> `domain`
- `di` -> `data`, `domain`, `analytics`
- `domain` -> nothing inside the app

Additional boundary rules:

- The `domain` layer must compile as pure Kotlin/JVM. Any `android.*` or `androidx.*` import in `domain` is a defect.
- Domain models are immutable data classes. DTOs live in `data` and map to domain models at the repository boundary.
- Analytics is called from ViewModels at documented product moments, never from composables.
- The paywall disclosure sentence is a pure domain formatter so its exact wording and named date are unit-testable. Every other user-facing string lives in `res/values/strings.xml`.

### 2.3 Coroutines and Flow patterns

- One-shot work uses `suspend` functions. Observable state uses `Flow`.
- Repository functions are main-safe: they switch to the required dispatcher internally. Callers never wrap repository calls in `Dispatchers.IO`.
- ViewModels expose exactly one `StateFlow<UiState>` per screen, built with `stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), initialState)`.
- Composables collect state with `collectAsStateWithLifecycle()`. They never collect with `collectAsState()`.
- `viewModelScope` owns screen work. No `GlobalScope`, no `runBlocking`, and no unstructured `CoroutineScope` in production code.
- `Clock`, dispatchers where needed, and analytics are injected so tests stay deterministic.
- Delays exist only for the documented simulated loading latency and debug slow mode. No retry loops and no network timeouts exist because there is no network.
- Analytics calls are fire-and-forget from ViewModel actions and must never throw into the caller.
- Durable state writes are atomic. Purchase success is reported to the UI only after the trial start timestamp is persisted.
- `SharedFlow` is not used for screen state. One-off navigation events are expressed as state consumed once or as callbacks from the screen.

### 2.4 Dependency injection

- Manual constructor injection only.
- `TiffinApplication` creates a single `AppContainer` holding the `Clock`, `Analytics`, repositories, and debug scenario holder.
- ViewModels receive dependencies through a `viewModelFactory` using `CreationExtras` and `SavedStateHandle` where restoration is required.
- Tests construct ViewModels and repositories directly with fakes and fixed clocks. No DI framework is used in tests.
- `AppContainer` is the only place where interfaces are bound to concrete implementations.

## 3. Idiomatic Kotlin Rules

### 3.1 Banned Java-isms

The following are forbidden in production code:

- `if`/`else` chains that select between more than two branches where a `when` expression belongs.
- `when` over a sealed type without exhaustive handling, or with an `else` branch that hides a new subtype.
- Mutable data class properties (`var`), mutable collections exposed from models, or `MutableList` used as UI state.
- Nullable booleans such as `isPaid: Boolean?`. Use an enum or sealed type.
- `java.util.Optional`, Java streams, `java.util.Calendar`, `java.text.SimpleDateFormat`, and `String.format` for user-facing copy.
- Getter/setter boilerplate, `static` utility classes, and `new` style factory objects where top-level functions or companion factories belong.
- `!!` in production code. A non-null assertion is allowed only when an invariant is proven and commented, or inside tests.
- `lateinit` in ViewModels, domain classes, or repositories.
- Wildcard imports.
- `GlobalScope`, `runBlocking` in application code, and hardcoded dispatchers in ViewModels.
- Business logic, state holders, `remember`-based caches of domain data, or analytics calls inside composables.

### 3.2 Required idioms

- **Exhaustive `when` expressions.** State rendering and policy decisions use `when` expressions over sealed types with no `else`.
- **Sealed interfaces for states and outcomes.** UI states (`KitchenListUiState`, `KitchenDetailUiState`, `PaywallUiState`), entitlement (`Entitlement`), load outcomes, and error kinds are sealed interfaces. Events that carry parameters use sealed interfaces or data classes with typed fields, never string-keyed maps.
- **Analytics shape.** `Analytics.kt` contains exactly one interface, `Analytics`, plus a sealed class hierarchy of events and the `LogcatAnalytics` implementation. Event classes are not interfaces.
- **Immutable models.** Every model and UI state uses `val` properties and immutable collections (`List`, `Set`, `Map`). UI state classes are annotated `@Immutable`.
- **Expression bodies where appropriate.** Single-expression functions use `=` bodies, including `when`, `map`, and policy calculations. Multi-step functions use block bodies.
- **`val` over `var`.** A `var` requires a local reason such as accumulation inside a single function.
- **Explicit visibility.** Public declarations in `domain` and `data` state their visibility when not `public`; everything else stays private by default.
- **Named arguments for booleans.** Calls such as `track(event = ...)` or `formatNamedDate(zone = ..., locale = ...)` name boolean and same-typed arguments.
- **Nullability at the edges.** Parse and validate at the data boundary, then pass non-null domain types inward. Missing kitchen lookups return a typed error, not `null` in UI state.
- **Compose conventions.** Composables are small, stateless, and hoist state through parameters and lambdas. Preview functions cover every UI state of a screen.
- **Test names.** Backticked names describe behavior and outcome, for example `trial converts to paid exactly at twenty four hours`.
- **No dead parameters.** Remove unused parameters, imports, and debug scaffolding from release paths.

## 4. Testing Mandate

1. **No task is marked complete until its unit tests are written and verified with `./gradlew testDebugUnitTest`.**
2. Every acceptance criterion in the feature spec maps to at least one automated unit test or to an explicitly listed manual device verification. Untested criteria block completion.
3. **Test pyramid for this project:**
   - Domain policy tests: entitlement transitions, 24-hour boundary, launch eligibility, paywall wording and named date formatting, slot rules.
   - Data tests: dataset parsing with 12 valid kitchens, empty dataset mapping, malformed or missing dataset mapping, error mapping.
   - ViewModel tests: state transitions for Loading, Empty, Error, Retry, Content, Detail, Paywall purchase, and analytics emission using fakes, `kotlinx-coroutines-test`, Turbine, and fixed clocks.
   - Persistence tests: launch count increments once per cold start, trial timestamp survives restore, conversion to paid is durable.
   - Compose UI tests only for critical user flows that cross screens, run on a physical device. No emulator is required.
4. **Determinism.** Tests inject `Clock`, dispatchers or test scopes, and fake repositories. No `Thread.sleep`, no real time, no real device storage in unit tests.
5. **Boundaries.** Time tests cover `endsAt - 1 ms`, `endsAt`, and `endsAt + 1 ms`. Launch tests cover launches 1, 2, 3, and 4. Concurrency tests cover double taps on purchase and retry.
6. **Regression rule.** Every bug fix adds a failing test first, then the fix, in the same commit or a preceding test commit.
7. **Analytics tests.** A fake `Analytics` records events. Tests assert exact event order for a flow and assert that rotation or recomposition produces no duplicate events.
8. **Definition of done:** acceptance criteria implemented, unit tests pass, `./gradlew assembleDebug` succeeds, manual device checks for rotation, process death, and force-stop pass when a device is connected, and the README or spec is updated when behavior changes.

## 5. Workflow and Governance

1. **Phases:** constitution -> feature spec (`/specify`) -> clarification -> technical plan (`/plan`) -> task breakdown -> implementation. Each phase is committed as its own logical change.
2. **Spec discipline.** The spec states what and why with numbered requirements and acceptance criteria. The plan maps every requirement to contracts, files, and modules. Implementation that is not traceable to a requirement is scope creep.
3. **Amendments.** Changes to this constitution require a dedicated `docs:` commit that increments the version using semantic versioning and updates the ratification date.
4. **Source control.** Conventional Commits only, lowercase types, scopes, and subjects, imperative mood, under 72 characters. Work happens on branches, never directly on `main`. Build output, local machine files, and secrets are never committed. `NOTES.local.md` is local only and ignored.
5. **Documentation voice.** Committed docs speak as notes from the author to a future reader. No session notes, no progress reports, no tool attribution.
