# 0008: DataStore Preferences for settings

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

iOS keeps settings in standard `UserDefaults`, app-group `UserDefaults` (shared with widgets) and iCloud
key-value storage. First-launch defaults are seeded in `app/dime/ContentView.swift`. Android needs one settings
store that the app and its Glance widgets can read.

## Options

1. **DataStore Preferences (KMP).**
2. **multiplatform-settings.**

## Decision

DataStore Preferences, `androidx.datastore:datastore-preferences-core` 1.3.0 (latest stable on 2026-12-11).
Apache 2.0. No OSV advisories.

## Consequences

- The settings API is defined in `commonMain`. The file path for the store is provided per platform.
- Reads are asynchronous (`Flow`). Code ported from synchronous `UserDefaults` reads must account for that.
- Defaults must match the iOS ones exactly, including the known mismatches the plan lists (for example
  `showUpcomingTransactions` is `true`, plan owner decision 1).
- iCloud key-value values move to Firebase later (decision 0002). Until then they are stored locally.
