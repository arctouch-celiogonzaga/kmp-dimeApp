# android-instrumented-test-generator

Cursor **agent skill** that generates Android **instrumented tests** (the
`androidTest` source set) - Compose UI tests, Espresso View tests, and
measurement/accumulation regression guards.

It is the on-device sibling of the KMP unit-test generators
(`kmp-viewmodel-test-generator`, `kmp-repository-test-generator`,
`kmp-api-test-generator`), which never touch `androidTest`. Like them, it reads
its configuration from `.cursor/rules/project-config.mdc` (the "Instrumented
tests" section). Fill the placeholders there before running the skill.

## What it generates

| Family | For | Rule used |
| ------ | --- | --------- |
| Compose UI test | Composable screens | `createAndroidComposeRule` / `createComposeRule` |
| Espresso View test | Views/XML screens | `ActivityScenarioRule` + Espresso matchers |
| Measurement / accumulation guard | threshold crashes (unbounded back stack, saved-state size, leaks) | drive the mechanism in a loop, assert the quantity stays bounded |

The measurement guard is the regression test the debug flow needs for
accumulation/threshold crashes: it fails before the fix (unbounded) and passes
after (bounded).

## Config keys

Beyond the module, source-set and test-stack keys, this skill adds
`instrumented_tests_dir`, `ui_test_framework` (`compose` / `espresso` / `both` /
`auto`), and optional `compose_test_rule` and `hilt_test`. Any key set to `auto`
is detected from the repo.

## Running the tests

Generating is JVM-side; running needs a device. Hand off to
[`android-device-runtime`](../../debugging/android-device-runtime/SKILL.md)
(`./gradlew connectedDebugAndroidTest`). If no device is reachable, the skill
generates the test but says it was not executed - it never claims a green run it
did not observe.

## Guardrails

- Writes only to `instrumented_tests_dir`; never to the unit-test source sets, never edits
  production code without confirmation.
- Stops and asks before adding a missing instrumented-test dependency.
- Synchronizes instead of `Thread.sleep`; stable `testTag`/resource matchers.
- Never logs or screenshots secrets or PII.

Used standalone to author UI/instrumented tests, or by
[`android-debug`](../../debugging/android-debug/SKILL.md) and
[`android-crash-analysis`](../../debugging/android-crash-analysis/SKILL.md) to produce the
regression guard.
