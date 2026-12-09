---
name: install-kover
description: Install/wire test coverage (Kover) into a consuming Android/KMP project per the harness coverage policy (80% across layers, exclusions, anti-gaming). Prefers an existing coverage tool (Kover or JaCoCo) over introducing a second. Use to set up coverage verification.
disable-model-invocation: false
---

# Install Kover (test coverage)

Wires coverage per the harness policy. Policy: `.cursor/rules/testing-coverage.mdc`
(coverage is a signal, not a goal; 80% target across testable layers; mandatory exclusions; anti-gaming).
Wiring snippets (version-sensitive `kover { }` DSL for 0.7 / 0.8 / 0.9): `.cursor/skills/quality/install-quality-tooling/references/wiring.md`.

## Step 1 - Detect (do not assume Kover)
- Does the project already use **Kover** (`org.jetbrains.kotlinx.kover`) or **JaCoCo** (`jacoco` plugin /
  `JacocoReport` tasks, often via a buildSrc convention plugin), or **no** coverage tool?
- Prefer the tool already present. Only introduce Kover if there is none and the user agrees. The policy
  (bounds, exclusions, anti-gaming) is **tool-agnostic** - apply it to whichever tool is installed.

## Step 2 - Version freshness
If installing Kover, use the **latest stable** compatible with the project's Gradle/AGP. The `kover { }` DSL
changed across 0.7 / 0.8 / 0.9 - confirm the nesting for the chosen version against
https://kotlin.github.io/kotlinx-kover/gradle-plugin/. Do not pin a number from this harness.

## Step 3 - Ask, then wire
After confirming with the user, add the plugin and the policy config (see README for the exact 0.8/0.9 vs
0.7 DSL). Defaults from the policy:
- **80%** line-coverage target on `domain` / `data` / `presentation`; Compose UI report-only.
- Exclude generated/DI/preview glue (`*_Factory`, `@Preview`, `BuildConfig`, Dagger/Hilt, etc.).
- On a **legacy module**, start report-only (or set the bound to the current measured value) and ratchet up.
- Enforcement is **tooling-side** - wire `koverVerify` into `check`/the `qualityCheck` task.

## Step 4 - Verify
```bash
./gradlew koverHtmlReport koverVerify   # Android variant: koverVerifyDebug
```
Report the tool used (Kover/JaCoCo), version + DSL variant, bounds set, exclusions applied, and (for KMP)
note that only JVM + `common` source sets are measured.
