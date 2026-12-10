# Migration issue backlog

Issues raised by the owner decisions of 2026-12-10 (see `plan.md`, "Owner decisions"). Nothing is
published to a store, so iOS-side work is described as if it would ship. Each issue says what Android
needs for parity.

Format, kept stable so a script can turn each entry into a GitHub issue: one `## ISSUE-NN: Title`
heading, a `Labels:` line, then the body up to the next heading. None of these exist on GitHub yet.

## ISSUE-01: Tip jar on Android (deferred)

Labels: migration, android, deferred

The iOS app has a StoreKit 1 tip jar (`app/dime/Views/UnlockManager.swift`,
`app/dime/Utilities/SKProduct-LocalizedPrice.swift`). It is out of scope for the Android port for now.

To have parity on Android we would have to implement a tip jar with the Play Billing Library: create
in-app products in Play Console, pick their product ids, show localized prices, and handle cancelled and
pending purchases. The Billing dependency needs approval.

## ISSUE-02: Crash reporting with Sentry on Android (deferred)

Labels: migration, android, deferred, observability

iOS reports crashes to Sentry with event scrubbing and a 10% trace sample rate
(`app/dime/SentryBootstrap.swift`, `SENTRY.md`). The pure redaction rules are ported in plan task S11-T08.

To have parity on Android we would have to implement the Sentry Android SDK with the same scrubbing and
sample rate. We would also have to decide on the Sentry project and where the DSN and upload token live,
without committing either. The SDK dependency needs approval.

## ISSUE-03: iOS: Upcoming settings toggle shows off when the setting was never changed

Labels: migration, ios, bug

`SettingsUpcomingView.swift:64` reads `showUpcomingTransactions` with `bool(forKey:)`, which returns
`false` for a missing key. `LogView.swift:912` and `SettingsView.swift:129` default it to `true`. So the
toggle shows off while the Log shows upcoming transactions.

Fix on iOS: seed `showUpcomingTransactions = true` on first launch (next to the other defaults in
`ContentView.swift:138-165`), or read it with a `true` default.

To have parity on Android we would have to implement the `true` default in the settings store (plan task
S0-T10). Android does this from the start.

## ISSUE-04: iOS: Category duplicate check should ignore case

Labels: migration, ios, bug

Creating a category whose name differs from an existing one only by letter case is currently allowed
(`app/dime/Views/CategoryView.swift`). Owner decision: duplicate names are compared case-insensitively.

To have parity on Android we would have to implement case-insensitive comparison in the shared category
validation (plan task S1-T16). Android does this from the start.

## ISSUE-05: iOS: Colour picker removes the first colour when a lookup fails

Labels: migration, ios, bug

`CategoryView.swift:618` and `CategoryView.swift:1756` remove index 0 of the available colours when the
current colour is not found. The wrong colour disappears from the picker.

To have parity on Android we would have to implement colour allocation that removes only a colour that was
found (plan task S1-T17). Android does this from the start.

## ISSUE-06: iOS: One income colour instead of three

Labels: migration, ios, bug

Income categories use `IncomeGreen` in some places and the hex values `#76FBB0` and `#76FBB1` in others.

To have parity on Android we would have to implement a single income colour token (plan tasks S1-T17 and
S0-T12). The canonical value is picked in spec from `Assets.xcassets`.

## ISSUE-07: iOS: Default category icon is not one of the picker options

Labels: migration, ios, bug

The default `activeIcon` used when creating a category matches no option in the icon picker, so no option
is selected.

To have parity on Android we would have to implement a default icon that is one of the picker options
(plan task S1-T17).

## ISSUE-08: iOS: Budget deep link ignores the budget parameter

Labels: migration, ios, bug, deep-links

`app/ExpenditureWidget/BudgetWidget.swift:76` opens `dimeapp://budget?budget=<name>`, but the router in
`app/dime/Views/HomeView.swift:308` switches on the host only. Tapping a single-budget widget opens the
budget list instead of that budget.

To have parity on Android we would have to implement routing of `budget=<name>` to that budget's detail
(plan task S0-T13). Android does this from the start.

## ISSUE-09: Deep-link contract with query parameters (both platforms)

Labels: migration, ios, android, deep-links, needs-spec

Owner decision: deep links should take query parameters so agents and Maestro flows can drive the app
directly, for example opening a new expense with a prefilled amount, note and category. Today only the
hosts `newExpense`, `search`, `insights`, `budget` and `quickAdd` exist, and every parameter is ignored.

Next step: write `docs/specs/deep-links.md`. For each route it should define the parameters, their
types, validation and what happens with unknown or invalid values. The owner approves it (plan task
S11-T10).

On iOS this would mean extending the `HomeView` router to read the agreed parameters. To have parity on
Android we would have to implement the same contract in the navigation shell and its intent filters, with
instrumented tests for each route.

## ISSUE-10: iOS: Replace CloudKit sync with Firebase sync and sign-in

Labels: migration, ios, sync

Owner decision: cross-device sync moves from `NSPersistentCloudKitContainer` and iCloud key-value storage
to Firebase Auth and Firestore, run on the local Firebase Emulator Suite. Nothing is deployed or
published.

On iOS this would mean adding sign-in, switching persistence sync to the shared sync client, and migrating
existing CloudKit data and key-value settings without loss. That includes the iCloud currency adoption in
`ContentView.swift` and the recurring-generation gate that waits for iCloud. The Firebase iOS SDK needs
approval, and the `dime.entitlements` iCloud entries would change only with approval.

To have parity on Android we would have to implement the same sign-in and the shared sync client (plan
slice S12). Android has no CloudKit data to migrate.

## ISSUE-11: Receipt scanning for currencies without exactly 2 decimals

Labels: migration, ios, android, enhancement

Receipt amounts are rounded to 2 decimals (`app/dime/Data/ReceiptScanner.swift`). Owner decision: only
2-decimal currencies are supported for receipt scanning for now. The rest of the app already handles 0-
and 3-decimal currencies (`CurrencyDigits`).

If receipt scanning should support them later, on iOS this would mean rounding to the currency's own
digits. To have parity on Android we would have to implement the same rule in the shared receipt drafts
(plan task S10-T06).

## ISSUE-12: Lock-screen budget widget has no confirmed Android phone equivalent

Labels: migration, android, widgets, needs-research

iOS has a lock-screen budget widget (`app/ExpenditureWidget/LockBudgetWidget.swift`). Owner decision: all
widgets ship on Android. The other home-screen widgets map to Glance, and the Control Center control maps
to a Quick Settings tile. Lock-screen widgets on Android phones have not been verified against current
Android documentation.

To have parity on Android we would have to implement the closest supported surface. Possibilities are a
small home-screen Glance widget, or a lock-screen surface if current Android supports one on phones. Check
the official docs first and record the choice in the plan.
