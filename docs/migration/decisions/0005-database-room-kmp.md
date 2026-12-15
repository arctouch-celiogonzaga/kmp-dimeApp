# 0005: Room KMP for local persistence

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

iOS stores six entities in Core Data, model version 7 (`app/dime/Data/MainModel.xcdatamodeld`). Android needs
a local database with the same entities, relations and delete rules. Category delete cascades to budgets,
transactions and templates in model 7, and the Android schema must match.

## Options

1. **Room KMP:** Google's library, with KMP support and generated DAOs.
2. **SQLDelight:** SQL written by hand, generated Kotlin APIs.

## Decision

Room KMP (owner choice). Versions:

| Artifact | Version | Licence | Advisories (OSV) |
|---|---|---|---|
| `androidx.room3:room3-runtime`, `room3-compiler`, Gradle plugin `androidx.room3` | 3.0.3 | Apache 2.0 | none |
| `androidx.sqlite:sqlite-bundled` | 2.7.1 | Apache 2.0 | none |

Room 3 is the artifact family the official KMP guide documents. 3.0.3 is the latest stable; 3.1 is still alpha.

## Consequences

- The Room compiler runs through KSP for each target (`kspAndroid`, `kspIosArm64`, `kspIosSimulatorArm64`).
- The database uses `BundledSQLiteDriver`, so SQLite behaves the same on every platform.
- Schemas are exported to `shared/schemas` and reviewed in PRs.
- The database class uses an `expect object` constructor that the Room compiler implements. This counts as an
  `expect`/`actual` declaration under `kmp-migration.mdc`.
- Schema choices that sync depends on (IDs, delete handling, timestamps) are still open question 3 in the plan.

## References

- https://developer.android.com/kotlin/multiplatform/room
