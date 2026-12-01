# Quality Harness - Adoption Log

> **Historical record.** This log was written against the `arctouch/android-skills` repository before the
> harness 0.1.0 reorganization. Paths such as `common/.ai/...` refer to that old layout; see
> `../CHANGELOG.md` for where each file lives now.

Single living document for applying the quality harness (branch `feat/kotlin_syntax_skills`) to
real projects, capturing verifications, validations, benchmarks, and learnings, and feeding
durable improvements back into this repo.

> Scope: this log covers ONLY what this branch adds - the cross-cutting quality harness. The
> test-generator skills (`*-repository-test-generator`, `*-api-test-generator`) live on the base
> branch and are out of scope here.

---

## 1. What this branch adds (inventory)

| Artifact | Type | What it does |
|---|---|---|
| `common/.ai/agents.md` | personas | 5 AI personas + selection/resolution order |
| `common/.ai/rules/kotlin-clean-code.md` | rule | Idiomatic Kotlin, naming, SOLID/KISS/YAGNI |
| `common/.ai/rules/architecture-konsist.md` | rule | Clean/MVVM layer boundaries + naming |
| `common/.ai/rules/testing-coverage.md` | rule | Kover policy (coverage = signal, not goal) |
| `android/.ai/rules/compose-performance.md` | rule | Compose stability/perf (Android) |
| `kmp/.ai/rules/compose-performance.md` | rule | CMP delta (commonMain purity, expect/actual) |
| `common/.ai/skills/code-review-agent/SKILL.md` | skill | Pre-delivery self-review checklist (the 20% linters miss) |
| `common/.ai/skills/fix-architecture-violation/SKILL.md` | skill | Playbook to fix Detekt/Lint/Konsist/Kover failures at root |
| `common/.ai/config/detekt-config.yml` | config | Detekt smells/complexity + Compose ruleset |
| `common/.ai/config/.editorconfig` | config | ktlint formatting (official Kotlin style) |
| `android/.ai/config/lint.xml` | config | Android Lint: perf/a11y/security escalated to error |
| `common/.ai/templates/konsist/BaseArchitectureTest.kt` | template | Konsist architecture-test base class |
| `common/.ai/config/README.md` | doc | Wiring + versioning policy |

---

## 2. What we will run (per consuming project)

### A. Wiring / setup
- [ ] Copy `.editorconfig` to project repo root; wire ktlint plugin.
- [ ] Wire detekt + point at `detekt-config.yml`; add compose-rules plugin on the detekt classpath.
- [ ] Wire Android Lint with `lint.xml` (`abortOnError = true`).
- [ ] Wire Konsist; copy `BaseArchitectureTest.kt`, extend with the project's package roots + base ViewModel.
- [ ] Wire Kover per README; set initial bounds (report-only on legacy modules).

### B. Static gates - run + validate
- [ ] `./gradlew ktlintCheck` - formatting findings; false positives.
- [ ] `./gradlew detekt` - config validation passes; findings by category; watch the tuned rules
      (`LongParameterList` @Composable exemption, `LateinitUsage` @Inject, `ReturnCount`, `MagicNumber`).
- [ ] `./gradlew :app:lint` (with `lint.xml`) - perf/a11y/security as error; `UnusedResources`
      warning behavior in multi-module projects.
- [ ] Konsist architecture suite - layer boundaries + naming conventions.
- [ ] `./gradlew koverVerify` / `koverHtmlReport` - coverage as signal; legacy adoption path.

### C. AI skills - exercise on real input
- [ ] `code-review-agent` - run the self-review checklist on a real diff/PR; does it catch the semantic 20%?
- [ ] `fix-architecture-violation` - feed a real Detekt/Lint/Konsist/Kover failure log; does it fix the
      root cause without blanket-suppressing?

### D. Rules as context
- [ ] `kotlin-clean-code`, `architecture-konsist`, `compose-performance` - validate guidance quality when
      the AI edits/reviews code in the project.

---

## 3. Benchmark method (run in the consuming project)

Detekt/Gradle do not run in this skills repo - measure in the consuming project.

- **Detekt task overhead:** `./gradlew detekt --profile` (HTML report in `build/reports/profile/`) and
  `./gradlew detekt --debug` (per-phase breakdown: LoadConfig, Parsing, Binding, Analyzer, Reporting).
- **Type-resolution cost:** compare `detekt` (no type resolution) vs `detektMain` / `detektDebug`
  (with type resolution). Reserve type-resolution runs for CI if local cost is high.
- **Clean numbers:** add `--no-build-cache --rerun-tasks` so cached results don't skew timings.
- **Build-time delta:** baseline `./gradlew :module:assembleDebug` vs the same plus the gates.
- **Speed levers (consuming project, not this repo):** `detekt { parallel = true }` (Gradle extension,
  NOT a `detekt-config.yml` key), `excludes` for `build/`/`generated/`, and
  `detekt.use.worker.api=true` in `gradle.properties`.

---

## 4. Per-project run record (copy this block per project)

### Project: <name>
- Repo / branch:
- Stack: Android | KMP/CMP | both
- Key versions (from `libs.versions.toml`): Kotlin / AGP / detekt / ktlint / compose-rules / konsist / kover
- Harness surfaces applied: <wiring | static gates | skills | rules>

#### Verification performed
| Gate / skill | Command | Result | Findings | False positives | Notes |
|---|---|---|---|---|---|
| ktlint | | | | | |
| detekt | | | | | |
| Android Lint | | | | | |
| Konsist | | | | | |
| Kover | | | | | |
| code-review-agent | | | | | |
| fix-architecture-violation | | | | | |

#### Benchmarks
| Metric | Value | How measured |
|---|---|---|
| detekt task time (no TR) | | `detekt --profile` |
| detekt task time (with TR) | | `detektMain --profile` |
| build delta with gates | | assembleDebug A/B |

#### Friction observed
- 

#### Verification NOT performed
- 

---

### Project: arcadia-android
- Repo / branch: `/Users/.../arcadia-android`, base `develop` (trial branch pending; pre-existing
  uncommitted `.continue/agents/*.yaml` changes left untouched)
- Stack: Android only - Compose **design system** library (`:arcadia`) + demo `:app`. No
  domain/data/presentation layers, no repositories, no ViewModels.
- Key versions: Kotlin 1.9.22 / AGP 8.6.1 / Compose compiler ext 1.5.8 / Compose BOM 2025.10.01.
  detekt, ktlint, Konsist, Kover: NONE installed. Tests: JUnit4 + Robolectric + Compose UI test.
- Harness surfaces applicable: ktlint (formatting), detekt (smells + Compose ruleset),
  Android Lint (a11y/perf/security), `compose-performance.md`, `kotlin-clean-code.md`,
  `code-review-agent`, `fix-architecture-violation`.
- NOT applicable: `architecture-konsist.md` + `BaseArchitectureTest.kt` (no layered architecture),
  test-generators (out of this branch's scope + no repos/VMs), Kover (only UI/Robolectric tests, no
  unit-logic layer to gate).

#### What was wired (trial branch `quality-harness-trial`, no commit)
- detekt **1.23.6** (pairs with Gradle 8.7) + compose-rules (detekt) **0.4.2** via `detektPlugins`;
  ktlint-gradle **12.1.1**. Configs copied to `.editorconfig`, `config/detekt/detekt.yml`,
  `config/lint.xml`. Plugins + detekt + lint wired into `:arcadia` only.

#### Verification performed
| Gate / skill | Command | Result | Findings | Notes |
|---|---|---|---|---|
| detekt | `:arcadia:detekt` | FAIL (`maxIssues: 0`) | 113 | Config validation PASSED - compose-rules 0.4.2 already has all our `Compose:` keys, so the predicted 0.3.x key-mismatch risk did NOT apply at 0.4.2. Compose ruleset fired. |
| ktlint (main) | `:arcadia:ktlintCheck` | ERROR (parse) | n/a | ktlint 1.2.1 failed to PARSE the valid file `ArcadiaTheme.kt`. Leading hypothesis: bundled ktlint ahead of the project Kotlin (ktlint 1.2.1 -> Kotlin 1.9.23 syntax vs project 1.9.22; matrix pairs ktlint 1.1.1 with 1.9.22). |
| ktlint (test/script) | `:arcadia:ktlintCheck` | FAIL (style) | >0 | Style violations in the test source set + `.gradle.kts` scripts (exact count not parsed). |
| Android Lint | `:arcadia:lint` | PASS | 4 warn | Only `ObsoleteLintCustomCheck` (a dependency's lint jar vs a newer lint API). No a11y/perf/security errors. |
| Kover / Konsist | - | N/A | - | No layered architecture and no unit-logic layer in a pure design system. |

#### detekt findings breakdown (113 raw)
- Native: LongMethod 17, MagicNumber 15, MaxLineLength 13, UnusedPrivateMember 12,
  NewLineAtEndOfFile 12, CognitiveComplexMethod 5, UnusedParameter 4, MatchingDeclarationName 3,
  LongParameterList 1.
- Compose (compose-rules 0.4.2): ModifierWithoutDefault 7, ComposableParamOrder 6, ParameterNaming 5,
  MutableStateAutoboxing 5, CompositionLocalAllowlist 3, ModifierNotUsedAtRoot 2, ModifierComposed 1,
  DefaultsVisibility 1, ContentTrailingLambda 1.

#### Key issues surfaced
- FALSE POSITIVE: `UnusedPrivateMember` flagged preview funcs annotated `@PreviewLightDark` (multipreview),
  because our `ignoreAnnotated: ['Preview']` only matches the literal `Preview` and (without type
  resolution) cannot see that a multipreview is meta-annotated with `@Preview`.
- FORMATTING OVERLAP: detekt `style` `MaxLineLength` (13) + `NewLineAtEndOfFile` (12) duplicate ktlint's
  formatting domain - contradicts the harness's own "ktlint = formatting, detekt = smells" split.
- LINT/COMPOSE GAP: the escalated View-era a11y checks (`ContentDescription`, `TouchTargetSizeCheck`, etc.)
  do not fire on Compose code, so the a11y escalation gives a false sense of coverage for Compose UIs.
- DESIGN-SYSTEM NOISE: `MagicNumber` (15) clusters in token/color/dimension files where literals are
  inherent - a tuning candidate for design-system modules.

#### Benchmarks (cold / first-run; NOT isolated `--profile`)
- detekt cold (incl. plugin download): ~1m53s. ktlint+lint cold: ~2m04s. Android Lint warm: ~0.74s.

#### Verification NOT performed
- ktlint main-set parse-failure root cause not confirmed (version-pairing is a hypothesis, not proven).
- Exact ktlint violation counts (report format not parsed).
- Isolated detekt benchmark (`--profile`; `detekt` vs `detektMain` type-resolution A/B).
- `code-review-agent` / `fix-architecture-violation` skills not yet exercised on this project.
- No production code changed; nothing committed.

---

### Project: arctouch-coffee-with-android
- Repo / branch: `/Users/.../arctouch-coffee-with-android`, base `main` (working tree clean).
  NOTHING wired or run - read-only assessment (harness configs do not fit; see below).
- Stack: KMP + Compose Multiplatform. Modules: `androidApp`, `desktopApp`, `iosApp` (planned), `sharedUI`,
  `arcadia-designsystem`, `core/{arch,network,repository,models,common,ui}`. Layered = module-per-concern.
- Key versions: Kotlin 2.3.10 / AGP 9.1.0 / Gradle 9.4.0-rc-1 / Compose Multiplatform 1.11.0-alpha03.
  Test doubles: Mokkery 3.2.0 (+ mockk). Bleeding-edge.
- Already-installed tooling: **detekt 2.0.0-alpha.2** (`dev.detekt`) applied at root with
  `ignoreFailures = true`, a 1170+ line `config/detekt/detekt.yml`, a `detektAll` aggregate task, and the
  **ktlint-wrapper ruleset** (`dev.detekt:detekt-rules-ktlint-wrapper`) - ktlint runs INSIDE detekt.
  No separate ktlint plugin, no Konsist, no Kover.

#### Applicability of the harness here
- detekt config: NOT applicable. Ours is **detekt 1.x schema** (`build: maxIssues: 0`,
  `io.nlopez.compose.rules` `Compose:` block). This project is **detekt 2.x** (`dev.detekt`, no `maxIssues`,
  ktlint-wrapper). Dropping ours in would break - this project is a ready-made REFERENCE for a detekt-2.x track.
- ktlint `.editorconfig`: redundant here - they fold ktlint into detekt via the wrapper (a different, valid
  division of labor vs our "separate ktlint = formatting").
- `architecture-konsist.md` + `BaseArchitectureTest.kt`: RELEVANT (real layers) BUT assume a PACKAGE-based
  Clean Architecture (`..domain../..data../..presentation..`); this project is MODULE-based. Konsist layers
  must map to MODULES, not packages - an adaptation the harness should document.
- `compose-performance.md` (KMP), `kotlin-clean-code.md`, `testing-coverage.md`, `code-review-agent`,
  `fix-architecture-violation`: APPLICABLE as version-agnostic guidance. Mokkery present -> matches KMP guidance.

#### Verification performed
- Initial assessment was read-only. LATER used as the detekt-2.x VALIDATION target (trial branch
  `quality-harness-trial`, no commit): pointed `detektAll` at the harness `detekt-config-2.x.yml` and ran it.
  First run surfaced 12 invalid 2.x keys; after fixing the schema, the config parses + validates + produces
  findings (e.g. `LongMethod` on a commonMain Compose screen at `allowedLines: 60`). The 2.x variant is validated.
- KONSIST (module-based, KMP) VALIDATED: added a `jvmTest` source set to `:core:arch` (Konsist is JVM-only)
  with Konsist 0.17.3 + the fixed `BaseArchitectureTest` (`import kotlin.test.Test`) and module-root overrides
  (domain=`cwa.models`, data=`cwa.repository`, presentation=`cwa.features`). Ran `:core:arch:jvmTest` ->
  compiled + ran on KMP (Kotlin 2.3 / Gradle 9.4): 5 tests, all pass. Proved NON-VACUOUS via a probe (a bogus
  presentation package made the ViewModel test FAIL), so `scopeFromProject()` does scan the multi-module
  commonMain from jvmTest. KEY: Konsist works on KMP when the test runs in a JVM source set (`jvmTest`).

- COMPOSE 2.x block VALIDATED: added `io.nlopez.compose.rules:detekt:0.5.7` (0.5.6+ targets detekt
  2.0.0-alpha.2) + the `Compose:` block to the 2.x config; `detektAll` parses/validates it and fires real
  Compose findings (ComposableParamOrder, ModifierMissing, ModifierWithoutDefault, MutableStateAutoboxing,
  PreviewPublic, etc.) on the CMP code. All our Compose keys are valid in 0.5.7.

#### Verification NOT performed
- Did not run their OWN `detekt.yml` as a reference benchmark (used this project only to validate the harness 2.x config).

---

### Project: LeapMobileSDK-Android
- Repo / branch: `/Users/.../LeapMobileSDK-Android`, base `feat/dokka_mkdocs`; trial branch
  `quality-harness-trial` (no commit). Android Lint WIRED + RUN on `:LeapMobileSDK`; rest read-only.
- Stack: legacy Android SDK, View/Fragment-based (`androidx.fragment`, `appcompat`, `recyclerview`,
  `constraintlayout`); Compose only in the demo. 100% Kotlin (1505 `.kt`, 0 Java). Kotlin 2.2.10 / Gradle 8.13.
- Modules: `LeapMobileSDK` (the SDK), `LeapMobileSDK-Fanatics`, `LeapMobileSDK-BDD`, `LeapMobileSDKTestMocks`,
  `app` (demo), `buildSrc` (convention plugins incl. `JacocoReportsPlugin`).
- Tooling installed: NONE of detekt/ktlint/Konsist. Coverage = **Jacoco** (not Kover) via buildSrc convention.
  Tests: JUnit5 + Mannodermaus + MockK 1.13.8 + AssertJ.

#### Applicability of the harness here
- detekt config: NOT directly applicable. Kotlin 2.2.10 + Gradle 8.13 -> detekt **2.0.0-alpha.0** (exact
  compat-table match). Same detekt-2.x gap as project 2 - our 1.x-schema config does not fit.
- ktlint `.editorconfig`: applicable, but needs a ktlint version paired to Kotlin 2.2.x (recent 1.6/1.7 line).
- Android Lint (`lint.xml`): APPLICABLE and HIGH VALUE - a View/Fragment codebase, so the escalated
  View-era a11y/perf/security checks (`ContentDescription`, `TouchTargetSizeCheck`, `Recycle`, etc.) WILL
  fire here (the coverage the Compose-only arcadia could not exercise). Zero new dependencies.
- `testing-coverage.md`: Kover-specific; this project uses **Jacoco** -> the policy principles apply but the
  Kover wiring/tasks do not.
- `compose-performance.md`: applies only to the Compose demo, not the View-based SDK.
- `kotlin-clean-code.md`, `code-review-agent`, `fix-architecture-violation`: applicable.
- `architecture-konsist.md`: applicability depends on the SDK's internal package layering (not a classic
  module-split domain/data/presentation); would need per-project package mapping.

#### Verification performed
| Gate | Command | Result | Findings | Notes |
|---|---|---|---|---|
| Android Lint | `:LeapMobileSDK:lint` (abortOnError=false) | ran (after fixing lint.xml) | 35 errors / 61 warnings | a11y/perf/correctness FIRE on View code: HardcodedText 21, **ContentDescription 7 (a11y)**, InlinedApi 6, DefaultLocale 1; plus UseKtx 31, IconColors 5, etc. Validates the View-vs-Compose contrast - these did NOT fire on arcadia (Compose). |

#### Two findings from the lint run
- CRITICAL BUG (FIXED in harness): `lint.xml` had `--` sequences inside XML comments (a `-----` ruler and
  the `--config` / `--list` CLI examples). `--` is illegal in XML comments; Android Lint's strict parser
  (Leap, newer AGP) CRASHED with `The string "--" is not permitted within comments`. arcadia's older AGP
  (8.6.1) tolerated it, which is why P1 lint appeared to pass. FIXED `android/.ai/config/lint.xml` (removed
  all `--` from comments); re-ran -> BUILD SUCCESSFUL.
- STALE ISSUE IDS: 12 `UnknownIssueId` - lint.xml escalates IDs not present in current AGP, incl.
  `CleartextTraffic`, `ExportedActivity` (and the other `Exported*`), `RedundantContentDescription`,
  `TouchTargetSizeCheck`. Needs an audit against `lint --list` for a current AGP.

#### Verification NOT performed
- detekt (needs the 2.x track for this stack), ktlint, skills - not exercised.

---

### Project: lightship-android
- Repo / branch: `/Users/.../lightship-android`, base `feat/api_tests` (working tree clean).
  Read-only assessment - nothing wired or run.
- Stack: native Android, Compose + ViewModels (MVVM). 522 `.kt`, 0 Java. Kotlin 1.9.22 / AGP 8.11.1 /
  Gradle 8.13. Hilt (Dagger 2.50) + kapt, protobuf, Firebase/Crashlytics. Single module `:app`,
  **no version catalog** (plugin versions declared inline in `build.gradle.kts`).
- Architecture: PACKAGE-based, single module - `com.lightshiprv.rv.ui` (presentation/Compose) +
  `com.lightshiprv.rv.data` (`source/local`, `source/remote`). ViewModels present; explicit `domain`
  layer not confirmed in the quick scan.
- Tooling installed: NONE (no detekt/ktlint/Konsist/Kover).

#### Applicability of the harness here (the "classic stack" validating case)
- detekt config: APPLICABLE (Kotlin 1.9.22 -> detekt 1.x fits, like arcadia). NUANCE: Gradle 8.13 is newer
  than detekt 1.23.x's tested Gradle (1.23.8 -> 8.12.1), so the detekt version must satisfy BOTH the bundled
  Kotlin (parsing 1.9.22) AND the Gradle-plugin compat - a two-axis pairing. Pragmatic pick: detekt 1.23.8.
- `architecture-konsist.md` + `BaseArchitectureTest.kt`: APPLICABLE and well-fit - package-based layers in a
  single module match the template's assumption (the validating case vs coffee's module-based layout).
- Hilt + kapt: confirms the `LateinitUsage: ignoreAnnotated: ['Inject']` fix is needed (field injection).
- `compose-performance.md`, `kotlin-clean-code.md`, `code-review-agent`, `fix-architecture-violation`: applicable.
  Multipreview false-positive risk (P1) likely recurs in the Compose UI.
- Wiring nuance: NO version catalog -> wiring/detection must handle inline plugin versions, not assume
  `libs.versions.toml`.

#### Verification performed
- None (read-only assessment). Good candidate for a full wire+run later (detekt 1.x fits, like arcadia).

#### Verification NOT performed
- No gates run, no skills exercised, no edits, no trial branch.

---

### Project: nuvu-android
- Repo / branch: `/Users/.../nuvu-android`, base `ARC-390/category-page` (working tree clean).
  Read-only assessment - nothing wired or run.
- Stack: native Android, Compose + ViewModels. 91 `.kt`, 0 Java. Kotlin 2.0.21 / AGP 8.13.1 / Gradle 8.13.
  Hilt 2.57.1 + KSP, Navigation 3, **Turbine 1.2.1**, MockK 1.14.7, Robolectric, JUnit4. Modules: `app` + `arcadia`.
- Architecture: PACKAGE-based, FEATURE-FIRST Clean Architecture - `features/<x>/ui` (presentation per feature),
  `domain`, `data/repositories/impl`, `core/ui`. Explicit `domain` + `data` layers.
- Tooling installed: NONE.

#### Applicability of the harness here
- detekt config: APPLICABLE (Kotlin 2.0.21 -> detekt **1.23.8** exact match + compose-rules 0.4.23). 1.x config fits.
- `architecture-konsist.md` + `BaseArchitectureTest.kt`: APPLICABLE but presentation is distributed under
  `features/<x>/ui` (not a single `presentation` package). The Konsist layer patterns need a FEATURE-aware
  mapping (presentation = `..features..ui..` / `..ui..`).
- Hilt + KSP: DI present -> `LateinitUsage ignoreAnnotated: ['Inject']` fix relevant.
- `compose-performance.md`, `kotlin-clean-code.md`, skills: applicable; multipreview risk likely recurs.
- OBSERVATION: project uses **Turbine** for flow tests, which the harness/test-gen skills removed. (Test-gen
  is on the base branch, not this one, but worth flagging that a real project relies on Turbine.)

#### Verification performed
- KONSIST VALIDATED here (trial branch `quality-harness-trial`, no commit): wired Konsist 0.17.3 (JUnit4),
  copied `BaseArchitectureTest` + a concrete `LightshipArchitectureTest`, ran `:app:testDebugUnitTest`.
  - The template FIRST failed to COMPILE - 2 real API bugs in `BaseArchitectureTest.kt`: missing imports for
    the list extensions `withNameEndingWith` / `withPackage`, and `resideInPackage` does not exist on
    `KoFileDeclaration` (use `.files.withPackage(...)`). FIXED in the harness template; re-ran -> compiles.
  - After the fix: 5 tests run, 2 pass, 3 fail with `KoAssertionFailedException` (real findings, not template
    bugs): ViewModel rule violated 35x (lightship ViewModels are not in `..presentation..` / a different base -
    likely under `ui`/features), layer-direction violation ('Domain' depends on a forbidden layer), and 1
    domain-purity file importing android/androidx. => the template now compiles, runs, and detects correctly.

#### Verification NOT performed
- The 3 failing assertions were not triaged as lightship fixes (out of scope - goal was to validate the template).
  The `presentationPackage`/`baseViewModelName` overrides likely need tuning to lightship's real convention.

---

### Project: ToDoApp
- Repo / branch: `/Users/.../ToDoApp`, base `main`. Working tree has PRE-EXISTING uncommitted changes
  (`core-data/network/.../GoogleCalendarApiService.kt` + many `.DS_Store`) - left untouched. Read-only.
- Stack: native Android, Compose, Clean Architecture with FEATURE MODULES. 271 `.kt`, 0 Java.
  AGP 9.2.1 / Gradle 9.5.0 (Kotlin exact version not captured this pass). Heavily modularized:
  `app`, `designsystem`, `core-model`, `core-extensions`, `core-common`,
  `core-data{,/database,/datastore,/repository,/sync,/network}`,
  `core-features/{focus,groups,location,tasks,achievements,pomodoro,filter,calendar,settings}`.
- Tooling installed: **detekt 1.23.8** (`io.gitlab.arturbosch.detekt` = detekt **1.x**) applied at root + `:app`,
  config at `config/detekt/detekt.yml`, detekt-cli. No ktlint/Konsist/Kover.

#### Key finding - RECONCILES the detekt-track inference
- ToDoApp wires **detekt 1.x (1.23.8) on Gradle 9.5 / AGP 9.2** - detekt 1.x on a bleeding-edge Gradle. This
  NUANCES the earlier inference (from P2/P3) that a modern Gradle "needs" detekt 2.x. Reality: the
  detekt-version is a TEAM CHOICE - coffee chose 2.x, ToDoApp chose 1.x, both on Gradle 9.x.
- NOT VERIFIED whether detekt 1.23.8 actually RUNS cleanly on Gradle 9.5 (could emit unsupported-Gradle
  warnings or fail at execution) - only confirmed it is wired.
- => the harness must support BOTH detekt tracks; the 1.x-vs-2.x choice is not strictly forced by Gradle.

#### Applicability
- detekt: existing setup is detekt 1.x -> our 1.x config schema is compatible (could compare/merge). Config at
  `config/detekt/detekt.yml` (same convention as coffee).
- `architecture-konsist.md`: MODULE-based Clean Architecture (native Android) -> like coffee, Konsist layers
  must map to MODULES, not packages. Confirms module-based is common in BOTH KMP and native.
- `compose-performance.md`, `kotlin-clean-code.md`, skills: applicable.

#### Verification performed
- KONSIST (module-based, native) VALIDATED here (trial branch `quality-harness-trial`, no commit): wired
  Konsist 0.17.3 into `:app` test (JUnit4) + the fixed `BaseArchitectureTest` with module-root package
  overrides (domain=`apphico.core_model`, data=`apphico.repository`, presentation=`apphico.todoapp`). Ran
  `:app:testDebugUnitTest` -> compiled + ran on Gradle 9.5 / Kotlin 2.3.21 / AGP 9.2: 5 tests, 2 fail
  (real findings: ViewModel rule + 1 android import in the model layer), 0 errors. KEY: the SAME package-based
  template works module-based - Konsist's package patterns (`..apphico.core_model..`) match across modules,
  so no separate "module variant" file is needed; only different override values. Konsist 0.17.3 runs fine
  on this bleeding-edge stack.

#### Verification NOT performed
- Did not run their detekt as a reference benchmark.
- The 2 failing assertions were not triaged as project fixes (goal was to validate the template module-based).

---

### Project: nowinandroid (Google reference, not an ArcTouch project)
- Path: `/Users/.../nowinandroid-main`. NOT a git repo (downloaded). Read-only. Gradle 9.4.0 / AGP 9.0.0
  (Kotlin 2.x; exact not captured). 310 `.kt`, 0 Java.
- Heavily modular with api/impl split: `feature/<x>/impl`, `core/{data,domain,database,network,datastore,designsystem,ui}`,
  `build-logic` (convention plugins), `lint/` (custom lint checks module), `app`, `app-nia-catalog`, `benchmarks`, `sync`.
- Tooling installed (contrasts the harness): **Spotless 8.3.0 wrapping ktlint 1.4.0** (formatting),
  **Jacoco 0.8.12** (coverage via convention plugins), a **custom Android Lint** module, **Roborazzi**
  (screenshot + accessibility-check), **Dependency Guard**. NO detekt, NO Konsist, NO Kover.

#### Applicability / contrasts (reference baseline)
- Formatting: NIA uses Spotless(ktlint) - a THIRD approach vs the harness's standalone ktlint and coffee's
  detekt-ktlint-wrapper. Three real setups exist; the harness assumes one.
- detekt: the canonical Google reference does NOT use detekt at all (custom Lint + Spotless + Roborazzi).
  The harness is detekt-centric. Not a mandate to drop detekt (it is an ArcTouch preference), but worth
  noting the divergence from the reference.
- Coverage: Jacoco (like Leap) - reinforces that Kover is not a de-facto default; generalize the policy.
- Compose a11y: NIA validates a11y via Roborazzi accessibility-check (screenshot-based), NOT View Lint -
  concrete evidence for the "Lint a11y does not cover Compose" finding, and shows the real Compose-a11y path.
- Architecture: module-based with api/impl split -> a 4th shape; Konsist must map to modules AND can enforce
  the api/impl public-boundary.

#### Verification performed
- None (read-only).

#### Verification NOT performed
- Nothing run; Kotlin exact version not captured; this is a reference baseline, not a wiring target.

---

## 5. Friction -> repo improvement triage

Friction that recurs (3x) becomes a durable change here. Map each item to the cheapest fix.

> **Batch status (2026-06-16).** APPLIED (config): lint.xml invalid-XML `--` fix (validated on Leap),
> lint.xml stale-ID audit (UnknownIssueId -> 0 on Leap), detekt multipreview `ignoreAnnotated` (B), detekt
> formatting-overlap disable `MaxLineLength`/`NewLineAtEndOfFile` (C). DOCUMENTED (README/rules): both detekt
> tracks + two-axis version pairing (A/D/L), three formatting setups (H), coverage Kover/Jacoco tool-agnostic
> (G), Compose-vs-View a11y (E), architecture shapes + Konsist layer mapping (F), compare/merge posture (M),
> don't-assume-installed (O), no-version-catalog (K), MagicNumber design-system tuning (J), Turbine (N).
> APPLIED (detekt-2.x): `common/.ai/config/detekt-config-2.x.yml` authored and VALIDATED end-to-end on
> coffee (detekt 2.0.0-alpha.2 / Kotlin 2.3 / Gradle 9.4) - first run surfaced 12 invalid 2.x keys (complexity
> `threshold` -> `allowedComplexity`/`allowedLines`/`allowedConditions`/`allowedDepth`/`allowedFunctionParameters`/
> `allowedFunctionsPer*`; `UnusedPrivateMember` -> `UnusedPrivateFunction`; `UnnecessaryAbstractClass` removed);
> after fixing, it parses + validates + produces findings. KONSIST: the `BaseArchitectureTest` template is
> FIXED (2 real API bugs) and VALIDATED on 3 shapes - package-based single-module, module-based native, and
> module-based KMP (test placed in `jvmTest`; proven non-vacuous). Finding: the same package-pattern template
> serves module-based projects with module-root overrides, so NO separate module variant file is needed.
> COMPOSE 2.x: the `Compose:` block is now included in `detekt-config-2.x.yml` and VALIDATED with
> compose-rules 0.5.7 on detekt 2.0.0-alpha.2 (parses, validates, and fires real Compose findings).
> No remaining TODOs in the batch.

| Date | Friction observed | Source project | Proposed fix (rule / config / skill / doc) | Status |
|---|---|---|---|---|
| 2026-06-16 | `detekt-config.yml` `Compose:` block assumes compose-rules 0.4.x rule keys; would break `config.validation` on older compose-rules 0.3.x (Kotlin 1.9.x). NOTE: did NOT trigger at 0.4.2 - risk is real only below ~0.4.x | arcadia-android | Document in README/detekt-config that the Compose-block KEYS vary by compose-rules version (not just version pairing) | proposed |
| 2026-06-16 | `UnusedPrivateMember`/`TooManyFunctions`/etc. `ignoreAnnotated: ['Preview']` misses multipreview annotations (`@PreviewLightDark`, `@PreviewScreenSizes`, `@PreviewFontScale`, custom). Real false positives on preview funcs | arcadia-android | Broaden `ignoreAnnotated` to common multipreview annotations in `detekt-config.yml`; document adding custom multipreviews | **APPLIED** (UnusedPrivateMember + TooManyFunctions now list Preview + PreviewLightDark/ScreenSizes/FontScale/DynamicColors) |
| 2026-06-16 | detekt `style` `MaxLineLength` + `NewLineAtEndOfFile` duplicate ktlint's formatting domain, contradicting the harness "ktlint = formatting / detekt = smells" division of labor | arcadia-android | Disable `MaxLineLength`/`NewLineAtEndOfFile` (and other pure-format rules) in `detekt-config.yml`; let ktlint own them | **APPLIED** (both set to `active: false` in detekt-config.yml) |
| 2026-06-16 | Harness `.editorconfig` does not pin a ktlint version; a recent ktlint-gradle bundles a ktlint ahead of an older project Kotlin and threw a parse failure on valid code | arcadia-android | README: document pinning the ktlint version to the project's Kotlin (matrix), e.g. ktlint 1.1.1 for Kotlin 1.9.22 | proposed |
| 2026-06-16 | `lint.xml` escalates View-era a11y checks that do not fire on Compose; false sense of a11y coverage for Compose-only modules. View project (Leap) DID fire them (ContentDescription 7, HardcodedText 21). Google ref validates Compose a11y via Roborazzi, not Lint | arcadia-android; LeapMobileSDK-Android; nowinandroid | Document that Compose a11y needs semantics tests / screenshot-a11y (e.g. Roborazzi), not View Lint a11y; note this in lint.xml/README | proposed |
| 2026-06-16 | CRITICAL: `lint.xml` had `--` inside XML comments (`-----` ruler + `--config`/`--list`), which is invalid XML; Android Lint's strict parser (newer AGP) CRASHES. Older AGP (arcadia 8.6.1) tolerated it | LeapMobileSDK-Android (crashed); arcadia-android (tolerated) | Remove all `--` from XML comments in `lint.xml` | **APPLIED** (fixed in android/.ai/config/lint.xml) |
| 2026-06-16 | `lint.xml` escalates 12 issue IDs unknown in current AGP (`CleartextTraffic`, `ExportedActivity` + other `Exported*`, `RedundantContentDescription`, `TouchTargetSizeCheck`, ...) -> `UnknownIssueId` | LeapMobileSDK-Android | Audit lint.xml issue IDs against `lint --list` for a current AGP; fix/remove the stale/renamed ones | **APPLIED** (removed the 4 invalid IDs; re-ran on Leap -> UnknownIssueId 0, BUILD SUCCESSFUL; header now notes IDs are AGP-version-sensitive) |
| 2026-06-16 | `MagicNumber` noisy on design-system token/color/dimension files | arcadia-android | Document a design-system tuning note (exempt token/theme packages or widen `ignoreNumbers`) | proposed |
| 2026-06-16 | Harness `detekt-config.yml` is **detekt 1.x schema only** (`build: maxIssues`, `io.nlopez.compose.rules`). Modern Kotlin/Gradle projects resolve to **detekt 2.x** (`dev.detekt`, ktlint-wrapper, changed schema) - config cannot be dropped in for a 2.x project. Both detekt tracks appear in real ArcTouch projects: coffee uses 2.x and ToDoApp uses 1.x (1.23.8) - both on Gradle 9.x. So the track is a TEAM CHOICE, not forced by Gradle. The harness ships only a 1.x config | arctouch-coffee-with-android (2.x); ToDoApp (1.x on Gradle 9.5); LeapMobileSDK-Android | Support BOTH detekt tracks: keep the 1.x config and add a detekt-2.x variant (use coffee as the 2.x reference). HIGH PRIORITY | **APPLIED** (`detekt-config-2.x.yml` added + validated end-to-end; the `Compose:` block is included and validated with compose-rules 0.5.7 on detekt 2.0.0-alpha.2) |
| 2026-06-16 | THREE real formatting setups across projects: standalone ktlint (harness default), detekt-ktlint-wrapper (coffee), and Spotless-wrapping-ktlint (nowinandroid). The harness assumes one | arctouch-coffee-with-android; nowinandroid | Document all three divisions of labor in README and let adopters pick (don't hard-assume standalone ktlint) | proposed |
| 2026-06-16 | `architecture-konsist.md` + `BaseArchitectureTest.kt` assume PACKAGE-based layers (`..domain../..data..`); module-based projects (core/arch, core-data/*, core-features/*, ...) need layers mapped to MODULES. Common in BOTH KMP (coffee) and native Android (ToDoApp) | arctouch-coffee-with-android; ToDoApp | Document module-based Konsist mapping (and/or provide a module-based template variant) | proposed |
| 2026-06-16 | `testing-coverage.md` is **Kover-only**; legacy/large projects commonly use **Jacoco** (Leap via a buildSrc convention plugin; nowinandroid via convention plugins). None of the 7 assessed used Kover | LeapMobileSDK-Android; nowinandroid | Generalize the coverage policy (principles tool-agnostic) and add a Jacoco note/variant alongside Kover | proposed |
| 2026-06-16 | Wiring/version detection assumes `libs.versions.toml`; some projects have NO version catalog (plugin versions inline in `build.gradle.kts`) | lightship-android | Document version detection + wiring for the no-catalog case (inline plugin versions) in README/skills | proposed |
| 2026-06-16 | Two-axis detekt version pairing: an old Kotlin (1.9.22) + a newer Gradle (8.13) pull the detekt version in different directions (bundled-Kotlin for parsing vs Gradle-plugin compat) | lightship-android | In the detekt version-track guidance, explain choosing a detekt that satisfies BOTH axes (e.g. 1.23.8 here) | proposed |
| 2026-06-16 | `BaseArchitectureTest.kt` assumes a single `presentation`/`ui` package; FEATURE-FIRST projects distribute presentation under `features/<x>/ui` | nuvu-android | Document/parametrize a feature-aware presentation pattern (`..features..ui..`) in the Konsist template/rule | proposed |
| 2026-06-16 | CRITICAL: `BaseArchitectureTest.kt` did NOT compile against Konsist 0.17.3 - missing imports for list extensions `withNameEndingWith`/`withPackage`, and `resideInPackage` is not a `KoFileDeclaration` method. Template had never been run (3rd "unrun config = broken" case after lint.xml and detekt-2.x) | lightship-android | Add the missing `com.lemonappdev.konsist.api.ext.list.*` imports; use `.files.withPackage(..)` instead of `.filter { it.resideInPackage(..) }` | **APPLIED** (fixed in template; validated on 3 projects - package-based single-module, module-based native, and module-based KMP via `jvmTest`. The same package-pattern template serves module-based projects with module-root overrides; no separate variant needed) |

---

## 6. Learnings (running list)

- The first project (arcadia-android) runs an older Kotlin (1.9.22). The harness *schemas*
  (detekt 1.x / ktlint 1.x) are compatible, but exact tool versions land on older releases
  (detekt 1.23.5, compose-rules 0.3.x) whose Compose rule-set is smaller - so version detection must
  reconcile the compose-rules RULE SET, not just the version number.
- A pure design-system module exercises only part of the harness (Compose perf, detekt Compose ruleset,
  Lint a11y/perf, ktlint, clean-code). The layered-architecture rule + Konsist template and the
  test-generators simply do not apply - worth signposting in the harness so adopters don't expect them.
- The detekt + compose-rules wiring works end-to-end on a real Compose design system: 113 findings,
  Compose ruleset firing correctly. The harness's `maxIssues: 0` means first adoption always "fails" -
  reinforces the policy of starting report-only / baseline on legacy modules.
- The biggest practical adoption risks are VERSION-PAIRING (ktlint<->Kotlin parse failure; compose-rules
  rule-set vs config keys) and CONTEXT MISMATCH (View-era Lint a11y on Compose; format-rule overlap
  between detekt and ktlint). None are blockers, but all need documentation or config tweaks in the repo.
- `@Preview` exemptions across the harness should account for MULTIPREVIEW annotations, which are now the
  common way design systems declare previews.
- Project 2 (arctouch-coffee-with-android) is AHEAD of the harness on tooling: detekt 2.x on
  Gradle 9.4-rc / Kotlin 2.3 / CMP. The harness's biggest gap is the lack of a **detekt-2.x track**
  (schema + ruleset packaging changed; ktlint-wrapper is the 2.x idiom). The harness must offer explicit
  version-track guidance, not just "detect the installed version".
- The harness's architecture model is PACKAGE-based Clean Architecture; module-based KMP apps need the
  Konsist layers mapped to MODULES. The architecture rule/template should document or support both.
- Cross-project pattern (projects 1 + 2): the dominant adoption friction is VERSION / SCHEMA pairing
  (detekt 1.x vs 2.x; ktlint vs Kotlin; compose-rules rule-set vs config keys). This recurs across very
  different projects - a strong signal the harness needs first-class version-track documentation.
- detekt track across 6 projects (RECONCILED TWICE - first I said 1.x was the minority, then that modern
  Gradle "needs" 2.x; ToDoApp disproves both): the detekt 1.x-vs-2.x choice is a TEAM DECISION, not forced
  by the Gradle/Kotlin version. Evidence: coffee runs detekt 2.x on Gradle 9.4; ToDoApp runs detekt 1.x
  (1.23.8) on Gradle 9.5. Of the 6, those with existing tooling split 1 (coffee 2.x) vs 1 (ToDoApp 1.x);
  the 4 without tooling resolve most cleanly to 1.x by their Kotlin version. CONCLUSION: ship BOTH detekt
  tracks; do not assume a Gradle version dictates the track. (Unverified: whether detekt 1.23.8 RUNS cleanly
  on Gradle 9.5 in ToDoApp - only confirmed it is wired.)
- Coverage tooling varies (Kover vs Jacoco). The harness coverage policy is Kover-specific but the
  underlying principles ("coverage is a signal, not a goal") are tool-agnostic and should be stated as such.
- Android Lint a11y/perf is only meaningful on View-based code (Leap = View -> applies; arcadia = Compose ->
  did not fire). The harness should make this conditional explicit so adopters don't assume Compose a11y
  coverage from View-era Lint checks.
- Project 4 (lightship-android) is the case that VALIDATES the harness defaults: package-based MVVM in a
  single module (architecture-konsist + BaseArchitectureTest fit), Kotlin 1.9.22 (detekt 1.x fits), Hilt DI
  (the `LateinitUsage ignoreAnnotated: ['Inject']` fix is needed). The harness is RIGHT for classic-stack
  apps; the gaps surfaced by P2/P3 are specifically for bleeding-edge (detekt 2.x), module-based, and
  design-system/Compose-only cases.
- Version detection must handle projects with NO version catalog (1 of 4 had none) - inline plugin versions.
- Two-axis version pairing: old Kotlin + new Gradle can pull the detekt version in opposite directions.
- Feature-first Clean Architecture (`features/<x>/ui` + `domain` + `data`) is common (nuvu); the Konsist
  template's single-`presentation`-package assumption needs a feature-aware mapping. Combined with coffee's
  module-based layout, the architecture template must support 3 shapes: single-package, feature-first
  package, and module-based.
- A real project (nuvu) ships **Turbine** for flow testing, which the harness/test-gen skills removed. Worth
  revisiting whether "no Turbine" should be absolute or "respect an installed Turbine" (test-gen is base
  branch, but the stance should be consistent with real ArcTouch projects).
- Module-based Clean Architecture is common in BOTH KMP (coffee) and native Android (ToDoApp). Across 6
  projects the architecture template must support 3 shapes: single-package (lightship), feature-first package
  (nuvu), and module-based (coffee, ToDoApp). Design systems (arcadia) have no layers at all.
- Existing-tooling projects (coffee, ToDoApp) keep their detekt config at `config/detekt/detekt.yml` and one
  folds ktlint into detekt (coffee). When a project already has detekt, the harness play is COMPARE/MERGE,
  not drop-in-replace.
- The Google reference (nowinandroid) uses NEITHER detekt NOR Kover NOR Konsist: Spotless(ktlint) +
  Jacoco + custom Android Lint + Roborazzi (incl. a11y) + Dependency Guard. The harness's tool choices
  (detekt-centric, Kover, Konsist) are an ArcTouch preference that diverges from the canonical reference -
  fine, but the harness should (a) acknowledge the alternatives and (b) not assume its tools are pre-installed.
- Formatting has THREE real shapes (standalone ktlint / detekt-ktlint-wrapper / Spotless-ktlint) and coverage
  TWO (Kover in the harness only; Jacoco in real projects). Version/tool pluralism, not a single pipeline,
  is the norm across 7 projects.
- Compose accessibility is validated by screenshot+a11y tooling (Roborazzi in NIA), confirming that the
  View-era Android Lint a11y escalation in `lint.xml` is not a Compose a11y solution.

- Running Android Lint on a real View project (Leap) finally exercised the escalated a11y/perf/correctness
  rules: 35 errors (incl. ContentDescription a11y x7, HardcodedText x21) + 61 warnings. Confirms empirically
  that these checks are meaningful on View and dead on Compose (arcadia fired none).
- TWO latent harness bugs surfaced only by RUNNING on a real project, not by reading the configs:
  (1) `lint.xml` was invalid XML (`--` in comments) and CRASHED the stricter newer-AGP Android Lint parser,
  while the older AGP (arcadia) masked it - validate config files against the strict tool, not "it worked once";
  (2) 12 `lint.xml` issue IDs are unknown in current AGP - several shipped IDs are already stale/renamed.
  This is the strongest argument for actually running the harness on projects rather than only reviewing it.
- THIRD "unrun config = broken" case: the Konsist `BaseArchitectureTest.kt` did not even COMPILE against
  Konsist 0.17.3 (missing list-extension imports; `resideInPackage` not on `KoFileDeclaration`). Fixed +
  validated on lightship (now compiles, runs, and detects real violations). Pattern across lint.xml,
  detekt-2.x, and Konsist: every config/template that had never been executed harbored a real defect.
- Konsist is now validated on all 3 architecture shapes (package-based single-module, module-based native,
  module-based KMP). Two reusable insights: (1) the package-pattern template is module-AGNOSTIC - module-based
  projects only need module-root override values, not a new template; (2) on KMP, the test must live in a
  JVM source set (`jvmTest`) since Konsist is JVM-only, but `scopeFromProject()` still scans `commonMain`
  across modules (proven non-vacuous with a deliberate bogus-package probe). Konsist 0.17.3 ran on Gradle 9.5
  / Kotlin 2.3 without issue.

## 7. Coverage of project archetypes (7 projects)

| Archetype | Project(s) | detekt fit | Coverage | Formatting |
|---|---|---|---|---|
| Design system (Compose, no layers) | arcadia | 1.x (ran) | n/a | none |
| KMP/CMP, module-based | arctouch-coffee | 2.x (theirs) | none | detekt ktlint-wrapper |
| View/Fragments legacy SDK | LeapMobileSDK | (View) | Jacoco | none |
| Single-package MVVM (Compose) | lightship | 1.x | none | none |
| Feature-first package (Compose) | nuvu | 1.x | none | none (Turbine present) |
| Module-based native (Compose) | ToDoApp | 1.x (theirs, Gradle 9.5) | none | none |
| Module-based api/impl (Google ref) | nowinandroid | none (uses Spotless) | Jacoco | Spotless(ktlint) |
