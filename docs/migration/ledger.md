# Migration ledger

One row per source file of the native iOS app, as required by `.cursor/rules/kmp-migration.mdc`. Created 2026-12-10 from the Phase 1 inventory; every row starts at `todo`.

## Decisions recorded with the owner (2026-12-10)

- Android UI is native Jetpack Compose in an Android-only module. Kotlin Multiplatform is used for shared logic only (not Compose Multiplatform). `AGENTS.md` still describes a shared `composeApp` and needs updating (human gate).
- Cross-device sync moves to Firebase (Auth + Firestore) on the local Emulator Suite, shared by iOS and Android, replacing CloudKit and iCloud key-value storage. Nothing is published to a store.
- Further decisions (defaults, bug fixes, scope, IDs) are in `plan.md` under "Owner decisions"; deferred and iOS-side work is in `issues.md`.
- Apple Intelligence features (auto-categorise, receipt scanning) are ported with an Android on-device equivalent. The model and SDK are not chosen yet (dependency gate).
- Each decision still needs a decision record in `docs/migration/decisions/`.

## Scope and legend

- **Rows cover:** everything under `app/` that is Swift, Core Data model versions, intent definitions, localization files, plists, entitlements, the privacy manifest, JSON/CSV resources, fonts, storyboards and scripts. Also the App Store screenshot pipeline in `scripts/appstore-screenshots/`, added after the review. Item IDs in Notes (DOM-, X-, CFG-, PLT-) refer to `inventory.md`.
- **Excluded:** `Assets.xcassets/**` (images and colour sets are ported with the design-system area), `Preview Content/**`, `dime.xcodeproj/**` (build configuration), and `dimeTests/**` (listed separately below as the characterization suite).
- **Target `compose`:** the Android Jetpack Compose app module.
- **Target `androidMain`:** Android-specific Kotlin (platform APIs or SDKs).
- **Target `commonMain`:** shared KMP code.
- **Target `stays-native`:** remains Swift. Specify only the data it reads and writes.
- **Target `delete`:** do not port. Removing native code needs human approval.
- **Several targets in one file:** the row carries the primary target, and Notes say which parts go elsewhere.
- **Module names** are not decided yet (`project-config.mdc` placeholders).

Totals: 230 files. By target: `androidMain` 8, `commonMain` 33, `compose` 125, `delete` 27, `stays-native` 37.

## Ledger

| Source file | Lines | Area | Target | Spec | Fixtures | Kotlin | Status | PR | Notes |
|---|---|---|---|---|---|---|---|---|---|
| app/BudgetIntent/BudgetIntent.entitlements | 22 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/BudgetIntent/Info.plist | 26 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). `IntentsRestrictedWhileLocked` is an empty array: the budget intent runs while locked (PLT-17). |
| app/BudgetIntent/IntentHandler.swift | 31 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/BudgetIntentUI/Base.lproj/MainInterface.storyboard | 26 | dead-code | delete | - | - | - | todo | - | Unmodified Xcode template extension. Removal needs human approval. |
| app/BudgetIntentUI/BudgetIntentUI.entitlements | 22 | dead-code | delete | - | - | - | todo | - | Unmodified Xcode template extension. Removal needs human approval. |
| app/BudgetIntentUI/Info.plist | 23 | dead-code | delete | - | - | - | todo | - | Unmodified Xcode template extension. Removal needs human approval. |
| app/BudgetIntentUI/IntentViewController.swift | 29 | dead-code | delete | - | - | - | todo | - | Unmodified Xcode template extension. Removal needs human approval. |
| app/BudgetIntentUI/ru.lproj/MainInterface.strings | 1 | dead-code | delete | - | - | - | todo | - | Unmodified Xcode template extension. Removal needs human approval. |
| app/ExpenditureWidget/Base.lproj/WidgetConfiguration.intentdefinition | 700 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/BudgetWidget.swift | 360 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/ExpenditureWidget.swift | 29 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/Info.plist | 27 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). Bundles its own fonts via `UIAppFonts` (lines 10-16); relevant for Glance typography (PLT-16). |
| app/ExpenditureWidget/InsightsWidget.swift | 560 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/LockBudgetWidget.swift | 68 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/MainBudgetWidget.swift | 89 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/NewExpenseControl.swift | 26 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/NewExpenseWidget.swift | 108 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/QuickAddWidget.swift | 296 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/RecentTransactionsWidget.swift | 381 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/en.lproj/WidgetConfiguration.strings | 102 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/fr.lproj/WidgetConfiguration.strings | 102 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidget/ru.lproj/WidgetConfiguration.strings | 102 | widgets | stays-native | - | - | - | todo | - | WidgetKit/SiriKit. All widgets ship on Android as Glance widgets; the control becomes a Quick Settings tile (plan decision 7). |
| app/ExpenditureWidgetExtension.entitlements | 22 | widgets | stays-native | - | - | - | todo | - |  |
| app/Localizations/bn.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/bn.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/de.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/de.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/en.lproj/Localizable.strings | 643 | localization | compose | - | - | - | todo | - | Android string resources. Backup copy (line 362) says "once a day"; the timer is 20 h (X-10). |
| app/Localizations/en.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/es.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/es.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/fr.lproj/Localizable.strings | 674 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/fr.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/gu.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/gu.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/hi.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/hi.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/id.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/id.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/it.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/it.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ja.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ja.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/kn.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/kn.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ko.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ko.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ml.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ml.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/mr.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/mr.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ms.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ms.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/nl.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/nl.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/or.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/or.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/pa.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/pa.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/pt-BR.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/pt-BR.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ru.lproj/Localizable.strings | 674 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ru.lproj/Localizable.stringsdict | 402 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ta.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ta.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/te.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/te.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/th.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/th.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/tr.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/tr.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/ur.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/ur.lproj/Localizable.stringsdict | 198 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/vi.lproj/Localizable.strings | 673 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/vi.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/zh-Hans.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/zh-Hans.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/Localizations/zh-Hant.lproj/Localizable.strings | 668 | localization | compose | - | - | - | todo | - | Android string resources. |
| app/Localizations/zh-Hant.lproj/Localizable.stringsdict | 176 | localization | compose | - | - | - | todo | - | Android string resources. Plurals. |
| app/dime/AppDelegate.swift | 20 | app-shell | stays-native | - | - | - | todo | - | UIKit scene-delegate plumbing only. |
| app/dime/Components/Buttons/AlertButtons.swift | 191 | design-system | compose | - | - | - | todo | - | ConfirmationSheet. |
| app/dime/Components/Buttons/DetailedBudgetViewTopBarButtons.swift | 29 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Buttons/InsightsSummaryBlock.swift | 58 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Buttons/SettingsBackButton.swift | 19 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Buttons/StepperButtons.swift | 9 | dead-code | delete | - | - | - | todo | - | Declares no types. |
| app/dime/Components/ConversionNote.swift | 58 | currency | compose | - | - | - | todo | - |  |
| app/dime/Components/FeatureTips.swift | 260 | feature-tips | compose | - | - | - | todo | - | FeatureTipStore logic goes to commonMain. |
| app/dime/Components/Toolbar/BackButton.swift | 18 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Toolbar/Toast.swift | 33 | design-system | compose | - | - | - | todo | - |  |
| app/dime/Components/Toolbar/Toolbar.swift | 22 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Toolbar/ToolbarButton.swift | 22 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Transactions/AutoCategoryGlimmer.swift | 115 | auto-categorise | compose | - | - | - | todo | - |  |
| app/dime/Components/Transactions/CurrencyPicker.swift | 87 | transaction-entry | compose | - | - | - | todo | - |  |
| app/dime/Components/Transactions/NumberPad.swift | 637 | transaction-entry | compose | - | - | - | todo | - | AmountEntry and CalculatorExpression live in CurrencyPreferences (commonMain). |
| app/dime/Components/Transactions/ReceiptScanRow.swift | 119 | receipt-scan | compose | - | - | - | todo | - |  |
| app/dime/Components/Transactions/SuggestedTransactions.swift | 75 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Components/Transactions/TransactionCategoryPicker.swift | 530 | transaction-entry | compose | - | - | - | todo | - | Category.budgetablePredicate goes to commonMain. |
| app/dime/ContentView.swift | 319 | app-shell | compose | - | - | - | todo | - | Launch tasks: first-launch defaults, legacy migrations 1/2, iCloud currency adoption, notification-permission sync, What's New. Startup orchestration moves to commonMain. |
| app/dime/Data/Accounts.swift | 480 | accounts | commonMain | - | - | - | todo | - | Main account, account scope, transfers, icon guess. Icons are SF Symbol names and need a mapping. |
| app/dime/Data/AutoCategorizer.swift | 534 | auto-categorise | commonMain | - | - | - | todo | - | Queue processing, candidates and prompt are pure. The model chooser is expect/actual (FoundationModels vs an Android on-device model; decision: port). |
| app/dime/Data/AutoCategoryQueue.swift | 219 | auto-categorise | commonMain | - | - | - | todo | - |  |
| app/dime/Data/Backups.swift | 734 | backups | commonMain | - | - | - | todo | - | Backup v3 format and additive restore are pure. File IO and the background task are expect/actual. Timer is 20 h (line 465) while the Settings copy says "once a day" (X-10). Format is v3; `docs/multi-currency.md` still says v2 (X-12). |
| app/dime/Data/CurrencyConverter.swift | 176 | currency | commonMain | - | - | - | todo | - | USD-pivot conversion; summation order is part of the contract. |
| app/dime/Data/CurrencyPreferences.swift | 496 | currency | commonMain | - | - | - | todo | - | CurrencyDigits, AmountEntry, CalculatorExpression (needs a decimal type: dependency gate). Formatters are platform-specific. |
| app/dime/Data/DataController.swift | 4146 | data-store | commonMain | - | - | - | todo | - | 4,146 lines covering store setup, CloudKit, recurring, budgets, insights, log totals, line graphs, accounts, templates and demo data. Split by area during spec. Core Data/CloudKit parts are replaced per the backend-sync decision. `currencyForNewTransaction()` returns `mainCurrency` (lines 2329-2331), unlike `docs/multi-currency.md:44` (X-12). Recurring 60 s fallback at lines 1137-1146. |
| app/dime/Data/DataIntegrityLog.swift | 423 | data-integrity | commonMain | - | - | - | todo | - | Redaction and token rules are pure. The Sentry sink is expect/actual. CloudKit error parsing is iOS-only. Redaction must satisfy `docs/privacypolicy.md:26` (X-11). |
| app/dime/Data/ExchangeRateStore.swift | 654 | exchange-rates | commonMain | - | - | - | todo | - | HTTP client, JSON parsing and file cache. HTTP and serialization libraries are dependency gates. |
| app/dime/Data/Helper.swift | 387 | data-model | commonMain | - | - | - | todo | - | Mixed: display fallbacks, recurrence dates, template limit, budget endDate, rollover (RolloverBudget/BudgetRollover/RolloverChange), DeleteCategoryFate. |
| app/dime/Data/MainCurrencyChange.swift | 250 | main-currency-change | commonMain | - | - | - | todo | - | The waitingForICloud precondition depends on the backend-sync design. |
| app/dime/Data/MainModel.xcdatamodeld/.xccurrentversion | 8 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 2.xcdatamodel/contents | 53 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 3.xcdatamodel/contents | 54 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 4.xcdatamodel/contents | 55 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 5.xcdatamodel/contents | 61 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 6.xcdatamodel/contents | 74 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/MainModel.xcdatamodeld/MainModel 7.xcdatamodel/contents | 75 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. Category delete cascades to Budget, Transactions and Templates (lines 33-35); Android schema must match what `deleteCategory(fate:)` expects (DOM-29). |
| app/dime/Data/MainModel.xcdatamodeld/MainModel.xcdatamodel/contents | 30 | data-model | commonMain | - | - | - | todo | - | Core Data schema version; current is v7. Maps to the shared DB schema. |
| app/dime/Data/ReceiptScanner.swift | 761 | receipt-scan | commonMain | - | - | - | todo | - | Parsing, drafts and prompt are pure. OCR and the model reader are expect/actual. NSDataDetector needs a replacement. |
| app/dime/Data/StoreSnapshot.swift | 261 | data-store | stays-native | - | - | - | todo | - | Core Data/SQLite pre-migration snapshots. Android equivalent is decided with the database choice. |
| app/dime/DeviceModels.json | 502 | support | stays-native | - | - | - | todo | - | iOS hardware ids for support email. Android uses Build.MODEL. |
| app/dime/Fonts/Allo-Bold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Allo-Medium.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Allo-OFL.txt | 93 | typography | compose | - | - | - | todo | - | OFL licence text. |
| app/dime/Fonts/Allo-Regular.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Allo-SemiBold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/AtkinsonHyperlegibleNext-Bold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/AtkinsonHyperlegibleNext-Medium.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/AtkinsonHyperlegibleNext-OFL.txt | 93 | typography | compose | - | - | - | todo | - | OFL licence text. |
| app/dime/Fonts/AtkinsonHyperlegibleNext-Regular.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/AtkinsonHyperlegibleNext-SemiBold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Fraunces-Bold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Fraunces-Medium.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Fraunces-OFL.txt | 93 | typography | compose | - | - | - | todo | - | OFL licence text. |
| app/dime/Fonts/Fraunces-Regular.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/Fraunces-SemiBold.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Fonts/GeistPixel-OFL.txt | 93 | typography | compose | - | - | - | todo | - | OFL licence text. |
| app/dime/Fonts/GeistPixel-Square.ttf | - | typography | compose | - | - | - | todo | - | Bundled font (OFL). |
| app/dime/Info.plist | 65 | config | stays-native | - | - | - | todo | - | URL scheme, quick actions, fonts, background modes. `NSUserActivityTypes` entry `RecentTransactionConfigurationIntent` (line 22) is stale, not in the intent definition (CFG-08). `PhotosPicker` is used with no photo-library usage string; camera string mentions Apple Intelligence (CFG-09). |
| app/dime/Models/BudgetTimeFrame.swift | 15 | time-frames | commonMain | - | - | - | todo | - |  |
| app/dime/Models/CategoryCreationErrors.swift | 12 | categories | commonMain | docs/specs/categories.md | fixtures/categories/add-*.json | domain/category/CategoryError.kt | spec | - | Spec awaits owner approval. Fixtures pass on iOS and the Kotlin port passes them in commonTest (F1 pilot, branch cg/F1-categories-pilot); the statuses move one gate at a time after approval. |
| app/dime/Models/ChartTimeFrame.swift | 12 | time-frames | commonMain | - | - | - | todo | - |  |
| app/dime/Models/Currency.swift | 52 | currency | commonMain | - | - | - | todo | - | 180 codes and knownCode. Names and symbols come from the platform locale (expect/actual). |
| app/dime/Models/FilterType.swift | 32 | log | commonMain | - | - | - | todo | - | SF Symbol names need an Android icon mapping. |
| app/dime/Models/Line.swift | 18 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Models/PowerCategory.swift | 85 | categories | commonMain | docs/specs/categories.md | fixtures/categories/suggestions.json | domain/category/SuggestedCategory.kt | spec | - | SuggestedCategory lists (12 expense, 6 income). Spec awaits owner approval; fixtures and port done in the F1 pilot. |
| app/dime/Models/SupportEmail.swift | 30 | support | androidMain | - | - | - | todo | - | mailto builder; body fields are platform-specific. |
| app/dime/Models/TimeFrame.swift | 16 | time-frames | commonMain | - | - | - | todo | - |  |
| app/dime/PrivacyInfo.xcprivacy | 51 | config | stays-native | - | - | - | todo | - | Android counterpart is the Play Data safety form. |
| app/dime/SceneDelegate.swift | 129 | app-lock | compose | - | - | - | todo | - | Lock overlay window above sheets and quick-action handling. Android: overlay + FLAG_SECURE + shortcuts.xml. |
| app/dime/SceneDelegate~.swift | 39 | dead-code | delete | - | - | - | todo | - | Not in the Xcode project; never compiled. |
| app/dime/SentryBootstrap.swift | 160 | crash-reporting | androidMain | - | - | - | todo | - | Sentry init and event scrubbing. Scrub rules can be commonMain (S11-T08). Android Sentry setup deferred (ISSUE-02). Privacy policy forbids amounts, notes, dates, currencies, names and typed text in reports (`docs/privacypolicy.md:26`, X-11). |
| app/dime/Shortcuts/Actions/BudgetInsightsIntent.swift | 159 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Shortcuts/Actions/GetInsightsIntent.swift | 226 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Shortcuts/Actions/NewTransactionIntent.swift | 345 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Shortcuts/Actions/OpenNewExpenseIntent.swift | 40 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Shortcuts/ShortcutsEntities.swift | 591 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Shortcuts/ShortcutsProvider.swift | 30 | siri-shortcuts | stays-native | - | - | - | todo | - | App Intents. Android App Actions parity needs a decision. |
| app/dime/Utilities/AlertToast.swift | 767 | design-system | compose | - | - | - | todo | - | Vendored toast library; use a Material Snackbar. |
| app/dime/Utilities/AppVersion.swift | 19 | support | androidMain | - | - | - | todo | - |  |
| app/dime/Utilities/Authentication.swift | 171 | app-lock | commonMain | - | - | - | todo | - | The grace-period state machine is pure (clock injected). The biometric prompt is androidMain. Settings live in the standard store, not the app group. |
| app/dime/Utilities/BottomSheet.swift | 141 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Utilities/CSVImport.swift | 672 | csv-import-export | commonMain | - | - | - | todo | - | CSVTable, ColumnMapping, ImportParsing, ImportParseResult, CSVExport. |
| app/dime/Utilities/Color.swift | 294 | design-system | compose | - | - | - | todo | - | The palette, colour migration map and nextExpenseColour go to commonMain. Colour tokens go to the Compose theme. One income colour (plan decision 5, ISSUE-06). The palette and nextExpenseColour are in `domain/category/CategoryColours.kt` (F1 pilot, `fixtures/categories/colour-*.json`); the legacy colour map stays with data migration. |
| app/dime/Utilities/DynamicType.swift | 31 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Utilities/EmailExtensions.swift | 67 | support | androidMain | - | - | - | todo | - | Device model lookup and bundle info. |
| app/dime/Utilities/FontExtension.swift | 167 | typography | compose | - | - | - | todo | - | AppFont raw values 0-5 must not change (commonMain enum). |
| app/dime/Utilities/KeyboardHeightHelper.swift | 177 | transaction-entry | compose | - | - | - | todo | - | Caches the keyboard height for number-pad sizing. Android uses IME insets. |
| app/dime/Utilities/OffsetHelper.swift | 77 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Utilities/PullToSearch.swift | 168 | search | compose | - | - | - | todo | - |  |
| app/dime/Utilities/SKProduct-LocalizedPrice.swift | 17 | tip-jar | androidMain | - | - | - | todo | - | Play Billing formatted price. Deferred with the tip jar (ISSUE-01). |
| app/dime/Utilities/StringExtension.swift | 63 | design-system | commonMain | - | - | - | todo | - | Emoji filtering goes to commonMain; text measurement and textToImage are UI-only. |
| app/dime/Utilities/TabBarHiding.swift | 490 | app-shell | compose | - | - | - | todo | - | UIKit tab-bar control and side-bar adaptation. |
| app/dime/Utilities/TestDragToAdd.swift | 238 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Utilities/TransactionSearchQuery.swift | 862 | search | commonMain | - | - | - | todo | - | Locale month and weekday names are expect/actual. Has no native tests. |
| app/dime/Utilities/URLExtension.swift | 15 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Utilities/ViewExtension.swift | 1415 | design-system | compose | - | - | - | todo | - | Glass components, GlassDatePicker (firstWeekday), EmptyStateView. Utilities.overrideDisplayMode is dead code. |
| app/dime/Utilities/Wiggle.swift | 54 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Views/AccountsView.swift | 1221 | accounts | compose | - | - | - | todo | - |  |
| app/dime/Views/BudgetModel.swift | 545 | budgets | commonMain | - | - | - | todo | - | BudgetPeriod, Snapshot, Status, Formatter and the spending predicate are pure. Meter and tile views go to compose. |
| app/dime/Views/BudgetView.swift | 828 | budgets | compose | - | - | - | todo | - | Extract view logic: canReach, averages, forecast. |
| app/dime/Views/CategoryView.swift | 1788 | categories | compose | docs/specs/categories.md | fixtures/categories/*.json | domain/category/**; androidApp ui/category/** | spec | - | Extract validation/save, reorder, colour allocation and suggestions. Commented-out OpenAI code is dead. Port fixes case-insensitive duplicates and index-0 removal (plan decisions 3 and 5; ISSUE-04, ISSUE-05). ISSUE-07 is the app icon, not this file (see the spec). F1 pilot: spec awaits owner approval; fixtures pass on iOS; domain passes them on both KMP targets; Android screen tested on Robolectric. Visual parity with iOS screenshots not done. |
| app/dime/Views/CustomTabBar.swift | 264 | app-shell | compose | - | - | - | todo | - |  |
| app/dime/Views/HomeView.swift | 492 | app-shell | compose | - | - | - | todo | - | Deep-link router (ignores query parameters), AppLockView, receipt island. Android honours query parameters (plan decision 6; ISSUE-08, ISSUE-09). |
| app/dime/Views/ImportDataView.swift | 1497 | csv-import-export | compose | - | - | - | todo | - | Extract duplicate detection, category/account linking and runImport to commonMain. |
| app/dime/Views/InsightsStyle.swift | 81 | insights | compose | - | - | - | todo | - | InsightsFormatter goes to commonMain. |
| app/dime/Views/InsightsView.swift | 2760 | insights | compose | - | - | - | todo | - | Extract InsightsPeriod, Projection, CashFlow, RecurringCharge and aggregates to commonMain. |
| app/dime/Views/LineGraph.swift | 284 | log | compose | - | - | - | todo | - |  |
| app/dime/Views/Localizable.strings | 483 | dead-code | delete | - | - | - | todo | - | Not referenced by the Xcode project (orphan, UTF-16). |
| app/dime/Views/LogView.swift | 2367 | log | compose | - | - | - | todo | - | Extract the search predicate, filters and totals. |
| app/dime/Views/NewBudgetView.swift | 1643 | budgets | compose | - | - | - | todo | - | Extract computedStartDate, save mapping and rollover notices. |
| app/dime/Views/ReceiptCameraView.swift | 971 | receipt-scan | androidMain | - | - | - | todo | - | CameraX and Photo Picker. Uses `PhotosPicker` (line 943) without a photo-library usage string; Android Photo Picker needs no storage permission [ASSUMPTION] (CFG-09). |
| app/dime/Views/Settings/Settings Subviews/ExportPeriodSheet.swift | 407 | csv-import-export | compose | - | - | - | todo | - | ExportCatalog and ExportCSV go to commonMain. |
| app/dime/Views/Settings/Settings Subviews/SettingsAppIconView.swift | 99 | appearance | androidMain | - | - | - | todo | - | Alternate icons via activity-alias (in scope, plan decision 7). |
| app/dime/Views/Settings/Settings Subviews/SettingsAppearanceView.swift | 123 | appearance | compose | - | - | - | todo | - | Theme and font. |
| app/dime/Views/Settings/Settings Subviews/SettingsAuthenticationView.swift | 85 | app-lock | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsBackupsView.swift | 157 | backups | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsCloudView.swift | 135 | sync | compose | - | - | - | todo | - | CloudKit status becomes Firebase sync status (local emulators; plan decision 9, ISSUE-10). |
| app/dime/Views/Settings/Settings Subviews/SettingsCurrencyView.swift | 132 | main-currency-change | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsEraseView.swift | 100 | erase-data | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsExchangeRatesView.swift | 108 | exchange-rates | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsFeatureLabView.swift | 133 | feature-lab | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsHapticsView.swift | 99 | appearance | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsNotificationView.swift | 593 | notifications | compose | - | - | - | todo | - | NotificationScheduler logic goes to commonMain; scheduling goes to androidMain. |
| app/dime/Views/Settings/Settings Subviews/SettingsNumberEntryView.swift | 97 | transaction-entry | compose | - | - | - | todo | - | Default 1 here vs 2 seeded on first launch. |
| app/dime/Views/Settings/Settings Subviews/SettingsQuickAddView.swift | 343 | quick-add | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsSubviewModifier.swift | 153 | settings | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/Settings Subviews/SettingsUpcomingView.swift | 70 | upcoming | compose | - | - | - | todo | - | Reads showUpcomingTransactions as false when unset; the rest of the app defaults to true. Decision: default true (plan decision 1, ISSUE-03). |
| app/dime/Views/Settings/Settings Subviews/SettingsWeekStartView.swift | 137 | time-frames | compose | - | - | - | todo | - |  |
| app/dime/Views/Settings/SettingsView.swift | 851 | settings | compose | - | - | - | todo | - |  |
| app/dime/Views/Shapes/CustomCapsule.swift | 60 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Views/Shapes/DonutSemicircle.swift | 95 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Views/Shapes/PencilShape.swift | 74 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Views/Shapes/Ring.swift | 35 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. |
| app/dime/Views/Shapes/RoundedTriangle.swift | 59 | insights | compose | - | - | - | todo | - |  |
| app/dime/Views/SingleTransactionPhotoView.swift | 154 | log | compose | - | - | - | todo | - | Image render, then save to MediaStore. |
| app/dime/Views/TestView.swift | 54 | dead-code | delete | - | - | - | todo | - | No references outside its own file (grep, 2026-12-10). Confirm before removal. Shader playground. |
| app/dime/Views/TransactionView.swift | 2191 | transaction-entry | compose | - | - | - | todo | - | Extract submit() validation and save to commonMain. |
| app/dime/Views/UnlockManager.swift | 121 | tip-jar | androidMain | - | - | - | todo | - | StoreKit 1 tip jar. Android port deferred (ISSUE-01). |
| app/dime/Views/UpdateSheet.swift | 196 | onboarding | compose | - | - | - | todo | - | Release-note content is iOS-specific. |
| app/dime/Views/WelcomeSheetView.swift | 167 | onboarding | compose | - | - | - | todo | - |  |
| app/dime/dime.entitlements | 22 | config | stays-native | - | - | - | todo | - | App group, iCloud/CloudKit, KVS, aps-environment. |
| app/dime/dimeApp.swift | 147 | app-shell | compose | - | - | - | todo | - | Composition root and StoreLoadFailedView. Init wiring maps to the Android Application/MainActivity. |
| app/dime/sample.csv | 9 | csv-import-export | commonMain | - | - | - | todo | - | Legacy 5-column export. Reuse as an import fixture. |
| app/scripts/upload-dsyms.sh | 206 | crash-reporting | stays-native | - | - | - | todo | - |  |
| scripts/appstore-screenshots/captions.json | 132 | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |
| scripts/appstore-screenshots/capture.sh | 140 | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |
| scripts/appstore-screenshots/compose.swift | 568 | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |
| scripts/appstore-screenshots/generate.sh | 38 | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |
| scripts/appstore-screenshots/locales.sh | 22 | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |
| scripts/appstore-screenshots/widgets/en-GB.png | - | store-screenshots | stays-native | - | - | - | todo | - | App Store screenshot pipeline (CFG-10). Nothing is published in this migration; an Android equivalent only matters if Play publishing starts. |

## Native characterization suite (`app/dimeTests`, 208 XCTest methods)

These stay in Swift. They are the source of expected values for fixtures, and their behavior cases get ported to `commonTest`.

| Test file | Tests | Area |
|---|---|---|
| app/dimeTests/AccountsTests.swift | 32 | accounts |
| app/dimeTests/AppLockGracePeriodTests.swift | 5 | app-lock |
| app/dimeTests/AutoCategorizerTests.swift | 27 | auto-categorise |
| app/dimeTests/BackupRoundTripTests.swift | 13 | backups |
| app/dimeTests/BudgetRolloverTests.swift | 7 | budgets |
| app/dimeTests/CSVCurrencyTests.swift | 8 | csv-import-export |
| app/dimeTests/CurrencyConverterTests.swift | 8 | currency |
| app/dimeTests/CurrencyPreferencesTests.swift | 20 | currency |
| app/dimeTests/DataIntegrityLogTests.swift | 8 | data-integrity |
| app/dimeTests/DeleteCategoryTests.swift | 3 | categories |
| app/dimeTests/ExchangeRateStoreTests.swift | 14 | exchange-rates |
| app/dimeTests/MainCurrencyChangeTests.swift | 9 | main-currency-change |
| app/dimeTests/MoneySummingEquivalenceTests.swift | 8 | data-store |
| app/dimeTests/QuickAddTemplateTests.swift | 8 | quick-add |
| app/dimeTests/ReceiptScannerTests.swift | 22 | receipt-scan |
| app/dimeTests/StoreMigrationTests.swift | 16 | data-model |
