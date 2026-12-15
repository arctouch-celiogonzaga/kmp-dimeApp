# 0011: Test and quality tooling

Status: proposed (agent, 2026-12-11, S0-T05/S0-T06; owner delegated the Slice 0 decisions, review pending)

## Context

Slice 0 needs tests on every target and the harness quality gates (ktlint, detekt, Android Lint, Kover,
Konsist) running locally and in CI. The harness configs were written for detekt 2.x and a single-target
Android project.

## Decision

Test dependencies (all test scopes, none ship in the app):

| Library | Version | Used for |
|---|---|---|
| Robolectric | 4.18.1 | Room, DataStore and resource tests on the JVM |
| androidx.test core / runner / ext-junit | 1.7.0 / 1.7.0 / 1.3.0 | Instrumented deep-link tests |
| Compose ui-test-junit4 / ui-test-manifest | Compose BOM 2026.12.00 | Instrumented deep-link tests |
| koin-test | Koin BOM 4.2.2 | Koin module checks |
| JUnit | 4.13.2 | Robolectric and Konsist runner |
| sqlite-framework | 2.7.1 | Room on the Android host tests |

Quality tooling:

| Tool | Version | Notes |
|---|---|---|
| ktlint Gradle plugin / engine | 15.0.1 / 1.8.0 | Harness `.editorconfig` |
| detekt | 2.0.0-alpha.8 | Harness 2.x config, adapted (below) |
| compose-rules (detekt) | 0.7.0 | |
| Kover | 0.9.11 | Total line bound 64%, the measured value on first adoption |
| Konsist | 0.18.1 | `androidApp/src/test/.../architecture/ArchitectureTest.kt` |
| Android Lint | AGP 9.5.3 | Harness `lint.xml` plus a Dime section |

`./gradlew qualityCheck` runs all of them. `.github/workflows/android.yml` runs the tests, the build,
`qualityCheck` and the generated-resource checks; `:shared:iosSimulatorArm64Test` runs on the `xcode-27`
runner. `ios.yml` is unchanged.

Adaptations, each fixing a real failure rather than suppressing a finding:

- detekt alpha.8 rejects the harness `processors` block and expects `UnnecessaryLet` under
  `standard-library`. Both were moved.
- The plain `detekt` task in a KMP module only reads `src/main/kotlin`, so it analysed nothing. Each module
  registers `detektAll` over the per-source-set tasks, and generated `build/` code is excluded.
- ktlint requires SCREAMING_SNAKE_CASE for constants while the harness detekt pattern rejected it. The detekt
  `TopLevelPropertyNaming.constantPattern` accepts both.
- `CompositionLocalAllowlist` allows `LocalDimeColors` and `LocalDimeTypography`.
- Konsist reads source files, which are not Gradle inputs, so a source-only change left the test task
  up to date. The `androidApp` test task declares the Kotlin sources as inputs.
- Android Lint: `MissingTranslation` and `ImpliedQuantity` are warnings, not errors. The strings are
  generated from the iOS app, which has the same untranslated keys, and `quantityString()` reads the
  `<name>_zero` string for 0 so quantity `one` is only shown for 1.

## Consequences

- The Kover bound is to be raised as slices land; it is not 80% yet because Compose UI is report-only.
- Harness gaps to report upstream: the detekt 2.x config is stale for alpha.8, its constant pattern conflicts
  with ktlint, and it does not cover KMP source sets.
- Versions were resolved from Maven Central and Google Maven by Gradle. Advisory and licence checks for these
  test and quality tools were not repeated in this record.
