---
name: fix-architecture-violation
description: Playbook for reacting to a quality-gate failure log - Detekt finding, Android Lint error, a failing Konsist architecture test, or a Kover coverage-verification failure. Diagnoses the root cause, applies the smallest correct fix (not a suppression), and re-verifies. Use when given a Detekt/Lint/Konsist/Kover failure output and asked to fix it.
disable-model-invocation: false
---

# Fix Architecture / Quality Violation

## Purpose

A step-by-step playbook for what the AI does when it receives a failure from a quality gate:
- a **Detekt** finding (code smell / complexity),
- an **Android Lint** error/warning (performance, accessibility, security, correctness),
- a failing **Konsist** architecture/naming test, or
- a **Kover** coverage-verification failure (`koverVerify` below a bound).

Goal: fix the **root cause** with the smallest correct change, then re-verify. Suppression is a last
resort that requires explicit justification.

## Required reference rules

- `.cursor/rules/kotlin-clean-code.mdc`
- `.cursor/rules/architecture-konsist.mdc`
- `.cursor/rules/testing-coverage.mdc`
- `.cursor/rules/compose-performance.mdc` and `.cursor/rules/kmp-shared-code.mdc` (shared code)
- Configs: `.cursor/skills/quality/install-detekt/assets/detekt-config.yml`, `.cursor/skills/quality/install-ktlint/assets/.editorconfig`, `.cursor/skills/quality/install-android-lint/assets/lint.xml`, `.cursor/skills/quality/install-quality-tooling/references/wiring.md` (Kover)

## Golden rules

1. **Diagnose before editing.** Identify the exact rule ID, file, and line from the log. Do not guess.
2. **Fix the cause, not the symptom.** Never weaken/skip a test or blanket-suppress a rule to make a gate pass.
3. **Smallest blast radius.** Touch only the file(s) named in the failure. No drive-by refactors.
4. **Re-verify.** Re-run the same gate after the fix; report the before/after.
5. **Stop-the-line.** If the fix requires a forbidden change (e.g. adding an Android dep to `domain`) or
   an undocumented business rule, stop and surface it instead of forcing it.

## Step 1 - Parse the failure

Extract from the log:
- **Tool**: Detekt / Lint / Konsist / Kover.
- **Rule ID**: e.g. `LongMethod`, `ComplexCondition`, `Compose:ModifierMissing` (Detekt);
  `UnusedResources`, `ContentDescription`, `Recycle`, `HardcodedText` (Lint); the test name + assertion (Konsist).
- **Location**: `file:line` (Detekt/Lint) or the offending declaration (Konsist).
- **Severity**: error vs. warning. Errors block; warnings are fixed unless explicitly deferred.

## Step 2 - Classify and route

### A) Detekt finding (logical quality / smell)

| Category | Typical IDs | Root-cause fix |
|---|---|---|
| Complexity | `LongMethod`, `LongParameterList`, `ComplexCondition`, `CyclomaticComplexMethod`, `NestedBlockDepth` | Extract functions, introduce a parameter object, use guard clauses / early return, flatten `when`. |
| Smell | `MagicNumber`, `ReturnCount`, `TooGenericExceptionCaught`, `SwallowedException`, `ForbiddenComment` | Name the constant, reduce returns/extract, catch a specific exception, log/rethrow, resolve the TODO. |
| Style/potential bugs | `UnusedPrivateMember`, `UnnecessaryLet`, `UnsafeCallOnNullableType` | Remove dead code, drop the redundant scope fn, replace `!!` with safe-call/guard. |
| Compose (ruleset) | `Compose:ModifierMissing`, `Compose:ModifierReused`, `Compose:UnstableCollections`, `Compose:MutableParams` | Add/thread `modifier: Modifier = Modifier`, apply it once, make params immutable (`compose-performance.mdc`). `UnstableCollections` is off in the harness config and meant only for projects with strong skipping off: if it fires with strong skipping on, ask the owner about the config; do not switch to `ImmutableList`. |

Fix by addressing the construct. Reach for `@Suppress("RuleId")` **only** when the rule is a genuine
false positive for this site - and then add a one-line comment stating *why*.

### B) Android Lint error

| Category | Typical IDs | Root-cause fix |
|---|---|---|
| Performance | `Recycle`, `DrawAllocation`, `UnusedResources`, `ObsoleteSdkInt`, `WakelockTimeout` | Close/recycle resources, hoist allocations out of draw/measure, delete unused resources. |
| Accessibility | `ContentDescription`, `ClickableViewAccessibility`, `LabelFor`, `TouchTargetSizeCheck` | Add `contentDescription` (or `null` for decorative), proper labels, >=48dp targets. |
| Security | `HardcodedDebugMode`, `TrustAllX509TrustManager`, `SetJavaScriptEnabled`, `ExportedReceiver`, `UnsafeIntentLaunch` | Remove hardcoded secrets/flags, proper TLS validation, gate `exported`, validate intents. |
| Correctness | `HardcodedText`, `NewApi`, `MissingPermission` | Move strings to resources, guard API level, request/check permission. |

Severities are governed by `.cursor/skills/quality/install-android-lint/assets/lint.xml` - Performance/Accessibility/Security are
escalated to `error`. Fix the issue; do not lower a severity to pass.

### C) Konsist test failure (architecture / naming)

1. Read the assertion message - it names the violating declaration and the broken rule.
2. Map to `architecture-konsist.mdc`:
   - **Boundary leak** (e.g. the `data` layer imports `domain`/`ui`, or a `ViewModel` references a
     `Context`/`Activity`): remove the wrong-direction dependency. Dependencies point one way toward the data
     layer - expose data through a repository and move Android-lifecycle types out of the ViewModel. **Never**
     add the forbidden import to silence the test.
   - **Wrong package**: move the class to the package its suffix mandates (a `ViewModel` belongs in presentation, etc.).
   - **Naming**: rename to match the suffix convention, or move it if the name is correct but misplaced.
   - **Missing base type** (e.g. `ViewModel` not extending the base): make it extend the project base class.
3. If the fix would change a public contract or cross module boundaries, surface it for approval first.

### D) Kover coverage-verification failure

`koverVerify` failing means a layer is below its bound (see `testing-coverage.mdc`). The fix is **almost
never** "raise coverage" - diagnose *why* logic is untested:

1. Identify the uncovered code from the Kover HTML/XML report (`koverHtmlReport`), not the bound number alone.
2. Route by cause:
   - **Real untested behavior/branch**: add a **behavior-asserting** test (use the `*-repository-test-generator`
     / `*-api-test-generator` skills). This is the correct fix.
   - **Glue/generated/preview code** dragging the % down: add it to the Kover `excludes` filter
     (`*_Factory`, `@Preview`, DI, `BuildConfig`) per `testing-coverage.mdc` - never to hide real logic.
   - **Legacy module just adopted**: start report-only or set the bound to the current value and ratchet up.
3. **Forbidden:** coverage-gaming tests (invoke code, assert nothing/`true`/no-throw), lowering a bound
   without a stated reviewed reason, or excluding a class purely to pass. These violate `testing-coverage.mdc`.

## Step 3 - Apply the smallest fix

- Edit only the named file(s). Keep behavior unchanged unless the finding is a behavior bug.
- Separate a required refactor from any behavior change (don't mix).
- Preserve existing public contracts unless the violation *is* the contract and a change is approved.

## Step 4 - Re-verify (mandatory)

Re-run the exact gate and report before -> after:

```bash
# Detekt
./gradlew detekt            # or: detekt --config .cursor/skills/quality/install-detekt/assets/detekt-config.yml

# ktlint (formatting, paired with .editorconfig)
./gradlew ktlintCheck

# Android Lint
./gradlew :app:lint         # or: lint --config .cursor/skills/quality/install-android-lint/assets/lint.xml

# Konsist architecture suite
./gradlew :module:test --tests "*ArchitectureTest*"

# Kover coverage verification
./gradlew koverVerify        # inspect with: ./gradlew koverHtmlReport
```

Confirm the specific finding is gone and no new finding was introduced.

## Step 5 - Report

```
Gate: Detekt | Lint | Konsist | Kover
Rule: <id / test name>   Location: <file:line / declaration>
Root cause: <one line>
Fix: <what changed, which file(s)>
Suppression used: none | <RuleId> because <justification>
Re-verify: <command> -> PASS (was: <n findings>)
Not verified: <anything not run>
```

## Suppression policy (last resort)

Allowed only when the rule is a verified false positive for the specific site. Required form:

```kotlin
@Suppress("TooGenericExceptionCaught") // 3rd-party callback throws Throwable; we log + rethrow domain error
```

Never: blanket file/module suppression, raising a global threshold, disabling a rule in config, deleting a
Konsist test, or weakening an assertion to pass.

## Stop conditions

- The only way to pass is a forbidden dependency edge or a business-rule guess -> stop, surface, recommend
  the architecture-correct fix.
- The same fix fails the gate twice -> stop, summarize what was tried and the narrower path, ask for guidance.
