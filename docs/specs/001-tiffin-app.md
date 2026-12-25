# Feature Specification: Tiffin daily tiffin ordering app

Feature: 001-tiffin-app
Status: Approved
Date: 2026-12-24
Author: Udhay Adithya
Scope: Task 1 of the Propel Spark Android Developer Intern take-home

## 1. Overview

Tiffin is an Android app for ordering a daily tiffin from home kitchens nearby. Free users browse kitchens. Trial and paid users get the weekly menu and delivery slots. The money model is a ₹1 trial purchase now, followed by the real plan activating automatically 24 hours later at ₹249 a month.

The app is fully offline. It ships a written local dataset of 12 kitchens, has no backend, and simulates the purchase locally while persisting the resulting entitlement on device.

### Why this exists

- It turns the assignment brief into testable product behavior before any implementation is designed.
- It proves the three required screens (list, detail, paywall) with real loading, empty, and error states.
- It models a trial-to-paid funnel honestly without a payment SDK while keeping the user's entitlement correct across rotation, process death, and force-stop.
- It defines the four analytics moments that explain the funnel from launch to purchase.

## 2. Goals

- **G1:** Browse 12 nearby home kitchens with name, cuisine, price per tiffin, veg or non-veg, and rating, backed by real loading, empty, and error states.
- **G2:** Open one kitchen and see its weekly menu and subscription status, with paid content gated for free users.
- **G3:** Explain the trial in words with an exact named date, take a simulated ₹1 purchase, persist it, and never show the paywall again once entitled.
- **G4:** Keep launch count, entitlement, navigation, and selections correct across rotation, process death, and force-stop.
- **G5:** Emit exactly four analytics events that tell the open, intent, paywall, and purchase story.
- **G6:** Deliver a polished, accessible, light and dark theme experience with a distinct warm home-kitchen identity.

## 3. Out of Scope (Non-Goals)

- **NG-01:** Real payments, Play Billing, card entry, or any payment SDK. The purchase is simulated locally.
- **NG-02:** Backend services, accounts, login, order placement, order history, or push notifications.
- **NG-03:** Category or diet filter chips, sorting, cart, multi-item orders, or checkout beyond the trial paywall. (Local text search by kitchen name, cuisine, or area is included.)
- **NG-04:** Network access of any kind, remote images, or network permission. The app works in airplane mode.
- **NG-05:** Map, location permission, or live distance calculation. Area and distance come from the bundled dataset.
- **NG-06:** Localization beyond English copy and INR formatting. Device locale and timezone affect only the named date formatting.
- **NG-07:** Tablet or foldable specific layouts, widgets, deep links, app shortcuts, and release build minification or signing.
- **NG-08:** Multiple user profiles or server-side entitlement reconciliation.

## 4. Actors, Terms, and State Model

### 4.1 Actors

- **User:** the single local user of the app. There are no accounts or roles.

### 4.2 Terms

| Term | Definition |
|---|---|
| Kitchen | A home kitchen in the bundled dataset with a weekly menu, price, cuisine, diet type, and rating. |
| Free | Entitlement before any successful purchase. Can browse list and detail basics; cannot see the weekly menu or delivery slots. |
| Trial | Entitlement from a successful ₹1 purchase until exactly 24 hours later. Has full access to weekly menu and delivery slots. |
| Paid | Entitlement after the trial converts automatically at 24 hours. Has full access and a ₹249 a month plan. |
| Entitled | Trial or Paid. Used where access rules are identical. |
| Launch | A cold start of the app process from the launcher with no restored task state. Defined precisely in 4.4. |
| Trial purchase moment | The instant the simulated purchase succeeds and its timestamp is persisted. |
| Named date | The exact weekday, date, time, and timezone 24 hours after a reference instant, shown in words on the paywall and plan status. |
| Weekly menu | Seven days, Monday to Sunday, each with 2 to 4 dishes for one kitchen. |
| Delivery slot | One of two daily windows offered to entitled users: Lunch (12:00 to 13:00) or Dinner (19:00 to 20:00). |
| Paywall trigger | The reason the paywall opened: `launch_gate` (third or later launch while not entitled) or `subscribe_tap` (Subscribe tapped while Free). |

### 4.3 Entitlement state machine

States:

- `Free`: no persisted trial start and no persisted plan activation.
- `Trial(startedAt, endsAt)`: persisted purchase timestamp, where `endsAt = startedAt + 24 hours` (86,400,000 milliseconds).
- `Paid(activatedAt)`: persisted conversion timestamp. Terminal state.

| From | Event or condition | To | Required side effects |
|---|---|---|---|
| None (first launch) | Launch count resolved | Free | Launch count becomes 1. |
| Free | Purchase persisted at instant `t` | Trial(startedAt = t, endsAt = t + 24 h) | Trial start stored before success is shown; paywall closes after confirmation; weekly menu and slots unlock; `purchase_completed` emitted once. |
| Free | Paywall dismissed | Free | Return to origin screen; no entitlement change. |
| Free | Purchase persistence fails | Free | Paywall shows error; no success; no `purchase_completed`. |
| Trial | Current time is before `endsAt` | Trial | None. |
| Trial | Current time is at or after `endsAt` | Paid(activatedAt persisted) | Conversion is stored so moving the device clock backward later cannot revert Paid to Trial. Plan status shows ₹249 a month active. |
| Trial or Paid | Subscribe or plan status tapped | No change | Paywall never opens. |
| Paid | Any condition | Paid | Terminal. Never converts back. |

Access rule: `Free` can browse the list and the basic detail. `Trial` and `Paid` can see the full weekly menu and choose a delivery slot.

### 4.4 Launch definition and counting

A launch is a cold start of the app process from the launcher or recents with no restored task state.

- **Counts as a new launch:** first open after install; reopening after force-stop; reopening after swiping the task away; opening after device reboot; opening after clearing app data.
- **Does not count as a new launch:** rotation or any configuration change; background to foreground resume; returning to the app from recents while the process is alive; system-initiated process death where Android restores the previous task and saved state.
- The launch count is stored durably, starts at 1 on first launch, and increases by exactly 1 per launch.
- The launch count and entitlement are resolved before the first screen is chosen. On a launch that must show the paywall, there is no flash of the list first. A neutral branded loading gate may appear while resolving; it always resolves.

### 4.5 Paywall trigger truth table

| Situation | Trigger | Paywall opens | Dismissible |
|---|---|---|---|
| Launch 1 while Free | None | No | Not applicable |
| Launch 2 while Free | None | No | Not applicable |
| Launch 3 or later while Free | `launch_gate` | Yes, automatically, with the list as origin | Yes, through Not now, close, or system back |
| Any launch while Free, Subscribe tapped on Detail | `subscribe_tap` | Yes, with Detail as origin | Yes, through close or system back |
| Any launch while Trial or Paid | None | No, never | Not applicable |

When the paywall is dismissed without purchase, the user returns to its origin screen and remains Free. A dismissed `launch_gate` paywall opens again on the next launch while the user stays Free.

## 5. Bundled Data

- **FR-DATA-01:** The app ships a local dataset of exactly 12 kitchens inside the app package. It makes no network request to load them.
- **FR-DATA-02:** Each kitchen contains: unique stable id, name, cuisine, price per tiffin as a whole number of rupees, diet type (`veg` or `non-veg`), rating from 0.0 to 5.0, area label, distance in kilometres with one decimal, a one or two sentence description, and a weekly menu with one entry for each day Monday through Sunday containing 2 to 4 dish names.
- **FR-DATA-03:** The 12 kitchens include both veg and non-veg options, realistic Indian home-kitchen names and cuisines, prices between ₹95 and ₹170, and ratings between 4.2 and 4.8.
- **FR-DATA-04:** Kitchens appear in the list in the order authored in the dataset. Order is stable across loads.
- **FR-DATA-05:** Area and distance are static dataset values. The app requests no location permission.
- **FR-DATA-06:** A dataset with zero kitchens is a valid Empty input. A missing, unreadable, malformed, or schema-invalid dataset is an Error input.

Acceptance criteria:

- **AC-DATA-01:** Loading the bundled dataset yields 12 kitchens, each with all fields in FR-DATA-02, seven menu days in order, and 2 to 4 dishes per day.
- **AC-DATA-02:** Both diet types are present and all prices and ratings fall inside the ranges in FR-DATA-03.
- **AC-DATA-03:** An empty dataset produces the Empty outcome, not Error or Content.
- **AC-DATA-04:** Malformed data or a missing dataset produces the Error outcome, not a crash and not partial Content.

## 6. Screen: Kitchens Near You (List)

### 6.1 Inputs and state transitions

Inputs: the bundled dataset and the user's tap on Retry or a kitchen card.

| Current state | Event | Next state |
|---|---|---|
| Loading | Valid dataset with 12 kitchens | Content(12 kitchens) |
| Loading | Valid dataset with zero kitchens | Empty |
| Loading | Dataset missing, unreadable, malformed, or schema-invalid | Error |
| Empty | Retry tapped | Loading |
| Error | Retry tapped | Loading |
| Content | Kitchen card tapped | Navigate to Detail(kitchenId) |
| Content | Retry or load events | No change |

Timing and termination:

- **FR-LIST-01:** Entering the list starts in Loading. Loading always resolves to Content, Empty, or Error and never stays as an endless spinner.
- **FR-LIST-02:** In normal mode, Loading is visible for a simulated latency of 400 milliseconds (allowed range 350 to 500 milliseconds) so the state is perceivable even though the data is local. Normal-mode time from Loading to Content stays under 1 second.
- **FR-LIST-03:** Rotation while on Content preserves Content and scroll position without flashing Loading. Process death restarts from Loading and resolves deterministically.

### 6.2 Display requirements

- **FR-LIST-04:** The screen has a top bar with the app name `Tiffin`, a heading or subtitle indicating nearby home kitchens, and a local search bar that filters loaded kitchens by name, cuisine, or area (showing a no-matches state with `Clear search` when nothing matches).
- **FR-LIST-05:** Each kitchen card shows name, cuisine, price formatted as `₹<price> / tiffin`, a veg or non-veg indicator that includes the words `Veg` or `Non-veg` plus a symbol and color, rating formatted to one decimal, area, and distance formatted as `<distance> km away`.
- **FR-LIST-06:** Veg and non-veg are never communicated by color alone.
- **FR-LIST-07:** Tapping anywhere on a card opens Detail for that kitchen. Cards are at least 48 dp tall and expose an accessible click label that includes the kitchen name.
- **FR-LIST-08:** Loading shows a progress indicator with text `Finding kitchens near you...`.
- **FR-LIST-09:** Empty shows the message `No kitchens are available right now.` and a `Retry` action. The message is not a spinner.
- **FR-LIST-10:** Error shows the message `We couldn't load kitchens.` and a `Retry` action. Raw exception text and stack traces never appear in the UI.
- **FR-LIST-11:** Retry is single-flight. Rapid repeated taps while Loading do not start overlapping loads or duplicate results.
- **FR-LIST-12:** Double tapping the same card opens only one Detail destination.

Acceptance criteria:

- **AC-LIST-01:** First entry shows Loading, then Content after the normal-mode latency, with exactly 12 kitchen cards in dataset order.
- **AC-LIST-02:** Every card shows all fields from FR-LIST-05 with the specified formatting; ratings show one decimal.
- **AC-LIST-03:** With a zero-kitchen dataset, Loading resolves to Empty with the exact message and Retry; Retry re-enters Loading and resolves again.
- **AC-LIST-04:** With a missing or malformed dataset, Loading resolves to Error with the exact message and Retry; Retry re-enters Loading.
- **AC-LIST-05:** A recovering dataset (error then valid on retry) moves Error -> Loading -> Content.
- **AC-LIST-06:** Tapping a card opens the matching kitchen Detail; system back returns to List with scroll position preserved.
- **AC-LIST-07:** Rotating on Content keeps Content and scroll position and does not show Loading.
- **AC-LIST-08:** Rapid Retry taps and rapid card taps produce one load and at most one Detail destination.

## 7. Screen: Kitchen Detail

### 7.1 Inputs and states

Input: kitchen id from the selected card or a restored route, plus the current entitlement and any saved slot for that kitchen.

States: Loading, Content(kitchen, entitlement, weekly menu view, slot selection), Error(kitchen not found).

| Current state | Event | Next state |
|---|---|---|
| Loading | Kitchen id exists | Content |
| Loading | Kitchen id does not exist | Error |
| Error | Back to kitchens | List |
| Content, Free | Subscribe tapped | Open Paywall with trigger `subscribe_tap` and origin Detail |
| Content, Trial or Paid | Delivery slot tapped | Same Content with that slot selected and persisted |
| Content, any entitlement | Paywall returns after success | Content re-evaluated as Trial or Paid, menu and slots unlocked |
| Content, any entitlement | Paywall dismissed | Same Content with entitlement unchanged |

### 7.2 Content requirements

- **FR-DETAIL-01:** Content shows name, cuisine, diet indicator, rating to one decimal, price as `₹<price> / tiffin`, area and distance, description, weekly menu section, delivery slot section, and the subscription area.
- **FR-DETAIL-02:** Free users see a locked weekly menu card that states the weekly menu is included with the Tiffin plan. No dish names are shown to Free users. The locked card is not selectable except through the Subscribe action.
- **FR-DETAIL-03:** Trial and Paid users see all seven days in order Monday to Sunday, each with its dishes. The current device weekday is highlighted with a `Today` label and distinct styling. Highlighting is not color-only.
- **FR-DETAIL-04:** Trial and Paid users see the delivery slot selector with exactly two options: `Lunch` with `12:00 to 13:00` and `Dinner` with `19:00 to 20:00`.
- **FR-DETAIL-05:** At most one slot is selected per kitchen. A new tap replaces the previous selection. The choice is saved durably per kitchen so it survives rotation, process death, force-stop, and reopening.
- **FR-DETAIL-06:** Free users do not see a selectable slot control. The delivery slot area is hidden or shown as a locked benefit.
- **FR-DETAIL-07:** While Free, the primary action is a `Subscribe` button with supporting text that mentions ₹1 today and ₹249 a month after 24 hours. Tapping it opens the paywall with trigger `subscribe_tap`.
- **FR-DETAIL-08:** While Trial, the subscription area shows a status card reading `₹1 trial active` and `₹249/month starts on <named date>` where the named date is computed from the persisted trial start. No action in this area opens the paywall, and no Subscribe button is shown.
- **FR-DETAIL-09:** While Paid, the subscription area shows `Tiffin plan active` and `₹249/month`. No action in this area opens the paywall.
- **FR-DETAIL-10:** An unknown kitchen id shows Error with `This kitchen is no longer available.` and a `Back to kitchens` action. It does not crash and does not emit `kitchen_detail_viewed`.
- **FR-DETAIL-11:** System back and top bar back return to List with List state and scroll preserved.
- **FR-DETAIL-12:** Rotation on Content preserves the kitchen, scroll position, slot selection, and entitlement state without a Loading flash. Process death restores the same kitchen route, reloads it from the dataset, and restores the saved slot and entitlement.

Acceptance criteria:

- **AC-DETAIL-01:** Opening a kitchen shows every field in FR-DETAIL-01 and the matching name, price, cuisine, diet, and rating from the dataset.
- **AC-DETAIL-02:** As Free, the weekly menu shows the locked card with no dish names, and the Subscribe action is visible.
- **AC-DETAIL-03:** As Trial or Paid, all seven days appear in order, today is labeled `Today`, and all dishes for each day are visible.
- **AC-DETAIL-04:** As Trial or Paid, both slot options appear; tapping Lunch selects Lunch; tapping Dinner moves the selection to Dinner and clears Lunch.
- **AC-DETAIL-05:** Selected slot persists per kitchen across rotation, process death, force-stop, and reopening, and a different kitchen keeps its own selection.
- **AC-DETAIL-06:** As Free, no selectable slot control exists.
- **AC-DETAIL-07:** Tapping Subscribe as Free opens Paywall with trigger `subscribe_tap`; dismissing returns to Detail still Free.
- **AC-DETAIL-08:** Completing purchase from Detail returns to Detail with menu and slots unlocked and no Subscribe button.
- **AC-DETAIL-09:** Trial status shows the named date equal to persisted trial start plus 24 hours; Paid status shows the ₹249 a month active text.
- **AC-DETAIL-10:** Unknown kitchen id shows the error state with Back to kitchens; Back returns to List.
- **AC-DETAIL-11:** Rotation preserves scroll and selection without Loading; process death restores the same kitchen route.

## 8. Screen: Paywall and Purchase

### 8.1 Opening, origin, and dismissal

- **FR-PAYWALL-01:** The paywall opens only for triggers in 4.5: `launch_gate` on launches 3 and later while Free, and `subscribe_tap` on Subscribe while Free.
- **FR-PAYWALL-02:** Origin is List for `launch_gate` and Detail for `subscribe_tap`. Dismissing or finishing purchase returns to the origin screen.
- **FR-PAYWALL-03:** In Idle, the first attempt to leave via close, `Not now`, or system back opens a fully expanded, dismissible exit-intent offer bottom sheet (`Exclusive offer`, `Flat ₹248 off`, 3-minute countdown, `Claim now`, and `I don't want it`). Selecting `I don't want it`, or dismissing via close, `Not now`, or back after the sheet has been shown once, returns to origin. During Processing, back and close are ignored. During Success, close, `Continue`, and system back all return to origin.
- **FR-PAYWALL-04:** Trial and Paid users never see the paywall automatically, never open it from Subscribe or plan status, and are redirected away if a restored route or back stack would otherwise show it.

### 8.2 Disclosure and named date

- **FR-PAYWALL-05:** Before purchase, the paywall shows the disclosure sentence in words, with the rupee amounts and the named date: `₹1 is charged now. ₹249 will be charged automatically on <named date>, 24 hours from now, then every month until you cancel.`
- **FR-PAYWALL-06:** The pre-purchase named date is 24 hours after the reference instant when the paywall becomes visible. The reference instant is captured when the paywall opens, kept stable across rotation, and refreshed when the paywall becomes visible again or after a failed purchase returns to Idle. No purchase can occur without this sentence being visible.
- **FR-PAYWALL-07:** After a successful purchase, the binding named date is exactly 24 hours after the persisted trial start. It appears in the success state and later in Trial status. It never shifts on rotation, process death, force-stop, timezone change, or locale change.
- **FR-PAYWALL-08:** The named date is formatted with weekday, day of month, full or abbreviated month name, year, hour and minute with AM or PM, and timezone abbreviation, in the device timezone and locale. With timezone Asia/Kolkata and locale en-IN, the format is `EEE, d MMM yyyy 'at' h:mm a z`, for example `Fri, 25 Dec 2026 at 9:45 PM IST` for a paywall opened at 9:45 PM on 24 December 2026.
- **FR-PAYWALL-09:** The paywall also lists the plan benefits in words: full weekly menu, lunch or dinner delivery slot choice, and cancellation before the plan starts. The amounts `₹1` and `₹249` and the billing cadence `a month` are shown outside the disclosure sentence as well.

### 8.3 Purchase flow

Paywall purchase states: Idle -> Processing -> Success, with Processing -> Error on persistence failure, and Error -> Idle on retry.

| State | User sees | Allowed actions | Persistence |
|---|---|---|---|
| Idle | Disclosure, plan summary, enabled primary action `Start my ₹1 trial`, dismiss actions | Start trial, dismiss | None |
| Processing | Primary action disabled with progress and text `Starting your trial...` | None; back and dismiss ignored | None yet |
| Success | `You're in!` and the binding named date, plus `Continue` | Continue, close, back | Trial start was persisted before entering Success |
| Error | `Could not start your trial. Nothing was charged. Try again.` and a retry action | Retry, dismiss | Nothing persisted; entitlement remains Free |

- **FR-PAYWALL-10:** Tapping `Start my ₹1 trial` enters Processing and starts exactly one purchase attempt. Repeated taps while Processing have no effect.
- **FR-PAYWALL-11:** On successful purchase at instant `t`, the trial start timestamp `t` is persisted atomically before Success is shown. Entitlement becomes Trial(t, t + 24 h) only after persistence succeeds.
- **FR-PAYWALL-12:** If persistence fails, the paywall shows Error, entitlement stays Free, `purchase_completed` is not emitted, and retry returns to Idle with a refreshed pre-purchase named date.
- **FR-PAYWALL-13:** On Success, `purchase_completed` is emitted once with the persisted named date. Returning to origin shows unlocked content immediately.
- **FR-PAYWALL-14:** If the app is force-stopped or the process dies during Processing before persistence, reopening shows no Success and no entitlement change. Attempting again is allowed. If persistence completed before death, entitlement is Trial and the paywall is not shown again.
- **FR-PAYWALL-15:** Rotation during Idle preserves the captured reference instant and wording. Rotation during Processing keeps Processing and does not duplicate the attempt. Rotation during Success preserves Success.

Acceptance criteria:

- **AC-PAYWALL-01:** The paywall contains the exact disclosure from FR-PAYWALL-05 with format `₹1 is charged now. ₹249 will be charged automatically on <named date>, 24 hours from now, then every month until you cancel.`
- **AC-PAYWALL-02:** With a fixed clock at 2026-12-24 21:45 Asia/Kolkata and locale en-IN, the named date is `Fri, 25 Dec 2026 at 9:45 PM IST`.
- **AC-PAYWALL-03:** The pre-purchase named date equals paywall open time plus exactly 24 hours (86,400,000 milliseconds), including across month and year boundaries.
- **AC-PAYWALL-04:** Rotating in Idle keeps the same named date; closing and reopening the paywall recomputes from the new open time.
- **AC-PAYWALL-05:** Tapping the primary action once moves Idle -> Processing -> Success; double tapping does not create two purchases or two `purchase_completed` events.
- **AC-PAYWALL-06:** After Success, the persisted trial start equals the purchase moment, and the binding named date equals that instant plus 24 hours.
- **AC-PAYWALL-07:** A forced persistence failure shows the exact Error message, keeps entitlement Free, emits no `purchase_completed`, and retry after the store recovers succeeds.
- **AC-PAYWALL-08:** Dismissing in Idle from `launch_gate` returns to List and stays Free; dismissing from `subscribe_tap` returns to Detail and stays Free.
- **AC-PAYWALL-09:** Trial or Paid users see no paywall on any launch, and Subscribe or plan status never opens it.
- **AC-PAYWALL-10:** Back or close during Processing is ignored; back during Success closes to origin.
- **AC-PAYWALL-11:** Rotation in Idle, Processing, and Success keeps the same state; process death during Processing before persistence yields no entitlement change; after persistence yields Trial with paywall suppressed.

## 9. Persistence, Rotation, and Process Death

### 9.1 Durable state

Persisted locally on device and preserved across rotation, process death, force-stop, reboot, and app update:

- Launch count.
- Trial start timestamp.
- Paid activation timestamp.
- Selected delivery slot per kitchen.

### 9.2 Lifecycle matrix

| State | Rotation | System process death with task restored | Force-stop, then reopen |
|---|---|---|---|
| Current screen | Same screen and inputs | Same back stack and screen restored | Starts at List, or Paywall on top of List when launch 3 or later and Free |
| List | Content and scroll preserved, no Loading flash | Reloads Loading -> Content or the deterministic error for current data; scroll restored | Fresh Loading -> Content; scroll at top |
| Detail | Same kitchen, scroll, slot, entitlement | Same kitchen route restored; reloads from dataset; slot and entitlement restored | Not restored; starts at List |
| Paywall Idle | Same trigger, origin, and captured named date | Paywall restored for the same trigger and origin; pre-purchase date recomputed from restore time | Not restored; `launch_gate` applies if Free and launch 3 or later |
| Paywall Processing | Keeps Processing; one attempt | Not persisted -> Idle, nothing charged; if persisted before death -> Trial and paywall suppressed | Not restored; nothing charged if not persisted |
| Paywall Success | Keeps Success | Restores as entitled; paywall not shown | Entitled; paywall never shown |
| Entitlement | Unchanged | Restored from durable state | Restored from durable state |
| Launch count | Unchanged | Unchanged, no increment | Incremented by 1 |
| Selected slot | Preserved and persisted | Restored from durable state | Restored from durable state |
| Analytics events | None re-emitted for rotation | No `app_opened` because this is not a new launch; restored screens emit only for a fresh display, never for restoration itself | `app_opened` fires once for the new launch |

Process death with task restoration does not fire `app_opened`; only a cold launch does. `kitchen_detail_viewed` and `paywall_shown` fire again only for a fresh display after restoration, never for rotation or restoration alone.

Acceptance criteria:

- **AC-PERSIST-01:** After three separate launches, launch count equals 3; rotation and background resume between launches do not change it.
- **AC-PERSIST-02:** Process death with task restoration on a launch does not increment launch count.
- **AC-PERSIST-03:** Force-stop and reopen increments launch count by exactly 1 and keeps trial start, paid activation, and saved slots.
- **AC-PERSIST-04:** After purchase, force-stop and reopen never shows the paywall and Detail shows Trial or Paid status with the same named date.
- **AC-PERSIST-05:** Rotating on List Content, Detail Content, and Paywall Idle, Processing, and Success keeps state and does not duplicate analytics events.
- **AC-PERSIST-06:** Process death on Detail with a selected slot restores the same kitchen and slot.
- **AC-PERSIST-07:** Process death during Paywall Processing before persistence leaves the user Free on restore; after persistence the user is Trial and the paywall is not shown.
- **AC-PERSIST-08:** Force-stop immediately after Paywall Success preserves Trial entitlement and the exact binding named date.

## 10. Analytics

- **FR-ANALYTICS-01:** The app ships an `Analytics.kt` containing exactly one interface named `Analytics` with a single tracking function, a sealed class hierarchy of events, and a Logcat implementation. No other analytics interface exists.
- **FR-ANALYTICS-02:** Exactly four event types exist, one for each moment below.
- **FR-ANALYTICS-03:** Events are emitted from screen state holders at the documented moments, never from composables, so recomposition and rotation never duplicate them.
- **FR-ANALYTICS-04:** The Logcat implementation writes each event as one readable log line under tag `TiffinAnalytics` with event name and all parameters. It collects no personal data, writes no files, and makes no network call.
- **FR-ANALYTICS-05:** An analytics failure is swallowed and never changes user-facing behavior.

| Event | Moment (exactly once per occurrence) | Parameters |
|---|---|---|
| `app_opened` | Each cold launch, after launch count and entitlement are resolved. Never on rotation, resume, or process-death restore. | `launchNumber` (1, 2, 3, ...), `entitlement` (`free`, `trial`, `paid`) |
| `kitchen_detail_viewed` | A valid kitchen Detail enters Content. Returning to List and opening again is a new occurrence. | `kitchenId`, `entitlement` |
| `paywall_shown` | The paywall becomes visible for a new trigger occurrence. Not repeated on rotation or when returning from background. | `trigger` (`launch_gate` or `subscribe_tap`), `trialEndsOn` (ISO-8601 instant for the pre-purchase named date, or for an already persisted trial the binding named date) |
| `purchase_completed` | Once per successful, persisted purchase, before or at the transition to Success. | `trigger`, `kitchenId` (present for `subscribe_tap`, absent for `launch_gate`), `trialEndsOn` (ISO-8601 instant equal to persisted trial start plus 24 hours) |

Acceptance criteria:

- **AC-ANALYTICS-01:** A fresh launch emits `app_opened` once with `launchNumber=1` and `entitlement=free`.
- **AC-ANALYTICS-02:** Opening a valid kitchen emits `kitchen_detail_viewed` once; rotating does not emit it again; reopening after back emits a new one.
- **AC-ANALYTICS-03:** An unknown kitchen id emits no `kitchen_detail_viewed`.
- **AC-ANALYTICS-04:** Paywall on launch 3 emits `paywall_shown` once with `trigger=launch_gate`; rotating does not emit it again.
- **AC-ANALYTICS-05:** Subscribe tap emits `paywall_shown` once with `trigger=subscribe_tap` and the kitchen id context on the purchase event.
- **AC-ANALYTICS-06:** Successful purchase emits `purchase_completed` once after persistence with the binding `trialEndsOn`; failed persistence emits none.
- **AC-ANALYTICS-07:** A full happy path from fresh install to purchase emits exactly: `app_opened`, `kitchen_detail_viewed`, `paywall_shown`, `purchase_completed`, in that order, with no duplicates.
- **AC-ANALYTICS-08:** Logcat output under `TiffinAnalytics` shows the event name and every parameter for each emitted event.
- **AC-ANALYTICS-09:** Trial and Paid launches emit `app_opened` with their entitlement and never emit `paywall_shown`.

## 11. Errors, Edge Cases, and Concurrency

### 11.1 Error mapping

| Condition | Detection point | User-facing outcome | Recovery |
|---|---|---|---|
| Dataset file missing or unreadable | List load | List Error: `We couldn't load kitchens.` | Retry reloads. |
| Dataset malformed or schema-invalid | List load | List Error: `We couldn't load kitchens.` | Retry reloads. |
| Dataset contains zero kitchens | List load | List Empty: `No kitchens are available right now.` | Retry reloads. |
| Kitchen id not found | Detail load | Detail Error: `This kitchen is no longer available.` | `Back to kitchens` returns to List. |
| Durable state read failure | App start | No crash; app opens as fresh Free with launch count 1 | Next launch retries storage. |
| Purchase write failure | Paywall purchase | Paywall Error: `Could not start your trial. Nothing was charged. Try again.` Entitlement stays Free. | Retry returns to Idle with refreshed named date. |
| Analytics failure | Any event | No visible change | Ignored. |

### 11.2 Edge cases and concurrency conflicts

- **EC-01 Launch boundaries:** Launches 1 and 2 show no auto paywall. Launch 3 while Free auto-opens `launch_gate`. Launch 4 while Free auto-opens again. Launch 4 while Trial or Paid shows no paywall.
- **EC-02 Rotation on launch-gate paywall:** Rotating does not increment launch count and does not emit a second `paywall_shown`.
- **EC-03 Force-stop with paywall open:** Force-stop on launch 3 while paywall is open, then reopen, counts as launch 4 and opens the paywall again while Free.
- **EC-04 24-hour boundary:** Trial at `endsAt - 1 ms` stays Trial. At exactly `endsAt` and at `endsAt + 1 ms` it is Paid. Conversion is evaluated on app foreground entry and while the app stays open, reflecting within 60 seconds of the boundary without a restart.
- **EC-05 Clock moved forward:** Moving the device clock past `endsAt` converts Trial to Paid on the next evaluation.
- **EC-06 Clock moved backward after Paid:** Paid stays Paid; it never reverts to Trial.
- **EC-07 Timezone or locale change:** The binding instant does not change. Displayed zone and month names follow the device setting at display time. The 24-hour duration is always 86,400,000 milliseconds, not clock time next day.
- **EC-08 Double tap on Subscribe:** Only one paywall destination is pushed.
- **EC-09 Double tap on purchase action:** One Processing attempt, one persisted trial start, one `purchase_completed`.
- **EC-10 Rapid Retry taps:** One reload in flight; stale results from earlier attempts are ignored.
- **EC-11 Paywall date across midnight and month boundaries:** Adding 24 hours to the reference instant gives the exact next day time, including 28 February, leap years, month ends, and year ends.
- **EC-12 Process death in Idle paywall:** Paywall restores with same trigger and origin and recomputes the pre-purchase named date. No `app_opened` event.
- **EC-13 Process death in Processing:** Before persistence, restores Free with no charge; after persistence, restores entitled with paywall suppressed.
- **EC-14 Back during Processing:** Ignored. Back during Success closes to origin.
- **EC-15 Detail opened for unknown id after restore:** Shows Detail Error, never crashes.
- **EC-16 Storage contains trial start but no activation and time is past `endsAt`:** Entitlement resolves directly to Paid and persists activation.
- **EC-17 Airplane mode:** Every screen and flow behaves identically; no network request is attempted and no permission dialog appears.
- **EC-18 Paywall dismissal from Detail:** Returns to Detail still Free; menu stays locked; Subscribe still opens the paywall.
- **EC-19 Trial purchase from launch gate:** Origin is List; Success returns to List; List is not affected by entitlement except no future auto paywall.
- **EC-20 Slot taps in quick succession:** Last selected slot wins and is the persisted value; no mixed slot state.
- **EC-21 Dataset changes between launches:** Previously saved kitchen ids not in the new dataset show Detail Error; list reflects new dataset.
- **EC-22 Process death on List Error:** Restores List, reloads from Loading, and reproduces Error or Content based on current dataset.
- **EC-23 Rapid navigation back and forward:** No duplicate screens, no duplicate analytics, no lost scroll.
- **EC-24 Multiple kitchens with the same slot:** Slot selection is stored per kitchen id, so kitchens never overwrite each other.
- **EC-25 Device font scale 200 percent:** Paywall disclosure remains fully readable through scrolling and no primary action is clipped.

Acceptance criteria:

- **AC-EDGE-01:** Launch counts 1, 2, 3, and 4 produce the paywall behavior in EC-01 for Free, Trial, and Paid states.
- **AC-EDGE-02:** Time tests at `endsAt - 1 ms`, `endsAt`, and `endsAt + 1 ms` produce Trial, Paid, and Paid, and Paid never reverts when the clock moves back.
- **AC-EDGE-03:** Double tapping Subscribe, purchase, and Retry creates at most one destination, one purchase, and one reload respectively.
- **AC-EDGE-04:** Named date additions across month end, year end, and 29 February are exact to the millisecond.
- **AC-EDGE-05:** Process death in Idle, Processing, and Success produces the outcomes in EC-12 and EC-13.
- **AC-EDGE-06:** Every error row in 11.1 has a matching test or manual check with the exact user-facing text.

## 12. Non-Functional Requirements

- **NFR-01 Platform:** Single-module Kotlin Jetpack Compose Android app, minSdk 24, installable debug APK, app label `Tiffin`.
- **NFR-02 Offline:** Zero network calls. No INTERNET permission. Works fully in airplane mode.
- **NFR-03 Responsiveness:** No main-thread blocking work, no ANR, no endless spinner. Normal-mode list load resolves under 1 second. Navigation and paywall date computation respond immediately.
- **NFR-04 Accessibility:** Touch targets at least 48 dp. Icons have content descriptions or are decorative with semantics merged into a labeled parent. Text contrast meets WCAG AA in light and dark themes. Diet indicators use text, symbol, and color. Loading, empty, and error states have text. Paywall disclosure is a single readable text block. Layout tolerates font scale up to 200 percent without clipping critical content.
- **NFR-05 Theme and system bars:** Light and dark themes with the same warm home-kitchen identity. Edge-to-edge layout with readable system bar icon contrast and scrim protection behind controls.
- **NFR-06 Robustness:** No crash for bad dataset, unknown kitchen id, storage read or write failure, double taps, rotation, process death, or force-stop.
- **NFR-07 Privacy:** No personal data is collected. Analytics stays in Logcat. No secrets or keys are present in the app.
- **NFR-08 Visual quality:** Three distinct screens with a clean consumer food-delivery layout: a crimson hero header with soft bottom corners, calm neutral surfaces, white photo-forward cards with locally bundled WebP food photography, default system typography with clear weight hierarchy, hairline borders, and green/red semantic accents. Loading, empty, error, locked, trial, and paid states are visually distinct.
- **NFR-09 Verification aids:** Debug builds expose the tools in Section 13; release behavior never exposes them.

Acceptance criteria:

- **AC-NFR-01:** Manifest declares no INTERNET permission; airplane-mode run passes the full happy path.
- **AC-NFR-02:** Content descriptions and semantics exist for cards, icons, diet badges, rating, slot options, paywall disclosure, and state messages.
- **AC-NFR-03:** At 200 percent font scale, the paywall disclosure is fully visible by scrolling and the primary action remains reachable.
- **AC-NFR-04:** Light and dark themes both render all three screens with readable contrast.

## 13. Developer Verification Aids (Debug Builds Only)

- **FR-DEBUG-01:** Debug builds show an overflow menu on List with a load scenario selector: `Normal`, `Slow (2 s)`, `Empty`, and `Error`. The selected scenario applies to the next and subsequent local loads until changed back to Normal.
- **FR-DEBUG-02:** The same menu has `Reset onboarding (debug)`, which clears launch count, trial start, paid activation, and saved slots so the next launch behaves like a first launch while Free.
- **FR-DEBUG-03:** None of these controls, labels, or behaviors exist in release builds.
- **FR-DEBUG-04:** Debug scenario changes and resets emit no analytics events.

Acceptance criteria:

- **AC-DEBUG-01:** Choosing Empty makes the next List load resolve to Empty; choosing Error resolves to Error; Slow shows Loading for about 2 seconds; Normal restores normal behavior.
- **AC-DEBUG-02:** Reset onboarding returns the next launch to launch count 1, Free, with no selected slots.
- **AC-DEBUG-03:** With debug helpers disabled, no overflow menu or debug strings appear on List.

## 14. Task 1 Completion Checklist

Task 1 is complete when every acceptance criterion above is implemented and either covered by a passing unit test or verified manually on a physical device, `./gradlew testDebugUnitTest` and `./gradlew assembleDebug` both pass, and the README carries the cut list and build steps.
