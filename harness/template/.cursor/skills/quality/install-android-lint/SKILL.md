---
name: install-android-lint
description: Install/wire the harness Android Lint config (performance, accessibility, security escalated to error) into a consuming project's Android module. Audits issue IDs against the installed AGP. Android-only - does not apply to commonMain/KMP shared code. Use to set up Android Lint.
disable-model-invocation: false
---

# Install Android Lint (perf / a11y / security)

Wires the harness `lint.xml`, which escalates Performance / Accessibility / Security issues to `error`.
Master config: `.cursor/skills/quality/install-android-lint/assets/lint.xml`.

## Scope note (important)
Android Lint is an **Android-Gradle-Plugin** tool - it only runs on the **Android target/module**. It does
NOT analyze `commonMain` or non-Android targets, so KMP projects reuse this same `lint.xml` in their Android
module only. There is no KMP-specific lint config.

## Step 1 - Detect
- The Android module(s) (`com.android.application` / `com.android.library`).
- The installed **AGP** version (lint issue IDs are AGP-version-sensitive).
- An existing `lint.xml`? COMPARE/MERGE rather than overwrite.

## Step 2 - Audit issue IDs
Before wiring, confirm the harness IDs exist for the project's AGP:

    ./gradlew :app:lint        # running lint surfaces UnknownIssueId for unsupported IDs
    # (optional) android-sdk lint CLI: lint --list
Remove/replace any ID that yields `UnknownIssueId` for that AGP (cleartext / exported-component /
touch-target checks vary by version). Never use the double-hyphen sequence inside `lint.xml` comments - it is
invalid XML and crashes newer AGP's parser.

## Step 3 - Ask, then wire
After confirming with the user:
1. Copy `.cursor/skills/quality/install-android-lint/assets/lint.xml` into the Android module (or repo root) and point the build at it.
2. Wire it:
```kotlin
// build.gradle.kts (Android module)
android {
    lint {
        lintConfig = file("lint.xml")
        abortOnError = true
        warningsAsErrors = false // perf/a11y/security are already `error` in lint.xml
    }
}
```

## Step 4 - Verify
```bash
./gradlew :app:lint
```
Report the `lint.xml` location, the AGP version, any IDs removed during the audit, and merge decisions.
Note: View-based a11y checks (`ContentDescription`, etc.) do not cover Compose - use semantics/screenshot
a11y tests for Compose UI.
