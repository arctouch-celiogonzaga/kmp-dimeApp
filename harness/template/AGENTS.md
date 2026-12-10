# Agents

Kotlin Multiplatform (KMP) and Compose Multiplatform (CMP) project. Agents deliver scoped ticket work from
ticket to PR: read the ticket, implement against the architecture and design sources, test, open a PR, and
self-review before human approval. Match what the app already does before introducing new patterns.

<!-- This file belongs to the project. The harness installer creates it once and never overwrites it.
     Fill every {{PLACEHOLDER}} and delete the mode section that does not apply. -->

## Project context

- **Mode:** {{MODE}} <!-- greenfield (new KMP+CMP app) | migration (converting a native app) -->
- **Source platforms:** {{SOURCE_PLATFORMS}} <!-- none | iOS (Swift) | Android (Kotlin) | both -->
- **Targets:** {{TARGETS}} <!-- e.g. Android, iOS -->
- **Architecture:** {{ARCHITECTURE}} <!-- e.g. MVVM with shared ViewModels in commonMain -->
- **Ticket tracker:** {{TICKET_TRACKER}} <!-- e.g. Jira via the Atlassian MCP -->
- **Design source:** {{DESIGN_SOURCE}} <!-- e.g. Figma via Framelink, or "none: existing app is the spec" -->

Module paths, source sets and test-stack values live in `.cursor/rules/project-config.mdc`.

## Layout

```
{{SHARED_MODULE_DIR}}/     # shared Kotlin: domain, data, ViewModels (commonMain, androidMain, iosMain)
{{COMPOSE_APP_DIR}}/       # shared Compose Multiplatform UI
{{ANDROID_HOST_DIR}}/      # Android host app
{{IOS_HOST_DIR}}/          # iOS host app (Xcode project that embeds the shared framework)
```

### Greenfield mode
- Start from the KMP wizard layout above; keep platform code in host apps and `androidMain`/`iosMain` thin.
- Put new logic and UI in shared code unless a platform API forces otherwise (see `kmp-shared-code.mdc`).

### Migration mode
- The native app keeps shipping while code moves to shared modules. Never break the release build of the
  source app.
- Port behavior, not code: write down what a screen or module does before porting it, and check parity
  after.
- Keep the source app's structure readable until a module is fully ported; remove native code only after
  parity is confirmed and a human approves.

## Commands

<!-- Replace with this repo's real module names, schemes and destinations. -->

- **Shared tests:** `./gradlew :{{SHARED_MODULE}}:allTests`
- **Android build:** `./gradlew :{{ANDROID_APP_MODULE}}:assembleDebug`
- **Android unit tests:** `./gradlew :{{ANDROID_APP_MODULE}}:testDebugUnitTest`
- **Android instrumented tests:** `./gradlew :{{ANDROID_APP_MODULE}}:connectedDebugAndroidTest`
- **iOS build:** `xcodebuild -project {{IOS_XCODEPROJ}} -scheme {{IOS_SCHEME}} -destination '{{IOS_DESTINATION}}' build`
- **iOS tests:** `xcodebuild -project {{IOS_XCODEPROJ}} -scheme {{IOS_SCHEME}} -destination '{{IOS_DESTINATION}}' test`
- **Quality:** `./gradlew ktlintCheck detekt koverVerify` (whichever are installed; see `install-quality-tooling`)

## Harness catalog

Installed by the harness under `.cursor/`. Files listed in `.cursor/harness.json` are managed by the
installer and are overwritten on update: do not edit them by hand. `AGENTS.md`, `.cursor/mcp.json` and
`.cursor/rules/project-config.mdc` belong to the project.

### Rules (`.cursor/rules/`)

| Rule | Loads | Purpose |
|------|-------|---------|
| `project-config` | When relevant | Project modules, targets, source sets, test stack, source-app paths |
| `kmp-shared-code` | Files in `src/commonMain` | `commonMain` purity, `expect`/`actual`, injected dispatchers |
| `compose-performance` | When relevant | Compose and CMP stability, state reads, `remember`, lazy keys, modifiers |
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
| **Framelink MCP for Figma** | Figma frames and components | `FIGMA_API_KEY` |
| **maestro** | Run and author Maestro UI flows | Maestro CLI installed |
| **firebase** | Crashlytics and Remote Config | `firebase login` (see `firebase-crashlytics` skill) |
| **kotlinlang** | Official Kotlin and KMP documentation | none |

## Local tools

| Tool | Use for | Needs |
|------|---------|-------|
| **Android CLI** | Read and drive a device or emulator (`android layout`, `android input`, `android screen capture`); install official Android skills (`android skills add <name> --agent=cursor`) | `android` 1.1+ on `PATH` |

## Git workflow

- **Branches:** `{{BRANCH_PATTERN}}` <!-- e.g. {initials}/{ticket-id}-{short-description} -->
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
