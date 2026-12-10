# Changelog

All notable changes to the KMP harness. Versions follow [Semantic Versioning](https://semver.org/).
`install.sh` reads the version from the first release heading below.

## [0.4.0] - 2026-12-10

The Android CLI becomes the local tool for device work and for official Android skills. Nothing from
`android/skills` is vendored.

### Added
- "Local tools" section in the README and the template `AGENTS.md`: Android CLI 1.1 or later, on-demand
  skills with `android skills add <name> --agent=cursor`, and the usage-data opt-out.
- `validate.sh` flags `android-skills`, `android-mcp`, `mobile_*` and `perfetto-trace-analysis` as stale.

### Changed
- `android-device-runtime`: Level 2 is `adb` plus the Android CLI (`android layout`, `android input`,
  `android screen capture`); the device gate checks for the CLI and asks before starting an emulator.
- `android-debug`, `android-log-debug` and `android-crash-analysis` defer to those levels; local crashes
  come from the `adb` crash buffer.
- The performance branch uses Google's `android-profiler` skill; `perfetto-trace-analysis` is no longer in
  the official catalog.
- `compose-performance.mdc` and `kmp-sheets-keyboard` point at official skills through the Android CLI.

### Removed
- The `android-skills` MCP server from the template `mcp.json` (community package with a May 2026
  snapshot of the skills).
- Every `android-mcp` and `mobile_*` reference; that server was never configured.

## [0.3.0] - 2026-12-07

First step of the migration toolkit: the rule the migration skills will follow.

### Added
- `kmp-migration.mdc` (agent-requested): migration ledger format, status lifecycle
  (`todo` to `removed`) with done criteria, human gates, shared fixture conventions, decision records and
  port rules.
- `project-config.mdc` seed: `migration_ledger`, `specs_dir`, `fixtures_dir` and `decisions_dir` keys.

## [0.2.0] - 2026-12-07

Adds KMP and CMP skills from JetBrains and the community, and aligns Compose stability guidance with
Google's strong skipping docs.

### Added
- `platform/` skill category.
- `kotlin-tooling-native-build-performance` (JetBrains, Apache-2.0) with its references and read-only audit
  script.
- `kmp-app-architecture`, `kmp-ios-build`, `kmp-testing-strategy`, `kmp-sheets-keyboard` and
  `kmp-strings-localization` (Filip Kowalski, MIT), adapted to the harness; two claims corrected to match
  official Kotlin docs (SwiftPM import status, `b+` script resource folders).
- `kotlinlang` documentation MCP server in the template `mcp.json`.
- Third-party skills section in the README with sources, commits and licenses.

### Changed
- Compose stability guidance follows strong skipping: plain `List` parameters are fine, `ImmutableList` is
  no longer recommended, and `@Immutable`/`@Stable` are reserved for small, flat, collection-free models the
  compiler cannot infer. Updated in `compose-performance.mdc`, `kmp-compose-specialist`, `code-review-agent`,
  `fix-architecture-violation` and the detekt 1.x config comment.
- `kmp-shared-code.mdc`: prefer `expect` functions over `expect class` (Beta); points to
  `kmp-app-architecture`.
- `testing-coverage.mdc`: no commas in backtick test names (Kotlin/Native), marked Medium confidence;
  points to `kmp-testing-strategy`.
- The dependency audit, missing-library protocol, configuration loading and crash protocol copied in
  `kmp-api-test-generator`, `kmp-repository-test-generator` and `kmp-viewmodel-test-generator` moved to
  `skills/testing/references/kmp-test-generator-setup.md`. The skills' duplicate source-set placement
  sections were removed (the rule has them), and their quality checklists were cut to a short final pass.
  `kmp-repository-test-generator` now offers to create a missing `common_tests_dir` like the other two.

## [0.1.0] - 2026-12-01

First release as a single Cursor-only template for Kotlin Multiplatform and Compose Multiplatform projects.

### Added
- `template/` payload installed into a project root by `install.sh`, with `--check` and `--prune`, and a
  `.cursor/harness.json` manifest of managed files.
- `scripts/validate.sh` for frontmatter, links, stale paths, Cursor-only wording, ASCII and US English.
- Rules `kmp-shared-code.mdc` (auto-attached to `src/commonMain`) and the project-owned
  `project-config.mdc` seed.
- Read-only subagents `arch-guardian`, `kmp-compose-specialist` and `test-coverage-guardian`.
- `firebase-crashlytics/references/setup.md`.

### Changed
- Rules moved to `.cursor/rules/*.mdc` with Cursor frontmatter; agent-requested rules no longer set
  `globs: []`.
- Skills grouped under `quality/`, `testing/`, `debugging/` and `ui/`; skill names are unchanged.
- Tool configs and templates moved into the `assets/` folder of the skill that installs them; the old config
  README became `install-quality-tooling/references/wiring.md`.
- `compose-performance.mdc` now covers Android and Compose Multiplatform in one rule.
- Shared KMP test-generator conventions moved into `testing-coverage.mdc`; project values moved into
  `project-config.mdc`, including the instrumented-test generator's settings.
- `mcp.json` reads secrets from `${env:NAME}`; Slack and Notion became optional snippets in the README.
- All text converted to ASCII.

### Removed
- The nested `android-skills` clone (history remains at its origin), the old `.agents/`, `config/` and
  `templates/` folders, and the Android-only README and AGENTS.md.
- `ai-add-tool` (the harness is Cursor-only).
- `android-viewmodel-test-generator`, `android-repository-test-generator`, `android-api-test-generator` and
  their config; the KMP generators replace them.
- The Code Style Guard and Clean Code Refactorer personas, folded into `code-review-agent`.
