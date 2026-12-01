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
      rules/   agents/   skills/{quality,testing,debugging,ui}/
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
| debugging | [`android-debug`](template/.cursor/skills/debugging/android-debug/SKILL.md) | Debugging entry point; routes to the skills below |
| debugging | `android-log-debug`, `android-crash-analysis`, `android-device-runtime`, `firebase-crashlytics`, `android-change-report` | Log-guided debugging, crash analysis, device primitive, Crashlytics, reviewer report |
| ui | [`android-a11y-patterns`](template/.cursor/skills/ui/android-a11y-patterns/SKILL.md) | Accessible Compose UI |
| migration | *(planned)* | `kmp-assess`, `kmp-new-project`, `spec-extract`, `characterize-behavior`, `port-module`, `port-screen`, `parity-check` |

Skill names do not include the category, so `/install-ktlint` works as before.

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
| **android-skills** | none | [npm](https://www.npmjs.com/package/android-skills-mcp) |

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

**Unresolved:** the debugging skills can drive a device through an `android-mcp` server that provides
`mobile_*` tools. No server for this is configured yet; check package name, maintenance and license before
adding one. Until then those skills fall back to `adb`.

## Maintaining the harness

- Edit files under `template/`, then run `harness/scripts/validate.sh`. It checks skill, rule and subagent
  frontmatter, relative links, stale paths, Cursor-only wording, ASCII text and US English spelling.
- Add an entry to `CHANGELOG.md` and bump the version for every change that projects should pick up.
- Rules must be `.mdc` files with `description` and `alwaysApply`; set `globs` only for auto-attached rules.
- Keep project-specific values out of harness-owned files. They belong in `project-config.mdc`.
- While you edit `template/`, Cursor also discovers `template/.cursor/skills/` as nested skills scoped to that
  folder, so skills can appear twice in this repo. This is harmless.
