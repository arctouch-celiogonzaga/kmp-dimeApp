# 0014: Feature slices and presentation architecture

Status: proposed (agent, 2026-12-15, pilot F1 Categories; owner approved the vertical-slice plan, review of
this record pending)

## Context

The plan ported layers first: every pure rule (S1) before any screen (S2 and later). Nothing proved that the
layers fit together until late. The owner chose to port one feature through every layer first (Categories),
then repeat the pattern per feature. `AGENTS.md` still had the architecture as `TODO(owner)`, and
`kmp-shared-code.mdc` asks for UI state holders in `commonMain`, while decision 0001 keeps the iOS UI in
SwiftUI and the Android UI in native Compose.

## Decision

Layers follow `.cursor/rules/architecture-konsist.mdc` (data, optional domain, UI), arranged per feature:

| Layer | Module and package | Holds |
|---|---|---|
| Model | `shared`, `com.rafaelsoh.dime.model` | Entities shared by every feature |
| Data | `shared`, `com.rafaelsoh.dime.data` (+ `.db`) | Repositories; queries and atomic writes a feature needs, such as deleting a category and moving its entries in one transaction |
| Domain | `shared`, `com.rafaelsoh.dime.domain.<feature>` | Pure rules (validation, colours, suggestions) and use cases in `.usecase` with one `operator fun invoke` |
| UI | `androidApp`, `com.rafaelsoh.dime.ui.<feature>` | One `<Feature>ViewModel` with a single `uiState: StateFlow`, and `<Feature>Screen` composables |

- **ViewModels live in `androidApp`, not in `commonMain`.** iOS keeps SwiftUI and does not call Kotlin yet
  (S0-T16 deferred), so a shared state holder would have one consumer. Everything a SwiftUI screen would
  need to reuse (rules and use cases) is in `commonMain`. This departs from `kmp-shared-code.mdc` section 3
  on purpose; revisit when the iOS app starts calling the shared framework.
- **Navigation stays as in 0013**: a feature route is a state on `DimeNavigator`, with no navigation library.
- **No new dependency.** Compose ui-test-junit4 (already in the catalog, 0011) is added to the `androidApp`
  unit-test scope so screen tests run on the JVM under Robolectric, next to the instrumented tests.
- **A feature slice is done** when it has: a spec with a parity checklist (`docs/specs/<feature>.md`),
  fixtures taken from the native tests, domain tests in `commonTest` passing on Android and iOS, data tests
  against a real in-memory Room database, a ViewModel integration test over real use cases and Room, a
  Compose screen test, updated ledger rows, and a self-review.

## Consequences

- `ArchitectureTest` gains the domain and UI layers: data depends on model only, domain on data and model,
  UI on domain, data, model and design system. Only navigation depends on UI, because it hosts the feature
  screens.
- Generic CRUD stays in `EntityRepository<T>`; a feature adds methods to its own repository interface when
  it needs a query or an atomic write. The pilot measures whether this is enough.
- ASSUMPTION (confidence M): iOS will not call shared state holders during this migration. Risk if wrong:
  ViewModels move to `commonMain` and their tests to `commonTest`; the use cases do not change.
