# 0009: Base libraries and test stack

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

Shared code needs dates, coroutines, an HTTP client for exchange rates (S6) and JSON. Tests have to run in
`commonTest` on Android and iOS.

## Decision

| Library | Version | Use | Licence | Advisories (OSV) |
|---|---|---|---|---|
| `org.jetbrains.kotlinx:kotlinx-datetime` | 0.8.0 | Dates, time zones, calendar math | Apache 2.0 | none |
| `org.jetbrains.kotlinx:kotlinx-coroutines-core` | 1.11.0 | Async work, `Flow` | Apache 2.0 | none |
| `org.jetbrains.kotlinx:kotlinx-coroutines-test` | 1.11.0 | `runTest`, virtual time | Apache 2.0 | none (same release) |
| `io.ktor:ktor-client-*` | 3.6.2 | Exchange-rate refresh (S6 only) | Apache 2.0 | none |
| `org.jetbrains.kotlinx:kotlinx-serialization-json` | 1.13.0 | JSON for rates and backups | Apache 2.0 | none |
| `kotlin.test` | with Kotlin 2.5.0 | Assertions in `commonTest` | Apache 2.0 | none |

All are the latest stable on 2026-12-11. kotlinx-datetime 0.8.0 is chosen over the `0.8.0-0.6.x-compat`
artifact, because there is no existing code that needs the compatibility layer.

## Deferred

Decided when a slice needs them, each with its own record:

- chart rendering (S2, S5)
- confetti (S11)
- how KMP code reaches Firebase (S12)
- the on-device AI model (S10-T00)

## Consequences

- Ktor and serialization are added only when S6 starts, not in S0-T03.
- The test stack values go into `project-config.mdc` when the shared module exists:
  - framework: `kotlin.test`
  - coroutines: `kotlinx-coroutines-test`
  - test doubles: fakes
