# Technical Plan: Tiffin daily tiffin ordering app

Plan: 001-tiffin-app
Spec: `docs/specs/001-tiffin-app.md` (approved 2026-12-24)
Constitution: `constitution.md` version 1.0.0
Status: Approved
Date: 2026-12-24

## 1. Architecture Summary

Single Gradle module `:app` with four source packages that enforce Clean Architecture dependency rules inside the module:

```
com.tiffin.app
├── domain                 pure Kotlin/JVM, zero android.* or androidx.* imports
│   ├── model              Kitchen, MenuDay, Weekday, DietType, DeliverySlot, Entitlement, PaywallTrigger, result types
│   ├── policy             EntitlementResolver, PaywallPolicy, PaywallCopy, NamedDateFormatter, KitchenFormatting
│   ├── repository         KitchenRepository, LaunchRepository, EntitlementRepository, DeliverySlotRepository, DebugControls
│   └── usecase            one focused use case per user action or query
├── data                   implements domain contracts
│   ├── model              serializable DTOs
│   ├── parser             KitchenCatalogParser and DTO to domain mapper with validation
│   ├── source             KitchenLocalDataSource and asset implementation
│   ├── store              AppStateStore and Preferences DataStore implementation
│   ├── repository         DefaultKitchenRepository, DefaultLaunchRepository, DefaultEntitlementRepository,
│   │                      DefaultDeliverySlotRepository, DefaultDebugControls
│   └── ...
├── analytics              Analytics.kt (one interface, sealed events, LogcatAnalytics)
├── di                     AppContainer composition root
└── ui                     Compose screens, ViewModels, UI state, navigation, theme, components
```

Dependency rule: `ui -> domain`, `data -> domain`, `di -> data + domain + analytics`, `domain -> nothing`. Data implementations are never referenced by `ui`; `AppContainer` binds them once.

## 2. SOLID Compliance

| Principle | How this design satisfies it |
|---|---|
| Single Responsibility | `KitchenCatalogParser` only parses and validates. `AssetKitchenLocalDataSource` only reads the asset. `DefaultKitchenRepository` only coordinates delay, scenario, and result mapping. `EntitlementResolver` is one pure function. `NamedDateFormatter` only formats dates. `PaywallCopy` only builds disclosure copy. Each ViewModel owns one screen state. Each composable renders one visual concern. |
| Open/Closed | New list outcomes or entitlement states are added to sealed hierarchies and the compiler forces every `when` to handle them. New load scenarios extend `LoadScenario` and `DebugControls` without editing policies. Repository implementations can be replaced through DI without touching ViewModels. |
| Liskov Substitution | Every repository implementation honors the same domain contract (for example, all `KitchenRepository` implementations return domain result types, never throw for expected failures). Fakes in tests implement the exact domain interfaces and are substituted without special cases. |
| Interface Segregation | Five small domain contracts (`KitchenRepository`, `LaunchRepository`, `EntitlementRepository`, `DeliverySlotRepository`, `DebugControls`) plus one `Analytics` interface. ViewModels receive only the use cases and analytics they need; no god repository. |
| Dependency Inversion | Domain defines every contract and policy. Data implements them. UI ViewModels depend on use cases, which depend on domain interfaces. Android classes (`Context`, `AssetManager`, `DataStore`, `Log`, `BuildConfig`) stay in `data`, `analytics`, and `di`. |

### 2.1 Clean Architecture boundary enforcement

- `domain` imports only Kotlin standard library and `java.time`/`java.util.Locale`.
- `data` maps `KitchenDto` to `Kitchen` and never exposes DTOs upward.
- `ui` receives domain models and entitlements; it never sees DataStore keys, assets, JSON, or DataStore exceptions.
- `ArchitectureTest` in unit tests scans every file under `app/src/main/java/com/tiffin/app/domain` and fails if any import starts with `android.` or `androidx.`.

## 3. Signatures and Contracts

### 3.1 Domain models (`domain/model`)

```kotlin
enum class DietType { VEG, NON_VEG }

enum class Weekday {
    MONDAY, TUESDAY, WEDNESDAY, THURSDAY, FRIDAY, SATURDAY, SUNDAY;

    companion object {
        fun from(date: LocalDate): Weekday
    }
}

data class MenuDay(val day: Weekday, val dishes: List<String>)

data class Kitchen(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val diet: DietType,
    val rating: Double,
    val area: String,
    val distanceKm: Double,
    val description: String,
    val weeklyMenu: List<MenuDay>,
)

enum class DeliverySlot { LUNCH, DINNER }

sealed interface Entitlement {
    val key: String
    val isEntitled: Boolean

    data object Free : Entitlement
    data class Trial(val startedAt: Instant, val endsAt: Instant) : Entitlement
    data class Paid(val activatedAt: Instant) : Entitlement
}

enum class PaywallTrigger(val key: String) {
    LAUNCH_GATE("launch_gate"),
    SUBSCRIBE_TAP("subscribe_tap");

    companion object {
        fun fromKey(key: String): PaywallTrigger?
    }
}

enum class KitchenLoadError { DATASET_MISSING, DATASET_MALFORMED }

sealed interface KitchenCatalogResult {
    data class Loaded(val kitchens: List<Kitchen>) : KitchenCatalogResult
    data object Empty : KitchenCatalogResult
    data class Failed(val error: KitchenLoadError) : KitchenCatalogResult
}

sealed interface KitchenDetailResult {
    data class Found(val kitchen: Kitchen) : KitchenDetailResult
    data object NotFound : KitchenDetailResult
    data class Failed(val error: KitchenLoadError) : KitchenDetailResult
}

sealed interface TrialStartResult {
    data class Success(val trialStartedAt: Instant, val trialEndsAt: Instant) : TrialStartResult
    data object Failure : TrialStartResult
}

enum class LoadScenario { NORMAL, SLOW, EMPTY, ERROR }
```

### 3.2 Domain policies (`domain/policy`)

```kotlin
data class EntitlementResolution(
    val entitlement: Entitlement,
    val shouldPersistActivation: Boolean,
)

object EntitlementResolver {
    val TRIAL_DURATION: Duration = Duration.ofHours(24)

    fun resolve(
        trialStartedAt: Instant?,
        paidActivatedAt: Instant?,
        now: Instant,
    ): EntitlementResolution
}

object PaywallPolicy {
    const val PAYWALL_START_LAUNCH = 3

    fun shouldShowLaunchPaywall(launchNumber: Int, entitlement: Entitlement): Boolean
}

object PaywallCopy {
    fun disclosure(namedDate: String): String
}

object NamedDateFormatter {
    fun format(instant: Instant, zone: ZoneId, locale: Locale): String
}

object KitchenFormatting {
    fun formatOneDecimal(value: Double): String
    fun formatRupees(amount: Int): String
}
```

Rules:

- `EntitlementResolver.resolve`: existing `paidActivatedAt` wins and returns `Paid` with no persist flag. With no trial start, returns `Free`. Before `startedAt + 24 h`, returns `Trial`. At or after `startedAt + 24 h`, returns `Paid(activatedAt = startedAt + 24 h)` with `shouldPersistActivation = true`.
- `NamedDateFormatter.format`: pattern `EEE, d MMM yyyy 'at' h:mm a z` with the supplied zone and locale.
- `PaywallCopy.disclosure`: returns the exact sentence from FR-PAYWALL-05 with the supplied named date.
- `KitchenFormatting.formatOneDecimal`: pure integer rounding to one decimal, no `String.format`.
- `KitchenFormatting.formatRupees`: returns `₹` followed by the whole number.

### 3.3 Repository and debug contracts (`domain/repository`)

```kotlin
interface KitchenRepository {
    suspend fun getKitchens(): KitchenCatalogResult
    suspend fun getKitchen(id: String): KitchenDetailResult
}

interface LaunchRepository {
    suspend fun recordLaunch(): Int
}

interface EntitlementRepository {
    val entitlement: Flow<Entitlement>
    suspend fun startTrial(): TrialStartResult
}

interface DeliverySlotRepository {
    fun observeSlot(kitchenId: String): Flow<DeliverySlot?>
    suspend fun selectSlot(kitchenId: String, slot: DeliverySlot): Boolean
}

interface DebugControls {
    val loadScenario: StateFlow<LoadScenario>
    fun setLoadScenario(scenario: LoadScenario)
    suspend fun resetOnboarding(): Boolean
}
```

### 3.4 Use cases (`domain/usecase`)

```kotlin
class GetKitchensUseCase(private val kitchenRepository: KitchenRepository) {
    suspend operator fun invoke(): KitchenCatalogResult
}

class GetKitchenUseCase(private val kitchenRepository: KitchenRepository) {
    suspend operator fun invoke(kitchenId: String): KitchenDetailResult
}

class RecordLaunchUseCase(private val launchRepository: LaunchRepository) {
    suspend operator fun invoke(): Int
}

class ObserveEntitlementUseCase(private val entitlementRepository: EntitlementRepository) {
    operator fun invoke(): Flow<Entitlement>
}

class StartTrialUseCase(private val entitlementRepository: EntitlementRepository) {
    suspend operator fun invoke(): TrialStartResult
}

class ObserveDeliverySlotUseCase(private val deliverySlotRepository: DeliverySlotRepository) {
    operator fun invoke(kitchenId: String): Flow<DeliverySlot?>
}

class SelectDeliverySlotUseCase(private val deliverySlotRepository: DeliverySlotRepository) {
    suspend operator fun invoke(kitchenId: String, slot: DeliverySlot): Boolean
}
```

### 3.5 Analytics contract (`analytics/Analytics.kt`)

```kotlin
interface Analytics {
    fun track(event: AnalyticsEvent)
}

sealed class AnalyticsEvent {
    abstract val name: String
    abstract val params: Map<String, String>

    data class AppOpened(val launchNumber: Int, val entitlement: String) : AnalyticsEvent()
    data class KitchenDetailViewed(val kitchenId: String, val entitlement: String) : AnalyticsEvent()
    data class PaywallShown(val trigger: PaywallTrigger, val trialEndsOn: String) : AnalyticsEvent()
    data class PurchaseCompleted(
        val trigger: PaywallTrigger,
        val kitchenId: String?,
        val trialEndsOn: String,
    ) : AnalyticsEvent()
}

class LogcatAnalytics internal constructor(
    private val logger: (tag: String, message: String) -> Unit,
) : Analytics {
    constructor() : this { tag, message -> Log.i(tag, message) }
    override fun track(event: AnalyticsEvent)
    companion object {
        const val TAG = "TiffinAnalytics"
        internal fun format(event: AnalyticsEvent): String
    }
}
```

Rules:

- Exactly one interface in `Analytics.kt`.
- Event names: `app_opened`, `kitchen_detail_viewed`, `paywall_shown`, `purchase_completed`.
- `trialEndsOn` is `Instant.toString()` (ISO-8601 UTC).
- `LogcatAnalytics.format`: `<event_name> key=value key=value` in declaration order; optional `kitchenId` is omitted for `launch_gate` purchases.
- `Analytics.track` is called from ViewModels only and is wrapped so a failure in a sink never affects state.

### 3.6 Data layer (`data`)

```kotlin
@Serializable
internal data class KitchenDto(
    val id: String,
    val name: String,
    val cuisine: String,
    val pricePerTiffin: Int,
    val diet: String,
    val rating: Double,
    val area: String,
    val distanceKm: Double,
    val description: String,
    val weeklyMenu: List<MenuDayDto>,
)

@Serializable
internal data class MenuDayDto(val day: String, val dishes: List<String>)

internal sealed interface CatalogParseResult {
    data class Success(val kitchens: List<Kitchen>) : CatalogParseResult
    data object Invalid : CatalogParseResult
}

internal class KitchenCatalogParser(private val json: Json = defaultJson) {
    fun parse(raw: String): CatalogParseResult
}

internal interface KitchenLocalDataSource {
    suspend fun readCatalog(): String?
}

internal class AssetKitchenLocalDataSource(
    private val assets: AssetManager,
    private val ioDispatcher: CoroutineDispatcher,
) : KitchenLocalDataSource {
    override suspend fun readCatalog(): String?
}

internal class DefaultKitchenRepository(
    private val localDataSource: KitchenLocalDataSource,
    private val parser: KitchenCatalogParser,
    private val debugControls: DebugControls,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val normalLoadDelayMs: Long = 400L,
    private val slowLoadDelayMs: Long = 2_000L,
) : KitchenRepository

internal interface AppStateStore {
    val launchCount: Flow<Int>
    val trialStartedAt: Flow<Instant?>
    val paidActivatedAt: Flow<Instant?>
    suspend fun incrementLaunchCount(): Int
    suspend fun startTrialIfAbsent(startedAt: Instant): Instant
    suspend fun markPaid(activatedAt: Instant)
    fun observeSlot(kitchenId: String): Flow<DeliverySlot?>
    suspend fun saveSlot(kitchenId: String, slot: DeliverySlot)
    suspend fun clearAll()
}

internal class PreferencesAppStateStore(
    private val dataStore: DataStore<Preferences>,
) : AppStateStore

internal class DefaultLaunchRepository(private val store: AppStateStore) : LaunchRepository
internal class DefaultEntitlementRepository(
    private val store: AppStateStore,
    private val clock: Clock,
    private val tickerIntervalMs: Long = 30_000L,
) : EntitlementRepository
internal class DefaultDeliverySlotRepository(private val store: AppStateStore) : DeliverySlotRepository
internal class DefaultDebugControls(private val store: AppStateStore) : DebugControls
```

Data behavior:

- Parser validation: non-blank `id`, `name`, `cuisine`, `area`, `description`; unique ids; `pricePerTiffin > 0`; `rating` in `0.0..5.0`; `distanceKm >= 0.0`; diet is `veg` or `non-veg`; weekly menu has exactly 7 entries in Monday to Sunday order; every day has 2 to 4 non-blank dishes. Any violation returns `Invalid`.
- Repository delay applies to `getKitchens` only: `SLOW` is 2,000 ms, all other scenarios are 400 ms. `EMPTY` returns `Empty`; `ERROR` returns `Failed(DATASET_MALFORMED)`; `NORMAL` and `SLOW` read and parse. Missing asset returns `Failed(DATASET_MISSING)`. `getKitchen` reads without delay and maps scenarios and outcomes as in the spec.
- `DefaultLaunchRepository.recordLaunch` returns 1 on storage failure instead of throwing.
- `DefaultEntitlementRepository.entitlement` combines trial start, paid activation, and a 30-second ticker, resolves via `EntitlementResolver`, persists activation on the first observation at or after `endsAt`, catches storage failures to `Free`, and applies `distinctUntilChanged`. `startTrial` persists `clock.instant()` through `startTrialIfAbsent`, is idempotent, maps failures to `TrialStartResult.Failure`, and rethrows `CancellationException`.
- DataStore uses `ReplaceFileCorruptionHandler { emptyPreferences() }` with file `tiffin_state`.
- `DefaultDebugControls` holds `MutableStateFlow(LoadScenario.NORMAL)` and delegates `resetOnboarding` to `store.clearAll()`.

### 3.7 DI composition root (`di/AppContainer.kt`)

```kotlin
class AppContainer(
    context: Context,
    val clock: Clock = Clock.systemDefaultZone(),
    val locale: Locale = Locale.getDefault(),
) {
    val analytics: Analytics
    val debugControls: DebugControls
    val getKitchens: GetKitchensUseCase
    val getKitchen: GetKitchenUseCase
    val recordLaunch: RecordLaunchUseCase
    val observeEntitlement: ObserveEntitlementUseCase
    val startTrial: StartTrialUseCase
    val observeSlot: ObserveDeliverySlotUseCase
    val selectSlot: SelectDeliverySlotUseCase
    val zoneId: ZoneId
    val isDebugBuild: Boolean
}
```

`TiffinApplication` creates one `AppContainer`. `isDebugBuild` reads `BuildConfig.DEBUG`.

### 3.8 UI state models and ViewModels (`ui`)

```kotlin
sealed interface StartupUiState {
    data object Loading : StartupUiState
    data class Ready(
        val launchNumber: Int,
        val entitlement: Entitlement,
        val openPaywallOnLaunch: Boolean,
    ) : StartupUiState
}

class MainViewModel(
    private val recordLaunch: RecordLaunchUseCase,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val analytics: Analytics,
    private val savedStateHandle: SavedStateHandle,
) : ViewModel() {
    val state: StateFlow<StartupUiState>
    fun onLaunchPaywallHandled()
    companion object { fun factory(container: AppContainer): ViewModelProvider.Factory }
}
```

- SavedStateHandle keys: `launch_recorded` and `open_paywall_pending`. Fresh process records launch, emits `app_opened`, stores `open_paywall_pending = PaywallPolicy.shouldShowLaunchPaywall(...)`. Restored process skips `recordLaunch` and `app_opened` and reads the pending flag so a paywall not yet consumed before process death still opens.

```kotlin
sealed interface KitchenListUiState {
    data object Loading : KitchenListUiState
    data class Content(val kitchens: List<Kitchen>) : KitchenListUiState
    data object Empty : KitchenListUiState
    data object Error : KitchenListUiState
}

class KitchenListViewModel(
    private val getKitchens: GetKitchensUseCase,
    private val debugControls: DebugControls,
) : ViewModel() {
    val state: StateFlow<KitchenListUiState>
    val debugScenario: StateFlow<LoadScenario>
    fun retry()
    fun setDebugScenario(scenario: LoadScenario)
    fun resetOnboarding()
    companion object { fun factory(container: AppContainer): ViewModelProvider.Factory }
}
```

```kotlin
sealed interface KitchenDetailUiState {
    data object Loading : KitchenDetailUiState
    data class Content(
        val kitchen: Kitchen,
        val entitlement: Entitlement,
        val namedPlanDate: String?,
        val selectedSlot: DeliverySlot?,
        val today: Weekday,
    ) : KitchenDetailUiState
    data object Error : KitchenDetailUiState
}

class KitchenDetailViewModel(
    private val kitchenId: String,
    private val getKitchen: GetKitchenUseCase,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val observeSlot: ObserveDeliverySlotUseCase,
    private val selectSlot: SelectDeliverySlotUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val zoneId: ZoneId,
    private val locale: Locale,
) : ViewModel() {
    val state: StateFlow<KitchenDetailUiState>
    fun selectDeliverySlot(slot: DeliverySlot)
    companion object {
        fun factory(container: AppContainer, kitchenId: String): ViewModelProvider.Factory
    }
}
```

- Detail emits `kitchen_detail_viewed` once when valid `Content` is first shown, guarded by an instance flag so entitlement changes, rotation, and slot changes do not re-emit.
- `namedPlanDate` is `NamedDateFormatter.format(trial.endsAt, zoneId, locale)` during Trial and null for Free or Paid.
- `today` is `Weekday.from(LocalDate.now(clock))`, refreshed on each content emission.

```kotlin
sealed interface PaywallUiState {
    data class Offer(val previewEndsAt: Instant, val namedDate: String, val disclosure: String)
    data object Checking : PaywallUiState
    data object AlreadyEntitled : PaywallUiState
    data class Idle(val offer: Offer) : PaywallUiState
    data class Processing(val offer: Offer) : PaywallUiState
    data class Success(val bindingEndsAt: Instant, val bindingNamedDate: String) : PaywallUiState
    data object Error : PaywallUiState
}

class PaywallViewModel(
    private val trigger: PaywallTrigger,
    private val kitchenId: String?,
    private val observeEntitlement: ObserveEntitlementUseCase,
    private val startTrial: StartTrialUseCase,
    private val analytics: Analytics,
    private val clock: Clock,
    private val zoneId: ZoneId,
    private val locale: Locale,
) : ViewModel() {
    val state: StateFlow<PaywallUiState>
    fun startTrialPurchase()
    fun retry()
    companion object {
        fun factory(
            container: AppContainer,
            trigger: PaywallTrigger,
            kitchenId: String?,
        ): ViewModelProvider.Factory
    }
}
```

- Initial resolution: read first entitlement. If not Free, set `AlreadyEntitled` without emitting `paywall_shown`. If Free, build `Offer` from `Instant.now(clock)`, emit `paywall_shown` once, set `Idle`.
- `startTrialPurchase` is single-flight, runs only from Idle, sets `Processing`, calls `StartTrialUseCase`, on `Success` emits `purchase_completed` once and sets `Success` with the persisted binding date, on `Failure` sets `Error`.
- `retry` runs only from Error and recomputes the offer from the new current time into Idle without emitting `paywall_shown` again.

### 3.9 Navigation and screen contracts (`ui`)

```kotlin
@Serializable internal data object KitchenListRoute
@Serializable internal data class KitchenDetailRoute(val kitchenId: String)
@Serializable internal data class PaywallRoute(val triggerKey: String, val kitchenId: String? = null)

@Composable
internal fun TiffinNavHost(
    startup: StartupUiState.Ready,
    container: AppContainer,
    onLaunchPaywallHandled: () -> Unit,
)
```

- `MainActivity` calls `enableEdgeToEdge()`, observes `MainViewModel.state`, shows `StartupGateScreen` while Loading, and shows `TiffinNavHost` when Ready.
- `TiffinNavHost` navigates to `PaywallRoute(PaywallTrigger.LAUNCH_GATE.key)` from `LaunchedEffect(startup.openPaywallOnLaunch)` with `launchSingleTop = true`, then calls `onLaunchPaywallHandled()`.
- List card and Detail Subscribe taps use a `navigationLocked` saveable flag reset on `Lifecycle.Event.ON_RESUME` and `launchSingleTop = true` to prevent duplicate destinations.
- Paywall system back: consumed and ignored during Processing; Idle, Error, Success, and AlreadyEntitled allow back or pop through `onClose`.
- `AlreadyEntitled` immediately pops through `LaunchedEffect` calling `onClose`, and never renders paywall content.

### 3.10 UI components and theme (`ui/theme`, `ui/components`)

- `TiffinTheme`: Material 3 light and dark schemes with warm cream backgrounds, terracotta primary, herb secondary, amber tertiary, 24 dp card shapes, serif display and headline typography paired with sans body text.
- `TiffinBowlMark`: Compose Canvas bowl and steam mark used on startup gate, list header, empty state, and paywall success.
- `DietBadge`: text `Veg` or `Non-veg`, outlined symbol box with dot, accessible description, semantic color tokens for light and dark.
- `RatingPill`: star icon, one-decimal value, accessible label from strings.
- `KitchenCard`: whole-card clickable Surface with onClickLabel, all list fields.
- `StatePanel`: illustration, title, message, optional action button for Empty, Error, Detail Error, and locked sections.
- `SlotPicker`: two `selectable` options in a `selectableGroup`, radio semantics, Lunch and Dinner windows from string resources.
- `MenuDayCard`: day label, `Today` pill for the current weekday, dishes list.
- `PaywallOfferContent`: benefits, price timeline, and disclosure block with `testTag("paywall_disclosure")`.

All user-facing copy lives in `res/values/strings.xml` except the disclosure sentence produced by `PaywallCopy`.

## 4. Dependency and Module Impact

### 4.1 Gradle and build files (new)

| File | Purpose |
|---|---|
| `settings.gradle.kts` | Plugin and dependency repositories, `rootProject.name = "Tiffin"`, `include(":app")` |
| `build.gradle.kts` | Root plugin aliases with `apply false` |
| `gradle.properties` | `org.gradle.jvmargs=-Xmx2g -Dfile.encoding=UTF-8`, `android.useAndroidX=true` |
| `gradle/libs.versions.toml` | All versions, libraries, plugins |
| `gradle/wrapper/gradle-wrapper.properties`, `gradle-wrapper.jar`, `gradlew`, `gradlew.bat` | Gradle 9.7.0 wrapper |
| `app/build.gradle.kts` | Android app configuration, built-in Kotlin, Compose, serialization, desugaring, test config |
| `app/proguard-rules.pro` | Empty release keep file; minification disabled |
| `local.properties` | Ignored machine SDK path; never committed |

### 4.2 Versions added to `libs.versions.toml`

| Dependency | Version |
|---|---|
| AGP | 9.5.3 |
| Kotlin (Compose and serialization plugins) | 2.5.0 |
| Compose BOM | 2026.12.00 |
| core-ktx | 1.20.0 |
| activity-compose | 1.13.1 |
| lifecycle-runtime-compose, lifecycle-viewmodel-compose, lifecycle-viewmodel-savedstate | 2.11.1 |
| navigation-compose | 2.10.2 |
| datastore-preferences | 1.3.0 |
| kotlinx-serialization-json | 1.13.0 |
| kotlinx-coroutines-android, kotlinx-coroutines-test | 1.11.0 |
| desugar_jdk_libs | 2.1.5 |
| material-icons-core | via Compose BOM |
| junit | 4.13.2 |
| turbine | 1.2.1 |
| androidx.test.ext:junit | 1.3.0 |
| espresso-core | 3.7.0 |

No new Gradle module is added. No INTERNET permission is declared. `buildFeatures` enables `compose` and `buildConfig`. `compileSdk = 37`, `compileSdkMinor = 1`, `targetSdk = 36`, `minSdk = 24`, Java target 17, core library desugaring enabled.

### 4.3 Android source, assets, and resources (new)

| Area | Files |
|---|---|
| Manifest | `app/src/main/AndroidManifest.xml` |
| Assets | `app/src/main/assets/kitchens.json` (12 kitchens, 7 days each, 2 to 4 dishes per day) |
| Resources | `res/values/strings.xml`, `res/values/colors.xml`, `res/values/themes.xml`, `res/values-night/colors.xml`, `res/values-night/themes.xml`, `res/mipmap-anydpi/ic_launcher.xml`, `res/mipmap-anydpi/ic_launcher_round.xml`, `res/mipmap-anydpi-v26/ic_launcher.xml`, `res/mipmap-anydpi-v26/ic_launcher_round.xml`, `res/drawable/ic_launcher_foreground.xml`, `res/drawable/ic_launcher_legacy.xml` |
| App entry | `TiffinApplication.kt`, `MainActivity.kt` |
| DI | `di/AppContainer.kt` |
| Analytics | `analytics/Analytics.kt` |
| Domain model | `domain/model/DietType.kt`, `Weekday.kt`, `MenuDay.kt`, `Kitchen.kt`, `DeliverySlot.kt`, `Entitlement.kt`, `PaywallTrigger.kt`, `Results.kt`, `LoadScenario.kt` |
| Domain policy | `domain/policy/EntitlementResolver.kt`, `PaywallPolicy.kt`, `PaywallCopy.kt`, `NamedDateFormatter.kt`, `KitchenFormatting.kt` |
| Domain repository | `domain/repository/KitchenRepository.kt`, `LaunchRepository.kt`, `EntitlementRepository.kt`, `DeliverySlotRepository.kt`, `DebugControls.kt` |
| Domain use cases | `domain/usecase/GetKitchensUseCase.kt`, `GetKitchenUseCase.kt`, `RecordLaunchUseCase.kt`, `ObserveEntitlementUseCase.kt`, `StartTrialUseCase.kt`, `ObserveDeliverySlotUseCase.kt`, `SelectDeliverySlotUseCase.kt` |
| Data DTO and parser | `data/model/KitchenDto.kt`, `data/parser/KitchenCatalogParser.kt` |
| Data source | `data/source/KitchenLocalDataSource.kt` |
| Data store | `data/store/AppStateStore.kt`, `PreferencesAppStateStore.kt` |
| Data repositories | `data/repository/DefaultKitchenRepository.kt`, `DefaultLaunchRepository.kt`, `DefaultEntitlementRepository.kt`, `DefaultDeliverySlotRepository.kt`, `DefaultDebugControls.kt` |
| UI theme | `ui/theme/Color.kt`, `Type.kt`, `Shape.kt`, `Theme.kt` |
| UI components | `ui/components/TiffinBowlMark.kt`, `DietBadge.kt`, `RatingPill.kt`, `KitchenCard.kt`, `StatePanel.kt`, `SlotPicker.kt`, `MenuDayCard.kt` |
| UI list | `ui/list/KitchenListUiState.kt`, `KitchenListViewModel.kt`, `KitchenListScreen.kt` |
| UI detail | `ui/detail/KitchenDetailUiState.kt`, `KitchenDetailViewModel.kt`, `KitchenDetailScreen.kt` |
| UI paywall | `ui/paywall/PaywallUiState.kt`, `PaywallViewModel.kt`, `PaywallScreen.kt` |
| UI startup and navigation | `ui/startup/MainViewModel.kt`, `StartupGateScreen.kt`, `ui/navigation/TiffinNavHost.kt` |
| UI previews | `ui/previews/ScreenPreviews.kt`, `ui/previews/SampleData.kt` |
| Tests | `app/src/test/java/com/tiffin/app/...` listed in Section 5 |

### 4.4 Documentation files (new)

| File | Purpose |
|---|---|
| `README.md` | Public overview, cut list at the top, build and run steps, test instructions, paywall and analytics verification, debug tools |
| `docs/plans/001-tiffin-app-plan.md` | This plan |

## 5. Test Plan

All tests are JVM unit tests run with `./gradlew testDebugUnitTest`. No emulator is used. Physical device checks are listed separately for when a device is connected over wireless debugging.

| Test file | Coverage |
|---|---|
| `domain/EntitlementResolverTest.kt` | Free, Trial, Paid transitions; `endsAt - 1 ms`, `endsAt`, `endsAt + 1 ms`; paid stays paid when clock moves back; 86,400,000 ms duration; activation persist flag |
| `domain/NamedDateFormatterTest.kt` | Exact format in Asia/Kolkata and en-IN; month end, year end, leap day; 24-hour addition; timezone display change keeps instant |
| `domain/PaywallPolicyTest.kt` | Launches 1, 2, 3, 4 for Free, Trial, Paid |
| `domain/PaywallCopyTest.kt` | Exact disclosure sentence; rupee amounts; named date embedded |
| `domain/KitchenFormattingTest.kt` | One-decimal rounding and rupee formatting |
| `domain/WeekdayTest.kt` | Mapping all seven `LocalDate` days to `Weekday` |
| `architecture/ArchitectureTest.kt` | Domain source files contain no `android.*` or `androidx.*` imports; `Analytics.kt` declares one interface |
| `data/KitchenCatalogParserTest.kt` | Actual asset parses to 12 valid kitchens with ordered menus; both diets; price and rating ranges; empty array; malformed JSON; missing field; invalid diet, rating, day order, dish count |
| `data/DefaultKitchenRepositoryTest.kt` | Normal and slow latency; Loaded, Empty, Error, missing asset, malformed asset; getKitchen found, not found, failed; debug scenarios |
| `data/AppStateRepositoriesTest.kt` | Launch increments 1, 2, 3; storage failure fallback 1; startTrial persists and is idempotent; failure result; entitlement flow persists activation and handles clock rollback; slot per-kitchen save, overwrite, observe; debug reset clears state |
| `analytics/AnalyticsTest.kt` | Logcat format for four events, tag, optional kitchenId, LogcatAnalytics logger injection |
| `ui/MainViewModelTest.kt` | Fresh launch records once, emits `app_opened`, computes launch paywall at launches 1, 2, 3, 4; restored SavedStateHandle skips record and `app_opened`; pending paywall flag; consume callback |
| `ui/KitchenListViewModelTest.kt` | Loading to Content, Empty, Error; retry single-flight; scenario overrides; reset onboarding; no analytics events |
| `ui/KitchenDetailViewModelTest.kt` | Valid kitchen Content; unknown id Error; analytics once; entitlement change unlocks and formats date; slot selection; today mapping |
| `ui/PaywallViewModelTest.kt` | Free Idle with exact disclosure and named date; paywall_shown once; entitled AlreadyEntitled without events; purchase success, processing state, single-flight, purchase_completed once with binding date; failure and retry; double tap; event ordering |
| `ui/FakeAnalytics.kt`, `ui/MainDispatcherRule.kt` | Shared test doubles and main dispatcher rule |

Manual physical device checks after build: install debug APK, launches 1 to 4 flow, named date text, purchase success, force-stop and reopen, rotation on each screen, process death through developer options or `adb shell am kill`, dark theme, 200 percent font scale, debug menu scenarios, airplane mode, and `adb logcat -s TiffinAnalytics`.

## 6. Implementation Slices

1. Gradle scaffold, manifest, resources, icon, placeholder app entry; verify `assembleDebug`.
2. Domain models, policies, repository contracts, use cases, and domain tests.
3. Kitchen asset (12 kitchens) plus data layer sources, parser, store, repositories, and data tests.
4. Analytics contract, Logcat implementation, and tests.
5. DI container and application wiring.
6. Theme, shared components, and previews.
7. Kitchen list screen, ViewModel, and tests.
8. Kitchen detail screen, ViewModel, and tests.
9. Paywall screen, ViewModel, and tests.
10. Startup ViewModel, navigation host, MainActivity wiring, and tests.
11. README, full `./gradlew testDebugUnitTest assembleDebug` verification, APK check, commits.

## 7. Verification Commands

```
./gradlew testDebugUnitTest
./gradlew assembleDebug
./gradlew lintDebug
```

`ANDROID_HOME` must point at an Android SDK with platform 37.1 and build-tools 36.0.0 or newer. The debug APK output is `app/build/outputs/apk/debug/app-debug.apk`.
