# Changelog

All notable changes to the KMP harness. Versions follow [Semantic Versioning](https://semver.org/).
`install.sh` reads the version from the first release heading below.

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
