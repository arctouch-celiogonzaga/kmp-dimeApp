# Agents

Dime is a personal finance tracker that ships today as a native iOS app (Swift). This repository moves its
logic to Kotlin Multiplatform (KMP), shared by the iOS app and a new native Android app built with Jetpack
Compose. The iOS app keeps its SwiftUI. Agents deliver scoped
ticket work from ticket to PR: read the ticket, implement against the architecture and the existing app,
test, open a PR, and self-review before human approval. Match what the app already does before introducing
new patterns.

<!-- This file belongs to the project. The harness installer creates it once and never overwrites it. -->

## Project context

- **Mode:** migration (converting a native app)
- **Source platforms:** iOS (Swift), in `app/`
- **Targets:** Android, iOS
- **iOS host:** `app/dime.xcodeproj` stays the iOS app permanently; it will embed the shared framework.
- **Architecture:** layered per feature (data, domain and model in `shared`; ViewModels and screens in
  `androidApp` under `ui.<feature>`), ported one vertical feature slice at a time. See
  `docs/migration/decisions/0014-feature-slices-and-presentation-architecture.md`.
- **Ticket tracker:** TODO(owner): not decided yet.
- **Design source:** none. The shipping iOS app is the spec for behavior and UI.

Module paths, source sets and test-stack values live in `.cursor/rules/project-config.mdc`.

## Layout

```
app/                       # native iOS app (Swift) and the permanent iOS host
  dime.xcodeproj           # schemes: dime, ExpenditureWidgetExtension
  dime/                    # app sources
  dimeTests/               # iOS unit tests
  BudgetIntent/, BudgetIntentUI/, ExpenditureWidget/   # app extensions
shared/                    # shared Kotlin (commonMain, androidMain, iosMain); framework name Shared
androidApp/                # native Android app (Jetpack Compose)
```

Module names come from owner decision 8 in `docs/migration/plan.md`; update this section and
`project-config.mdc` when the first KMP module is created.

### Migration mode
- The native app keeps shipping while code moves to shared modules. Never break the release build of the
  source app.
- Port behavior, not code: write down what a screen or module does before porting it, and check parity
  after.
- Keep the source app's structure readable until a module is fully ported; remove native code only after
  parity is confirmed and a human approves.

## Commands

- **iOS build:** `xcodebuild -project app/dime.xcodeproj -scheme dime -destination 'generic/platform=iOS Simulator' build`
- **iOS tests:** `xcodebuild test -project app/dime.xcodeproj -scheme dime -destination 'id=<simulator-udid>' CODE_SIGNING_ALLOWED=NO`
  (CI picks the newest iPhone simulator; see `.github/workflows/ios.yml`)
- **Shared tests (Android host and iOS simulator):** `./gradlew :shared:allTests`
  (needs JDK 17+; Android Studio's bundled JBR works as `JAVA_HOME`)
- **Android build:** `./gradlew :androidApp:assembleDebug`
- **Android unit tests (includes Konsist):** `./gradlew :androidApp:testDebugUnitTest`
- **Android instrumented tests (device or emulator):** `./gradlew :androidApp:connectedDebugAndroidTest`
- **Quality (ktlint, detekt, Android Lint, Kover):** `./gradlew qualityCheck`; `./gradlew ktlintFormat` fixes formatting
- **Generated resources:** `python3 scripts/convert-strings.py` and `python3 scripts/generate-colors.py`
  (CI: `.github/workflows/android.yml`)

## Harness catalog

Installed by the harness under `.cursor/`. Files listed in `.cursor/harness.json` are managed by the
installer and are overwritten on update: do not edit them by hand. `AGENTS.md`, `.cursor/mcp.json` and
`.cursor/rules/project-config.mdc` belong to the project.

### Rules (`.cursor/rules/`)

| Rule | Loads | Purpose |
|------|-------|---------|
| `project-config` | When relevant | Project modules, targets, source sets, test stack, source-app paths |
| `kmp-shared-code` | Files in `src/commonMain` | `commonMain` purity, `expect`/`actual`, injected dispatchers |
| `compose-performance` | When relevant | Compose stability, state reads, `remember`, lazy keys, modifiers |
| `kotlin-clean-code` | When relevant | Idiomatic Kotlin and semantic clean code |
| `architecture-konsist` | When relevant | Layer boundaries and naming, verified by Konsist |
| `testing-coverage` | When relevant | Coverage policy and shared KMP test-generator conventions |
| `kmp-migration` | When relevant | Migration ledger, status lifecycle, human gates, fixtures and port rules |

### Subagents (`.cursor/agents/`, all read-only)

| Subagent | Use for |
|----------|---------|
| `arch-guardian` | Layer boundaries, package placement, module dependencies |
| `kmp-compose-specialist` | Composables, UI state, `expect`/`actual`, `commonMain` code |
| `test-coverage-guardian` | Test quality, coverage gaps, regression tests |

When their findings conflict, resolve in this order: **arch-guardian, then test-coverage-guardian, then
code-review-agent, then kmp-compose-specialist** (correctness and structure before cosmetics).

### Skills (`.cursor/skills/`)

| Category | Skills |
|----------|--------|
| `quality/` | `install-quality-tooling`, `install-ktlint`, `install-detekt`, `install-android-lint`, `install-kover`, `install-konsist`, `fix-architecture-violation`, `code-review-agent` |
| `testing/` | `kmp-viewmodel-test-generator`, `kmp-repository-test-generator`, `kmp-api-test-generator`, `android-instrumented-test-generator`, `kmp-testing-strategy` |
| `debugging/` | `android-debug`, `android-log-debug`, `android-crash-analysis`, `android-device-runtime`, `firebase-crashlytics`, `android-change-report` |
| `ui/` | `android-a11y-patterns`, `kmp-sheets-keyboard`, `kmp-strings-localization` |
| `platform/` | `kmp-app-architecture`, `kmp-ios-build`, `kotlin-tooling-native-build-performance` |

Run `code-review-agent` before presenting any code change.

## MCP servers

Configured in `.cursor/mcp.json`. Secrets come from environment variables (`${env:NAME}`); never paste a
token into the file.

| Server | Use for | Needs |
|--------|---------|-------|
| **github** | Issues, PRs, reviews, file contents | `GITHUB_PAT` |
| **Atlassian** | Jira issues and acceptance criteria | OAuth on first use |
| **maestro** | Run and author Maestro UI flows | Maestro CLI installed |
| **firebase** | Crashlytics and Remote Config | `firebase login` (see `firebase-crashlytics` skill) |
| **kotlinlang** | Official Kotlin and KMP documentation | none |

Dime has no design files, so Figma is not configured. Production crashes for the iOS app go to Sentry (see
`SENTRY.md`), not Crashlytics.

## Local tools

| Tool | Use for | Needs |
|------|---------|-------|
| **Android CLI** | Read and drive a device or emulator (`android layout`, `android input`, `android screen capture`); install official Android skills (`android skills add <name> --agent=cursor`) | `android` 1.1+ on `PATH` |

Dime has no Android host yet, so the device commands apply once the Android app module exists.

## Git workflow

- **Branches:** `{initials}/{ticket-id}-{short-description}`, e.g. `cg/ABC-1234-sign-up`
- **PRs:** Open after acceptance criteria and tests pass; include the design source for UI work and what was
  not verified.
- **Merge:** Never self-merge. Human approval required.

## Guardrails

The ArcTouch governance rules (Rule-00 to Rule-13) apply as team rules in Cursor and are not repeated here.
If they are not active in your Cursor, follow at least this fallback list:

- Do not invent requirements, business rules or visual design; ask.
- Ask before adding dependencies, Gradle plugins or SDKs, or changing CI, signing or secrets.
- Do not weaken, skip or delete failing tests to get a green build.
- Do not commit secrets, keystores or credentials.
- Do not force-push shared branches or rewrite history without explicit approval.
- State what was and was not verified; never claim a check passed without running it.

KMP-specific:

- No Android or Apple framework imports in `commonMain`.
- Do not change the iOS host's signing, entitlements or bundle identifiers without approval.
- Keep shared-module API changes backward compatible with every host app in the same PR.

Dime-specific:

- The iOS app keeps shipping during the migration: the `dime` scheme must build and its tests must pass
  (`.github/workflows/ios.yml`) in every PR.
- Do not commit `.sentryclirc` or the Sentry upload token (see `SENTRY.md`).
