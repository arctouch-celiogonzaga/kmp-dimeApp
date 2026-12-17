# Retrospective: F1 Categories pilot

Branch `cg/F1-categories-pilot`, 2026-12-15. Goal: port one feature through every layer (iOS
characterization, Room, shared domain, ViewModel, Compose screen) to prove the layers fit and to get a
repeatable recipe for the next slices. The recipe is `docs/migration/slice-definition-of-done.md`.

## What was delivered

| Layer | Result | Evidence |
|---|---|---|
| Spec | `docs/specs/categories.md`, 23 rules with `file:line`, 12-item parity checklist | Awaits owner approval |
| Fixtures | 19 files in `fixtures/categories/`, exported by `CategoryCharacterizationTests` and `DeleteCategoryTests` | iOS suite: 211 tests, 0 failures |
| Data | Reorder (`saveAll`), transaction count, atomic delete-with-move in one Room transaction | 4 new tests on in-memory Room, both KMP targets |
| Domain | Validation, colours, suggestions, name normalisation, 4 use cases | 24 `commonTest` tests on Android host and iOS simulator |
| ViewModel | `CategoriesViewModel` over the real use cases | 9 integration tests (Room + DataStore) |
| Screen | List, suggestions, editor sheet, reorder, delete sheet, Settings entry | 5 Compose tests on Robolectric, emulator screenshots |

## Findings

1. **Characterize, don't read.** The spec first said saved names are "trimmed and capitalised". The fixtures
   showed Foundation's `capitalized` starts a new word after digits and punctuation ("2Nd Hand",
   "O'neil's") and trims spaces and tabs but not newlines. Reading the Swift would not have found this.
   Unicode and whitespace cases now belong in every slice's fixtures.
2. **Plan facts drift.** ISSUE-07 is the app icon (`SettingsView.swift:34-35`), not the category default
   icon, and only `CategoryView.swift:1756` has the index-0 bug. Each spec should recheck the plan's claims
   for its area.
3. **The data layer held.** `EntityRepository<T>` plus three methods on `CategoryRepository` was enough;
   the atomic move-and-delete fits a `@Transaction` default method on the DAO.
4. **Grapheme handling is platform code.** Keeping the newest emoji needs ICU `BreakIterator`, which
   `commonMain` lacks, so `lastEmoji` lives in `androidApp`. iOS keeps its own.
5. **Test infrastructure traps** (now in the definition of done):
   - Robolectric starts `DimeApplication`, which starts Koin; tests that build their own graph need
     `@Config(application = Application::class)`.
   - DataStore writes on a real IO thread; `advanceUntilIdle` does not wait for them.
   - The Compose rule disposes the composition after `@After`, so closing the database there fails the
     screen's last query. The screen test leaves the in-memory database open.
   - Async data must be awaited before each interaction. Moving to the v2 `createComposeRule` exposed a
     test that clicked a suggestion before it loaded.
   - Koin's `verify()` cannot see lambdas passed inline; `Function0` is declared in `extraTypes`.
6. **ViewModel scope is too wide.** `koinViewModel()` inside the overlay scopes `CategoriesViewModel` to the
   Activity, so editor and reorder state survive closing and reopening the screen. Per-destination scoping
   without a navigation library is an open question for decision 0013 before the next screen.
7. **iOS visual parity was not reachable here.** The simulator cannot be driven without a UI automation
   tool (Maestro did not connect to the devices). Screenshots exist for Android only.

## Open items

- Owner: approve the spec and review the fixture expected values (ledger gates).
- One unexplained `CategoriesScreenTest` failure (`aDuplicateNameIsRefusedWithItsToast`, 1 run in 18, no
  trace captured). Suspect: the 2-second toast dismisses under the test clock before `waitUntil` polls.
- The editor text fields use the value-based `BasicTextField`, deprecated in favour of `TextFieldState`.
  Kept because the text lives in the ViewModel; decide a pattern before more forms land.
- Visual parity checklist (12 items) against iOS.
