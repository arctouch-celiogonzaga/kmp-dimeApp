# Feature slice: definition of done

Copy this checklist into the slice's PR series. It comes from the F1 Categories pilot
(`docs/migration/retros/f1-categories.md`) and decision 0014. One commit (and later one PR) per step.

## 1. Spec and characterization (iOS side)

- [ ] `docs/specs/<feature>.md`: entry point, rules with `file:line`, owner-decided differences, parity
      checklist, business context gaps, plan corrections.
- [ ] Every rule the domain will own has a fixture in `fixtures/<feature>/`, exported by an XCTest that runs
      against the unchanged app (`TEST_RUNNER_DIME_EXPORT_FIXTURES`). Edge cases (Unicode, whitespace,
      empty, boundaries) are characterized, not assumed.
- [ ] The full `dime` scheme test suite passes.

## 2. Data (`shared`, `data`)

- [ ] Feature queries and atomic writes are added to the feature's repository interface, not to
      `EntityRepository<T>`.
- [ ] Slice 0 models, Room entities and repositories are provisional until their feature's slice lands:
      that slice owns them and may reshape them, and no new code from another feature uses them before it
      (the Slice 0 `BudgetFinder` deep-link lookup is the one existing use).
- [ ] Tests run against a real in-memory Room database on both KMP targets.
- [ ] Every fake that implements the interface (for example in `DimeNavigatorTest`) is updated.

## 3. Domain (`shared`, `domain.<feature>`)

- [ ] Pure rules plus use cases in `.usecase` with one `operator fun invoke`.
- [ ] A fixture test replays every fixture and fails on an unknown one.
- [ ] `./gradlew :shared:allTests` passes, and Android host and iOS simulator report the same test counts.
- [ ] Mutation check: break one rule by hand, see a test fail, revert.

## 4. ViewModel (`androidApp`, `ui.<feature>`)

- [ ] One `<Feature>ViewModel` with a single `uiState: StateFlow`; Koin bindings; `AppModuleTest` passes.
- [ ] Integration test over the real use cases, in-memory Room and a temp-file DataStore, with
      `@Config(application = Application::class)` so Koin does not start.
- [ ] DataStore writes are awaited with `uiState.first { … }`, not `advanceUntilIdle`.

## 5. Screen (`androidApp`, `ui.<feature>`)

- [ ] Compose screen test (v2 `createComposeRule`) for the main flows; wait for async data with
      `waitUntilExactlyOneExists` before every interaction.
- [ ] Run the screen tests at least 3 times to catch flakiness.
- [ ] Screenshots on the emulator. Side by side with iOS for every parity-checklist item, or say it was
      not done.
- [ ] Accessibility: content descriptions, custom actions instead of gesture-only affordances.

## 6. Close

- [ ] Ledger rows updated one status step at a time; human gates named in Notes.
- [ ] `./gradlew :shared:allTests :androidApp:testDebugUnitTest :androidApp:assembleDebug qualityCheck`
      passes.
- [ ] `xcodebuild` build and tests of the `dime` scheme pass.
- [ ] `code-review-agent` self-review; findings fixed or listed.
- [ ] PR descriptions list what was not verified.
