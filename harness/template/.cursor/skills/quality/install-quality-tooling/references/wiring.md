# Quality Harness - Configuration Wiring

How a consuming Android / KMP-CMP project plugs in the master configs from this harness.

> **Division of labor (important):** **ktlint = formatting only**, **detekt = code smells + Compose
> semantic rules (compose-rules)**, **Android Lint = platform/perf/a11y/security**, **Konsist = architecture
> tests**. Do **not** enable the compose-rules ruleset on *both* ktlint and detekt - the same checks would
> run twice. In this harness they live in **detekt**.

## Master config files

Paths are relative to the repository root.

| File | Tool | Scope |
|---|---|---|
| `.cursor/skills/quality/install-ktlint/assets/.editorconfig` | ktlint | Formatting (official Kotlin style) |
| `.cursor/skills/quality/install-detekt/assets/detekt-config.yml` | detekt **1.x** (+ compose-rules) | Code smells, complexity, Compose semantic rules |
| `.cursor/skills/quality/install-detekt/assets/detekt-config-2.x.yml` | detekt **2.x** (`dev.detekt`) | Same policy in the detekt 2.x schema (validated on a real 2.x project) |
| `.cursor/skills/quality/install-android-lint/assets/lint.xml` | Android Lint | Performance, accessibility, security |
| `.cursor/skills/quality/install-konsist/assets/BaseArchitectureTest.kt` | Konsist | Architecture/layer tests |
| `.cursor/rules/testing-coverage.mdc` | Coverage (Kover / JaCoCo) | Test-coverage policy (signal, not goal) |

---

## 1. ktlint (formatting)

Copy `.editorconfig` to the **consuming project's repository root**. With a Gradle plugin:

```kotlin
// build.gradle.kts (root or module) - ktlint-gradle (JLLeitschuh)
plugins {
    id("org.jlleitschuh.gradle.ktlint") version "<version>" // verify current version
}
```

```bash
# CLI
ktlint --format         # or: ./gradlew ktlintFormat / ktlintCheck
```

Do **not** add `io.nlopez.compose.rules:ktlint` here (see division of labor above).

## 2. detekt (smells + Compose semantic rules)

```kotlin
// build.gradle.kts (module)
plugins {
    id("io.gitlab.arturbosch.detekt") version "<detekt-version>"
}

dependencies {
    // Compose semantic rules - REQUIRED for the `Compose:` block in detekt-config.yml
    detektPlugins("io.nlopez.compose.rules:detekt:<compose-rules-version>")
}

detekt {
    config.setFrom(files("path/to/detekt-config.yml")) // point at this harness file
    buildUponDefaultConfig = true
}
```

```bash
./gradlew detekt
# CLI with the compose-rules uber-jar:
detekt -p detekt-compose-<version>-all.jar -c detekt-config.yml
```

If the compose-rules plugin is **not** on the classpath, remove (or comment out) the `Compose:` block
in `detekt-config.yml`, otherwise `config.validation: true` will fail on unknown keys.

> **detekt 1.x vs 2.x:** use `detekt-config.yml` for detekt **1.x** (`io.gitlab.arturbosch.detekt`) and
> `detekt-config-2.x.yml` for detekt **2.x** (`dev.detekt`). The 2.x schema renames several keys
> (e.g. complexity `threshold` -> `allowedComplexity`/`allowedLines`; `UnusedPrivateMember` ->
> `UnusedPrivateFunction`) and drops `build > maxIssues` (use `ignoreFailures` + severities). The 2.x
> `Compose:` block needs compose-rules **0.5.6+**; the 1.x block needs compose-rules 0.4.x.

## 3. Android Lint (platform / perf / a11y / security)

```kotlin
// build.gradle.kts (Android module)
android {
    lint {
        lintConfig = file("path/to/lint.xml")
        abortOnError = true
        warningsAsErrors = false // Performance/Accessibility/Security are already error in lint.xml
    }
}
```

```bash
./gradlew :app:lint   # or: lint --config lint.xml
lint --list           # confirm issue IDs exist for your AGP version
```

> **KMP/CMP - Android Lint scope:** Android Lint is an Android-Gradle-Plugin tool, so it
> only runs on the **Android target/module**. It does not analyze `commonMain` or non-Android targets
> (iOS / JS / desktop). A KMP project **reuses this
> same `lint.xml`** in its Android module; for shared/common code, rely on detekt + ktlint (both
> cross-platform) and the Compose Multiplatform rules instead.

## 4. Konsist (architecture tests)

```kotlin
// build.gradle.kts (module with the test source set)
dependencies {
    testImplementation("com.lemonappdev:konsist:<version>")
}
```

Copy `BaseArchitectureTest.kt` into the project's test source set and extend it with the project's package
roots (see the KDoc in that file). The same package-pattern template works for single-package, feature-first,
and module-based projects - set the layer overrides to the module-root packages. On KMP, run the test in a
JVM source set (`jvmTest`); `Konsist.scopeFromProject()` still scans `commonMain` across all modules.

For a **design-system** module, use `DesignSystemArchitectureTest.kt` instead - it encodes the DS-specific
layering (`tokens` -> `theme` -> `components`) rather than Clean Architecture's domain/data/presentation.

## 5. Kover (test coverage)

Policy lives in `.cursor/rules/testing-coverage.mdc` (coverage is a **signal, not a goal**; moderate bounds;
excluding generated code; anti-gaming). Kover is configured via the `kover { }` Gradle DSL - there is no
standalone config file.

```kotlin
// build.gradle.kts (module) - Android or KMP
plugins {
    id("org.jetbrains.kotlinx.kover") version "<kover-version>" // detect from version catalog/build
}
```

> The `kover { }` DSL is **version-sensitive** (it changed across 0.7/0.8/0.9). The snippets below show the syntax for each version. Confirm the exact nesting against the docs for **your installed Kover version** (https://kotlin.github.io/kotlinx-kover/gradle-plugin/).

### Kover 0.8.x and 0.9.x DSL (Current)
```kotlin
kover {
    reports {
        // Exclude generated / DI / preview glue so the % reflects real logic.
        filters {
            excludes {
                classes(
                    "*.BuildConfig",
                    "*.databinding.*",
                    "*_Factory", "*_MembersInjector", "*_HiltModules*",
                    "hilt_aggregated_deps.*", "Dagger*",
                )
                // `annotatedBy` requires annotations with BINARY/RUNTIME retention.
                annotatedBy("androidx.compose.ui.tooling.preview.Preview", "dagger.Module")
            }
        }
        // One bound per rule, grouped by APPLICATION (default) - Kover has no "layer" concept.
        verify {
            rule {
                minBound(80) // line coverage %, default CoverageUnit.LINE / COVERED_PERCENTAGE
            }
        }
    }
}
```

### Kover 0.7.x DSL (Legacy)
```kotlin
koverMerged {
    enable()
    filters {
        classes {
            exclude(
                "*.BuildConfig",
                "*.databinding.*",
                "*_Factory", "*_MembersInjector", "*_HiltModules*",
                "hilt_aggregated_deps.*", "Dagger*",
            )
        }
        annotations {
            exclude("androidx.compose.ui.tooling.preview.Preview", "dagger.Module")
        }
    }
    verify {
        rule {
            minBound = 80
        }
    }
}
```

```bash
./gradlew koverHtmlReport        # human report  (Android variant: koverHtmlReportDebug)
./gradlew koverXmlReport         # machine report (CI)  (variant: koverXmlReportDebug)
./gradlew koverVerify            # enforce bounds - wire into `check`  (variant: koverVerifyDebug)
```

Notes:
- **Android variants:** Kover creates a report variant per build variant; the variant name is appended
  to the task (`koverVerifyDebug`). `koverVerify` (no suffix) is the *total* variant (all classes/tests).
- **KMP:** only JVM + `common` source sets are measured; iOS/native/JS targets are ignored.
- **Adoption:** on a legacy module, start **report-only** (or set the bound to the current measured value)
  and ratchet up. Do not block the build on day one.

## 6. CI-agnostic quality gate (`qualityCheck`)

CI tooling varies by project (GitHub Actions, Bitrise, Jenkins, ...), so the harness exposes a single Gradle
entry point any CI can call instead of locking to one platform. Wire the gates into one aggregate task:

```kotlin
// build.gradle.kts (root) - adjust task / module / variant names to your project
tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs all harness quality gates (ktlint, detekt, Android Lint, Kover)."
    dependsOn(
        "ktlintCheck",
        "detekt",
        ":app:lintDebug", // Android Lint runs on the Android module/variant
        "koverVerify",    // or koverVerifyDebug for an Android variant
    )
}
// The Konsist architecture test is an ordinary unit test, so `check` / `test` already runs it.
```

Then any CI just runs:

```bash
./gradlew qualityCheck
```

Wire `qualityCheck` (or the individual tasks) into `check` to gate every build. Opt-in templates - a
**reference** CI workflow, a pre-commit hook, and Danger - live in this skill's `assets/` folder (`ci/`, `hooks/`,
`danger/`); adapt them to whatever CI the project uses.

---

## Versioning policy & Missing Library Protocol (read this before pinning anything)

**This is a shared skills repo consumed by many projects over time, so it pins NO library versions.**
A version written here today is wrong tomorrow. Instead: **detect the version installed in the consuming
project, then verify the config/DSL against the docs for *that* version.**

### 1. Where to detect the installed version (in the consuming project)
- **Version catalog:** `gradle/libs.versions.toml`. This is the primary source of truth.
- **Build files:** `build.gradle(.kts)` `plugins {}` / `dependencies {}`.
- **Resolved:** `./gradlew buildEnvironment` (plugins) and `./gradlew :app:dependencies`.

### 2. Missing Library Protocol (Interactive & Graceful)
If a quality tool is not installed in the consuming project, follow this protocol:
1. **Proactive Installation Prompt:** Ask the user if they would like to install the missing library. If they agree, write the required dependency/plugin declarations to `libs.versions.toml` and `build.gradle.kts` automatically.
2. **Graceful Fallbacks (If Declined or Skipped):** if a quality tool is skipped, stop the quality action and provide the onboarding recipe rather than guessing.

### 3. Durable compatibility constraints (the relationships, not the numbers)
These hold regardless of version; look up the current numbers in the linked official matrices:

| Tool | Constraint to honor | Where to check current versions |
|---|---|---|
| ktlint | `.editorconfig` properties target the ktlint **1.x** schema; 2.x may differ. | https://github.com/ktlint/ktlint |
| detekt | `detekt-config.yml` targets the detekt **1.x** config schema; `detekt-config-2.x.yml` targets **2.x** (changed/removed keys). Match the file to your installed major version. | https://detekt.dev |
| compose-rules (detekt) | The compose-rules artifact version **must match your detekt version** (strict - a mismatch fails config validation): 0.4.x for detekt 1.x, 0.5.6+ for detekt 2.x. | https://mrmans0n.github.io/compose-rules/detekt/ (version matrix) |
| compose-rules (ktlint) | Not used here (ktlint = formatting only). If ever used, its version **must match your ktlint version**. | https://mrmans0n.github.io/compose-rules/ktlint/ (version matrix) |
| Konsist | `BaseArchitectureTest.kt` uses the public API (`assertArchitecture`, `Layer`, `withNameEndingWith`, `withPackage`, `resideInPackage`, `hasParentWithName`); confirm signatures for your version (validated on 0.17.3). | https://docs.konsist.lemonappdev.com |
| Android Lint | Issue IDs are tied to your **Android Gradle Plugin** version. | `lint --list` |
| Kover | `kover { }` DSL is version-sensitive (changed across 0.7/0.8/0.9). Confirm the nesting for your version. | https://kotlin.github.io/kotlinx-kover/gradle-plugin/ |

> Rule of thumb for anyone editing this harness: **never hardcode a library version into a skill, rule,
> or config.** Use `<version>` placeholders in snippets, cite the official docs, and describe the
> *constraint* (e.g. "compose-rules must match detekt") rather than a number.

---

## Adoption notes

Guidance for wiring this harness into a consuming project. Detect the project's actual setup and adapt to
it; do not assume a single pipeline.

### detekt: support BOTH the 1.x and 2.x tracks
- The 1.x-vs-2.x choice is a **team decision**, not dictated by the Gradle/Kotlin version: detekt 1.x and
  detekt 2.x both appear in practice, even on the same Gradle generation.
- This harness ships a **detekt 1.x** config (`detekt-config.yml`: `build > maxIssues`,
  `io.nlopez.compose.rules` `Compose:` block). For a **detekt 2.x** project use **`detekt-config-2.x.yml`**:
  a 2.x translation (incl. a `Compose:` block) validated end-to-end against a real detekt `2.0.0-alpha` build -
  it parses, validates, and produces findings. The 2.x `Compose:` block needs compose-rules **0.5.6+**
  (validated with 0.5.7); for detekt 1.x the `Compose:` block needs compose-rules 0.4.x instead.
- Version pairing is **two-axis**: the detekt version must satisfy both the bundled-Kotlin (parsing the
  project's Kotlin) and the Gradle-plugin compatibility (e.g. Kotlin 1.9.22 + Gradle 8.13 -> detekt 1.23.8).

### Formatting: three valid setups - detect, don't assume
- standalone **ktlint** (this harness default, via `.editorconfig`), **detekt ktlint-wrapper**, or
  **Spotless wrapping ktlint**. Detect which the project uses and align; don't force a second.
- Pin the **ktlint version to the project's Kotlin** (matrix: https://mrmans0n.github.io/compose-rules/ktlint/):
  a ktlint ahead of the project's Kotlin can fail to PARSE valid files (observed: ktlint 1.2.1 vs Kotlin 1.9.22).

### Coverage: Kover OR Jacoco
- The coverage policy (`.cursor/rules/testing-coverage.mdc`) is tool-agnostic. Projects commonly use Jacoco or
  none; do not assume Kover. Prefer the tool already present; do not introduce a second.

### Accessibility: View Lint a11y does NOT cover Compose
- `lint.xml`'s escalated a11y checks (`ContentDescription`, etc.) fire on View/XML code but are silent on
  Compose. For Compose a11y use semantics tests / screenshot-a11y (e.g. Roborazzi accessibility-check),
  not View Lint.

### Lint issue IDs are AGP-version-sensitive
- Several IDs are renamed/removed across AGP versions; an unknown ID yields `UnknownIssueId`. Also: never put
  the double-hyphen sequence inside `lint.xml` XML comments - it is invalid XML and crashes Android Lint on
  newer AGP (older AGP silently tolerated it). Verify IDs against the lint catalog for the installed AGP.

### When a project already has tooling: COMPARE / MERGE, don't replace
- Some projects already ship a `config/detekt/detekt.yml`. Compare the harness config against theirs and
  merge improvements; never blindly overwrite an existing, working setup.

### Misc
- **Multipreview previews:** detekt `ignoreAnnotated`/`ignoreAnnotatedFunctions` include the common
  multipreview annotations (`Preview`, `PreviewLightDark`, `PreviewScreenSizes`, `PreviewFontScale`,
  `PreviewDynamicColors`); add project-specific custom multipreviews as needed.
- **Design-system modules:** `MagicNumber` is noisy on token/color/dimension files; consider exempting
  token/theme packages or widening `ignoreNumbers` there.
- **No version catalog:** some projects declare plugin versions inline in `build.gradle.kts` (no
  `libs.versions.toml`); detect versions from the build files directly in that case.
