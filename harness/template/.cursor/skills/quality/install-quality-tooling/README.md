# Quality Tooling Installer - skill family

Interactive skills that scaffold the quality harness into a **consuming** Android / KMP project. One
umbrella skill orchestrates five per-tool sub-skills; each sub-skill can also be run on its own.

## How to invoke
- **Everything:** "install the quality harness" / "set up code quality" -> runs `install-quality-tooling`.
- **One tool:** "install ktlint" / "add detekt" / etc. -> runs that sub-skill directly.

## The skills

| Skill | Installs | Tool's job | Config / source | Scope |
|---|---|---|---|---|
| `install-quality-tooling` | (umbrella) | Detect project -> menu -> wire each chosen tool -> offer CI/pre-commit/Danger -> verify | orchestrates the sub-skills | Android + KMP |
| `install-ktlint` | **ktlint** | Kotlin **formatting** (code style: indentation, imports, line length, official Kotlin style) | `.cursor/skills/quality/install-ktlint/assets/.editorconfig` | Android + KMP |
| `install-detekt` | **detekt** | **Code smells / complexity** + Compose **semantic** rules (compose-rules) | `.cursor/skills/quality/install-detekt/assets/detekt-config.yml` (1.x) / `detekt-config-2.x.yml` (2.x) | Android + KMP |
| `install-android-lint` | **Android Lint** | **Android-platform** checks: performance, accessibility, security, resources, manifest, API levels | `.cursor/skills/quality/install-android-lint/assets/lint.xml` | Android target only |
| `install-kover` | **Kover** (or JaCoCo) | **Test-coverage** policy/bounds (80% target; exclusions; anti-gaming) | `.cursor/rules/testing-coverage.mdc` + DSL in `.cursor/skills/quality/install-quality-tooling/references/wiring.md` | JVM + `common` source sets |
| `install-konsist` | **Konsist** | **Architecture tests** (layer boundaries, naming) | `.cursor/skills/quality/install-konsist/assets/BaseArchitectureTest.kt` / `DesignSystemArchitectureTest.kt` | Android + KMP (`jvmTest`) |

> `install-ktlint`, `install-detekt`, and `install-android-lint` are three **different** tools, despite the
> shared word "lint": ktlint = Kotlin formatting; detekt = code smells + Compose semantics; Android Lint =
> Android-platform checks. They are complementary and do not overlap.

## What every sub-skill does (shared behavior)
1. **Detect** the version already installed (if any) and any existing setup.
2. **Version freshness:** if missing, pick the latest stable version **compatible with the project's
   Kotlin/AGP** (Maven Central / the tool's official matrix) - never copy a stale number from this harness.
3. **Ask before writing** (Missing Library Protocol): confirm before adding a dependency/plugin or a config.
4. **COMPARE / MERGE:** never blind-overwrite an existing, working config.
5. **Copy to the wired location** in the consumer (root `.editorconfig`, `config/detekt/...`, the test
   source set, etc.) - **not** a reference to the copy under `.cursor/skills/` (no duplication).
6. **Verify** by running the tool's task and report what was written, the versions used, and what was skipped.

## After installing
The umbrella offers to wire the CI-agnostic **`qualityCheck`** aggregate task plus the pre-commit hook and
Danger templates (see [`references/wiring.md`](references/wiring.md) and [`assets/`](assets/)). All opt-in.
