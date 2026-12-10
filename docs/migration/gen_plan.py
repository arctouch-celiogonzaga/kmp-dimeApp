"""Fills the task tables and YAML in docs/migration/plan.md from the task list below. Run: python3 docs/migration/gen_plan.py"""
import json, os, re

HERE = os.path.dirname(os.path.abspath(__file__))
T = "app/dimeTests/"

def case(s):
    s = re.sub(r"^test", "", s)
    return re.sub(r"(?<!^)(?=[A-Z])", " ", s).lower()

def tests(file, names):
    return [f"{case(n)} ({T}{file}::{n})" for n in names.split()]

# fields: id, title, desc, ios, ac, cases, start, footprint, size, iso, spec, verif, plat, deps, impact
TASKS = []
def task(id, title, desc, ios, ac, cases, start, footprint, size, iso, spec, verif, plat, deps, impact):
    TASKS.append(dict(id=id, title=title, description=desc, ios_reference=ios, acceptance_criteria=ac,
                      behavior_cases=cases, starting_state=start, expected_footprint=footprint, size=size,
                      isolation=iso, spec_clarity=spec, verifiability=verif, platform_surface=plat,
                      dependencies=deps, impact_if_wrong=impact))

SH = "shared/src/commonMain/kotlin/"
ST = "shared/src/commonTest/kotlin/"
AN = "androidApp/src/main/kotlin/"
SHARED_AC = ["Ported cases pass in `:shared:allTests` on Android and iosSimulatorArm64",
             "No Android or Apple imports in commonMain"]
F = "foundation-only"
BASE = "S0-T03 (shared module) and S0-T07 (fixture harness) merged"

# ---------------- Slice 0: foundations ----------------
task("S0-T01", "Record the three owner decisions as ADRs and update AGENTS.md",
     "Write decision records for native Jetpack Compose UI, backend sync, and porting the on-device AI features. Update the AGENTS.md layout and project-config.mdc to drop composeApp.",
     "AGENTS.md; .cursor/rules/project-config.mdc", ["Three ADRs in docs/migration/decisions/ with context, decision, consequences",
     "AGENTS.md and project-config.mdc no longer list a shared composeApp", "Owner approves the PR"],
     ["n/a (documentation)"], "Ledger merged", ["docs/migration/decisions/*.md", "AGENTS.md", ".cursor/rules/project-config.mdc"],
     "S", "cross-cutting", "fully-specified", "manual-only", "pure-kotlin", "none", "medium")
task("S0-T02", "Approve the shared and Android dependency set",
     "Pick and approve: database (SQLDelight or Room KMP), date (kotlinx-datetime), money representation (Double parity vs decimal library), HTTP (Ktor) and serialization, DI (Koin or manual), settings storage, chart rendering, confetti.",
     "app/dime/Data/CurrencyPreferences.swift (decimal use); app/dime/Data/MainModel.xcdatamodeld (attribute types)",
     ["ADR per choice with version, licence, maintenance, advisories checked (Rule-01 dependency quick-scan)", "Money-representation ADR states how bit-exact parity with iOS sums is kept"],
     ["sequential summation must match iOS (MoneySummingEquivalenceTests)"], "S0-T01 merged", ["docs/migration/decisions/*.md"],
     "M", "cross-cutting", "needs-decision", "manual-only", "third-party-sdk", ["S0-T01"], "high")
task("S0-T03", "Create the Gradle build and the shared KMP module",
     "Gradle wrapper, version catalog, `shared` module with Android and iOS (iosArm64, iosSimulatorArm64) targets, empty commonMain/commonTest with one smoke test.",
     "AGENTS.md Commands section", ["`./gradlew :shared:allTests` passes locally", "iOS `dime` scheme still builds unchanged", "AGENTS.md Commands updated"],
     ["n/a (scaffold)"], "S0-T02 approved", ["settings.gradle.kts", "build.gradle.kts", "gradle/libs.versions.toml", "shared/build.gradle.kts"],
     "M", "multi-module", "minor-gaps", "unit-testable", "expect-actual", ["S0-T02"], "high")
task("S0-T04", "Create the Android app module",
     "Android application module with Jetpack Compose and Material 3 showing an empty screen; depends on `shared`.",
     "app/dime/dimeApp.swift", ["`./gradlew :androidApp:assembleDebug` passes", "App launches on an emulator (screenshot)",
     "applicationId is `com.rafaelsoh.dime`, minSdk is 26, module is `androidApp` (owner decision 8)"],
     ["n/a (scaffold)"], "S0-T03 merged", ["androidApp/**"],
     "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S0-T03"], "high")
task("S0-T05", "Add a Gradle CI workflow",
     "GitHub Actions job running allTests, testDebugUnitTest, assembleDebug and the quality tasks next to the existing iOS workflow.",
     ".github/workflows/ios.yml", ["Workflow green on the PR", "ios.yml unchanged"], ["n/a"], "S0-T04 merged",
     [".github/workflows/android.yml"], "S", "cross-cutting", "minor-gaps", "manual-only", "pure-kotlin", ["S0-T04"], "medium")
task("S0-T06", "Install quality tooling",
     "ktlint, detekt, Kover, Konsist via the harness install skills.", ".cursor/skills/quality/install-quality-tooling",
     ["Quality tasks run in CI", "No suppressions added"], ["n/a"], "S0-T05 merged", ["build files", "config/detekt", "konsist tests"],
     "M", "multi-module", "minor-gaps", "unit-testable", "third-party-sdk", ["S0-T05"], "medium")
task("S0-T07", "Fixture harness for characterization data",
     "Load JSON fixtures from fixtures/ in commonTest on every target; document how expected values are exported from the iOS tests.",
     "app/dimeTests/* (in-memory /dev/null store with demo data)", ["A sample fixture loads in commonTest on Android and iOS", "README in fixtures/ explains the export"],
     ["n/a"], "S0-T03 merged", ["fixtures/README.md", ST + "fixtures/FixtureLoader.kt", "expect/actual file reader"],
     "M", "multi-module", "minor-gaps", "unit-testable", "expect-actual", ["S0-T03"], "medium")
task("S0-T08", "Shared domain entities matching Core Data model v7",
     "Plain Kotlin types for Transaction, Category, Budget, Account, QuickAddTemplate and their optional fields as in model v7.",
     "app/dime/Data/MainModel.xcdatamodeld/MainModel 7.xcdatamodel/contents", ["Every v7 attribute has a field with matching optionality", "Mapping table in docs/specs/data-model.md"],
     tests("StoreMigrationTests.swift", "testModelThreeOnlyAddsAnOptionalCurrencyToTransactions testModelFiveOnlyAddsOptionalRolloverToBudgets testCurrentModelOnlyAddsAccountsAndTransfers testModelSevenOnlyAddsAnOptionalIconToAccounts"),
     BASE, [SH + "model/*.kt", "docs/specs/data-model.md"],
     "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", F, "high")
task("S0-T09", "Android persistence: schema and repositories",
     "Database schema and repository interfaces in commonMain with the Android implementation; iOS keeps Core Data for now.",
     "app/dime/Data/DataController.swift (store setup, fetches)", ["CRUD tests for every entity pass", "Repository interfaces have no database types in signatures"],
     ["records survive process restart", "deleting a category or account follows the fate rules (see S1-T21, S1-T23)"],
     "S0-T08 merged", [SH + "data/*.kt", "shared/src/androidMain/kotlin/data/*.kt"],
     "L", "multi-module", "minor-gaps", "unit-testable", "third-party-sdk", ["S0-T02", "S0-T08"], "high")
task("S0-T10", "Settings store with first-launch defaults",
     "Key-value settings behind an interface; seed the same first-launch defaults as iOS.",
     "app/dime/ContentView.swift:138-165; app/dime/Views/LogView.swift:912; app/dime/Views/Settings/Settings Subviews/SettingsUpcomingView.swift:64",
     ["Defaults seeded once: firstWeekday=1, haptics=1, firstDayOfMonth=1, notificationOption=1, confetti=false, chromatic=false, showCents=true, animated=true, numberEntryType=2, showUpcomingTransactions=true",
      "Every screen reads showUpcomingTransactions as true when unset (owner decision 1, ISSUE-03)"],
     ["Given a fresh install, when the app starts twice, then the defaults are written once and a user-changed value survives the second start",
      "Given showUpcomingTransactions was never set, when the Log and the Upcoming settings screen read it, then both get true"],
     "S0-T03 merged", [SH + "settings/*.kt", ST + "settings/*Test.kt"],
     "M", "single-module", "fully-specified", "unit-testable", "expect-actual", ["S0-T02", "S0-T03"], "medium")
task("S0-T11", "Android composition root and DI",
     "Wire repositories, settings and dispatchers in the Application / MainActivity.", "app/dime/dimeApp.swift",
     ["App starts with the graph built once", "ViewModels receive dependencies by constructor"], ["n/a"], "S0-T04 and S0-T09 merged",
     [AN + "DimeApplication.kt", AN + "di/*.kt"], "S", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T04", "S0-T09"], "medium")
task("S0-T12", "Compose design system: colours, typography, components",
     "Theme from the asset colour sets (light/dark), six AppFont families with stable raw values 0-5, toast/confirmation sheet equivalents.",
     "app/dime/Utilities/Color.swift; app/dime/Utilities/FontExtension.swift; app/dime/Fonts/*; app/dime/Assets.xcassets (colour sets)",
     ["Every colour set has a token", "Font choice persists by raw value", "Preview screenshots in PR"],
     ["AppFont raw values 0-5 map to the same families as iOS"], "S0-T04 merged", [AN + "designsystem/**", "androidApp/src/main/res/font/*"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T04"], "medium")
task("S0-T13", "Navigation shell and deep-link routes",
     "Bottom navigation matching the iOS tab bar and routes for dimeapp:// newExpense, search, insights, budget, quickAdd.",
     "app/dime/Views/CustomTabBar.swift; app/dime/Views/HomeView.swift (deep-link router); app/dime/Info.plist (URL scheme)",
     ["Instrumented test opens each of the 5 hosts and lands on the iOS destination", "`budget=<name>` opens that budget's detail (owner decision 6, ISSUE-08)",
      "`quickAdd` opens the Settings tab, as on iOS (`HomeView.swift:318`)"],
     ["Given a budget named \"Food\", when dimeapp://budget?budget=Food opens, then the Food budget detail shows",
      "Given no budget named \"Rent\", when dimeapp://budget?budget=Rent opens, then the Budget tab shows"],
     "S0-T12 merged", [AN + "navigation/**"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T04", "S0-T12"], "medium")
task("S0-T14", "Convert the 28 localizations to Android resources",
     "Script that converts Localizable.strings / .stringsdict to values-xx/strings.xml and plurals, plus a check that keys match.",
     "app/Localizations/*", ["All 28 locales generate", "Placeholders converted (%@ to %s, positional args)", "Plural rules preserved"],
     ["a key missing in a locale falls back to English"], "S0-T04 merged", ["scripts/convert-strings.*", "androidApp/src/main/res/values-*/strings.xml"],
     "M", "single-module", "minor-gaps", "unit-testable", "android-sdk", ["S0-T04"], "medium")
task("S0-T15", "Injected clock, calendar and dispatchers",
     "Clock and first-weekday-aware calendar interfaces for commonMain with platform actuals.", "app/dime/Utilities/Authentication.swift; app/dime/Models/TimeFrame.swift",
     ["Fake clock usable in commonTest", "firstWeekday setting drives week start"], ["week starts on the configured weekday"], BASE,
     [SH + "time/*.kt"], "S", "single-unit", "fully-specified", "unit-testable", "expect-actual", F, "medium")
task("S0-T16", "iOS host links the shared framework (no behavior switch)",
     "Embed the shared framework in app/dime.xcodeproj without calling it yet, keeping the release build intact.",
     "app/dime.xcodeproj; .github/workflows/ios.yml", ["`dime` scheme builds and its 208 tests pass", "No signing, entitlement or bundle-id change"],
     ["n/a"], "S0-T03 merged", ["app/dime.xcodeproj/project.pbxproj", "shared/build.gradle.kts"],
     "M", "cross-cutting", "minor-gaps", "manual-only", "expect-actual", ["S0-T03"], "high")

# ---------------- Slice 1: domain core ----------------
task("S1-T01", "Time-frame enums", "Port TimeFrame, BudgetTimeFrame, ChartTimeFrame with their stored raw values.",
     "app/dime/Models/TimeFrame.swift; BudgetTimeFrame.swift; ChartTimeFrame.swift", ["Raw values identical to Swift"] + SHARED_AC,
     ["Given TimeFrame raw values \"today\", \"this week\", \"this month\", \"this year\", when each is decoded, then day, week, month, year come back (`TimeFrame.swift:11-16`)",
      "Given BudgetTimeFrame raw values \"Daily\", \"Weekly\", \"Monthly\", \"Yearly\" and ChartTimeFrame \"week\", \"month\", \"year\", when decoded, then each matches its case",
      "Given an unknown raw value such as \"fortnight\", when decoded, then the result is null; Swift has only the synthesized failable init, so callers choose the fallback"], BASE, [SH + "timeframe/*.kt", ST + "timeframe/*Test.kt"],
     "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T02", "Log filter and category-error enums", "Port FilterType and CategoryCreationErrors (icon names as string ids).",
     "app/dime/Models/FilterType.swift; app/dime/Models/CategoryCreationErrors.swift", ["Cases and raw values identical"] + SHARED_AC,
     ["every case exists with the Swift raw value"], BASE, [SH + "log/FilterType.kt", SH + "category/CategoryCreationError.kt"],
     "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T03", "Currency catalogue and fraction digits", "Port the 180 currency codes, knownCode and CurrencyDigits.",
     "app/dime/Models/Currency.swift; app/dime/Data/CurrencyPreferences.swift (CurrencyDigits)", ["Same 180 codes", "Fraction digits match Swift for every code"] + SHARED_AC,
     tests("CurrencyPreferencesTests.swift", "testFractionDigits testZeroDecimalCurrencies"), BASE, [SH + "currency/Currency.kt", SH + "currency/CurrencyDigits.kt"],
     "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T04", "Amount digit entry", "Port AmountEntry (typing digits into an amount respecting currency decimals).",
     "app/dime/Data/CurrencyPreferences.swift (AmountEntry)", SHARED_AC,
     tests("CurrencyPreferencesTests.swift", "testTwoDigitEntryIsUnchanged testEntryFollowsTheCurrencysDigits testTruncatingToFewerDigits testTypingNumbers testStartingFromAnAmount"),
     "S1-T03 merged", [SH + "currency/AmountEntry.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T03"], "medium")
task("S1-T05", "Number-pad calculator expression", "Port CalculatorExpression (operators, precedence, single rounding, equals).",
     "app/dime/Data/CurrencyPreferences.swift (CalculatorExpression)", SHARED_AC,
     tests("CurrencyPreferencesTests.swift", "testSplittingABill testTimesAndDivideGoFirst testRoundsOnceAtTheEnd testAnOperatorWaitingForItsNumberIsIgnored testASecondOperatorReplacesTheFirst testAnOperatorNeedsANumberFirst testAmountsTakeTheCurrencysDecimalsAndFactorsTakeMore testDeleteRemovesOperatorsToo testWhatCantBeWorkedOut testEqualsPutsTheTotalInPlaceOfTheSum testEqualsLeavesWholeTotalsWithoutDecimals"),
     "S1-T04 merged; money representation ADR (S0-T02)", [SH + "currency/CalculatorExpression.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T04", "S0-T02"], "medium")
task("S1-T06", "USD-pivot currency converter", "Port CurrencyConverter with sequential summation, exclusion counting and report merging.",
     "app/dime/Data/CurrencyConverter.swift", ["Totals bit-identical to iOS fixtures"] + SHARED_AC,
     tests("CurrencyConverterTests.swift", "testAmountsInTheMainCurrencyAreUntouched testTotalsMatchAddingUpDirectly testForeignAmountsWithoutARateAreExcludedAndCounted testCrossRatesGoThroughTheDollar testUnusableRatesAreNeverTreatedAsOneToOne testMainCurrencyWithoutARateExcludesOtherCurrencies testBreakdownAmountsMatchTotals testReportsMerge"),
     "S1-T03 merged", [SH + "currency/CurrencyConverter.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T03"], "medium")
task("S1-T07", "Default and recent currency", "Port last-used/main default and the recent-currencies list over the settings interface.",
     "app/dime/Data/CurrencyPreferences.swift", SHARED_AC, tests("CurrencyPreferencesTests.swift", "testDefaultCurrencyIsTheLastUsedOneOrTheMainOne testRecentCurrencies"),
     "S0-T10 merged", [SH + "currency/CurrencyPreferences.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S0-T10"], "low")
task("S1-T08", "Display titles for uncategorised items and templates", "Port the Uncategorised fallback and template display-title rule.",
     "app/dime/Data/Helper.swift", SHARED_AC, tests("QuickAddTemplateTests.swift", "testATemplateWithoutANoteIsNamedAfterItsCategoryOrItsType"),
     BASE, [SH + "transaction/DisplayTitle.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T09", "Recurrence next-date math", "Port recurrence date computation for recurring types 1/2/3.",
     "app/dime/Data/Helper.swift (recurrence dates)", ["Next dates match Swift for month-end and leap-year fixtures"] + SHARED_AC,
     ["month-end anchors [derive in spec]", "leap day anchors [derive in spec]", "week anchors honour firstWeekday [derive in spec]"],
     "S0-T15 merged", [SH + "recurring/RecurrenceDates.kt"], "S", "single-unit", "minor-gaps", "unit-testable", "pure-kotlin", F, "medium")
task("S1-T10", "Recurring-transaction generation engine", "Port head-pattern generation, transfer-leg skipping and the generation gate.",
     "app/dime/Data/DataController.swift (recurring); RecurringGenerationGate", ["No duplicate or missing occurrences on fixtures"] + SHARED_AC,
     tests("AccountsTests.swift", "testRecurringGenerationSkipsTransferLegs testRecurringOccurrencesStayInTheirAccount") + tests("MainCurrencyChangeTests.swift", "testOccurrencesOfALegacyRecurringTransactionNameTheMainCurrency") + ["Given sync has not reported a first import, when 60 s pass, then generation runs anyway (iOS fallback at `DataController.swift:1137-1146`); what replaces the iCloud signal comes from S12-T01"],
     "S1-T09 and S0-T09 merged; S12-T01 decided what replaces the iCloud gate", [SH + "recurring/*.kt"], "M", "single-module", "minor-gaps", "unit-testable", "pure-kotlin", ["S1-T09", "S0-T09", "S12-T01"], "high")
task("S1-T11", "Budget periods from anchor", "Port BudgetPeriod period counting and budget endDate.",
     "app/dime/Views/BudgetModel.swift; app/dime/Data/Helper.swift", SHARED_AC,
     tests("BudgetRolloverTests.swift", "testMonthlyPeriodsCountWholeMonthsFromTheAnchor testDailyWeeklyAndYearlyPeriods"),
     "S0-T15 merged", [SH + "budget/BudgetPeriod.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "medium")
task("S1-T12", "Budget rollover carry and edits", "Port carry = balance + periods x amount - spent, snapshot spend, edit changes and applying them.",
     "app/dime/Data/Helper.swift (RolloverBudget, BudgetRollover, RolloverChange)", SHARED_AC,
     tests("BudgetRolloverTests.swift", "testCarryAddsEachPeriodsAmountToTheBalanceLessSpending testSnapshotSpendsTheBudgetPlusWhatRolledIn testChangesFromEdits testApplyingChangesMovesTheAnchorAndBalance testCarryAndLeftoverFromStoredTransactions"),
     "S1-T11 merged", [SH + "budget/Rollover.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T11"], "medium")
task("S1-T13", "Budget status thresholds and formatter", "Port BudgetStatus (near-limit 0.8, minimum elapsed 0.02) and BudgetFormatter.",
     "app/dime/Views/BudgetModel.swift", SHARED_AC,
     ["Given a weekly budget of 100 with 80 spent and 0.9 of the period elapsed, when status is computed, then it is onTrack, because near-limit needs share >= 0.8 and share > elapsed for non-daily budgets (`BudgetModel.swift:209`)",
      "Given a daily budget of 100 with 80 spent, when status is computed, then it is nearLimit",
      "Given a current budget with 10 spent and 0.02 elapsed, when the projection is computed, then it is 10, because projecting needs elapsed > 0.02 (`BudgetModel.swift:197`)",
      "Given a period that is not current and is over budget, when status is computed, then it is ended, because checks run ended, over, fresh, nearLimit, abovePace, onTrack (`BudgetModel.swift:205-212`)"],
     BASE, [SH + "budget/BudgetStatus.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T14", "Account icon catalogue and name-based guess", "Port the icon list (string ids) and icon guessing from account names.",
     "app/dime/Data/Accounts.swift", SHARED_AC, tests("AccountsTests.swift", "testEveryIconExistsAndAppearsOnce testIconsAreGuessedFromNames testAccountsKeepThePickedIconAndGuessOneOtherwise"),
     BASE, [SH + "account/AccountIcons.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T15", "Account naming and ordering rules", "Port unique names including Main, new accounts last, Main first, stable scope storage.",
     "app/dime/Data/Accounts.swift", SHARED_AC, tests("AccountsTests.swift", "testNewAccountsGoLastAndMainStaysFirst testAccountNamesMustBeUniqueIncludingMain testScopeStorageIsStable"),
     BASE, [SH + "account/AccountRules.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T16", "Category validation", "Port category name/emoji validation and duplicate check.",
     "app/dime/Views/CategoryView.swift; app/dime/Utilities/StringExtension.swift; app/dime/Models/CategoryCreationErrors.swift",
     SHARED_AC + ["Duplicate names are compared case-insensitively (owner decision 3, ISSUE-04); iOS is case-sensitive today"],
     ["Given a category \"Food\", when \"food\" is saved, then it is rejected as a duplicate",
      "Given a category \"Food\", when \"Fuel\" is saved, then it is accepted",
      "Given an icon that is not a single emoji, when the category is saved, then it is rejected (error cases in `CategoryCreationErrors.swift`)"],
     "S1-T02 merged", [SH + "category/CategoryValidation.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T02"], "low")
task("S1-T17", "Category colour palette and allocation", "Port palette, legacy colour migration map and nextExpenseColour.",
     "app/dime/Utilities/Color.swift; app/dime/Views/CategoryView.swift:618,1756",
     SHARED_AC + ["The three fixes from owner decision 5 are implemented, each with a test (ISSUE-05, ISSUE-06, ISSUE-07)",
                  "The canonical income colour and default icon are recorded in docs/specs/categories.md, taken from Assets.xcassets"],
     ["Given the current colour is not in the available palette, when a colour is allocated, then no palette entry is removed (iOS removes index 0)",
      "Given income categories created from the editor and from CSV import, when their colours are read, then both use the one income colour",
      "Given a new category on a fresh install, when the icon picker opens, then the default icon is one of the picker options and shows selected"],
     BASE, [SH + "category/CategoryColours.kt"], "S", "single-unit", "minor-gaps", "unit-testable", "pure-kotlin", F, "low")
task("S1-T18", "Suggested categories", "Port the 12 expense and 6 income suggested categories as string keys plus emoji.",
     "app/dime/Models/PowerCategory.swift", SHARED_AC, ["lists and order identical to Swift"], BASE, [SH + "category/SuggestedCategories.kt"],
     "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T19", "Search query parser", "Port TransactionSearchQuery including localized month and weekday names.",
     "app/dime/Utilities/TransactionSearchQuery.swift", SHARED_AC + ["New characterization tests written from Swift first (no native tests)"],
     ["month name query [derive in spec]", "weekday query [derive in spec]", "amount query [derive in spec]"],
     "S0-T15 merged", [SH + "search/*.kt"], "M", "single-unit", "minor-gaps", "unit-testable", "expect-actual", F, "medium")
task("S1-T20", "Quick-add template list rules", "Port template limit 4, renumbering, copy-from-transaction and logging a template.",
     "app/dime/Data/Helper.swift; app/dime/Data/DataController.swift (templates)", SHARED_AC,
     tests("QuickAddTemplateTests.swift", "testAddingFromATransactionCopiesItsDetailsWithoutLinkingThem testLoggingATemplateMakesAnUnlinkedTransaction testATemplateWithoutACurrencyLogsInTheMainCurrency testThereAreNeverMoreThanFourTemplates testDeletingATemplateKeepsTheRestInOrderFromZero testMovingTemplatesRenumbersThemInTheNewOrder"),
     BASE, [SH + "quickadd/*.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S1-T21", "Delete-category fate", "Port move-to-category, move-to-none and delete-with-category over the repository.",
     "app/dime/Data/Helper.swift (DeleteCategoryFate)", SHARED_AC,
     tests("DeleteCategoryTests.swift", "testMovingToAnotherCategoryKeepsTransactionsAndTemplates testMovingToNoCategoryLeavesTransactionsUncategorised testDeletingRemovesTransactionsAndTemplatesWithTheCategory"),
     "S0-T09 merged", [SH + "category/DeleteCategory.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "medium")
task("S1-T22", "Transfer rules", "Port two-leg transfers, single listing, paired deletion, editing into/out of transfers.",
     "app/dime/Data/Accounts.swift", SHARED_AC,
     tests("AccountsTests.swift", "testTransfersLeaveEveryTotalUnchanged testATransferIsTwoLegsInTheirAccounts testListsShowATransferOnce testATransferMissingItsOutgoingLegStillShows testDeletingEitherLegDeletesTheTransfer testEditingAnExpenseIntoATransferKeepsItAndAddsTheOtherLeg testEditingALegWhoseOtherHalfIsMissingRecreatesIt testEndingATransferKeepsOneLegAsATransaction"),
     "S0-T09 merged", [SH + "account/Transfers.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", F, "high")
task("S1-T23", "Account deletion", "Port moving everything to Main, transfer removal, last-used fallback.",
     "app/dime/Data/Accounts.swift", SHARED_AC,
     tests("AccountsTests.swift", "testDeletingAnAccountMovesEverythingInItToMain testDeletingAnAccountRemovesOnlyItsTransfersWithMain testDeletingAnAccountNeverCountsAsABulkDeletion testAnAccountDeletedMeanwhileIsNeitherDeletedAgainNorLinked testLastUsedAccountFallsBackToMainOnceDeleted"),
     "S1-T22 merged", [SH + "account/DeleteAccount.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T22"], "high")

# ---------------- Slice 2: transactions and log ----------------
task("S2-T01", "Log totals and category breakdown", "Repository queries for totals per time frame and breakdown including Uncategorised, summed in iOS order.",
     "app/dime/Data/DataController.swift (log totals, line graphs)", SHARED_AC,
     tests("MoneySummingEquivalenceTests.swift", "testLogTotalsAreUnchanged testCategoryBreakdownIncludesUncategorised testLineGraphsAreUnchanged testTransactionTotalsMatchReduce"),
     "S0-T09 and S1-T06 merged", [SH + "log/LogTotals.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S0-T09", "S1-T06"], "medium")
task("S2-T02", "Transaction submit validation and save", "Extract TransactionView.submit() rules into a shared use case.",
     "app/dime/Views/TransactionView.swift (submit)", SHARED_AC + ["Rules written to docs/specs/transaction-entry.md first"],
     tests("MainCurrencyChangeTests.swift", "testNewTransactionsNameTheirCurrency testTransactionsWithoutAChosenCurrencyUseTheMainOne") + ["zero amount rejected [derive in spec]"],
     "S0-T09 and S1-T04 merged", [SH + "transaction/SaveTransaction.kt"], "M", "single-module", "minor-gaps", "unit-testable", "pure-kotlin", ["S0-T09", "S1-T04"], "medium")
task("S2-T03", "Number pad", "Compose number pad with digit and calculator modes (numberEntryType).",
     "app/dime/Components/Transactions/NumberPad.swift; app/dime/Views/Settings/Settings Subviews/SettingsNumberEntryView.swift",
     ["Compose UI test types an amount and an expression", "Screenshots both modes"], ["calculator equals replaces the sum with its total"],
     "S1-T05 and S0-T12 merged", [AN + "transaction/NumberPad.kt"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S1-T05", "S0-T12"], "low")
task("S2-T04", "Transaction entry screen", "Full new/edit transaction flow: category, currency, account, date, recurrence, note.",
     "app/dime/Views/TransactionView.swift; app/dime/Components/Transactions/*", ["Parity checklist vs iOS screen signed off", "Screenshots light/dark"],
     ["edit keeps unchanged fields", "currency picker shows recents first"], "S2-T02 and S2-T03 merged", [AN + "transaction/**"],
     "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S2-T02", "S2-T03", "S1-T07"], "medium")
task("S2-T05", "Log screen", "Day-grouped list, filters, totals header, upcoming section.",
     "app/dime/Views/LogView.swift", ["Parity checklist signed off", "Empty state screenshot"], ["upcoming section respects the setting default decided in S0-T10"],
     "S2-T01 and S0-T13 merged", [AN + "log/**"], "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S2-T01", "S0-T13", "S1-T01", "S1-T02"], "medium")
task("S2-T06", "Search UI", "Pull-to-search and results using the shared parser.", "app/dime/Utilities/PullToSearch.swift; app/dime/Views/LogView.swift",
     ["UI test: query filters the list"], ["empty query shows the full log"], "S2-T05 and S1-T19 merged", [AN + "search/**"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S2-T05", "S1-T19"], "low")
task("S2-T07", "Line graph", "Spending line graph per chart time frame.", "app/dime/Views/LineGraph.swift",
     ["Snapshot matches iOS shape for a fixture"], tests("MoneySummingEquivalenceTests.swift", "testLineGraphsAreUnchanged"),
     "S2-T01 merged", [AN + "log/LineGraph.kt"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S2-T01"], "low")
task("S2-T08", "Share transaction as image", "Render a transaction card and save or share it.", "app/dime/Views/SingleTransactionPhotoView.swift",
     ["Image saved to gallery on a device (screen recording)"], ["saving without permission shows an error [derive in spec]"],
     "S2-T05 merged", [AN + "log/SharePhoto.kt"], "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S2-T05"], "low")

# ---------------- Slice 3: categories and accounts ----------------
task("S3-T01", "Categories screen", "List, create, edit, reorder, suggestions.", "app/dime/Views/CategoryView.swift",
     ["Parity checklist signed off", "Screenshots"], ["suggested categories offered when list is empty"], "S1-T16, S1-T17, S1-T18 merged",
     [AN + "category/**"], "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S1-T16", "S1-T17", "S1-T18", "S0-T13"], "medium")
task("S3-T02", "Delete-category dialog", "Choose the fate of transactions when deleting a category.", "app/dime/Views/CategoryView.swift",
     ["UI test for each fate"], tests("DeleteCategoryTests.swift", "testMovingToNoCategoryLeavesTransactionsUncategorised"),
     "S1-T21 and S3-T01 merged", [AN + "category/DeleteCategoryDialog.kt"], "S", "single-module", "fully-specified", "UI/snapshot-testable", "android-sdk", ["S1-T21", "S3-T01"], "medium")
task("S3-T03", "Accounts screen", "List, create, rename, pick icon, delete.", "app/dime/Views/AccountsView.swift",
     ["UI test creates and deletes an account", "Screenshots"], tests("AccountsTests.swift", "testNewAccountsGoLastAndMainStaysFirst"),
     "S1-T14, S1-T15, S1-T23 merged", [AN + "account/**"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S1-T14", "S1-T15", "S1-T23"], "medium")
task("S3-T04", "Transfers in entry and log", "Create, edit and show transfers in the UI.", "app/dime/Views/TransactionView.swift; app/dime/Views/LogView.swift",
     ["Parity checklist signed off"], tests("AccountsTests.swift", "testListsShowATransferOnce testEndingATransferKeepsOneLegAsATransaction"),
     "S1-T22, S2-T04, S2-T05 merged", [AN + "transaction/**", AN + "log/**"], "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S1-T22", "S2-T04", "S2-T05"], "high")

# ---------------- Slice 4: budgets ----------------
task("S4-T01", "Budget spending query", "Shared spending predicate with account scope.", "app/dime/Views/BudgetModel.swift (predicate)",
     SHARED_AC, tests("AccountsTests.swift", "testBudgetsCountOnlyTheirAccounts testDeletedAccountsSpendingCountsWhereMainDoes") + tests("MoneySummingEquivalenceTests.swift", "testBudgetsAreUnchanged"),
     "S0-T09 and S1-T11 merged", [SH + "budget/BudgetSpending.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S0-T09", "S1-T11"], "medium")
task("S4-T02", "New and edit budget screen", "Types 1-4, start date, rollover toggle and notices.", "app/dime/Views/NewBudgetView.swift",
     ["UI test creates each budget type", "Screenshots"], tests("BudgetRolloverTests.swift", "testChangesFromEdits"),
     "S4-T01 and S1-T12 merged", [AN + "budget/NewBudget*.kt"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S4-T01", "S1-T12"], "medium")
task("S4-T03", "Budget list and detail", "Meters, tiles, reachability, averages and forecast.", "app/dime/Views/BudgetView.swift; app/dime/Views/BudgetModel.swift",
     ["Parity checklist signed off", "Screenshots of every status"], ["near-limit and over states render like iOS"],
     "S4-T01, S1-T13 merged", [AN + "budget/**"], "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S4-T01", "S1-T13", "S0-T13"], "medium")

# ---------------- Slice 5: insights ----------------
task("S5-T01", "Insights periods and aggregates", "Extract InsightsPeriod and aggregates; averages follow insightsAverageSpan (owner decision 2).",
     "app/dime/Views/InsightsView.swift:1008-1021 (insightsAverageSpan); app/dime/Data/DataController.swift (insights)",
     SHARED_AC + ["Averages divide by insightsAverageSpan; the legacy getInsights average is not ported as behavior"],
     tests("MoneySummingEquivalenceTests.swift", "testInsightsAreUnchanged") + [
         "Given a yearly period whose first transaction is in March and today is in June, when the average divisor is computed, then it is 4 months (March to June)",
         "Given a monthly period, firstDay the 10th and today the 20th, when the average divisor is computed, then it is 11 days (`InsightsView.swift:1019-1020`)"],
     "S2-T01 merged", [SH + "insights/*.kt"], "M", "single-module", "minor-gaps", "unit-testable", "pure-kotlin", ["S2-T01"], "medium")
task("S5-T02", "Projection, cash flow and recurring charges", "Extract the remaining Insights calculations.", "app/dime/Views/InsightsView.swift",
     SHARED_AC, ["projection for a partial month [derive in spec]", "recurring charges listed once [derive in spec]"],
     "S5-T01 merged", [SH + "insights/Projection.kt"], "M", "single-module", "minor-gaps", "unit-testable", "pure-kotlin", ["S5-T01"], "medium")
task("S5-T03", "Insights formatter", "Port InsightsFormatter number and date formatting.", "app/dime/Views/InsightsStyle.swift",
     SHARED_AC, ["showCents=false hides decimals [derive in spec]"], "S0-T15 merged", [SH + "insights/InsightsFormatter.kt"],
     "S", "single-unit", "minor-gaps", "unit-testable", "expect-actual", F, "low")
task("S5-T04", "Insights screen", "Charts, period switcher, breakdowns.", "app/dime/Views/InsightsView.swift; app/dime/Views/Shapes/RoundedTriangle.swift",
     ["Parity checklist signed off", "Screenshots"], ["empty period shows empty state"], "S5-T02, S5-T03 merged", [AN + "insights/**"],
     "L", "multi-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S5-T02", "S5-T03", "S0-T13"], "medium")

# ---------------- Slice 6: multi-currency and exchange rates ----------------
task("S6-T01", "Exchange-rate providers: URLs, day formats, parsing", "Port request building and response parsing for currency-api and Frankfurter.",
     "app/dime/Data/ExchangeRateStore.swift", SHARED_AC,
     tests("ExchangeRateStoreTests.swift", "testDaysFormatForEachProvider testRequestURLs testParsesBothProviders testRecentDaysUseExchangeAPIAndOlderDaysAreBatchedByYear"),
     BASE + "; serialization library approved", [SH + "rates/Providers.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S6-T02", "Rate lookup with date fallback", "Exact day, then earlier, then a later day within 31 days; never guess.",
     "app/dime/Data/ExchangeRateStore.swift", SHARED_AC, tests("ExchangeRateStoreTests.swift", "testLookupFallsBackToEarlierDaysThenARecentLaterDayAndNeverGuesses"),
     BASE, [SH + "rates/RateLookup.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "medium")
task("S6-T03", "Rate refresh over HTTP", "Fetch latest and missing days with mirror fallback, request limits, retries and refresh interval.",
     "app/dime/Data/ExchangeRateStore.swift", SHARED_AC,
     tests("ExchangeRateStoreTests.swift", "testRefreshFetchesLatestAndMissingDaysOnce testMirrorAndFrankfurterFallbacks testFailuresAreRetriedLaterAndCountedNotGuessed testRequestsPerRefreshAreLimited testOnlyPastDaysWithinProviderHistoryAreFetched testChangesAreLookedForAtMostOncePerInterval"),
     "S6-T01 merged; HTTP client approved", [SH + "rates/RateRefresher.kt"], "M", "single-module", "fully-specified", "unit-testable", "third-party-sdk", ["S6-T01", "S0-T02"], "medium")
task("S6-T04", "Rate cache file", "Versioned cache file shared across processes; discard corrupt or other-version caches.",
     "app/dime/Data/ExchangeRateStore.swift", SHARED_AC,
     tests("ExchangeRateStoreTests.swift", "testCacheIsSharedThroughTheFile testCorruptCacheIsDiscardedAndRefetched testCacheFromAnotherFormatVersionIsDiscarded"),
     "S6-T01 merged", [SH + "rates/RateCache.kt"], "S", "single-unit", "fully-specified", "unit-testable", "expect-actual", ["S6-T01"], "low")
task("S6-T05", "Main-currency change plans", "Relabel vs convert, batching, resume after interruption, persisted plans.",
     "app/dime/Data/MainCurrencyChange.swift", SHARED_AC,
     tests("MainCurrencyChangeTests.swift", "testRelabelOnlyRewritesTheOldCurrency testConvertOnlyLabelsTransactionsWithoutACurrency testTemplatesFollowTheSameRuleAsTransactions testChangesInBatchesAndResumesAfterAnInterruption testPlansSurviveBeingStored"),
     "S0-T09 and S8-T06 merged (backup runs first); S12-T01 decided the wait-for-sync precondition", [SH + "currency/MainCurrencyChange.kt"], "M", "single-module", "minor-gaps", "unit-testable", "pure-kotlin", ["S0-T09", "S8-T06", "S12-T01"], "high")
task("S6-T06", "Currency and exchange-rate settings screens", "Main currency picker, rate status, conversion note.",
     "app/dime/Views/Settings/Settings Subviews/SettingsCurrencyView.swift; SettingsExchangeRatesView.swift; app/dime/Components/ConversionNote.swift",
     ["UI tests", "Screenshots"], ["excluded foreign amounts show the conversion note"], "S6-T03 and S6-T05 merged", [AN + "settings/currency/**"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S6-T03", "S6-T05"], "medium")

# ---------------- Slice 7: settings ----------------
task("S7-T01", "Settings root screen", "Settings list linking to every subscreen.", "app/dime/Views/Settings/SettingsView.swift",
     ["UI test opens each entry", "Screenshot"], ["n/a"], "S0-T13 merged", [AN + "settings/SettingsScreen.kt"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T13"], "low")
task("S7-T02", "Simple preference screens", "Appearance, haptics, week start, number entry, upcoming.",
     "app/dime/Views/Settings/Settings Subviews/{SettingsAppearanceView,SettingsHapticsView,SettingsWeekStartView,SettingsNumberEntryView,SettingsUpcomingView}.swift",
     ["Each preference persists and is read by its consumer", "Screenshots"], ["defaults match S0-T10"], "S7-T01 and S0-T10 merged",
     [AN + "settings/prefs/**"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S7-T01", "S0-T10"], "low")
task("S7-T03", "Quick Add settings", "Manage up to four templates.", "app/dime/Views/Settings/Settings Subviews/SettingsQuickAddView.swift",
     ["UI test adds, reorders and deletes templates"], tests("QuickAddTemplateTests.swift", "testThereAreNeverMoreThanFourTemplates"),
     "S1-T20 and S7-T01 merged", [AN + "settings/quickadd/**"], "M", "single-module", "fully-specified", "UI/snapshot-testable", "android-sdk", ["S1-T20", "S7-T01"], "low")
task("S7-T04", "Notification schedule logic", "Port NotificationScheduler: options, 60-notification cap, 62-day look-ahead.",
     "app/dime/Views/Settings/Settings Subviews/SettingsNotificationView.swift (NotificationScheduler)", SHARED_AC + ["New characterization tests written from Swift first"],
     ["never more than 60 pending", "nothing beyond 62 days"], "S0-T15 merged", [SH + "notifications/*.kt"],
     "M", "single-unit", "minor-gaps", "unit-testable", "pure-kotlin", F, "medium")
task("S7-T05", "Android notification delivery", "Schedule with WorkManager/AlarmManager, request POST_NOTIFICATIONS, settings screen.",
     "app/dime/Views/Settings/Settings Subviews/SettingsNotificationView.swift", ["Reminder fires on a device (recording)", "Denied permission handled"],
     ["reboot keeps the schedule [derive in spec]"], "S7-T04 merged", [AN + "notifications/**"], "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S7-T04"], "medium")
task("S7-T06", "Erase all data", "Confirmation flow that erases everything.", "app/dime/Views/Settings/Settings Subviews/SettingsEraseView.swift",
     ["UI test confirms and cancels", "All tables empty after erase"], ["cancel erases nothing"], "S0-T09 and S7-T01 merged", [AN + "settings/erase/**"],
     "S", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T09", "S7-T01"], "high")
task("S7-T07", "Feature lab", "Experimental toggles screen.", "app/dime/Views/Settings/Settings Subviews/SettingsFeatureLabView.swift",
     ["Toggles persist", "Screenshot"], ["n/a"], "S7-T01 merged", [AN + "settings/lab/**"], "S", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S7-T01"], "low")

# ---------------- Slice 8: data portability ----------------
task("S8-T01", "CSV parsing and column mapping", "Port CSVTable, ColumnMapping and ImportParsing.", "app/dime/Utilities/CSVImport.swift",
     SHARED_AC, tests("CSVCurrencyTests.swift", "testFilesWithoutACurrencyColumnUseTheMainCurrency testUnknownCurrenciesAreSkippedAndEmptyOnesUseTheMainCurrency testCurrencyColumnIsNotTakenForACategory testFilesWithoutACategoryColumnImport"),
     BASE, [SH + "csv/*.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S8-T02", "CSV export", "Port CSVExport and ExportCSV columns.", "app/dime/Utilities/CSVImport.swift (CSVExport); ExportPeriodSheet.swift",
     SHARED_AC, tests("CSVCurrencyTests.swift", "testExportKeepsEarlierColumnsAndEachCurrencysDigits") + tests("AccountsTests.swift", "testExportWritesAccountsAndTransferTypes") + tests("MainCurrencyChangeTests.swift", "testExportNamesEveryTransactionsCurrency"),
     "S1-T03 merged", [SH + "csv/CsvExport.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", ["S1-T03"], "low")
task("S8-T03", "CSV import run", "Duplicate detection, category and account linking, transfer pairing.", "app/dime/Views/ImportDataView.swift (runImport)",
     SHARED_AC, tests("CSVCurrencyTests.swift", "testExportedFileImportsWithItsCurrencies testImportedRowsConvertLikeTransactions testRowsWithoutACategoryAreImportedWithoutOne") + tests("AccountsTests.swift", "testExportedTransfersPairUpOnImport testImportListsAccountNamesOnceEachMostUsedFirst testImportedTransfersAreLeftOutOfCategories"),
     "S8-T01, S0-T09, S1-T15 and S1-T16 merged", [SH + "csv/ImportRun.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S8-T01", "S0-T09", "S1-T15", "S1-T16"], "medium")
task("S8-T04", "Import and export screens", "File pickers (Storage Access Framework), mapping UI, period sheet.",
     "app/dime/Views/ImportDataView.swift; ExportPeriodSheet.swift", ["UI test with a fake file source", "Screenshots"], ["app/dime/sample.csv imports"],
     "S8-T02 and S8-T03 merged", [AN + "csv/**"], "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S8-T02", "S8-T03"], "medium")
task("S8-T05", "Backup format v1-v3", "Encode v3 and decode v1/v2/v3; reject newer versions.", "app/dime/Data/Backups.swift",
     SHARED_AC + ["iOS-produced backup fixtures decode"], tests("BackupRoundTripTests.swift", "testVersionOneBackupRestores testVersionTwoBackupKeepsTheCurrency testBackupFromANewerFormatIsNotRestored"),
     BASE, [SH + "backup/BackupFormat.kt"], "M", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "medium")
task("S8-T06", "Additive restore", "Idempotent restore that never changes existing data; account matching and scope remapping.",
     "app/dime/Data/Backups.swift", SHARED_AC,
     tests("BackupRoundTripTests.swift", "testRestoringIntoAnEmptyStoreRecreatesEverything testRestoringTwiceAddsNothingTheSecondTime testRestoringNeverChangesExistingTransactions testRestoreGivesTransactionsWithoutACurrencyTheBackupsMainCurrency testIdLessTransactionsStillMatchByContent testAccountsTransfersAndBudgetScopesRoundTrip testRestoreMatchesAccountsByNameAndRemapsScopes testRestoreFillsInLostAccountsButNeverMovesTransactions testRestoreHandsBackMainsName testVersionTwoBackupRestoresIntoMain"),
     "S8-T05 and S0-T09 merged", [SH + "backup/Restore.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S8-T05", "S0-T09"], "high")
task("S8-T07", "Automatic backups and backups screen", "Every 20 h, keep 14; list and restore.", "app/dime/Data/Backups.swift; SettingsBackupsView.swift",
     ["Backup created by WorkManager on a device", "Only 14 kept"], ["15th backup deletes the oldest"], "S8-T06 merged", [AN + "backup/**"],
     "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S8-T06"], "medium")

# ---------------- Slice 9: app lock ----------------
task("S9-T01", "App-lock grace period", "Port the grace-period state machine with grace options 0/60/300/900 s.", "app/dime/Utilities/Authentication.swift",
     SHARED_AC, tests("AppLockGracePeriodTests.swift", "testExistingSettingsLockImmediately testSwitchingAppsDoesNotExtendGracePeriod testAuthenticatingAgainStartsANewPeriod testPeriodEndingInTheBackgroundLocksBeforeForeground testOnlyThePreferenceSurvivesRelaunch"),
     "S0-T15 merged", [SH + "applock/GracePeriod.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "medium")
task("S9-T02", "Biometric lock overlay", "BiometricPrompt, lock overlay above dialogs, hide content in recents.",
     "app/dime/SceneDelegate.swift; app/dime/Views/HomeView.swift (AppLockView)", ["Lock shown on resume past grace (recording)", "Recents thumbnail hidden"],
     ["device without biometrics falls back to device credential [ASSUMPTION M]"], "S9-T01 merged", [AN + "applock/**"],
     "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S9-T01", "S0-T11"], "high")
task("S9-T03", "App-lock settings", "Toggle and grace-period picker.", "app/dime/Views/Settings/Settings Subviews/SettingsAuthenticationView.swift",
     ["UI test", "Screenshot"], ["n/a"], "S9-T01 and S7-T01 merged", [AN + "settings/applock/**"], "S", "single-module", "fully-specified", "UI/snapshot-testable", "android-sdk", ["S9-T01", "S7-T01"], "medium")

# ---------------- Slice 10: on-device AI ----------------
task("S10-T00", "Choose the Android on-device model", "Pick the model/SDK (for example Gemini Nano through ML Kit GenAI or AICore), device support and fallback when unavailable.",
     "app/dime/Data/AutoCategorizer.swift; app/dime/Data/ReceiptScanner.swift (FoundationModels use)", ["ADR with supported devices, SDK version, licence, privacy review"],
     ["no model available: feature hidden like iOS (testDoesNothingWithoutAModel)"], "S0-T02 approved", ["docs/migration/decisions/*.md"],
     "S", "cross-cutting", "needs-decision", "manual-only", "third-party-sdk", ["S0-T02"], "high")
task("S10-T01", "Auto-categorise candidates and prompt", "Port candidate selection and prompt building.", "app/dime/Data/AutoCategorizer.swift",
     SHARED_AC, tests("AutoCategorizerTests.swift", "testOffersCategoriesOfTheSameKindWithRecentNotes testCategoriesWithTheSameNameAreOfferedOnce testNoneChoiceAvoidsTheUsersCategories testPromptListsEveryOptionAndNone testMeaningfulText"),
     BASE, [SH + "autocategorise/Prompt.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S10-T02", "Auto-categorise answer handling", "Apply the model answer with the concurrency guards.", "app/dime/Data/AutoCategorizer.swift",
     SHARED_AC, tests("AutoCategorizerTests.swift", "testFilesTheTransactionUnderTheChosenCategory testLeavesANoteThatFitsNoCategoryUncategorised testAModelErrorLeavesItUncategorised testAnAnswerThatIsNoCategoryIsIgnored testACategoryPickedMeanwhileWins testANoteChangedMeanwhileIsLeftAlone testATransactionDeletedMeanwhileIsLeftAlone testOnlyTheLatestRunFilesIt testRecurringOccurrencesAreFiledToo testDoesNothingWhenSwitchedOff testDoesNothingWithoutAModel testDoesNothingForAChosenCategoryOrAMeaninglessNote testACategoryTheUserRemovedIsNeverPutBack testARemovalWhileTheModelThinksWins testOccurrencesOfARecurringTransactionLeftUncategorisedStayThatWay"),
     "S10-T01 and S0-T09 merged", [SH + "autocategorise/AutoCategorizer.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S10-T01", "S0-T09"], "medium")
task("S10-T03", "Auto-categorise queue", "Queue background and quick-add saves, retry then forget, expiry.", "app/dime/Data/AutoCategoryQueue.swift",
     SHARED_AC, tests("AutoCategorizerTests.swift", "testAShortcutOrQuickAddTransactionIsQueuedThenFiled testAShortcutSavedInTheBackgroundIsQueuedThenFiled testImportsAndSwitchedOffSavesAreNotQueued testNewRecurringOccurrencesAreFiledWithOneQuestion testFailedTriesAreRetriedThenForgotten testTheQueueForgetsWhatNoLongerNeedsACategory testOldEntriesExpireAndSwitchingOffClearsTheQueue"),
     "S10-T02 merged", [SH + "autocategorise/Queue.kt"], "M", "single-module", "fully-specified", "unit-testable", "pure-kotlin", ["S10-T02"], "medium")
task("S10-T04", "Android model adapter", "actual implementation of the language-model interface.", "app/dime/Data/AutoCategorizer.swift (model chooser)",
     ["Works on a supported device (recording)", "Unsupported device reports no model"], ["model error leaves the item uncategorised"],
     "S10-T00 decided; S10-T02 merged", ["shared/src/androidMain/kotlin/ai/*.kt"], "M", "single-module", "needs-decision", "manual-only", "third-party-sdk", ["S10-T00", "S10-T02"], "medium")
task("S10-T05", "Receipt text assembly", "Join OCR pieces into lines and keep long receipts' top and bottom.", "app/dime/Data/ReceiptScanner.swift",
     SHARED_AC, tests("ReceiptScannerTests.swift", "testPiecesOnOneLineAreJoinedLeftToRightAndLinesGoTopToBottom testTextNeedsLettersAndANumber testALongReceiptKeepsItsTopAndBottom testAPhotoWithoutTextIsNoReceipt"),
     BASE, [SH + "receipt/ReceiptText.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "low")
task("S10-T06", "Receipt drafts and prompt", "Turn the model reply into expense drafts with amount, date, note, category and currency rules.",
     "app/dime/Data/ReceiptScanner.swift", SHARED_AC + ["Receipt amounts round to 2 decimals; only 2-decimal currencies are in scope (owner decision 4, ISSUE-11)"],
     tests("ReceiptScannerTests.swift", "testAmountsAreReadEitherWay testATotalThatIsntPrintedIsLeftOut testAPrintedTotalIsKept testNothingFreeOrNegativeIsLogged testTheSameExpenseTwiceIsLoggedOnce testSeveralReceiptsAreEachLogged testAStatementsPurchasesAreEachLogged testThePromptSaysWhatDayItIs testTheNoteIsTidied testOnlyTheUsersCategoriesAreUsed testACurrencyIsKeptOnlyWhenTheReceiptShowsIt testAnEarlierPrintedDateIsUsedAtMidday testADateThatIsntPrintedIsIgnored testTodayAndTheFutureAreLoggedNow testADateOverAYearAgoIsIgnored testLogsTheExpenseOnTheReceipt testAMadeUpTotalLogsNothing testAModelErrorCanBeTriedAgain"),
     "S10-T05 merged", [SH + "receipt/ReceiptDrafts.kt"], "M", "single-unit", "minor-gaps", "unit-testable", "pure-kotlin", ["S10-T05"], "medium")
task("S10-T07", "Receipt capture and OCR on Android", "CameraX / photo picker plus on-device text recognition feeding the shared parser.",
     "app/dime/Views/ReceiptCameraView.swift; app/dime/Components/Transactions/ReceiptScanRow.swift; app/dime/Views/HomeView.swift (receipt island)",
     ["Scan logs an expense on a device (recording)", "Camera permission denial handled"], ["photo without text reports no receipt"],
     "S10-T04, S10-T06, S2-T04 merged", [AN + "receipt/**"], "L", "multi-module", "minor-gaps", "manual-only", "third-party-sdk", ["S10-T04", "S10-T06", "S2-T04"], "medium")

# ---------------- Slice 11: platform extras ----------------
task("S11-T01", "Welcome and What's New sheets", "First-run welcome and release-notes sheet.", "app/dime/Views/WelcomeSheetView.swift; app/dime/Views/UpdateSheet.swift",
     ["Shown once per version", "Screenshots"], ["upgrade shows What's New once"], "S0-T13 and S0-T10 merged", [AN + "onboarding/**"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T13", "S0-T10"], "low")
task("S11-T02", "Feature tips", "Tip store and tip UI.", "app/dime/Components/FeatureTips.swift", ["Dismissed tip stays dismissed"], ["each tip shown once"],
     "S0-T10 merged", [SH + "tips/*.kt", AN + "tips/**"], "S", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T10"], "low")
task("S11-T03", "Support email", "Email intent with app version and device details.", "app/dime/Models/SupportEmail.swift; app/dime/Utilities/EmailExtensions.swift",
     ["Mail app opens with prefilled body (screenshot)"], ["no mail app shows a fallback [derive in spec]"], "S7-T01 merged", [AN + "support/**"],
     "S", "single-unit", "minor-gaps", "manual-only", "android-sdk", ["S7-T01"], "low")
task("S11-T05", "Glance widget foundation", "Glance setup shared by every widget: data access from the widget process, refresh after saves, theme and fonts.",
     "app/ExpenditureWidget/ExpenditureWidget.swift (DimeWidgets bundle); app/ExpenditureWidget/Info.plist (UIAppFonts)",
     ["A placeholder widget renders on a device (screenshot)", "Saving a transaction in the app refreshes widgets within one update",
      "Font approach recorded, since the iOS widgets bundle custom fonts (inventory PLT-16)"],
     ["Given a widget on the home screen, when a transaction is saved in the app, then the widget redraws with the new data"],
     "S0-T09 and S1-T20 merged", [AN + "widget/core/**"], "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S0-T09", "S1-T20", "S0-T12"], "medium")

def widget(id, title, ios, swift, cases, deps):
    task(id, f"{title} widget", f"Glance version of the iOS {title} widget.", f"app/ExpenditureWidget/{swift}",
         [f"Widget renders populated and empty states on a device (screenshots side by side with iOS)", "Tapping it opens the same destination as iOS"],
         cases, "S11-T05 merged", [AN + f"widget/{swift.replace('.swift', '').lower()}/**"],
         "M", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S11-T05"] + deps, "low")

widget("S11-T11", "Recent Transactions", "RecentTransactionsWidget.swift", "RecentTransactionsWidget.swift",
       ["Given fewer than 2 transactions, when the widget is tapped, then the new-expense screen opens (`RecentTransactionsWidget.swift:264`)"], ["S2-T01"])
widget("S11-T12", "Insights", "InsightsWidget.swift", "InsightsWidget.swift",
       ["Given the widget, when tapped, then the Insights tab opens (`dimeapp://insights`, `InsightsWidget.swift:354`)"], ["S2-T01", "S5-T01"])
widget("S11-T13", "Budget", "BudgetWidget.swift", "BudgetWidget.swift",
       ["Given a widget configured for budget \"Food\", when tapped, then the Food budget opens (`dimeapp://budget?budget=Food`, `BudgetWidget.swift:76`)"], ["S4-T01", "S0-T13"])
widget("S11-T14", "Overall Budget", "MainBudgetWidget.swift", "MainBudgetWidget.swift",
       ["Given an overall budget, when the widget renders, then it shows the same leftover as the Budget tab"], ["S4-T01"])
widget("S11-T15", "Lock-screen Budget", "LockBudgetWidget.swift", "LockBudgetWidget.swift",
       ["Given no confirmed Android phone lock-screen surface (ISSUE-12), when this task starts, then the chosen surface is checked against current Android docs and recorded first"], ["S4-T01"])
widget("S11-T16", "New Expense", "NewExpenseWidget.swift", "NewExpenseWidget.swift",
       ["Given the widget, when tapped, then the new-expense screen opens (`dimeapp://newExpense`, `NewExpenseWidget.swift:77`)"], ["S0-T13"])
widget("S11-T17", "Quick Add", "QuickAddWidget.swift", "QuickAddWidget.swift",
       ["Given a template tile, when tapped, then that template is logged without opening the app (LogQuickAddIntent, `QuickAddWidget.swift:183`)",
        "Given fewer templates than tiles, when the empty tile is tapped, then the app opens on Settings (`dimeapp://quickAdd`, `QuickAddWidget.swift:189`)"], ["S1-T20"])
task("S11-T18", "New Expense Quick Settings tile", "Quick Settings tile that opens new-expense, mirroring the iOS Control Center control.",
     "app/ExpenditureWidget/NewExpenseControl.swift; app/dime/Shortcuts/Actions/OpenNewExpenseIntent.swift",
     ["Tile added from the Quick Settings editor opens new-expense (recording)"], ["Given the tile, when tapped on a locked device, then the app asks to unlock before opening new-expense [ASSUMPTION M]"],
     "S0-T13 merged", [AN + "tile/**"], "S", "single-unit", "minor-gaps", "manual-only", "android-sdk", ["S0-T13"], "low")
task("S11-T06", "Launcher shortcuts and deep-link intents", "Static shortcuts mirroring iOS quick actions plus intent filters for dimeapp://.",
     "app/dime/Info.plist (UIApplicationShortcutItems, URL types); app/dime/SceneDelegate.swift", ["Instrumented test opens each route", "Shortcut screenshot"],
     ["each quick action opens the same screen as iOS"], "S0-T13 merged", ["androidApp/src/main/res/xml/shortcuts.xml", "AndroidManifest.xml"],
     "M", "single-module", "minor-gaps", "UI/snapshot-testable", "android-sdk", ["S0-T13"], "low")
task("S11-T07", "Alternate app icons", "Icon switching with activity-alias for the iOS icons AppIcon1-AppIcon4 (owner decision 7).", "app/dime/Views/Settings/Settings Subviews/SettingsAppIconView.swift",
     ["Each of the 4 alternate icons can be selected and shows in the launcher (screenshots)", "The choice survives an app restart"],
     ["Given AppIcon2 is selected, when the app restarts, then the launcher still shows AppIcon2 and the picker marks it selected"],
     "S7-T01 merged", [AN + "settings/icon/**"], "S", "single-module", "minor-gaps", "manual-only", "android-sdk", ["S7-T01"], "low")
task("S11-T08", "Failure-summary redaction", "Port the redaction of domains, codes and exception reasons for crash reports.", "app/dime/Data/DataIntegrityLog.swift",
     SHARED_AC + ["Output never contains amounts, notes, dates, currencies, names or typed text (`docs/privacypolicy.md:26`, inventory X-11)"],
     tests("DataIntegrityLogTests.swift", "testFailureSummaryKeepsDomainsAndCodesOnly testFailureSummaryRedactsDomainsThatLookLikeUserText testExceptionReasonsLoseTheRecordTheyDescribe"),
     BASE, [SH + "integrity/Redaction.kt"], "S", "single-unit", "fully-specified", "unit-testable", "pure-kotlin", F, "high")
task("S11-T10", "Deep-link contract spec", "Define query parameters for every dimeapp:// route so agents and Maestro flows can drive the app (owner decision 6).",
     "app/dime/Views/HomeView.swift:307-323; app/dime/Info.plist (URL types)",
     ["docs/specs/deep-links.md lists each route, its parameters, types, validation and behavior for unknown or invalid values", "Owner approves the spec", "ISSUE-09 links to it"],
     ["Given dimeapp://newExpense?amount=abc, when it opens, then the spec says whether the field is left empty or the link is rejected [decide]"],
     "S0-T13 merged", ["docs/specs/deep-links.md"], "S", "cross-cutting", "needs-decision", "manual-only", "pure-kotlin", ["S0-T13"], "medium")

# ---------------- Slice 12: sync backend ----------------
task("S12-T00", "Firebase Local Emulator Suite setup", "Local-only Firebase: firebase.json with the Auth and Firestore emulators and a demo- project id; nothing deployed.",
     "none on iOS (CloudKit today)", ["`firebase emulators:start` brings up Auth and Firestore locally", "No real Firebase project, google-services.json or key is committed",
     "The firebase-tools CLI and any Firebase SDK are approved before use (dependency gate)"],
     ["Given the emulators are running, when a test signs in anonymously and writes a document, then the document is readable from the emulator UI"],
     "S0-T01 merged", ["firebase.json", "firestore.rules", "docs/migration/firebase-emulators.md"],
     "S", "single-module", "minor-gaps", "manual-only", "third-party-sdk", ["S0-T01"], "medium")
task("S12-T01", "Firestore data model and conflict rules", "Design the Firestore collections, document IDs, delete handling, timestamps, conflict resolution, offline behavior and the CloudKit migration path.",
     "app/dime/Data/DataController.swift (NSPersistentCloudKitContainer); app/dime/dime.entitlements; app/dime/Views/Settings/Settings Subviews/SettingsCloudView.swift",
     ["ADR approved by owner", "States how it squares with `docs/privacypolicy.md:17` (data stays on the device or the user's iCloud; inventory X-11)",
      "Says what replaces the iCloud 'data is current' signal used by recurring generation and main-currency change"],
     ["Given two devices edit the same transaction offline, when both sync, then the ADR names which edit wins [decide]"], "S0-T01 and S12-T00 merged", ["docs/migration/decisions/*.md"],
     "L", "cross-cutting", "needs-decision", "manual-only", "third-party-sdk", ["S0-T01", "S12-T00"], "high")
task("S12-T02", "Firebase Auth sign-in", "Sign-in against the Firebase Auth emulator on both platforms (owner decision 9).", "none on iOS (no auth today)",
     ["Sign-in and sign-out work against the Auth emulator on Android", "iOS work tracked in ISSUE-10"],
     ["Given a signed-out user, when they sign in on the Auth emulator, then their uid is available to the sync client"], "S12-T01 approved", ["shared/**", "androidApp/**", "app/**"],
     "L", "cross-cutting", "needs-decision", "manual-only", "third-party-sdk", ["S12-T01"], "high")
task("S12-T03", "Shared sync client", "commonMain sync engine against the backend.", "app/dime/Data/DataController.swift (CloudKit)",
     ["Per S12-T01"], ["[decide in S12-T01]"], "S12-T02 merged", [SH + "sync/**"], "L", "cross-cutting", "needs-decision", "unit-testable", "third-party-sdk", ["S12-T01", "S12-T02"], "high")
task("S12-T04", "Move iOS users from CloudKit to the backend", "One-time migration of existing iCloud data and KVS settings without loss.",
     "app/dime/Data/DataController.swift; app/dime/Data/StoreSnapshot.swift; app/dime/ContentView.swift (iCloud currency adoption)",
     ["Migration rehearsed on production-shaped data", "Rollback plan approved"], tests("StoreMigrationTests.swift", "testEveryEarlierModelVersionMigratesWithoutLosingData"),
     "S12-T03 merged; S0-T16 merged", ["app/dime/**", "shared/**"], "L", "cross-cutting", "needs-decision", "manual-only", "third-party-sdk", ["S12-T03", "S0-T16"], "high")

# ---------------- checkable acceptance criteria for screen tasks ----------------
def screen_ac(spec, test, extra=()):
    return [f"Every row of docs/specs/{spec}.md is ticked against the iOS app on the same fixture",
            "Screenshots of the empty, populated and dark states, side by side with iOS on the same fixture",
            f"Compose UI test `{test}` passes in `:androidApp:connectedDebugAndroidTest`"] + list(extra)

UI_AC = {
    "S2-T04": screen_ac("transaction-entry", "TransactionEntryScreenTest", ["Editing a saved transaction and saving without changes leaves every field unchanged (UI test)"]),
    "S2-T05": screen_ac("log", "LogScreenTest", ["The upcoming section shows on a fresh install (S0-T10 default true)"]),
    "S3-T01": screen_ac("categories", "CategoriesScreenTest", ["Create, rename, reorder and delete each covered by the UI test"]),
    "S3-T04": screen_ac("transfers", "TransferFlowTest", ["A transfer shows once in the log, as its outgoing leg (UI test)"]),
    "S4-T03": screen_ac("budgets", "BudgetScreenTest", ["Screenshots of each status: fresh, onTrack, abovePace, nearLimit, over, ended"]),
    "S5-T04": screen_ac("insights", "InsightsScreenTest", ["Screenshots of the week, month and year periods"]),
    "S10-T04": ["Named supported device and model version recorded in the PR, with a recording of a categorised expense",
                "On an unsupported device or emulator, the language-model interface reports no model and auto-categorise stays hidden (screenshot)",
                "`LanguageModelAdapterTest` passes with a fake that throws, leaving the item uncategorised"],
}

# Literal cases taken from the native test bodies; file:line points at the test.
GIVEN_WHEN_THEN = {
    "S0-T08": ["Given a model-2 store, when compared with model 3, then the only change is an optional `Transaction.currencyCode` String with no default (StoreMigrationTests.swift:137)"],
    "S1-T03": ["Given currency codes \"KWD\", \"JPY\", \"krw\", \"USD\", \"EUR\", when fraction digits are looked up, then they are 3, 0, 0, 2, 2 (CurrencyPreferencesTests.swift:10)"],
    "S1-T04": ["Given a 3-digit currency, when 1, 2, 3, 4 are typed, then the value is 1.234 and shows \"1.234\"; after one delete it is 0.123 (CurrencyPreferencesTests.swift:164)"],
    "S1-T05": ["Given \"2+3*4\" and \"10-4/2\", when evaluated, then the results are 14 and 8 (CurrencyPreferencesTests.swift:237)"],
    "S1-T06": ["Given main GBP and rates EUR 0.9, GBP 0.75, JPY 150, when 90 EUR and 1500 JPY are converted, then they are 75 GBP and 7.5 GBP, marked approximate and counted once (CurrencyConverterTests.swift:94)"],
    "S1-T07": ["Given main \"SGD\" and recents [\"EUR\", \"JPY\"], when a new transaction picks its currency, then it is \"EUR\"; with no recents and main \"sgd\" it is \"SGD\" (CurrencyPreferencesTests.swift:18)"],
    "S1-T08": ["Given a template with no note and category \"Coffee\", when it is named, then the name is \"Coffee\"; with no category it is \"Expense\", or \"Income\" for income (QuickAddTemplateTests.swift:125)"],
    "S1-T10": ["Given a 10 transfer from Main to \"Savings\" 5 days ago whose outgoing leg is recurring type 1, coefficient 1, when recurring items are fetched, then it is not among them (AccountsTests.swift:214)"],
    "S1-T11": ["Given a monthly 300 budget anchored 2026-01-15, when periods are counted to 2026-04-15, 2026-03-01 and 2026-01-14, then the results are 3, 1 and nil (BudgetRolloverTests.swift:19)"],
    "S1-T12": ["Given a monthly 200 budget anchored 2026-01-01 with balance 25, when the carry is computed at 2026-03-01, then it is 75 after 350 spent and -175 after 600 spent (BudgetRolloverTests.swift:37)"],
    "S1-T14": ["Given account names \"Amex Gold\", \"Car loan\" and \"Wallet\", when icons are suggested, then they are \"creditcard\", \"car\" and the default (AccountsTests.swift:462)"],
    "S1-T15": ["Given an account \"Card\", when \"card\", Main's name uppercased, \"  \" and \"Savings\" are validated, then they are duplicate, duplicate, missing and ok (AccountsTests.swift:314)"],
    "S1-T20": ["Given 4 templates made from \"Lunch\" 12, when a fifth is added, then nil comes back and the count stays 4 (QuickAddTemplateTests.swift:75)"],
    "S1-T21": ["Given \"Test\" 5 and a template in category \"Doomed\", when Doomed is deleted with move-to-none, then both remain, uncategorised (DeleteCategoryTests.swift:52)"],
    "S1-T22": ["Given a 42.5 expense, 1000 income and a type-3 budget of 500, when transfers of 750 Main to Savings and 120 back are added, then every total and the leftover are unchanged (AccountsTests.swift:92)"],
    "S1-T23": ["Given account \"Card\" with a 12 expense and a 4 template, when Card is deleted, then both remain with no account and show in Main (AccountsTests.swift:227)"],
    "S2-T01": ["Given 240 demo transactions with odd indexes uncategorised, when the breakdown is built, then it has an Uncategorised slice, sums to the expense total within 0.01 and its shares sum to 1 (MoneySummingEquivalenceTests.swift:116)"],
    "S2-T02": ["Given \"Coffee\" 4.5 with no currency and \"Ramen\" 1200 \"JPY\", when saved, then Coffee gets currencyForNewTransaction() and Ramen keeps JPY (MainCurrencyChangeTests.swift:124)"],
    "S2-T07": ["Given amounts 0.1, 1,234,567.89 and 19.99, when the type-1 net, income and expense graphs are built, then they equal the legacy result (MoneySummingEquivalenceTests.swift:128)"],
    "S3-T02": ["Given \"Test\" 5 and a template in \"Doomed\", when the dialog's move-to-none is chosen, then both remain uncategorised (DeleteCategoryTests.swift:52)"],
    "S3-T03": ["Given accounts created as \"First\" then \"Second\", when listed, then the order is Main, First, Second (AccountsTests.swift:303)"],
    "S3-T04": ["Given a 300 transfer, when the log renders, then only the outgoing leg shows (AccountsTests.swift:131)"],
    "S4-T01": ["Given 10 in Main, 20 in Card, 40 in Cash, a 1000 transfer Card to Cash and a type-3 budget of 100 scoped to Card, when spending is computed, then it is 20 (AccountsTests.swift:375)"],
    "S4-T02": ["Given a budget edit, when only the amount changes, then the period is locked in; when the type and amount change, or the category changes, then it resets (BudgetRolloverTests.swift:70)"],
    "S5-T01": ["Given an insights period of type 1 starting 6 days before today, when computed, then it matches the legacy result exactly (MoneySummingEquivalenceTests.swift:149)"],
    "S6-T01": ["Given the date 2025-03-01, when URLs are built, then the first is https://cdn.jsdelivr.net/npm/@fawazahmed0/currency-api@2025.3.1/v1/currencies/usd.min.json and the mirror is https://2025-03-01.currency-api.pages.dev/v1/currencies/usd.min.json (ExchangeRateStoreTests.swift:99)"],
    "S6-T02": ["Given EUR 0.97 cached for 2025-01-01 and latest EUR 0.9 dated 2025-06-09, when EUR is read for 2025-02-15, 2024-06-01 and XYZ for any date, then the results are 0.97, nil and nil (ExchangeRateStoreTests.swift:179)"],
    "S6-T03": ["Given at most 3 requests, missing dates 2025-04-01 to 2025-04-10, now 2025-06-10 and no stubs, when a backfill runs, then 3 requests are made (9 URLs with mirrors) and 10 days remain (ExchangeRateStoreTests.swift:228)"],
    "S6-T04": ["Given rates.json contains \"{not json\", when the store loads, then EUR is nil and the file is deleted; after a refresh a new store reads EUR 0.9 (ExchangeRateStoreTests.swift:283)"],
    "S6-T05": ["Given currencies [nil x3, USD, usd, USD, USD, EUR, EUR], when USD is relabelled to SGD, then 4 change, leaving nil:3, SGD:4, EUR:2, and a rerun changes 0 (MainCurrencyChangeTests.swift:55)"],
    "S8-T01": ["Given rows Lunch 12.50 EUR, Taxi 8.00 with an empty currency and Book 20.00 \"Bitcoin\", when parsed, then currencies are [\"EUR\", nil] and 1 row is skipped (CSVCurrencyTests.swift:57)"],
    "S8-T02": ["Given 12.5 USD, 1.25 KWD and 1200 JPY, when exported, then the header is \"Date,Note,Amount,Category,Type,Currency,Account\" and amounts are \"12.50\", \"1.250\", \"1200.00\" (CSVCurrencyTests.swift:18)"],
    "S8-T03": ["Given imported EUR rows 50 out of Main, 12 \"Lunch\" from Card, 50 into Savings and a lone 7 leg, when imported, then one transfer pair is made from rows 0 and 2 (AccountsTests.swift:418)"],
    "S8-T05": ["Given a backup with \"version\": 4, when restored, then restore throws and nothing changes (BackupRoundTripTests.swift:208)"],
    "S8-T06": ["Given the demo backup (3 transactions, 2 categories, 2 budgets, 1 template) already restored, when restored again, then 0 records are added (BackupRoundTripTests.swift:60)"],
    "S9-T01": ["Given a 5-minute grace, unlocked at 100 and backgrounded at 200, when the app returns at 399, then it stays unlocked; backgrounded again and returning at 400, it locks (AppLockGracePeriodTests.swift:36)"],
    "S10-T00": ["Given no model (makeChooser returns nil), when categoriseIfNeeded runs, then it returns nil and nothing is pending (AutoCategorizerTests.swift:241)"],
    "S10-T01": ["Given categories [\"Food\"], [\"Food\", \"none\"] and [\"None\", \"None of these\"], when the none choice is built, then it is \"None\", \"None of these\" and \"No category fits\" (AutoCategorizerTests.swift:483)"],
    "S10-T02": ["Given \"Cake\" 5 with the model answering \"Food\" while the user sets \"Treats\", when the answer arrives, then the category stays \"Treats\" (AutoCategorizerTests.swift:137)"],
    "S10-T03": ["Given \"Lunch\" 5 with a model that always throws and maximumAttempts = 3 (AutoCategoryQueue.swift:32), when attempts 1 and 2 fail it stays queued, and after the 3rd it is dropped and stays uncategorised (AutoCategorizerTests.swift:404)"],
    "S10-T05": ["Given pieces \"12.50\" at (0.7, 0.2), \"BLUE BOTTLE\" at (0.3, 0.9) and \"TOTAL\" at (0.1, 0.205), when joined, then the text is \"BLUE BOTTLE\\nTOTAL  12.50\" (ReceiptScannerTests.swift:49, ReceiptParsingTests)"],
    "S10-T06": ["Given now is 29 Nov 2026 15:00 in London and the model reads \"2024-03-02\" from text \"2 Mar 2024\", when the draft is built, then its date is nil (ReceiptScannerTests.swift:189)"],
    "S11-T08": ["Given NSCocoaErrorDomain 134100 \"Rent note for March\" wrapping CloudKit quotaExceeded \"Coffee 4.50\" and PartialDomain 99 \"Groceries 12.40\", when summarised, then only domain:code pairs remain (DataIntegrityLogTests.swift:117)"],
    "S12-T04": ["Given each earlier model store with 3 categories, 60 transactions (such as 1,234,567.89) and a 420.5 \"Food\" budget, when migrated, then nothing changes and there are no accounts (StoreMigrationTests.swift:85)"],
}
GIVEN_WHEN_THEN["S7-T03"] = GIVEN_WHEN_THEN["S1-T20"]
GIVEN_WHEN_THEN["S11-T17"] = ["Given a \"Bus\" 2.9 template, when the widget looks it up by URI, then it is found until the template is deleted, then nil (QuickAddTemplateTests.swift:115)"]

byid = {t["id"]: t for t in TASKS}
assert len(byid) == len(TASKS), "duplicate task id"
for tid, ac in UI_AC.items():
    byid[tid]["acceptance_criteria"] = ac
for tid, cases in GIVEN_WHEN_THEN.items():
    byid[tid]["behavior_cases"] = byid[tid]["behavior_cases"] + cases

for t in TASKS:
    d = t["dependencies"]
    t["dependency_ids"] = [] if isinstance(d, str) else list(d)
    if not isinstance(d, str) and all(x.startswith("S0-") for x in d):
        t["dependencies"] = F

# ---------------- tiering ----------------
def deps_kind(d):
    return d if isinstance(d, str) else "other-tasks"

def tier(t):
    dk = deps_kind(t["dependencies"])
    if t["isolation"] == "cross-cutting": return "T4", "T4: the change cuts across modules and platforms"
    if t["spec_clarity"] == "needs-decision": return "T4", "T4: the spec needs an owner decision"
    if t["impact_if_wrong"] == "high": return "T4", "T4: impact if wrong is high"
    t1 = [(f"size is {t['size']}", t["size"] == "S"), (f"isolation is {t['isolation']}", t["isolation"] == "single-unit"),
          (f"spec has {t['spec_clarity']}", t["spec_clarity"] == "fully-specified"), (f"verification is {t['verifiability']}", t["verifiability"] == "unit-testable"),
          (f"platform surface is {t['platform_surface']}", t["platform_surface"] == "pure-kotlin"), ("it depends on other tasks", dk in ("none", "foundation-only")),
          (f"impact if wrong is {t['impact_if_wrong']}", t["impact_if_wrong"] == "low")]
    miss = [n for n, ok in t1 if not ok]
    if not miss: return "T1", "T1: meets every T1 criterion"
    t2 = (t["size"] in ("S", "M") and t["isolation"] in ("single-unit", "single-module")
          and t["spec_clarity"] in ("fully-specified", "minor-gaps") and t["verifiability"] in ("unit-testable", "UI/snapshot-testable"))
    if t2: return "T2", "T2 rather than T1: " + " and ".join(miss)
    why = [m for m, hit in ((f"size is L", t["size"] == "L"), ("isolation is multi-module", t["isolation"] == "multi-module"),
                            ("verification is manual-only", t["verifiability"] == "manual-only")) if hit]
    return "T3", "T3 rather than T2: " + " and ".join(why)

for t in TASKS:
    t["tier"], t["tier_reason"] = tier(t)
    t["slice"] = t["id"].split("-")[0]

def deps_str(t):
    kind = deps_kind(t["dependencies"])
    return f"{kind}: " + ", ".join(t["dependency_ids"]) if t["dependency_ids"] else kind

# ---------------- output ----------------
GOOD_FIRST = [
    ("S1-T01", "Three enums with fixed raw values; nothing else to learn."),
    ("S1-T02", "Two small enums; icon names stay strings."),
    ("S1-T18", "Static lists copied from one Swift file."),
    ("S1-T08", "One fallback rule with a native test."),
    ("S1-T03", "Static catalogue plus digits, with two native tests."),
    ("S1-T14", "Icon list and name matching, three native tests."),
    ("S1-T15", "Pure list rules, three native tests."),
    ("S1-T13", "Threshold logic with fixed constants."),
    ("S1-T07", "One recents-first rule with a native test."),
    ("S10-T05", "Text joining with four native tests; OCR stays out of scope. Ships only after S10-T00 picks a model."),
    ("S10-T01", "Prompt building with five native tests; no model needed. Ships only after S10-T00 picks a model."),
    ("S1-T20", "In-memory list rules, six native tests."),
    ("S6-T02", "Date-fallback lookup with one thorough native test (T2: medium impact)."),
    ("S1-T11", "Period counting with two native tests (T2: medium impact)."),
    ("S9-T01", "State machine on an injected clock, five native tests (T2: medium impact)."),
    ("S1-T09", "Date math; needs a short spec first (T2: minor gaps)."),
    ("S8-T01", "Self-contained parser with four native tests (T2: size M)."),
]

import io
f = io.StringIO()
if True:
    f.write("| ID | Title | Tier | Size | Isolation | Spec | Verify | Platform | Deps | Impact | Tier reason |\n|---|---|---|---|---|---|---|---|---|---|---|\n")
    for t in TASKS:
        f.write(f"| {t['id']} | {t['title']} | **{t['tier']}** | {t['size']} | {t['isolation']} | {t['spec_clarity']} | {t['verifiability']} | {t['platform_surface']} | {deps_str(t)} | {t['impact_if_wrong']} | {t['tier_reason']} |\n")
    f.write("\n### Good first tasks (easiest first; all depend only on Slice 0 and not on each other)\n\nEvery pick needs S0-T03 (shared module) and S0-T07 (fixture harness) merged first.\n\n| # | Task | Tier | Why it is a good first task |\n|---|---|---|---|\n")
    byid = {t["id"]: t for t in TASKS}
    for i, (tid, why) in enumerate(GOOD_FIRST, 1):
        t = byid[tid]
        assert deps_kind(t["dependencies"]) in ("none", "foundation-only"), tid
        assert t["tier"] in ("T1", "T2"), tid
        f.write(f"| {i} | {tid} {t['title']} | {t['tier']} | {why} |\n")

def y(v, ind=0):
    p = "  " * ind
    if isinstance(v, list):
        return "".join(f"\n{p}- {json.dumps(x, ensure_ascii=False)}" for x in v) if v else " []"
    return " " + json.dumps(v, ensure_ascii=False)

tasks_md = f.getvalue()
f = io.StringIO()
if True:
    f.write("```yaml\ntasks:\n")
    order = ["id", "slice", "title", "description", "ios_reference", "acceptance_criteria", "behavior_cases", "starting_state",
             "expected_footprint", "size", "isolation", "spec_clarity", "verifiability", "platform_surface", "dependencies", "impact_if_wrong", "tier", "tier_reason"]
    for t in TASKS:
        f.write(f"  - id: {t['id']}\n")
        for k in order[1:]:
            v = t[k]
            if k == "dependencies":
                f.write(f"    dependencies:{y(deps_kind(v))}\n")
                if t["dependency_ids"]: f.write(f"    dependency_ids: [{', '.join(t['dependency_ids'])}]\n")
            else:
                f.write(f"    {k}:{y(v, 3)}\n")

    f.write("```\n")
yaml_md = f.getvalue()

plan_path = os.path.join(HERE, "plan.md")
plan = open(plan_path).read()
for name, body in (("TASKS", tasks_md), ("YAML", yaml_md)):
    plan = re.sub(rf"<!-- BEGIN:{name} -->.*?<!-- END:{name} -->",
                  lambda _: f"<!-- BEGIN:{name} -->\n{body}<!-- END:{name} -->", plan, flags=re.S)
open(plan_path, "w").write(plan)

from collections import Counter
print(len(TASKS), Counter(t["tier"] for t in TASKS))
