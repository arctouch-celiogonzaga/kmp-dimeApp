---
name: install-detekt
description: Install/wire detekt (code smells + Compose semantic rules) into a consuming Android/KMP project. Detects detekt 1.x vs 2.x, copies the matching harness config, wires the compose-rules plugin, and asks before changing build files. Use to add detekt or set up code-smell/Compose static analysis.
disable-model-invocation: false
---

# Install detekt (code smells + Compose semantic rules)

detekt owns code smells, complexity, and the **Compose semantic rules** (`compose-rules`). Master configs:
- `.cursor/skills/quality/install-detekt/assets/detekt-config.yml` - detekt **1.x** (`io.gitlab.arturbosch.detekt`).
- `.cursor/skills/quality/install-detekt/assets/detekt-config-2.x.yml` - detekt **2.x** (`dev.detekt`).

## Step 1 - Detect
- Is detekt already present? Which **major version** (1.x vs 2.x)? This picks the config file and plugin id.
- Existing config (`config/detekt/detekt.yml`)? If so, COMPARE/MERGE - do not blind-overwrite.
- Is `ktlint` folded into detekt (ktlint-wrapper)? If so, keep formatting on ONE engine only.

## Step 2 - Version freshness
If detekt is missing, choose the **latest stable detekt** whose bundled Kotlin parses the project's Kotlin
(two-axis: bundled-Kotlin + Gradle-plugin compat). Then pick the **compose-rules** version that matches the
detekt major: **0.4.x** for detekt 1.x, **0.5.6+** for detekt 2.x (strict - a mismatch fails config
validation). Sources: https://detekt.dev and https://mrmans0n.github.io/compose-rules/detekt/.

## Step 3 - Ask, then wire
After confirming with the user:
1. Copy the config matching the detekt major: `detekt-config.yml` (1.x) or `detekt-config-2.x.yml` (2.x) to
   the project (e.g. `config/detekt/detekt.yml`).
2. Wire the plugin + compose-rules:
```kotlin
// build.gradle.kts (module)
plugins { id("io.gitlab.arturbosch.detekt") version "<detekt-version>" }   // 2.x: id("dev.detekt")
dependencies { detektPlugins("io.nlopez.compose.rules:detekt:<compose-rules-version>") }
detekt { config.setFrom(files("config/detekt/detekt.yml")); buildUponDefaultConfig = true }
```
3. If compose-rules is NOT on the classpath, remove/comment the `Compose:` block or `config.validation`
   will fail on unknown keys.

## Step 4 - Verify
```bash
./gradlew detekt
```
Report the config file used (1.x vs 2.x), detekt + compose-rules versions wired (with sources), and any
merge decisions against a pre-existing config.
