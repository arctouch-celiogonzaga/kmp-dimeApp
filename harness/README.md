# KMP Harness

Cursor rules, skills and subagents for Kotlin Multiplatform (KMP) and Compose Multiplatform (CMP) projects.
It supports two jobs:

- **Greenfield:** creating a new KMP+CMP app.
- **Migration:** converting a native iOS or Android app to KMP+CMP.

The harness is Cursor-only and written in US English. See [CHANGELOG.md](CHANGELOG.md) for the current
version.

## Layout

```
harness/                 # maintainer side, not installed
  README.md              # this file
  CHANGELOG.md           # version history; install.sh reads the version from it
  install.sh             # installs template/ into a project root
  scripts/validate.sh    # checks the template before a release
  docs/adoption-log.md   # historical log from the android-skills era
  template/              # the payload; mirrors a project root
    AGENTS.md
    .cursor/
      mcp.json
      rules/   agents/   skills/{quality,testing,debugging,ui,platform}/
```

## Install or update

From the harness checkout, point the installer at the project root:

```bash
harness/install.sh /path/to/project            # install or update
harness/install.sh --check /path/to/project    # report drift, write nothing (exit 1 on drift)
harness/install.sh --prune /path/to/project    # update and delete files the harness no longer ships
```

The installer treats files in two groups:

| Group | Files | On install | On update |
|-------|-------|------------|-----------|
| Harness-owned | everything else under `template/` | copied | overwritten |
| Project-owned | `AGENTS.md`, `.cursor/mcp.json`, `.cursor/rules/project-config.mdc` | created | never touched |

It writes `.cursor/harness.json` with the version and the list of harness-owned files. Do not hand-edit
harness-owned files in a project; change them here and reinstall. Files a newer version stops shipping are
reported as stale and only deleted with `--prune`.

After the first install, fill in the placeholders in the three project-owned files, then set the environment
variables that `.cursor/mcp.json` reads and reload MCP servers in Cursor.

> The `arctouch-harness` CLI in [arctouch/harness-templates](https://github.com/arctouch/harness-templates)
> covers other stacks with an `init` command. It has no update, drift check or prune, so this harness ships
> its own script. Adding a `kmp` stack to that CLI is a possible follow-up.

## Catalog

### Rules (`.cursor/rules/`)

| Rule | Loads | Purpose |
|------|-------|---------|
| [`project-config`](template/.cursor/rules/project-config.mdc) | When relevant | Project-owned: modules, targets, source sets, test stack, source-app paths |
| [`kmp-shared-code`](template/.cursor/rules/kmp-shared-code.mdc) | Files in `src/commonMain` | `commonMain` purity, `expect`/`actual`, injected dispatchers |
| [`compose-performance`](template/.cursor/rules/compose-performance.mdc) | When relevant | Compose and CMP stability, state reads, `remember`, lazy keys, modifiers |
| [`kotlin-clean-code`](template/.cursor/rules/kotlin-clean-code.mdc) | When relevant | Idiomatic Kotlin and semantic clean code |
| [`architecture-konsist`](template/.cursor/rules/architecture-konsist.mdc) | When relevant | Layer boundaries and naming, verified by Konsist |
| [`testing-coverage`](template/.cursor/rules/testing-coverage.mdc) | When relevant | Coverage policy and shared KMP test-generator conventions |
| [`kmp-migration`](template/.cursor/rules/kmp-migration.mdc) | When relevant | Migration mode: ledger, status lifecycle, human gates, fixtures, port rules |

### Subagents (`.cursor/agents/`, all `readonly: true`)

| Subagent | Use for |
|----------|---------|
| [`arch-guardian`](template/.cursor/agents/arch-guardian.md) | Layer boundaries, package placement, module dependencies |
| [`kmp-compose-specialist`](template/.cursor/agents/kmp-compose-specialist.md) | Composables, UI state, `expect`/`actual`, `commonMain` code |
| [`test-coverage-guardian`](template/.cursor/agents/test-coverage-guardian.md) | Test quality, coverage gaps, regression tests |

### Skills (`.cursor/skills/`)

| Category | Skill | Purpose |
|----------|-------|---------|
| quality | [`install-quality-tooling`](template/.cursor/skills/quality/install-quality-tooling/SKILL.md) | Umbrella installer for ktlint, detekt, Android Lint, Kover, Konsist, plus CI, pre-commit and Danger templates |
| quality | `install-ktlint`, `install-detekt`, `install-android-lint`, `install-kover`, `install-konsist` | Per-tool installers; each ships its master config in `assets/` |
| quality | [`fix-architecture-violation`](template/.cursor/skills/quality/fix-architecture-violation/SKILL.md) | React to a failing quality gate (detekt, Lint, Konsist, Kover) |
| quality | [`code-review-agent`](template/.cursor/skills/quality/code-review-agent/SKILL.md) | Self-review checklist before delivering any change |
| testing | `kmp-viewmodel-test-generator`, `kmp-repository-test-generator`, `kmp-api-test-generator` | Unit tests for shared code in `commonTest`/`jvmTest` |
| testing | [`android-instrumented-test-generator`](template/.cursor/skills/testing/android-instrumented-test-generator/SKILL.md) | `androidTest` tests: Compose UI, Espresso, accumulation guards |
| testing | [`kmp-testing-strategy`](template/.cursor/skills/testing/kmp-testing-strategy/SKILL.md) | JVM and Kotlin/Native test parity, no commas in test names, virtual time (third-party) |
| debugging | [`android-debug`](template/.cursor/skills/debugging/android-debug/SKILL.md) | Debugging entry point; routes to the skills below |
| debugging | `android-log-debug`, `android-crash-analysis`, `android-device-runtime`, `firebase-crashlytics`, `android-change-report` | Log-guided debugging, crash analysis, device primitive, Crashlytics, reviewer report |
| ui | [`android-a11y-patterns`](template/.cursor/skills/ui/android-a11y-patterns/SKILL.md) | Accessible Compose UI |
| ui | [`kmp-sheets-keyboard`](template/.cursor/skills/ui/kmp-sheets-keyboard/SKILL.md) | Sheets, IME insets, focus and back handling on iOS and Android (third-party) |
| ui | [`kmp-strings-localization`](template/.cursor/skills/ui/kmp-strings-localization/SKILL.md) | Compose resources, plurals, locale-aware dates, numbers and currency (third-party) |
| platform | [`kmp-app-architecture`](template/.cursor/skills/platform/kmp-app-architecture/SKILL.md) | Composition roots, `expect`/`actual` vs interface vs Swift bridge, state after suspension, deep links (third-party) |
| platform | [`kmp-ios-build`](template/.cursor/skills/platform/kmp-ios-build/SKILL.md) | iOS host: Swift bridges, iOS test linking, CI heap, App Store host config (third-party) |
| platform | [`kotlin-tooling-native-build-performance`](template/.cursor/skills/platform/kotlin-tooling-native-build-performance/SKILL.md) | Slow Kotlin/Native compile and link: measure, then fix in a safe order (JetBrains) |
| migration | *(planned)* | `kmp-assess`, `kmp-new-project`, `spec-extract`, `characterize-behavior`, `port-module`, `port-screen`, `parity-check` |

Skill names do not include the category, so `/install-ktlint` works as before.

## Local tools

Command-line tools the skills call through the shell. They are not MCP servers and have no entry in
`mcp.json`.

| Tool | Used by | Install |
|------|---------|---------|
| **Android CLI** 1.1+ | `android-device-runtime` Level 2 (`layout`, `input`, `screen capture`); official Android skills on demand | [Android CLI](https://developer.android.com/tools/agents/android-cli), then `android update` |

- Official Android skills are installed on demand, not vendored: `android skills add <name> --agent=cursor`
  writes `~/.cursor/skills/<name>/`. With `--project=<root>` it writes `<root>/.cursor/skills/<name>/`,
  which `harness.json` does not track; commit such a folder only on purpose. Do not use `--all`.
- `android skills add android-cli --agent=cursor` installs Google's skill for the CLI itself.
- The CLI collects usage data (command and flag names, not values). Opt out with `--no-metrics`, or add
  that flag to `~/.androidrc` to apply it to every call.

## MCP servers

The template `mcp.json` ships these servers. Secrets use `${env:NAME}` so the file can be committed
([Cursor MCP docs](https://cursor.com/docs/context/mcp)).

| Server | Needs | Docs |
|--------|-------|------|
| **github** | `GITHUB_PAT` | [GitHub MCP server](https://docs.github.com/en/copilot/how-tos/context/model-context-protocol/using-the-github-mcp-server) |
| **Atlassian** | OAuth on first use | [Atlassian remote MCP](https://www.atlassian.com/platform/remote-mcp-server) |
| **Framelink MCP for Figma** | `FIGMA_API_KEY` | [npm](https://www.npmjs.com/package/figma-developer-mcp) |
| **maestro** | Maestro CLI installed | [Maestro](https://docs.maestro.dev/) |
| **firebase** | `firebase login`; `--only crashlytics,remoteconfig` | [Firebase MCP](https://firebase.google.com/docs/cli/mcp-server) |
| **kotlinlang** | none | [Kotlin documentation MCP](https://github.com/Kotlin/kotlin-agent-skills#readme), `https://mcp.kotlinlang.org/mcp` |

Remove servers the project does not use. Optional servers to add by hand:

```json
"slack": {
  "command": "npx",
  "args": ["-y", "@modelcontextprotocol/server-slack"],
  "env": {
    "SLACK_BOT_TOKEN": "${env:SLACK_BOT_TOKEN}",
    "SLACK_TEAM_ID": "${env:SLACK_TEAM_ID}"
  }
},
"notion": {
  "url": "https://mcp.notion.com/mcp"
}
```

## Third-party skills

These skills are vendored and modified to pass `validate.sh` (ASCII, US spelling, links to skills the
harness does not ship replaced with official docs or removed). Each folder keeps the upstream `LICENSE`, and
each `SKILL.md` opens with a provenance line naming the source commit and every change of substance. Where
a community rule disagreed with official Kotlin docs, the rule was edited to match the docs.

| Skill | Source | Commit | License |
|-------|--------|--------|---------|
| `kotlin-tooling-native-build-performance` | [Kotlin/kotlin-agent-skills](https://github.com/Kotlin/kotlin-agent-skills) (JetBrains, official) | `087f5689c1934135ed58718cdf524525e452b7e9` | Apache-2.0 |
| `kmp-app-architecture`, `kmp-ios-build`, `kmp-testing-strategy`, `kmp-sheets-keyboard`, `kmp-strings-localization` | [filippkowalski/kmp-skills-by-filip](https://github.com/filippkowalski/kmp-skills-by-filip) (community) | `13211c14104ef03a25cbce0edd56f3b6ff21c2df` | MIT |

Not vendored: Google's [android/skills](https://github.com/android/skills). The skills install them on
demand with the Android CLI (see [Local tools](#local-tools)), for example `jetpack-compose-performance`,
`edge-to-edge`, `navigation-event` and `android-profiler`. `android skills add` overwrites local edits, so a
modified copy in the template would drift.

To update a vendored skill, copy the new upstream file over it, reapply the changes listed in its provenance
line, update the commit, and run `validate.sh`.

## Maintaining the harness

- Edit files under `template/`, then run `harness/scripts/validate.sh`. It checks skill, rule and subagent
  frontmatter, relative links, stale paths, Cursor-only wording, ASCII text and US English spelling.
- Add an entry to `CHANGELOG.md` and bump the version for every change that projects should pick up.
- Rules must be `.mdc` files with `description` and `alwaysApply`; set `globs` only for auto-attached rules.
- Keep project-specific values out of harness-owned files. They belong in `project-config.mdc`.
- While you edit `template/`, Cursor also discovers `template/.cursor/skills/` as nested skills scoped to that
  folder, so skills can appear twice in this repo. This is harmless.
