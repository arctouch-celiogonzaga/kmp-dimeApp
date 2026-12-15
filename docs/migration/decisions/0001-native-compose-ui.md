# 0001: Native Jetpack Compose UI on Android, SwiftUI stays on iOS

Status: accepted (owner decision, 2026-12-10)

## Context

Dime ships as a native iOS app written in SwiftUI (`app/dime`). The first version of `AGENTS.md` described the
target as Kotlin Multiplatform plus Compose Multiplatform, with a planned shared `composeApp/` module for UI.
There are no design files: the shipping iOS app is the only spec for behavior and UI.

## Options

1. **Compose Multiplatform:** one shared UI module (`composeApp`) used by Android and iOS. The iOS screens
   would be rewritten in Compose and hosted with `ComposeUIViewController`.
2. **Native Jetpack Compose on Android, SwiftUI kept on iOS:** KMP holds only logic. Android gets its own
   Compose UI, and the iOS app keeps its current SwiftUI screens and later calls the shared module.

## Decision

Option 2. The shared KMP module holds domain logic, data and platform adapters. Android UI is native Jetpack
Compose in `androidApp`. The iOS app keeps its SwiftUI and links the shared framework without changing
behavior first (S0-T16). Modules are `shared` and `androidApp` (plan owner decision 8).

## Consequences

- No `composeApp` module. `AGENTS.md` and `project-config.mdc` drop it.
- Every screen is built once for Android. The iOS UI is not rewritten, so UI parity is checked by comparing
  side by side with the iOS app, using the same fixture data.
- Strings become Android string resources (S0-T14), not Compose Multiplatform resources.
- The `compose-performance` rule still applies to Android Compose code. The harness parts that assume shared
  Compose Multiplatform UI on iOS (for example `ComposeUIViewController` hosting) do not apply.
- Shared code must not leak UI types into `commonMain`. View-embedded logic on iOS (Log grouping, Insights
  math) is pulled into `commonMain` before Android screens use it.
