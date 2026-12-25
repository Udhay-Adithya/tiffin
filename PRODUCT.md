# Product

<!-- impeccable:product-schema 1 -->

## Platform

android

## Users

People ordering a daily tiffin from home kitchens nearby. They are deciding quickly between a small set of kitchens, often on a phone, and want to know what a kitchen cooks, what it costs, and whether it fits their diet before subscribing.

## Product Purpose

Tiffin lets a user browse 12 nearby home kitchens, inspect one kitchen, and start a ₹1 trial that unlocks the weekly menu and a lunch or dinner delivery slot. Twenty-four hours after purchase the plan becomes ₹249 a month. Success means a reviewer can install the debug APK, understand the offer in seconds, complete the trial, and find their entitlement intact after rotation, process death, and force-stop.

## Positioning

A small, honest, offline-first tiffin subscription flow: every kitchen has a real weekly menu, veg and non-veg choices sit side by side, and the trial price is stated in plain words with a named billing date instead of hidden terms.

## Operating Context

- Practice Android app for the Propel Spark android developer intern take-home.
- No backend, accounts, network calls, or payment SDK. The 12-kitchen catalog is bundled in the APK and the trial purchase is simulated locally.
- Evaluated on a physical Android device (minSdk 24) through a debug APK, unit tests, and a short screen recording.
- Money model: ₹1 charged now, then ₹249 a month automatically 24 hours later.

## Capabilities and Constraints

- Three screens: kitchen list, kitchen detail, paywall.
- Free users browse list and detail basics. Trial and paid users see the weekly menu and choose a delivery slot.
- Paywall opens on the third and later cold launches while free and on any Subscribe tap while free. It never opens once the user is on the trial or plan.
- List loading takes about 400 ms in normal mode so the loading state is visible. Empty and error states have explicit retry actions.
- Durable state lives in DataStore: launch count, trial start, paid activation, and the selected slot per kitchen.
- Single Gradle module, Kotlin and Jetpack Compose, default system font, no remote images, no INTERNET permission.
- Task 1 scope plus local client-side search by name, cuisine, or area. Real payments, backend, filter chips, sorting, and cart are cut.

## Brand Commitments

- Use the default system font.
- Keep the app fully offline with locally bundled WebP food photography instead of remote network images.
- The interface should feel like a clean, simple consumer food-delivery app: appetizing, calm to scan, and clearly crafted rather than generic or cluttered.

## Evidence on Hand

- `app/src/main/assets/kitchens.json`: 12 authored kitchens with cuisines, prices, ratings, areas, distances, descriptions, and seven-day menus.
- `docs/specs/001-tiffin-app.md`: approved feature specification and acceptance criteria.
- `README.md`: cut list, build steps, and device test checklist.

## Product Principles

1. Say the price plainly, including the date the ₹249 plan starts.
2. Browse first, lock only what the plan actually buys.
3. Every state names what happened and how to recover.
4. Device truth wins: rotation, process death, and force-stop never lose entitlement.
5. Keep the surface calm enough to scan twelve kitchens quickly.

## Accessibility & Inclusion

- Touch targets at least 48 dp, visible text labels for every state, content descriptions for cards and controls, and veg or non-veg communicated by text, symbol, and colour.
- Body and label text meets WCAG AA contrast in light and dark themes.
- Layouts tolerate 200 percent font scale without clipping the paywall disclosure or primary actions.
