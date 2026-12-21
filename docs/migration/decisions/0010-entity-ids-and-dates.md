# 0010: Entity IDs, dates and relations in the shared model

Status: accepted (agent decision under owner delegation, 2026-12-14; owner to review)

## Context

Core Data model 7 declares `id` as an optional `UUID` on every entity except `MainBudget`, which has no `id`.
Relations are object references. The plan's open question 3 asks whether sync (decision 0002) should shape the
local schema now, so it does not change when S12 lands.

## Options

1. Mirror Core Data exactly: nullable `id`, object references.
2. Non-null string UUID `id` on every entity, foreign-key ids for relations, `kotlin.time.Instant` for dates.

## Decision

Option 2.

- `id` is a non-null lowercase UUID string. Rows imported from iOS with a nil `id` get a new one at import time.
  A string UUID is a valid Firestore document ID, so sync can reuse it.
- `MainBudget` is a single row, so its key is the fixed string `main`.
- To-one relations become nullable foreign-key ids (`accountId`, `categoryId`). A null `accountId` means the
  Main account, as on iOS.
- Dates are `kotlin.time.Instant`. Calendar fields (`day`, `month`) stay instants, computed the same way as iOS.
- Optionality follows the Swift classes Core Data generates: scalar attributes with `usesScalarValueType=YES`
  are non-null with their model default, and `Date`, `String` and `UUID` attributes are nullable.

Sync-only fields (timestamps for conflict resolution, deletion tombstones) are not added yet. They are decided in
S12-T01 and added as a schema migration.

## Consequences

- `docs/specs/data-model.md` maps every v7 attribute to its Kotlin field.
- The delete rules from model 7 (category cascades to budget, transactions and templates; account nullifies) are
  enforced by the repository layer in S0-T09.
