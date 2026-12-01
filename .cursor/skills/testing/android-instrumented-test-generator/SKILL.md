---
name: android-instrumented-test-generator
description: Generate Android instrumented tests (androidTest source set) - Compose UI tests, Espresso View tests, and measurement/accumulation regression tests that assert a growing quantity stays bounded. Use when the user asks to create or update UI/instrumented tests, or when a debug flow needs an on-device regression guard (e.g. a back-stack or saved-state-size guard). Complements the unit-test generators, which never touch androidTest.
disable-model-invocation: true
---

# Android Instrumented Test Generator

## Purpose

Generate reusable, behavior-focused **instrumented tests** that run on a
device/emulator, in the `androidTest` source set. This is the sibling of the
unit-test generators (`kmp-viewmodel-test-generator`,
`kmp-repository-test-generator`, `kmp-api-test-generator`), which target
`commonTest`/`jvmTest` and explicitly never write instrumented tests. Three families:

- **Compose UI tests** - assert semantics/state through the Compose test rule.
- **Espresso View tests** - for screens still using Android Views/XML.
- **Measurement / accumulation tests** - drive a mechanism in a loop and assert a
  growing quantity stays bounded (the on-device regression guard for
  accumulation/threshold crashes, e.g. an unbounded back stack or oversized saved
  state).

## Configuration

Read the keys from the "Instrumented tests" section of
`.cursor/rules/project-config.mdc` before generating tests, and use only those
values for any analysis or generation. Any key set to `auto` MUST be resolved by
inspecting the repository (see Workflow step 2). If a key is still a
`{{PLACEHOLDER}}`, stop and ask the user to fill it.

Keys: `android_module_dir`, `main_dir`, `instrumented_tests_dir`,
`ui_test_framework`, `test_framework`, `test_doubles_strategy`,
`coroutines_test_lib`, and optional `compose_test_rule`, `hilt_test`,
`gradle_module_path`.

Reference examples:

- `android_module_dir`: `app`, or the feature module holding the UI under test
- `main_dir`: `app/src/main/java` or `app/src/main/kotlin` (source set the instrumented path is derived from)
- `instrumented_tests_dir`: `app/src/androidTest/java` or `app/src/androidTest/kotlin`
- `ui_test_framework`: `compose`, `espresso`, `both`, or `auto`
- `test_framework`: `org.junit:junit` (JUnit 4) or `org.junit.jupiter:junit-jupiter` (JUnit 5)
- `test_doubles_strategy`: `org.mockito.kotlin:mockito-kotlin`, `io.mockk:mockk`, or `fakes`
- `coroutines_test_lib`: `kotlinx-coroutines-test`
- `compose_test_rule`: `createAndroidComposeRule<MainActivity>`, `createComposeRule`, or `auto` (optional)
- `hilt_test`: `true` or `false` (optional)
- `gradle_module_path`: `:data:datasource:network` (optional; must start with `:`)

## Hard constraints

- Generate tests **only** in `instrumented_tests_dir` (the `androidTest` source
  set). Never write to the unit-test source sets (`commonTest`, `jvmTest`, `test`) and never edit production code without
  explicit user confirmation.
- These tests require a device/emulator to run. Use
  [`android-device-runtime`](../../debugging/android-device-runtime/SKILL.md) to install and
  run them; if no device is reachable, generate the test but state that it was
  not executed - do not claim it passed.
- If a required instrumented-test dependency is missing
  (`androidx.compose.ui:ui-test-junit4`, `androidx.test.espresso:espresso-core`,
  `androidx.test.ext:junit`, `androidx.navigation:navigation-testing`,
  `hilt-android-testing`), **stop and ask** before adding it; do not silently
  modify build files.
- Match the project's existing instrumented-test conventions (runner, base
  classes, test tags) before introducing new ones.
- Never hard-code waits (`Thread.sleep`); synchronize (see Quality checklist).
- Never log or screenshot secrets or PII.
- Write all output in English (US).

## Workflow

### 0) Version catalog & dependency audit (mandatory)

Inspect `gradle/libs.versions.toml` and the module `build.gradle.kts` for the
instrumented-test stack: the `testInstrumentationRunner`
(`androidx.test.runner.AndroidJUnitRunner` or a custom Hilt runner), Compose UI
test artifacts, Espresso, `navigation-testing`, and Hilt testing. If something
required for the requested test is absent, stop and ask (see Hard constraints).

### 1) Load and validate configuration

Use the values from `.cursor/rules/project-config.mdc` (see Configuration above). Resolve every `auto` key
from the repo. If `instrumented_tests_dir` does not exist, derive it by replacing
`/main/` with `/androidTest/` in `main_dir` and proactively offer to create it.

### 2) Detect the UI framework and entry points

- If `ui_test_framework` is `auto`, detect: Compose (`androidx.compose.ui.test.*`,
  `@Composable` screens) vs Espresso/Views (`findViewById`, XML layouts). A screen
  may be mixed.
- Identify the composable/Activity/Fragment under test and how it is launched
  (`createAndroidComposeRule<Activity>()`, `createComposeRule()`, an
  `ActivityScenarioRule`, or a `NavHost` test host for navigation cases).

### 3) Analyze the surface to test

Map what a user-visible behavior asserts: rendered text/state, a state change
after an interaction, navigation result, or - for a measurement test - the
concrete growing quantity (e.g. `navController.currentBackStack.value.size`,
saved-state `Bundle` byte size, a cache/collection count).

### 4) Generate test files

Generate into `instrumented_tests_dir`, matching the package of the code under
test. Use the detected framework's rule, explicit arrange/act/assert markers, and
the project's naming convention. Prefer resource-backed or `testTag` matchers
over brittle raw-string matches.

### 5) Validate

Confirm imports resolve and the test compiles for the `androidTest` variant. To
actually run it, hand off to [`android-device-runtime`](../../debugging/android-device-runtime/SKILL.md)
(`./gradlew connectedDebugAndroidTest` or a single-test invocation). Report the
result honestly; if unrun, say so.

## Test templates

### Compose UI test (JUnit4 + Compose rule)

```kotlin
@RunWith(AndroidJUnit4::class)
class ProductDetailsScreenTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun addToCart_withoutSelection_showsGuidanceAndDoesNotAdd() {
        composeRule.onNodeWithTag("add_to_cart").performClick()

        composeRule.onNodeWithText("Please select size and color").assertIsDisplayed()
        composeRule.onNodeWithTag("cart_badge").assertDoesNotExist()
    }
}
```

### Measurement / accumulation guard (regression test for a threshold crash)

Drive the offending mechanism in a loop and assert the quantity stays bounded.
This is the guard for accumulation crashes - it fails before the fix (unbounded)
and passes after (bounded).

```kotlin
@RunWith(AndroidJUnit4::class)
class BackStackAccumulationTest {
    @get:Rule val composeRule = createAndroidComposeRule<MainActivity>()

    @Test
    fun repeatedTopLevelNavigation_keepsBackStackBounded() {
        val routes = listOf("home", "search", "library", "settings")

        repeat(40) { i ->
            composeRule.onNodeWithTag("nav_${routes[i % routes.size]}").performClick()
            composeRule.waitForIdle()
        }

        val backStackSize = composeRule.activity.navController.currentBackStack.value.size
        assertThat(backStackSize).isLessThanOrEqualTo(12) // bounded; would grow 1:1 without popUpTo
    }
}
```

### Espresso View test (Views/XML screens)

```kotlin
@RunWith(AndroidJUnit4::class)
class LoginActivityTest {
    @get:Rule val scenarioRule = ActivityScenarioRule(LoginActivity::class.java)

    @Test
    fun emptyCredentials_showsError() {
        onView(withId(R.id.loginButton)).perform(click())
        onView(withId(R.id.errorText)).check(matches(isDisplayed()))
    }
}
```

## Quality checklist

- Test lives in `instrumented_tests_dir`, package mirrors the code under test.
- Uses the correct rule for the framework (`createAndroidComposeRule` for Compose,
  `ActivityScenarioRule` for Views).
- Synchronizes instead of sleeping: `composeRule.waitForIdle()` /
  `waitUntil { ... }`, Espresso `IdlingResource`; no `Thread.sleep`.
- Matchers are stable: `testTag` / resource ids over raw strings.
- A measurement/accumulation test asserts the concrete quantity and would fail if
  the accumulation regressed (not a tautology).
- Reuses project base classes, runner, and test tags.
- For Hilt screens, uses `HiltAndroidRule` + the custom runner when `hilt_test` is set.

## Ambiguity protocol

If the framework, launch mechanism, or the quantity to measure is unclear, ask
one focused question rather than guessing. If the requested test needs a missing
dependency or a `testTag` the app does not expose, surface that (and suggest the
minimal production change to add a tag) instead of writing a brittle matcher.
