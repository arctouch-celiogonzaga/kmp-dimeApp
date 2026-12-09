---
name: install-ktlint
description: Install/wire ktlint (formatting only) into a consuming Android/KMP project using the harness master .editorconfig. Detects the project's Kotlin version and existing formatting setup, asks before changing build files, and pins ktlint to the project's Kotlin. Use to add ktlint or set up Kotlin formatting.
disable-model-invocation: false
---

# Install ktlint (formatting)

Wires ktlint as the **formatting** engine. ktlint owns formatting only; Compose semantic rules live in
detekt (see `install-detekt`). Master config: `.cursor/skills/quality/install-ktlint/assets/.editorconfig`.

## Step 1 - Detect
- Existing formatting setup: standalone **ktlint-gradle**, **Spotless** (wrapping ktlint), or the
  **detekt ktlint-wrapper**. If one already exists, COMPARE/MERGE - do not add a second engine.
- The project's **Kotlin version** (from `gradle/libs.versions.toml` or build files).

## Step 2 - Version freshness
If ktlint is missing, choose the **latest stable ktlint that matches the project's Kotlin** (a ktlint ahead
of the project's Kotlin can fail to PARSE valid files - observed: ktlint 1.2.1 vs Kotlin 1.9.22). Verify the
pairing against the matrix: https://mrmans0n.github.io/compose-rules/ktlint/ - do not pin a number from this
harness.

## Step 3 - Ask, then wire
After confirming with the user:
1. Copy `.cursor/skills/quality/install-ktlint/assets/.editorconfig` to the **consuming project's repository root** (merge with an
   existing root `.editorconfig` if present - keep project-specific keys).
2. Add the Gradle plugin (plugin version is independent of the ktlint engine version) and set the ktlint engine version explicitly:

    // build.gradle.kts (root or module)
    plugins {
        id("org.jlleitschuh.gradle.ktlint") version "<plugin-version>"
    }
    ktlint {
        version.set("<ktlint-version>")
    }
3. Do **not** add `io.nlopez.compose.rules:ktlint` (that ruleset belongs to detekt here).

## Step 4 - Verify
```bash
./gradlew ktlintCheck      # or: ktlint --format / ./gradlew ktlintFormat
```
Report the `.editorconfig` location, plugin/version wired, and any merge decisions. The `.editorconfig`
targets the ktlint **1.x** property schema - confirm against your installed ktlint if on 2.x.
