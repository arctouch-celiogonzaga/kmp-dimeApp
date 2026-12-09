---
name: kmp-viewmodel-test-generator
description: Generate unit tests for Kotlin Multiplatform ViewModel/state-holder classes in shared code. Use when the user asks to create or update tests for UI state (StateFlow/SharedFlow/Compose state) transitions, loading/success/error emissions, one-off events, dependency interaction, init behavior, and coroutine scheduling under common tests (or jvm tests when APIs or doubles are JVM-only).
disable-model-invocation: true
---

# KMP ViewModel Test Generator

## Purpose

Generate reusable, behavior-focused unit tests for Kotlin Multiplatform ViewModel/state-holder classes. These classes expose observable UI state and one-off events instead of returning values, so the skill asserts emitted sequences and effects rather than method return values. It detects the project's state holder and event mechanism before generating anything.

## Required input

- Always read `.cursor/rules/project-config.mdc` (project values) and follow the "KMP test-generator conventions" section of `.cursor/rules/testing-coverage.mdc`.
- Use only variables defined in that file before any analysis or generation.

Expected config keys:

- `project_root`
- `kmp_module_dir`
- `viewmodel_dir`
- `common_main_dir`
- `common_tests_dir`
- `ui_state_holder`
- `one_off_event_mechanism`
- `test_framework`
- `test_doubles_strategy`
- `coroutines_test_lib`
- `flow_test_lib`
- `turbine`

Optional config keys:

- `gradle_module_path`
- `jvm_tests_dir`
- `main_dispatcher_rule`

Any key set to `auto` MUST be resolved by inspecting the repository (see step 2).

## Hard constraints

- Generate tests only inside `common_tests_dir`, or inside `jvm_tests_dir` when the source-set placement in `testing-coverage.mdc` requires it.
- Target ViewModel/state-holder code in `common_main_dir` and `viewmodel_dir`.
- Do not create UI or instrumented tests.
- Do not alter production code unless the user gives explicit confirmation.
- Do not add or modify build/dependency files silently. If a required test dependency is missing, stop and ask.
- Use only APIs compatible with the target source set (no Android/JVM-only APIs in `commonTest`).
- Write all output in English (US).

## Workflow

### 0) Shared setup

Before anything else, read [the shared setup](../references/kmp-test-generator-setup.md) and run its
dependency audit (section 1) and missing-library protocol (section 2).

### 1) Load and validate configuration

Run section 3 of the shared setup. The target directory for this skill is `viewmodel_dir`.

### 2) Detect the current implementation in the repo (mandatory)

For every key set to `auto`, resolve it here; for explicitly set keys, verify they match the repo and flag any mismatch.

1. **State holder** (`ui_state_holder`): inspect `viewmodel_dir`.
   - `stateflow`: `MutableStateFlow`, `StateFlow`, `asStateFlow()`, `stateIn(...)`.
   - `sharedflow`: `MutableSharedFlow`, `SharedFlow`, replay/buffer configuration.
   - `compose`: `mutableStateOf`, `SnapshotStateList`, compose-runtime state exposed from shared code.
   - `livedata`: `LiveData`/`MutableLiveData` (JVM/Android only; route tests to `jvm_tests_dir`).
2. **One-off event mechanism** (`one_off_event_mechanism`): `Channel` + `receiveAsFlow()`, `MutableSharedFlow(replay = 0)`, custom effect stream, or `none`.
3. **Main-dispatcher strategy** (`main_dispatcher_rule`):
   - In `commonTest`, prefer injected dispatchers and `runTest`; do not depend on Android main.
   - In `jvmTest`, if code uses `Dispatchers.Main` or `viewModelScope`, detect/reuse an existing `MainDispatcherRule` when present.
4. **Test framework** (`test_framework`): `kotlin.test`, Kotest, or JUnit 5.
5. **Test doubles** (`test_doubles_strategy`): Mokkery, MockK (JVM), or fakes. Prefer configured strategy; do not switch without user request.
6. **Flow assertions** (`turbine`): prefer Turbine when available; otherwise use manual collection.
7. **Constructor dependencies**: identify use cases / repositories / mappers / state stores. Instantiate the class under test directly.
8. **Existing base test classes**: check `common_tests_dir` and `jvm_tests_dir` for base classes (e.g., `BaseViewModelTest`) and inherit when available.
9. **Dependency Injection Constraint (mandatory):** Do NOT use DI containers (Hilt, Koin, etc.) in unit tests. Always instantiate the class under test directly, passing mocked or faked dependencies via the constructor.

If a required dependency for the chosen source set is absent from the module, stop and ask before adding it.

### 3) Analyze the ViewModel/state-holder surface

For each class in `viewmodel_dir`:

1. Identify public functions (intents/actions) and expected state/event outcomes.
2. Identify dependencies and their outputs (`Result`/`Resource`, domain models, nullable/empty).
3. Identify exposed surface: state stream (`StateFlow`/`SharedFlow`/Compose state), one-off effects, and initial state.
4. Identify `init {}` behavior and constructor-triggered work.
5. Identify ordered emission sequence per action (for example `Idle -> Loading -> Success`, `Loading -> Error`), not only terminal state.
6. Map every decision branch so each gets a test: `when`/`if` result branches, nullability branches, retries, pagination, debounce/`flatMapLatest`.

#### Edge-case and crash discovery (mandatory)

While analyzing, actively look for constructs that crash or hang at runtime and design tests that exercise them:

- `.first()` / `.single()` / `list[index]` / `!!` / unchecked casts on data derived from `Error`/empty results.
- One-off effects on `Channel` / `MutableSharedFlow(replay = 0)`: values emitted with no active collector are DROPPED (not buffered).
- `stateIn(..., WhileSubscribed())` and similar operators that require an active collector.
- Hardcoded dispatcher launches (`Dispatchers.IO`/`Main`) that bypass the test scheduler.

For each such construct, drive the state-holder into the dangerous state (error result, empty payload, rapid input, no collector) and assert resulting state/event behavior.

### 4) Generate test files

Create tests under the source set chosen by the placement rule, mirroring package structure.

For each state-holder, generate tests that cover:

- initial state right after construction (including `init {}` behavior)
- happy path: ordered `Loading -> Success` emissions with mapped domain data
- error path: ordered `Loading -> Error` emissions with mapped error
- empty/null payload handling reflected in state (empty list/flag)
- one-off effects/events emitted exactly once with expected payload
- every conditional/nullability branch identified in analysis
- restored constructor/input state when present (for example query/filters restored from constructor params or state store)
- interaction checks: correct dependency calls and arguments, no unwanted calls
- edge-case/crash scenarios identified in discovery

Apply these rules:

- Arrange-Act-Assert in every test, marked with `// arrange` / `// act` / `// assert`.
- Test names: follow project convention; if none, use backtick descriptive English sentences.
- Assert state by value, not identity (`assertEquals`, not referential checks).
- Assert ordered emission sequences for transitional behavior; do not assert only terminal state when transitions are part of the contract.
- Assert concrete types, never wildcards.
- Avoid internal implementation coupling; assert observable state/effects and interactions.
- Avoid shallow no-arg delegation tests; prefer argument-forwarding, routing, and emitted-state assertions.
- Use deterministic test data and reusable helpers.
- For coroutines: wrap in `runTest`.
- For `StateFlow`/`SharedFlow`: prefer Turbine; without Turbine, collect in background and cancel collector job before assertions to avoid hangs.
- For replay-0 events: subscribe the collector BEFORE triggering action.
- For `LiveData`/`SavedStateHandle`: generate only in `jvm_tests_dir`; never in `commonTest`.
- For `commonTest`: never use Android/JVM-only APIs.

### 5) Validate generated tests

1. Confirm generated tests are under `common_tests_dir` or `jvm_tests_dir` according to placement rule.
2. Confirm no production files were edited.
3. Confirm imports/setup match project style and source-set compatibility.
4. Confirm no Android/JVM-only APIs are used in `commonTest`.
5. Run tests and confirm pass before reporting done:
   - common tests: `./gradlew <gradle_module_path>:allTests` (or module-specific shared target)
   - jvm tests: `./gradlew <gradle_module_path>:jvmTest`
6. If tests fail: fix only generated test code. Re-run once. If still failing after a second attempt, stop, report exact failure, and ask for guidance.

### 6) Handle crashes discovered in production code

Run section 4 of the shared setup. After the fix, assert the `Error` state or effect the state holder
exposes.

## Test templates

Replace every `{{placeholder}}` with values detected from the project. Pick template by source set and test strategy.

### commonTest - Mokkery + StateFlow + Turbine

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{ViewModelName}}Test {

    private val {{useCase}} = mock<{{UseCaseType}}>()
    private lateinit var sut: {{ViewModelName}}

    private fun createSut(): {{ViewModelName}} = {{ViewModelName}}({{useCase}})

    @Test
    fun `{{action}} emits Loading then Success when dependency succeeds`() = runTest {
        // arrange
        everySuspend { {{useCase}}.invoke({{expectedArg}}) } returns {{successResult}}
        sut = createSut()

        // act + assert
        sut.uiState.test {
            skipItems(1) // initial
            sut.{{action}}({{input}})
            assertEquals({{LoadingState}}, awaitItem())
            val success = assertIs<{{UiState}}.Success>(awaitItem())
            assertEquals({{expectedDomain}}, success.{{valueAccessor}})
            cancelAndIgnoreRemainingEvents()
        }
        verifySuspend { {{useCase}}.invoke({{expectedArg}}) }
    }

    @Test
    fun `{{action}} emits Loading then Error when dependency fails`() = runTest {
        // arrange
        everySuspend { {{useCase}}.invoke(any()) } returns {{errorResult}}
        sut = createSut()

        // act + assert
        sut.uiState.test {
            skipItems(1)
            sut.{{action}}({{input}})
            assertEquals({{LoadingState}}, awaitItem())
            val error = assertIs<{{UiState}}.Error>(awaitItem())
            assertEquals({{expectedError}}, error.{{errorAccessor}})
            cancelAndIgnoreRemainingEvents()
        }
    }
}
```

### commonTest - one-off effect (replay=0)

Subscribe before acting, or the event can be dropped.

```kotlin
@Test
fun `{{action}} emits {{ExpectedEffect}} once`() = runTest {
    // arrange
    everySuspend { {{useCase}}.invoke(any()) } returns {{successResult}}
    val sut = createSut()

    // act + assert
    sut.effects.test {
        sut.{{action}}({{input}})
        assertEquals({{ExpectedEffect}}, awaitItem())
        expectNoEvents()
        cancelAndIgnoreRemainingEvents()
    }
}
```

### commonTest - manual StateFlow collection (no Turbine)

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
@Test
fun `{{action}} emits Loading then Success without Turbine`() = runTest {
    // arrange
    everySuspend { {{useCase}}.invoke(any()) } returns {{successResult}}
    val sut = createSut()
    val emissions = mutableListOf<{{UiState}}>()
    val collector = backgroundScope.launch(UnconfinedTestDispatcher(testScheduler)) {
        sut.uiState.toList(emissions)
    }

    // act
    sut.{{action}}({{input}})
    runCurrent()

    // assert
    assertEquals({{LoadingState}}, emissions[1])
    assertIs<{{UiState}}.Success>(emissions.last())
    collector.cancel()
}
```

### jvmTest - Android/JVM ViewModel specialization (optional)

Use this template only when code under test is JVM/Android-specific (for example `androidx.lifecycle.ViewModel`, `LiveData`, `SavedStateHandle`) and tests are placed in `jvm_tests_dir`.

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{ViewModelName}}JvmTest {

    @get:Rule
    val instantTaskExecutorRule = InstantTaskExecutorRule()

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    private val {{useCase}}: {{UseCaseType}} = mockk()

    @Test
    fun `initial state is restored from SavedStateHandle`() = runTest {
        // arrange
        val savedStateHandle = SavedStateHandle(mapOf("{{key}}" to {{restoredValue}}))

        // act
        val sut = {{ViewModelName}}({{useCase}}, savedStateHandle)

        // assert
        assertEquals({{expectedState}}, sut.uiState.value)
    }
}
```

### Discovered crash

Recommended path (after production hardening with user confirmation): assert `Error` state/effect.

```kotlin
// assert: failure is surfaced as Error state/effect
sut.{{action}}({{dangerousInput}})
assertIs<{{UiState}}.Error>(sut.uiState.value)
```

Only if user declines production fix, pin the crash temporarily:

```kotlin
// LAST RESORT: temporary guard; update to assert Error state/effect once production is fixed.
assertFailsWith<{{ExpectedException}}> {
    sut.{{action}}({{dangerousInput}})
}
```

## Imports guide

### Mokkery (commonTest)

```kotlin
import dev.mokkery.mock
import dev.mokkery.everySuspend
import dev.mokkery.verifySuspend
import dev.mokkery.answering.returns
import dev.mokkery.matcher.any
```

### Coroutines / Flow (commonTest-compatible)

```kotlin
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.toList
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.UnconfinedTestDispatcher
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.runCurrent
```

### Turbine

```kotlin
import app.cash.turbine.test
```

### Assertions / framework

```kotlin
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import kotlin.test.assertIs
```

### JVM-only imports (use only in `jvmTest`)

```kotlin
import androidx.arch.core.executor.testing.InstantTaskExecutorRule
import androidx.lifecycle.SavedStateHandle
import io.mockk.mockk
```

## Quality checklist

A final pass over the generated files. The rules themselves are in the workflow above.

- [ ] Files are only in the chosen test source set, with no Android/JVM-only API in `commonTest`; no production or build file changed without confirmation.
- [ ] Initial state, `init {}` behavior and the ordered transitions of every action are asserted, not only the terminal state.
- [ ] No false-positive assertions: state compared by value, one-off effect collectors subscribed before the action, no collector left hanging.
- [ ] Discovered crashes are flagged, not pinned with `assertFailsWith` by default.
- [ ] The generated tests were run and pass.
- [ ] Missing dependencies and ambiguities were escalated, not assumed.

## Ambiguity protocol

Stop and ask for confirmation when:

- `ui_state_holder` cannot be resolved or mixed usage is ambiguous.
- The required source set is unclear (`commonTest` vs `jvmTest`).
- `test_doubles_strategy` is incompatible with the chosen source set.
- Turbine is requested but unavailable and fallback was not confirmed.
- `common_tests_dir` or `viewmodel_dir` cannot be resolved.
- `jvm_tests_dir` is required but not configured.
- Existing conventions conflict (framework, naming, base-test setup).

## Input ViewModel/state-holder -> output tests examples

### Example 1 - commonMain StateFlow

Input:
- `SearchStateHolder(search)` exposes `uiState: StateFlow<SearchUiState>`.

Output tests:
- initial state asserted
- success: `Loading -> Success(results)` with mapped data
- error: `Loading -> Error(message)`
- query forwarding verified to `search`

### Example 2 - one-off effect with SharedFlow replay=0

Input:
- `LoginStateHolder(login)` emits `NavigateHome` effect on success.

Output tests:
- subscribe before action
- verify `NavigateHome` emitted once
- verify no navigation effect on error

### Example 3 - debounced search

Input:
- `onQueryChanged` uses `debounce + flatMapLatest`.

Output tests:
- rapid input triggers only latest query dependency call
- stale emissions not rendered
- error path still emits `Error` state

### Example 4 - Android-specific ViewModel in KMP module

Input:
- `androidMain` ViewModel using `SavedStateHandle` + `LiveData`.

Output tests:
- generated under `jvm_tests_dir`, not `commonTest`
- `SavedStateHandle` restoration asserted
- LiveData updates asserted with JVM-only rules/helpers
