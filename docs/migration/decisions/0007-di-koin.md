# 0007: Koin for dependency injection

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

The shared module and the Android app need one place that builds repositories, the database, settings, clocks
and dispatchers, and hands them to screens.

## Options

1. **Manual wiring:** a hand-written composition root.
2. **Koin:** a KMP-ready DI library with Compose integration.

## Decision

Koin (owner choice), through the BOM `io.insert-koin:koin-bom` 4.2.2: `koin-core` in `commonMain`, and
`koin-android` and `koin-androidx-compose` in `androidApp`. Latest stable on 2026-12-11 (4.3 is in beta).
Apache 2.0. No OSV advisories for `koin-core` 4.2.2.

## Consequences

- Modules are declared in `shared` (data, domain) and `androidApp` (UI). Android starts Koin in the
  `Application` class (S0-T11).
- `commonMain` code does not call Koin's global lookup. Classes take their dependencies through the constructor,
  so tests build them directly without Koin.
- A Koin `verify` or start-up test checks the graph in CI.
