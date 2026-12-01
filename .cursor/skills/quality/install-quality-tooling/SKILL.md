---
name: install-quality-tooling
description: Interactive installer that scaffolds the quality harness (ktlint, detekt, Android Lint, Kover, Konsist) into a consuming Android / KMP project. Detects the project, asks what to install, wires each tool via its sub-skill, and offers the CI/pre-commit/Danger templates. Use when a user asks to "install the quality harness", "set up code quality", or to add any of these tools.
disable-model-invocation: false
---

# Install Quality Tooling

Umbrella installer for the harness. It orchestrates the per-tool sub-skills and never pins versions -
it detects what the consuming project already uses and adapts.

## When to run
- "Install the quality harness" / "set up code quality / linting / coverage / architecture tests".
- To add a single tool, the per-tool sub-skill can also be invoked directly (`install-ktlint`,
  `install-detekt`, `install-android-lint`, `install-kover`, `install-konsist`).

## Per-tool sub-skills (the building blocks)
- `install-ktlint` - formatting (`.editorconfig`).
- `install-detekt` - code smells + Compose semantic rules.
- `install-android-lint` - Android performance / a11y / security (Android target only).
- `install-kover` - test-coverage policy/bounds.
- `install-konsist` - architecture tests.

## Step 0 - Detect the project (mandatory, before writing anything)
1. **Build system:** confirm Gradle; find `gradle/libs.versions.toml` (the primary source of truth for
   versions), root and module `build.gradle(.kts)`, and `settings.gradle(.kts)`.
2. **Versions:** detect the installed **Kotlin** and **AGP** versions (catalog or build files). These gate
   tool versions (e.g. ktlint must match the project's Kotlin; compose-rules must match detekt).
3. **Module/architecture shape:** single-module vs multi-module; package layout; whether it is an Android
   app, a library, KMP/CMP, or a **design system** (affects Konsist - see `install-konsist`).
4. **Existing tooling:** is detekt / ktlint / Spotless / Kover / JaCoCo / Konsist already present? If so,
   plan to **COMPARE / MERGE**, never blind-overwrite (see [`references/wiring.md`](references/wiring.md) adoption notes).

## Step 1 - Ask what to install
Present the detected state and a menu: **install all** applicable tools, or **pick** a subset. For a
non-Android (pure KMP) target, skip Android Lint. For a design-system module, Konsist uses the DS layering.

## Step 2 - Run each chosen tool's sub-skill (interactive, one at a time)
For each selected tool, follow its sub-skill. Every sub-skill shares this shape:
1. **Detect** the version already installed (if any).
2. **Version freshness:** if not installed, look up the **latest stable version compatible with the
   project's Kotlin/AGP** (Maven Central / the tool's official version matrix) - do not copy a stale number
   from this harness. Cite the source.
3. **Ask before writing** (Missing Library Protocol): confirm with the user before adding a
   dependency/plugin or writing a config. If declined, stop that tool and leave an onboarding note.
4. **Copy the master config to its wired location** (NOT a second copy of the harness config - see below) and
   **wire Gradle** (`libs.versions.toml` entry + plugin + task).
5. **Confirm** the file(s) written and the task wired; move to the next tool.

## Step 3 - Offer CI / pre-commit / Danger (optional)
After the tools are wired, offer to:
- add the **`qualityCheck`** aggregate task and the **pre-commit** hook, and
- drop the **reference CI workflow** and **Danger** templates
(templates in `assets/ci/`, `assets/hooks/` and `assets/danger/`; this is opt-in and CI-agnostic).

## Step 4 - Verify and report
Run the checks that were wired and report results:
    ./gradlew ktlintCheck detekt :<android-module>:lint koverVerify    # whichever were installed
    ./gradlew :<module>:test --tests "*ArchitectureTest*"             # if Konsist was installed
Summarize: files written, tasks wired, versions detected/used (with sources), what was skipped, and any
follow-up the user must do.

## Anti-duplication (important)
This harness is the **source** of the configs. When installing into a consuming project, copy each config
to the location its tool reads (root `.editorconfig`, `config/detekt/detekt.yml`, the module test source set,
etc.) and **do not** point the build at the copies under `.cursor/skills/` - otherwise the project ends up
with the config twice. The `.cursor/` rules and skills are the AI context; the wired configs are what the build uses.

## Guardrails
- Pin **no** versions in the harness; detect and verify against the installed versions (see the versioning
  policy in [`references/wiring.md`](references/wiring.md)).
- Never overwrite an existing, working config - COMPARE / MERGE and surface differences.
- Do not modify build files silently; confirm each change with the user first.
