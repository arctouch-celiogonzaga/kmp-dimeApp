# Dime Phase 1 inventory

Recovered from the Phase 1 review message (2026-12-10) with its original IDs, then corrected and extended after
an independent review compared it with a second inventory (`phase1-inventory.html`, "Plan B"). Corrections are
marked **Corrected (review)**; additions are in the sections after the tests table. Owner decisions taken after
Phase 1 are in `plan.md` ("Owner decisions") and are not repeated here. Line numbers are approximate.

Line numbers are approximate. `[ASSUMPTION]` marks an assumption and `[UNKNOWN]` marks something unknown.

### 1. Screens and navigation

| ID | Screen | What it does | Evidence |
|---|---|---|---|
| SCR-01 | App entry and store-failure screen | Creates the singletons. If the database won't open, shows a blocking screen with Retry and Contact Support instead of crashing. | `dimeApp.swift:10-147` |
| SCR-02 | App lock window | The lock screen sits in a separate window above everything, including sheets and the app-switcher snapshot. | `SceneDelegate.swift:75-115`, `HomeView.swift:449-492` (`AppLockView`) |
| SCR-03 | Tab shell | Four tabs: Log, Insights, Budget, Settings. On iOS 27.1+ it uses the system `Tab` API, with an "Add" tab in the vertical-bar ("Duo") layout. Otherwise a custom tab bar with a "+" button; long-pressing "+" offers Scan Receipt or Log Expense. | `HomeView.swift:95-176`, `CustomTabBar.swift:12-152` |
| SCR-04 | Deep-link router | `dimeapp://` with `newExpense`, `search`, `insights`, `budget`, `quickAdd`. Links that arrive while locked are replayed after unlock. **Query parameters are ignored**, so `budget?budget=X` just opens the Budget tab. **Corrected (review):** `quickAdd` only switches to the Settings tab (`HomeView.swift:318`); it does not open Quick Add or any template. | `HomeView.swift:307-323, 400-411`, `Info.plist:5-17` |
| SCR-05 | Home-screen quick actions | "Search Entries" and "Add Expense", handled both at cold start and while running. | `Info.plist:25-43`, `SceneDelegate.swift:35,117` |
| SCR-06 | Onboarding | Intro page, then categories, then accounts. Can also import data from another app. | `WelcomeSheetView.swift`, `CategoryView.swift` (`.welcome` mode), `AccountsView.swift` (`.welcome` mode) |
| SCR-07 | What's New and the one-time Accounts intro | Hard-coded release notes (3.0, 3.0.1). The Accounts intro takes priority and the notes wait until the next launch. | `UpdateSheet.swift:22-196`, `ContentView.swift:291-318`, `AccountsView.swift:334-365` |
| SCR-08 | Log | Summary card, filters, search (also by pulling down), upcoming items, transactions grouped by day, rows, swipe to delete, Save as Photo. Refreshes on day or time-zone change. | `LogView.swift` (all), `PullToSearch.swift`, `LogView.swift:729` |
| SCR-09 | Add/edit transaction (also edits Quick Add templates) | Expense, Income or Transfer; repeat menu; number pad with calculator; currency, category, account and date pickers; note suggestions. Swipe-down is blocked while there is unsaved input. | `TransactionView.swift`, `Components/Transactions/*` |
| SCR-10 | Receipt camera and scan rows | Custom camera with torch, photo library picker, review step. Scan progress rows appear in the Log. | `ReceiptCameraView.swift`, `ReceiptScanRow.swift`, `HomeView.swift:185-305` |
| SCR-11 | Budgets tab and budget detail | Overall budget card and category tiles. Detail sheet with ring, rollover, breakdown, chart, transactions, and stepping back through past periods. | `BudgetView.swift:14-806` |
| SCR-12 | New/edit budget | A tappable sentence: "Spend at most [amount] on [category] from [accounts] every [period] starting [start] with [rollover]". | `NewBudgetView.swift:35-1626` |
| SCR-13 | Categories | List, suggested categories, new/edit/delete sheets, colour picker, emoji field. | `CategoryView.swift` |
| SCR-14 | Insights | Dashboard cards plus a detail sheet with its own back stack (9 routes), time-frame and account pickers. | `InsightsView.swift:13-2760` |
| SCR-15 | Accounts | One list shown in 4 modes (settings, onboarding, one-time intro, picker), an editor with an icon "keyboard", and an account picker sheet. | `AccountsView.swift` |
| SCR-16 | CSV import wizard | Start, columns, categories, accounts (if needed), review, finished. | `ImportDataView.swift` |
| SCR-17 | Settings and its sub-pages | General, Appearance, Data, Others; version footer. **Corrected (review):** `Settings Subviews/` holds 15 screens (AppIcon, Appearance, Authentication, Backups, Cloud, Currency, Erase, ExchangeRates, FeatureLab, Haptics, Notification, NumberEntry, QuickAdd, Upcoming, WeekStart) plus `ExportPeriodSheet` and the `SettingsSubviewModifier` helper, not 17 sub-pages. | `Settings/SettingsView.swift`, `Settings Subviews/*` |
| SCR-18 | Tip jar | Three tips (Coffee, Taco, Pizza) with confetti on purchase. | `SettingsView.swift:615-790` |

How the screens connect:

```
dimeApp ─ StoreLoadFailedView | ContentView
ContentView ─ cover: WelcomeSheetView → CategoryView(.welcome) → AccountsView(.welcome)
            ─ sheets: AccountsIntro | WhatsNew | restore-suggestion alert
            └ HomeView: Log | Insights | Budget | Settings  (+ CustomTabBar or iOS 27.1 Add tab)
                ├ sheet TransactionView (new/edit/template) → Category/Account/Currency/Date/CustomRecurring sheets
                ├ overlay ReceiptCameraView
                ├ Log → search, filter popover, day context menu, row edit/delete
                ├ Insights → InsightsDetailSheet [bucket, categoryBucket, category, allCategories,
                │            account, allAccounts, largest, cashFlow, recurring] → TransactionView
                ├ Budget → BudgetDetailSheet → BrandNewBudgetView, DeleteBudgetAlert
                └ Settings → sub-pages, CategoryView, AccountsView, ImportDataView, ExportPeriodSheet, TipJar
AppLockView: separate window above everything
Entry points: dimeapp:// links, quick actions, widgets, Control Center control, App Intents
```

### 2. Features and user flows

| ID | Flow | Screens | Services it uses |
|---|---|---|---|
| FL-01 | Onboarding and first-launch defaults | SCR-06 | `ContentView.swift:138-165` seeds settings on first launch: week start 1, haptics 1, number-entry type 2, show cents, and others. |
| FL-02 | Add, edit and delete an expense or income | SCR-09, SCR-08 | `TransactionView.submit():1149-1401`, `DataController.newTransaction/insertTransaction/deleteTransaction` |
| FL-03 | Transfers between accounts | SCR-09 | `saveTransfer`, `endTransfer` (`DataController.swift:1648-1873`), `TransferPredicate` (`Accounts.swift:344-432`) |
| FL-04 | Recurring transactions: create, generate, stop | SCR-09, SCR-08 | `updateRecurringTransaction(s)` (`DataController.swift:1327-1435`), `RecurringGenerationGate` |
| FL-05 | Upcoming transactions | SCR-08, Settings > Upcoming | `FutureListView` (`LogView.swift:1101-1218`) |
| FL-06 | Search by text, amount, currency or date phrase | SCR-08 | `FilteredSearchView` (`LogView.swift:763-834`), `TransactionSearchQuery`, `TransactionAmountSearch` |
| FL-07 | Log filters and summary card with line graph | SCR-08 | `LogInsightsView`, `loadLogInsightsSummary`, `lineGraph*` |
| FL-08 | Save a day as an image | SCR-08 | `SingleTransactionPhotoView.swift`, `UIImageWriteToSavedPhotosAlbum` |
| FL-09 | Budgets: create, edit, delete, rollover, account scope, detail | SCR-11, SCR-12 | `BudgetModel.swift`, `Helper.swift:196-387`, `budgetLeftover` |
| FL-10 | Categories: create, edit, reorder, delete (move or delete transactions), suggestions | SCR-13 | `categoryCheck*`, `deleteCategory(_:fate:)`, `Color.nextExpenseColour` |
| FL-11 | Insights dashboard and drill-downs | SCR-14 | View-level logic: `InsightsPeriod`, `InsightsProjection`, `InsightsCashFlow`, `InsightsRecurringCharge` |
| FL-12 | Accounts: create, rename, reorder, delete (contents move to Main) | SCR-15 | `DataController` account methods, `MainAccount`, `AccountIcons` |
| FL-13 | CSV import | SCR-16 | `CSVImport.swift`; duplicate detection and the database write live in `ImportDataView.swift:1025-1194` |
| FL-14 | CSV export by period | Settings > Export | `ExportPeriodSheet.swift` (`ExportCatalog`, `ExportCSV`), `CSVExport` |
| FL-15 | On-device JSON backups, restore, and suggesting a restore | Settings > Backups, `ContentView` alert | `Backups.swift` (`BackupStore`, `BackupManager`) |
| FL-16 | Erase all data | Settings > Erase | `DataController.deleteAll()` |
| FL-17 | Multiple currencies: per-transaction currency, exchange rates, changing the main currency (relabel or convert) | SCR-09, Settings > Currency / Exchange Rates | `CurrencyConverter`, `ExchangeRateStore`, `MainCurrencyChangeManager` |
| FL-18 | Quick Add templates (max 4): edit, drag to reorder, log from widget | Settings > Quick Add, QuickAdd widget | `DataController.swift:1555-1646`, `SettingsQuickAddView.swift` |
| FL-19 | Notifications: daily check-in, upcoming-charge reminders | Settings > Notifications | `NotificationScheduler` (`SettingsNotificationView.swift:382-593`). Taps only open the app: no actions, no deep link. |
| FL-20 | App lock with grace period | Settings > Authentication, SCR-02 | `AppLockViewModel` (`Authentication.swift`) |
| FL-21 | iCloud sync on/off and status | Settings > iCloud Sync | `CloudSyncStatus` (`DataController.swift:36-230`) |
| FL-22 | Feature Lab: Apple Intelligence auto-categorise and receipt scan, plus local switches | Settings > Feature Lab | `AutoCategorizer`, `ReceiptScanner`, `SettingsGoofyView` |
| FL-23 | Personalisation: theme, font, app icon, cents, +/- sign, animated charts, haptics, number entry, calculator, week and month start, income tracking | Settings sub-pages | `@AppStorage` settings; widgets reload on change |
| FL-24 | Tip jar (in-app purchase) | SCR-18 | `UnlockManager.swift` (StoreKit 1) |
| FL-25 | Support email, rate, share, X links | Settings | `SupportEmail`, `EmailExtensions.swift`, `DeviceModels.json` |
| FL-26 | Siri and Shortcuts: log a transaction, get insights, get budget leftover. **Corrected (review):** `ShortcutsProvider.swift:14-26` registers exactly these 3 App Shortcuts. `OpenNewExpenseIntent` has no Siri phrase; it backs the Control Center control (PLT-02). | none (system) | `Shortcuts/**` |
| FL-27 | Widgets and Control Center control | none (system) | `ExpenditureWidget/**` |

### 3. Domain and data

| ID | Item | Key rules | Evidence |
|---|---|---|---|
| DOM-01 | Data model, version 7 | Six entities: Account, Budget, Category, MainBudget, TemplateTransaction, Transaction. There are no uniqueness constraints (CloudKit forbids them), so duplicates are removed by hand. "Main" is not an entity: it means `account == nil`. | `MainModel 7.xcdatamodel` |
| DOM-02 | Transaction date fields | `day` (midnight) and `month` (first of month) use the Gregorian calendar in the device time zone. | `DataController.swift:1362,1524,1867` |
| DOM-03 | Creating a transaction | A blank note becomes the category name. Always gets a new id and a currency (the main one by default). | `DataController.swift:1456-1553` |
| DOM-04 | Recurring generation | Types 1/2/3 mean daily/weekly/monthly; interval is `max(1, coefficient)` in the device calendar. The "head" is copied for each date before tomorrow; the last copy becomes the new head. | `DataController.swift:1327-1422`, `Helper.swift:83-100` |
| DOM-05 | Wait for iCloud before generating | Generation waits until the store is current with iCloud, or 60 seconds while online, so two devices don't log the same occurrence. | `DataController.swift:232-288, 709-755` |
| DOM-06 | Budget periods | Types 1–4: +1 day / +7 days / +1 month / +1 year. `updateBudgetDates` rolls the start forward. Day of month capped at 28. | `Helper.swift:196-228`, `NewBudgetView.swift:1062-1118` |
| DOM-07 | Budget progress and status | Near limit at ≥ 0.8; projection only after 2% of the period has passed; status order is ended → over → fresh → nearLimit → abovePace → onTrack. Logic sits in view files. | `BudgetModel.swift:12-352` |
| DOM-08 | Rollover | Carry = balance + periods × amount − spent since anchor. The change classifier (start/stop/reset/lock-in) also drives the edit warnings. | `Helper.swift:230-387`, `NewBudgetView.swift:879-1004` |
| DOM-09 | What counts toward a budget | Not income, not a transfer, not in the future, matching category and account scope, converted to the main currency. | `BudgetModel.swift:510-545`, `DataController.swift:2781-2850` |
| DOM-10 | Category validation | Six error cases. Duplicate names are case-sensitive, unlike account names. Saved names are capitalised. Income colour is `"IncomeGreen"` or `#76FBB0`/`#76FBB1` depending on the path. | `DataController.swift:2082-2200`, `CategoryView.swift:634-736, 1320` |
| DOM-11 | Accounts and account scope | Names unique ignoring case and accents, Main included. Scope stored as comma-separated keys; empty means all. Icon is guessed from the name using 24 system icon names. | `Accounts.swift`, `DataController.swift:1648-1873` |
| DOM-12 | Transfers | Two legs share a `transferID`. Excluded from every total. Lists show one leg. Never recur. | `Accounts.swift:344-432` |
| DOM-13 | Money arithmetic | Per-currency decimal-digit table, `AmountEntry` (till-style entry), calculator with Decimal precedence and errors (division by zero, negative, too large), max 100,000,000. | `CurrencyPreferences.swift` |
| DOM-14 | Currency conversion | USD is the pivot. A missing rate excludes the amount and never counts it 1:1. Summation order must stay sequential (tests check exact bit patterns). | `CurrencyConverter.swift` |
| DOM-15 | Exchange-rate lookup | Exact day, else nearest earlier day, else a later day within 31 days, else no rate. | `ExchangeRateStore.swift:196-284` |
| DOM-16 | Main-currency change | Relabel or convert, 500-row batches, safe to resume, backup first, waits for iCloud. | `MainCurrencyChange.swift` |
| DOM-17 | Insights maths | Average divisors, forecast (≥ 3 expenses, > 2 days), cash flow over 6 or 12 slots, recurring monthly equivalent using 30.4375 days per month, largest-first sort. Two different average formulas exist. | `InsightsView.swift:368-1021`, `DataController.swift:2877-3179` |
| DOM-18 | Period totals and month start | Period types 1–5. Month starts on the user's `firstDayOfMonth` for log totals and widgets, but calendar months are used elsewhere. Week uses `firstWeekday` with `minimumDaysInFirstWeek = 4`. | `DataController.swift:2214-2456, 3620-3645` |
| DOM-19 | Line graphs | Net graph is a running all-time total sampled per day or month; income and expense graphs total per bucket. | `DataController.swift:2458-2779` |
| DOM-20 | Search grammar | Date phrases in English, French and Russian (13 pattern groups), payday-aware months, amount matching within ±0.005. | `TransactionSearchQuery.swift` |
| DOM-21 | CSV | Delimiter sniffing, quoting per RFC 4180, header detection, column auto-mapping (80% thresholds), 30 date formats, amount parsing, transfer pairing, export header `Date,Note,Amount,Category,Type,Currency,Account`. | `CSVImport.swift`, `ExportPeriodSheet.swift:37-143` |
| DOM-22 | Import duplicate detection and linking | Duplicate key is day, cents, note, income and currency; each existing transaction matches at most one row. Category and account matching rules. | `ImportDataView.swift:924-1066` |
| DOM-23 | Receipt parsing | OCR line grouping. Total must appear in the printed text within 0.005; ≤ 12 drafts; date rules (≤ 366 days, not today); currency must appear on the receipt. | `ReceiptScanner.swift:362-640` |
| DOM-24 | Auto-categorise queue and prompt | Note must contain a letter or emoji. 7-day lifetime, 3 attempts, few-shot examples from recent transactions, "none" choice. | `AutoCategoryQueue.swift`, `AutoCategorizer.swift:386-534` |
| DOM-25 | Notification schedule | Clears and rebuilds all pending notifications; looks ahead 62 days plus lead time; at most 60 requests; debounced 1.5 s. | `SettingsNotificationView.swift:382-593` |
| DOM-26 | App-lock grace period | 0/60/300/900 seconds on a monotonic clock; the Face ID prompt itself doesn't count as leaving the app. | `Authentication.swift:13-171` |
| DOM-27 | Display helpers and fallbacks | No-category colour `#8E8E93`; title fallbacks; money formatters (`BudgetFormatter` shows cents below 100, `InsightsFormatter` below 10,000). | `Helper.swift:11-190`, `BudgetModel.swift:226-260`, `InsightsStyle.swift` |
| DOM-28 | Reference data | 12 expense and 6 income suggested categories; 180 currency codes; 24-colour palette plus the legacy colour map. | `PowerCategory.swift`, `Currency.swift`, `Color.swift` |

### 4. Networking

| ID | Item | Details | Evidence |
|---|---|---|---|
| NET-01 | Exchange-rate client | URLSession with a 20 s timeout. No auth, no API keys. Tries mirrors in order, falls back to a second provider, at most 40 requests per refresh with 0.25 s spacing, one refresh at a time. | `ExchangeRateStore.swift:126-175, 476-653` |
| NET-02 | Endpoints | currency-api latest and per day (jsDelivr, then pages.dev); Frankfurter latest, per day and date range (`base=USD`). Days on or after 2024-03-02 use currency-api; older days use Frankfurter grouped by year. | `ExchangeRateStore.swift:350-413` |
| NET-03 | Sentry | A second outbound endpoint: crash reports plus 10% of performance traces, with user data scrubbed. | `SentryBootstrap.swift:13-92` |
| NET-04 | None of the following | No app backend, no user auth, no token refresh. Alamofire is linked but never used. OpenAI code in `CategoryView.swift:738-780` is commented out. | audit grep |

### 5. Persistence

| ID | Store | What it holds and why | Evidence |
|---|---|---|---|
| PER-01 | Core Data with CloudKit mirroring | `Main.sqlite` in the shared app-group folder, so widgets and intents can read it. History tracking is on; the app retries opening once; only the app migrates the store. | `DataController.swift:290-656` |
| PER-02 | Migration history and snapshots | Seven model versions, lightweight migration. Before migrating, a SQLite online-backup copy is taken (3 kept, space check). Record counts are compared before and after. | `StoreSnapshot.swift`, `StoreMigrationTests` |
| PER-03 | Merging extension writes | Changes tagged with author `"extension"` are merged into the app from persistent history. | `DataController.swift:1013-1127` |
| PER-04 | Exchange-rate cache | `<app group>/ExchangeRates/rates.json`, version 1, written atomically. A file that won't decode is deleted. Device-only; never synced. | `ExchangeRateStore.swift:63-346` |
| PER-05 | JSON backups | Format version 3 in `Application Support/Backups/` (app only). Automatic after 20 hours, 14 kept, skipped if the data looks lost. Restore only adds; it never removes or changes. | `Backups.swift` |
| PER-06 | Shared app-group settings | About 60 keys, for example `currency`, `firstWeekday`, `firstDayOfMonth`, `showCents`, `incomeTracking`, `haptics`, `colourScheme`, `appFont`, `iCloudSyncEnabled`, Feature Lab switches, queues, integrity counters. | All explorer reports (full list in the Settings and data-layer reports) |
| PER-07 | Standard settings (not shared) | `appLockEnabled`, `appLockGracePeriod`, `tipCounter`. | `Authentication.swift:52`, `DataController` |
| PER-08 | iCloud key-value storage | `currency`, `mainAccountName`, `mainAccountSymbol`, and the legacy `icloud_sync` (copied over once). | `ContentView.swift:52-69`, `Accounts.swift:40-107` |
| PER-09 | Legacy upgrades | `dataMigration1` (category order) and `dataMigration2` (numeric colours to hex). Skipped on fresh installs. | `ContentView.swift:177-207` |
| PER-10 | Temporary files | CSV exports written to the temp folder before sharing. | `ExportPeriodSheet.swift` |

The app uses no Keychain, SwiftData or Realm.

### 6. Platform capabilities

| ID | Capability | Details | Evidence |
|---|---|---|---|
| PLT-01 | Widgets | RecentTransactions, Insights, Budget, LockBudget, MainBudget, NewExpense, and the interactive QuickAdd (iOS 17; writes to the database from inside the widget). Timelines are a single entry; the app reloads widgets after saves. | `ExpenditureWidget/*` |
| PLT-02 | Control Center control | New-expense button (iOS 18), opens the app through `OpenNewExpenseIntent`, which routes to `dimeapp://newExpense` (`OpenNewExpenseIntent.swift:19`). | `NewExpenseControl.swift`, `OpenNewExpenseIntent.swift` |
| PLT-03 | Widget configuration intents and the BudgetIntent extension | Old-style SiriKit intent definition; the extension supplies the budget list, identified by Core Data object URIs. | `WidgetConfiguration.intentdefinition`, `BudgetIntent/IntentHandler.swift` |
| PLT-04 | BudgetIntentUI extension | Untouched Xcode template with no behaviour. Do not port. | `BudgetIntentUI/IntentViewController.swift` |
| PLT-05 | App Intents and Siri phrases | Three phrases plus entity queries; they read the database on a background context. | `Shortcuts/**` |
| PLT-06 | Local notifications | Repeating calendar triggers. No notification categories, no delegate. | `SettingsNotificationView.swift` |
| PLT-07 | Biometric lock | `LocalAuthentication` with passcode fallback. | `Authentication.swift` |
| PLT-08 | CloudKit, iCloud key-value storage, silent pushes | Container `iCloud.com.rafaelsoh.dime`; `remote-notification` background mode; network monitor. | entitlements, `Info.plist:44-47` |
| PLT-09 | Camera, photo library, saving to Photos | AVFoundation camera, `PhotosPicker`, `UIImageWriteToSavedPhotosAlbum`. | `ReceiptCameraView.swift`, `SingleTransactionPhotoView.swift` |
| PLT-10 | On-device OCR and Apple Intelligence | Vision text recognition; `FoundationModels` (iOS 26+, weak-linked) with constrained output. | `ReceiptScanner.swift`, `AutoCategorizer.swift`, `project.pbxproj` linker flags |
| PLT-11 | In-app purchase | StoreKit 1, three tip products `com.rafaelsoh.dime.{small,medium,large}tip`. | `UnlockManager.swift` |
| PLT-12 | Alternate app icons | `AppIcon1`–`AppIcon4`. | `SettingsAppIconView.swift`, `project.pbxproj` |
| PLT-13 | Haptics | UIKit feedback generators, plus Core Haptics in "Excessive" mode (`haptics == 2`). | `NumberPad.swift:573` |
| PLT-14 | Misc. system integration | Background task for receipt scans and backups; share sheet; file importer; private emoji keyboard (raw value 124); `significantTimeChangeNotification`. | various |
| PLT-15 | Device and OS support | iPhone only, iOS 15+, also runs on Apple Silicon Macs ("Designed for iPhone"), portrait only. | `project.pbxproj:2018-2081` |

### 7. Third-party SDKs

| SDK | Version | Used for | Android/KMP equivalent |
|---|---|---|---|
| sentry-cocoa | 9.35.0 | Crashes, hangs, 10% traces; disabled in Debug and tests | `sentry-kotlin-multiplatform` or `sentry-android` (needs approval) |
| Popovers | 1.3.2 | Anchored menus in 7 views | None needed: Compose `DropdownMenu`/`Popup` |
| ConfettiSwiftUI | 1.0.1 | Confetti (add, import, tip) | A Compose confetti library or a custom Canvas effect (needs approval) |
| AlertToast | vendored source | "Image Saved" toast | None needed |
| CrookedText, CloudKitSyncMonitor, IsScrolling, Alamofire, SwiftUI-Introspect | linked | **Never imported anywhere** | Don't port |

### 8. Cross-cutting

| ID | Item | Details | Evidence |
|---|---|---|---|
| X-01 | Crash reporting and data-integrity logging | Sentry with scrubbing; `DataIntegrityLog` (privacy-safe tokens, a queue for extensions); integrity checks for the store emptying, a migration reducing counts, or a sync deleting more than half the transactions. | `SentryBootstrap.swift`, `DataIntegrityLog.swift`, `DataController.swift:794-1011` |
| X-02 | Analytics and remote config | None. The Feature Lab switches are local settings. | audit |
| X-03 | Localization | 28 languages with `.strings` and `.stringsdict` (11 plural entries). English has 582 keys and other languages 610–613; about 30 keys fall back to their English key text. Widget strings exist only in English, French and Russian. A root-level `Views/Localizable.strings` is not referenced by the project. | `app/Localizations/**` |
| X-04 | Theming and dark mode | `colourScheme` 0/1/2; named light/dark colour sets; 24-colour category palette. iOS 26 "Liquid Glass" with fallbacks for older versions. | `Color.swift`, `ViewExtension.swift` |
| X-05 | Typography | Six font choices. SF Pro and SF Pro Rounded are system fonts (nothing to bundle); Allo, Atkinson Hyperlegible Next, Fraunces and Geist Pixel are bundled under the OFL licence. The stored setting values (0–5) must never change. | `FontExtension.swift` |
| X-06 | Accessibility | Dynamic Type capped at `.xxxLarge`; combined accessibility elements, header traits, adjustable and custom actions; VoiceOver announcements. | all view files |
| X-07 | In-app event bus | `DimeDataIsCurrentWithICloud`, `DimeExchangeRatesDidChange`, `DimeAutoCategoryDidQueue`, `recordsDidSave`. | `DataController.swift:3557-3583` |
| X-08 | Feature tips | In-house one-time callouts: shown up to 3 times. | `FeatureTips.swift` |
| X-09 | Debug launch arguments and demo data | `-demoData minimal/varied/empty` and about 20 screenshot arguments. Useful as fixtures. | `DataController.swift:3647-4145` |

### 9. Configuration

| ID | Item | Details |
|---|---|---|
| CFG-01 | Targets and bundle ids | `com.rafaelsoh.dime` plus `.ExpenditureWidget`, `.BudgetIntent`, `.BudgetIntentUI`; tests `com.rafaelsoh.dimeTests`. |
| CFG-02 | Build settings | iOS 15.0, Swift 5, version 3.1.1 (build 3). Debug and Release only: no environments, flavors or `.xcconfig` files. |
| CFG-03 | Signing, entitlements, privacy | Automatic signing, team `5UNNTHMF44`; app group; iCloud; `aps-environment=development`; privacy manifest (no tracking, diagnostics collected); camera, Face ID and photo-add usage strings. |
| CFG-04 | Secrets | The Sentry DSN is committed (it's a public client key). The Sentry upload token comes from an environment variable or `.sentryclirc` (gitignored). App Store Connect keys are kept in the home directory. |
| CFG-05 | Build phases | SwiftLint `--fix` runs on every build; dSYM upload in Release and archive builds. |
| CFG-06 | CI and delivery | GitHub Actions `ios.yml` runs build and tests, plus optional PR screenshots (`pr_screenshots.py`). Fastlane only handles store metadata and screenshots; `scripts/testflight.sh` is referenced but missing. |
| CFG-07 | Missing Android pieces | `.gitignore` has no Gradle or Android entries yet. |

### 10. Tests

There are 16 XCTest files with **208 tests**. I counted them directly because the test explorer reported 165. There is no UI or snapshot testing.

| File | Tests | Ports to shared Kotlin tests? |
|---|---|---|
| `AppLockGracePeriodTests` | 5 | Yes: the clock is injected and results are deterministic |
| `CurrencyConverterTests` | 8 | Yes: pure logic, checks exact bit patterns |
| `CurrencyPreferencesTests` (includes the calculator tests) | 20 | Yes: pure logic |
| `BudgetRolloverTests` | 7 | Mostly; the calendar needs pinning |
| `CSVCurrencyTests` | 8 | Yes |
| `ExchangeRateStoreTests` | 14 | Yes: UTC calendar pinned, network stubbed |
| `ReceiptScannerTests` | 22 | 18 parsing tests yes; 4 end-to-end tests use Vision, iOS only |
| `BackupRoundTripTests` | 13 | Yes: the JSON fixtures are cross-platform contracts |
| `MainCurrencyChangeTests` | 9 | Yes, with a repository fake |
| `DeleteCategoryTests` / `QuickAddTemplateTests` | 3 / 8 | Yes, with a repository |
| `AccountsTests` | 32 | Yes; needs a fixed clock |
| `AutoCategorizerTests` | 27 | Queue and prompt yes; the AI model is faked |
| `MoneySummingEquivalenceTests` | 8 | Compares new code against legacy code. Use it to generate fixed-clock expected values. |
| `DataIntegrityLogTests` | 8 | Redaction logic yes; the CloudKit-error parts are iOS only |
| `StoreMigrationTests` | 16 | iOS only; documents what the schema must preserve |

Areas with no tests: search grammar, recurring date maths with fixed dates, week and month bucketing with fixed values, notifications, in-app purchase, most App Intents, widgets, and all views.

### Conflicts resolved in code

Each row lists two sources that disagreed and what the code says. "Explorer" means a Phase 1 subagent; "Plan B" means the independent inventory in `phase1-inventory.html`; "Review" means the follow-up review.

| Conflict | Sources that disagreed | Evidence in code | Resolution |
|---|---|---|---|
| Week-start and number-entry defaults | Explorers said "unknown" or "mismatched" | `ContentView.swift:150-165` seeds `firstWeekday = 1` and `numberEntryType = 2` on fresh installs | Defaults are known; the mismatch only affects upgraders who never set them |
| "Show upcoming" default | Log and Settings root say `true`; `SettingsUpcomingView` says `false` | `LogView.swift:912`, `SettingsView.swift:129` default `true`; `SettingsUpcomingView.swift:64` reads `bool(forKey:)`, `false` when unset | Real UI inconsistency; owner decided `true` (plan decision 1) |
| Test count | Test explorer said 165; audit said 208 | grep of `func test` in `app/dimeTests` | 208 tests in 16 files |
| Dead files | Explorers listed files as live | Not in `project.pbxproj`: `SceneDelegate~.swift`, root `Views/Localizable.strings` | Not compiled; target `delete` in the ledger |
| Unused packages | `Package.resolved` lists 8 packages | No `import` of Alamofire, CloudKitSyncMonitor, CrookedText, IsScrolling, SwiftUI-Introspect | Only Sentry, Popovers and ConfettiSwiftUI are used |
| Account balances | Accounts exist, so balances might be expected | No balance computation anywhere | Feature does not exist |
| `UnlockManager` purpose | Name suggests a feature unlock | StoreKit 1 tip products only (`UnlockManager.swift`) | It is the tip jar |
| Number of App Shortcuts (FL-26) | Phase 1 listed 4 including "open new expense" | `ShortcutsProvider.swift:14-26` registers 3 | 3 App Shortcuts; `OpenNewExpenseIntent` backs the Control Center control |
| Settings sub-pages (SCR-17) | Phase 1 said 17 | `ls Settings Subviews/`: 15 screens + `ExportPeriodSheet` + `SettingsSubviewModifier` | 15 screens plus a sheet and a modifier |
| `quickAdd` deep link (SCR-04) | Name suggests it opens Quick Add | `HomeView.swift:318`: `currentTab = "Settings"` only | Tab switch to Settings only |
| Backup cadence | Settings copy says "once a day" | `en.lproj/Localizable.strings:362` vs `Backups.swift:465` (`20 * 60 * 60`) | Timer is 20 hours; the copy is loose |
| Backup format version | `docs/multi-currency.md:118` describes version 2 | `Backups.swift` writes version 3 | Code is v3; doc is behind |
| Currency for new transactions | `docs/multi-currency.md:44` says "last currency used" | `DataController.swift:2329-2331`: `currencyForNewTransaction()` returns `mainCurrency`; last-used is `currencyForNewEntry()` | Shortcuts, imports and automations use the main currency; only the entry screen starts from the last used |
| Widget configuration intents | `Info.plist:18-23` lists 4 `NSUserActivityTypes` | `WidgetConfiguration.intentdefinition` defines `BudgetWidgetConfiguration`, `InsightsWidgetConfiguration`, `RecentWidgetConfiguration` | `RecentTransactionConfigurationIntent` (`Info.plist:22`) is a stale entry |
| Sentry scope | Phase 1 described crash reports and traces | Plan B: `SentryBootstrap.swift` also enables hangs, watchdog and integrity events in release | Sentry is more than crash-only; matters for ISSUE-02 |
| "Subscriptions" | App Store keywords and suggested categories mention subscriptions | No `autoRenewable` or subscription StoreKit API in `app/` (grep, 0 hits) | Labels only; StoreKit products are tips |

### Suspected bugs and inconsistencies (flagged, not fixed, per the porting rules)

1. Deep links ignore `?budget=`, so the Budget widget can't open a specific budget (`HomeView.swift:307`, `BudgetWidget.swift:75`).
2. The colour picker removes the wrong palette colour when a lookup fails: `remove(at: firstIndex ?? 0)` (`CategoryView.swift:618,1756`).
3. Income categories get one of three colour values depending on how they were created (`CategoryView.swift`, `ImportDataView.swift`).
4. Two Insights average formulas disagree for past months (`DataController.swift:2877-3179`).
5. Receipt totals are rounded to 2 decimals, which breaks currencies that use 3 (`ReceiptScanner.swift:431-640`).
6. `docs/multi-currency.md` has drifted from the code in 9 places, including the rate fallback, template currency and accounts (two more listed in X-12).
7. Category duplicate checks are case-sensitive, while account and restore checks ignore case.
8. On a fresh install the default `activeIcon` matches no option in the picker, so no checkmark shows.

### Additions after the review

New IDs continue each table's numbering.

| ID | Item | Details | Evidence |
|---|---|---|---|
| DOM-29 | Model 7 delete cascades | Deleting a Category cascades to its Budget, Transactions and TemplateTransactions. `deleteCategory(_:fate:)` moves transactions and templates away first when the user picks "move", so the Android schema must cascade the same way and the fate logic must run before the delete. | `MainModel 7.xcdatamodel/contents:33-35` |
| X-10 | Backup copy vs timer | The Backups screen says Dime backs up "once a day"; the automatic backup runs after 20 hours. Port the 20-hour rule; the copy is a translation-level approximation. | `en.lproj/Localizable.strings:362`, `Backups.swift:465` |
| X-11 | Privacy policy constraints | Transactions, categories, budgets and notes stay on the device and in the user's own iCloud. Sentry reports never include amounts, notes, dates, currencies, category or budget names, typed text, name, Apple ID or device name. This constrains the redaction port (S11-T08) and the Firebase design (S12): moving data to a Firebase backend contradicts the current policy text. | `docs/privacypolicy.md:17,26` |
| X-12 | Docs behind the code | `docs/multi-currency.md` describes `currencyForNewTransaction()` as returning the last used currency (it returns the main currency) and describes backup format version 2 (code is version 3), on top of the 9 drifts found in Phase 1. Treat the code as the spec. | `docs/multi-currency.md:44,118`, `DataController.swift:2329-2331`, `Backups.swift` |
| CFG-08 | Stale user-activity type | `NSUserActivityTypes` lists `RecentTransactionConfigurationIntent`, which the intent definition doesn't define (it has `RecentWidgetConfiguration`). Don't carry it into any Android mapping. | `Info.plist:22`, `ExpenditureWidget/Base.lproj/WidgetConfiguration.intentdefinition` |
| CFG-09 | Usage strings | `PhotosPicker` is used for receipt import without an `NSPhotoLibraryUsageDescription`; the system picker runs out of process and normally needs no library permission [ASSUMPTION: verify against Apple docs before treating it as a defect]. The camera string reads "Dime uses the camera to scan receipts, which Apple Intelligence reads on your iPhone." Android needs its own wording (no Apple Intelligence) and the Android Photo Picker, which also needs no storage permission [ASSUMPTION]. | `ReceiptCameraView.swift:940-943`, `project.pbxproj:2011-2013` |
| CFG-10 | App Store screenshot pipeline | `scripts/appstore-screenshots/` (`capture.sh`, `compose.swift`, `generate.sh`, `locales.sh`, `captions.json`, `widgets/`) captures and composes localized store screenshots, using the screenshot launch arguments in X-09. Nothing is published in this migration, so it has no Android task. | `scripts/appstore-screenshots/*` |
| PLT-16 | Widget-bundled fonts | The widget extension bundles its own copies of the custom fonts through `UIAppFonts`. A Glance widget can't use arbitrary bundled fonts the same way [UNKNOWN: verify Glance font support], so widget typography may differ on Android. | `ExpenditureWidget/Info.plist:10-16` |
| PLT-17 | Intents allowed while locked | `BudgetIntent/Info.plist` declares `IntentsRestrictedWhileLocked` as an empty array, so the budget-list intent also runs on a locked device. Android widget configuration has no lock-state equivalent to match. | `BudgetIntent/Info.plist:9-10` |

### Confirmed absent

Each was searched in `app/` (excluding `.strings` and asset catalogs) with zero matches, and none appears in an entitlements file or as an extension point. Only three extension points exist: WidgetKit, Intents and Intents UI.

| Capability | Search terms |
|---|---|
| Live Activities | `ActivityKit`, `ActivityAttributes` |
| App Clips | `AppClip` |
| watchOS app | `WatchKit`, `watchOS`, `WKApplication` |
| Share extension | `NSExtensionPointIdentifier` share, `SLComposeServiceViewController` |
| Spotlight indexing | `CoreSpotlight`, `CSSearchableItem` |
| Handoff | `NSUserActivity(`, `userActivity(`, `becomeCurrent` |
| Associated domains (universal links) | `associated-domains` |
| HealthKit | `HealthKit`, `HKHealthStore` |
| Core Location | `CoreLocation`, `CLLocationManager` |
| Keychain | `SecItem`, `kSecClass`, `Keychain` |
| Subscriptions | `autoRenewable`, `SKProductSubscription`, `subscriptionPeriod` |
| Analytics SDKs | `Firebase`, `Mixpanel`, `Amplitude`, `TelemetryDeck`, `Analytics.` |
