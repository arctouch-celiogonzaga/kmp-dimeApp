---
name: kmp-repository-test-generator
description: Generate unit tests for Kotlin Multiplatform repository classes in shared code. Use when the user asks to create or update repository tests under common tests for behavior, business rules, error handling, mapping, and Result/Resource propagation.
disable-model-invocation: true
---

# KMP Repository Test Generator

## Purpose

Generate reusable, behavior-focused unit tests for Kotlin Multiplatform repository classes.

## Required input

- Always read `.cursor/rules/project-config.mdc` (project values) and follow the "KMP test-generator conventions" section of `.cursor/rules/testing-coverage.mdc`.
- Use only variables defined in that file before any analysis or generation.

Expected config keys:

- `project_root`
- `kmp_module_dir`
- `repository_dir`
- `common_main_dir`
- `common_tests_dir`
- `test_framework`
- `test_doubles_strategy`
- `coroutines_test_lib`
- `flow_test_lib`

## Hard constraints

- Generate tests only inside `common_tests_dir`.
- Target repository code in `common_main_dir` and `repository_dir`.
- Do not create UI or instrumented tests.
- Do not alter production code unless the user gives explicit confirmation.
- Use only APIs compatible with shared KMP tests (`commonTest`).
- Write all output in English (US).

## Workflow

### 0) Version Catalog & Dependency Audit (Mandatory)

Before analyzing any code or generating any test, you MUST inspect the project's dependency tree to determine the exact versions of the tools in use:
1. Read `gradle/libs.versions.toml` if it exists. This is the primary source of truth.
2. Scan root and module-level `build.gradle.kts` files.
3. Extract and pin the exact major/minor versions of:
   - Test Framework (kotlin.test or JUnit 5)
   - Mocking Library (Mokkery vs MockK)
   - Coroutines & Flow Test Libraries (kotlinx-coroutines-test version)
   - Coverage Tool (Kover version)
4. Adapt all generated imports, annotations, and test builders to match these resolved versions exactly. Never use deprecated APIs or newer APIs not supported by the resolved versions.

### Onboarding & Missing Library Protocol (Interactive)
If any required library (such as a mocking library like Mokkery, or a quality tool like Kover/Detekt) is **not installed** in the project:
1. **Do NOT silently modify build files.**
2. **Proactive Installation Prompt:** Ask the user if they would like you to install the missing library. If they agree, write the required dependency/plugin declarations to `libs.versions.toml` and `build.gradle.kts` automatically.
3. **Graceful Fallbacks (If Declined or Skipped):**
   - **Mokkery / MockK:** Fall back to generating clean, hand-written **Fakes** (which require zero external dependencies).

### 1) Load and validate configuration

1. Read `.cursor/rules/project-config.mdc`.
2. Resolve paths from config values; `project_root` is expected to be repo-relative (e.g. `.`). Treat any committed machine-specific absolute path (e.g. `/Users/<name>/...`) as a config smell and prefer the repo-relative root.
3. Validate that `repository_dir`, `common_main_dir`, and `common_tests_dir` exist.
4. If a required path is missing or ambiguous, stop and ask for confirmation.

### 2) Detect project testing patterns

1. Inspect existing tests in `common_tests_dir` for:
   - test framework (`test_framework`)
   - naming conventions
   - assertions style
   - coroutine test setup (`coroutines_test_lib`)
   - flow test setup (`flow_test_lib`) when applicable (standard coroutines flow operators, no external flow testing libraries)
2. Inspect existing doubles strategy and compatibility with KMP:
   - `test_doubles_strategy` (Mokkery / Fakes)
3. Prefer Mokkery for mocks in `commonTests`. Use fakes when they provide simpler and more stable coverage, or as a fallback if no mocking library is installed.
4. If configured strategy is incompatible with shared KMP tests, stop and ask the user to confirm fallback strategy.

### 3) Analyze repositories

For each repository class in `repository_dir`:

1. Identify public methods and expected behaviors.
2. Identify dependencies (datasource/API/local store/mapper).
3. Identify contract outputs:
   - Domain models
   - `Result`/`Resource`
   - nullable/empty responses
4. Identify error paths and exception translation rules.
5. Map every decision branch so each gets a test:
   - `filter { ... }` predicates (need a case that passes AND a case that is filtered out)
   - optional/nullable parameters (test both null and non-null, e.g. `sorts`, `cursor`)
   - nullable payload fields and `?:` fallbacks
   - secondary calls inside `flatMapMerge` / `scan` / `flatMapConcat` (their success AND error paths)

#### Edge-case and crash discovery (mandatory)

While analyzing, actively look for constructs that crash at runtime and design tests that exercise them:

- `.first()` / `.last()` / `.single()` on a collection that can be empty (e.g. an upstream call returned `Error`/empty) -> `NoSuchElementException`.
- `indexOf(...)` / `find { ... }` whose result is used as an index without a `-1` guard, or `list[index]` writes/reads with an unvalidated index -> `IndexOutOfBoundsException`.
- `!!` non-null assertions, unchecked casts, and `Map[key]!!` lookups.
- Accumulation over derived data (`scan`) where one branch produces inconsistent state.

For each such construct, create a test that drives the upstream into the dangerous state (empty/error/mismatched id). This is exactly the class of bug that "happy-path only" suites miss.

### 4) Generate test files

Create tests under `common_tests_dir` mirroring package structure.

For each repository method, generate tests that cover:

- happy path (ALWAYS include it, even when an error-path test already exists)
- datasource/API failure (top-level AND any secondary/nested call)
- exception handling
- empty/null payload handling
- every conditional branch identified in step 3, item 5 (filter pass + filter drop, null + non-null params)
- edge-case / crash scenarios identified in "Edge-case and crash discovery"
- DTO -> Domain mapping
- `Result`/`Resource` propagation
- relevant interaction checks (single call, correct parameters, no unwanted calls)

Apply these rules:

- Arrange-Act-Assert structure in every test, marked with `// arrange` / `// act` / `// assert` comments.
- Test names: follow the project's existing convention; if none, use backtick descriptive sentences in English, e.g. `` `method should <behavior> when <condition>` ``.
- Assert concrete generic types, never wildcards: use `assertIs<{{SuccessResultType}}<List<{{Domain}}>>>` and assert the concrete list, not `List<*>`. Wildcards weaken type-safety and hide mapping/type regressions.
- When capturing a request/query object to verify its fields, first unwrap it with `requireNotNull` (e.g. `val query = requireNotNull(capturedRequest)`), then assert each field on the non-nullable reference. Never write `assertEquals(null, captured?.field)` - it passes when `captured` is null and yields a false positive that hides a missing/un-built request.
- Avoid internal implementation coupling.
- Avoid shallow tests: a pure no-arg delegation check (`verify { collaborator() }` with no arguments, branch, return value, or state change) adds little value. Prefer asserting argument forwarding (the right value reaches the right collaborator), routing/branch selection, returned values, or emitted state.
- Use deterministic test data and reusable private helpers to avoid duplicated arrange blocks.
- For Flows: use standard Kotlin Coroutines flow testing patterns. For single-emission/cold flows, collect with `.first()`. For multi-emission/hot flows, collect with `.toList()` or collect in a background coroutine using standard Coroutines APIs (to avoid hanging). Do not use external flow testing libraries.
- Assert state by value, not identity, when the class under test rebuilds the wrapper. Helpers like `updateWith { Result.Success(it.data) }` emit a NEW `Result` instance, so use `assertEquals`, never `assertSame`/referential checks, on the resulting state.
- Hot flows with no buffer/replay (`MutableSharedFlow(replay = 0, extraBufferCapacity = 0)`) DROP a value emitted while no collector is active - it is not buffered or replayed. Subscribe the collector BEFORE triggering the emit (e.g. launch it on `backgroundScope` and `runCurrent()` so it subscribes), then act, then assert. Collecting after the emit will hang.

### 5) Validate generated tests

1. Confirm all generated test files are under `common_tests_dir`.
2. Confirm no production files were edited.
3. Confirm imports and setup match existing project style.
4. Confirm only shared-compatible APIs were used.
5. Run the tests (e.g. `:<module>:jvmTest --tests "<package>.*"`) and confirm they pass before reporting done.
6. If tests fail: fix only the generated test code (never production code). Re-run once. If still failing after a second attempt, stop, report the exact failure to the user, and ask for guidance before continuing.

### 6) Handle crashes discovered in production code

When edge-case analysis reveals a real crash in production code:

1. Do NOT silently change production code. The constraint "do not alter production code without explicit confirmation" wins.
2. Surface the crash explicitly to the user: the file, the line, the exception, and the triggering scenario.
3. Offer two paths and let the user choose. **Recommend the first.**
   - **Fix + verify (recommended):** harden production so the failure flows through the project's Result/Resource error channel instead of throwing (e.g. `firstOrNull()` instead of `first()`, guard `index != -1`, handle/ignore orphan children), then write the test asserting the project's `Error` result is emitted. Repositories should not throw for recoverable network/data issues - propagating failures via Result is the architecture contract.
   - **Pin current behavior (last resort):** only when the user declines the fix. Add a regression test using `assertFailsWith<...> { ... }` that documents the crash, with a comment stating it guards a known bug and must be updated to assert the emitted `Error` result once production is fixed.
4. Do NOT codify a crash as expected behavior by default. If the user does not respond, leave the crash flagged in the summary with the recommended fix; only add the `assertFailsWith` pin if explicitly asked, and never present it as normal happy/error-path coverage.

## Test template

Replace every `{{placeholder}}` with values detected from the project. Mock the dependency, drive answers with the configured `test_doubles_strategy`, run inside the coroutine test builder, collect the flow with the project's terminal operator, and assert the project's Result/Resource type.

### `{{flowTerminal}}` decision table

| Flow emission pattern | `{{flowTerminal}}` value |
|---|---|
| Single emission (suspend fun returning Flow) | `.first()` |
| Multi-emission / accumulation (`scan`, `flatMapMerge`) | `.toList().last()` |

```kotlin
@OptIn(ExperimentalCoroutinesApi::class)
class {{RepositoryName}}Test {

    @Test
    fun `{{method}} should return success`() = runTest {
        // arrange
        var capturedArg: {{ArgType}}? = null
        val source = mock<{{SourceName}}> {
            everySuspend { {{sourceMethod}}(any()) } calls { ({{arg}}: {{ArgType}}) ->
                capturedArg = {{arg}}
                {{successResultFactory}}
            }
        }

        // act
        val result = {{RepositoryName}}(source).{{method}}({{input}}){{flowTerminal}}

        // assert: request parameters (unwrap first so a missing request fails the test)
        val arg = requireNotNull(capturedArg)
        assertEquals({{expectedArg}}, arg.{{argField}})
        // assert: mapping + propagation (concrete generic type, no wildcards)
        val success = assertIs<{{SuccessResultType}}>(result)
        assertEquals({{expectedDomain}}, success.{{valueAccessor}})
    }

    @Test
    fun `{{method}} should return error`() = runTest {
        // arrange
        val source = mock<{{SourceName}}> {
            everySuspend { {{sourceMethod}}(any()) } calls { (_: {{ArgType}}) ->
                {{errorResultFactory}}
            }
        }

        // act
        val result = {{RepositoryName}}(source).{{method}}({{input}}){{flowTerminal}}

        // assert
        val error = assertIs<{{ErrorResultType}}>(result)
        assertEquals({{expectedError}}, error.{{errorAccessor}})
    }
}
```

For multi-emission flows (e.g. `scan`-based accumulation), collect with `.toList().last()` instead of `.first()`.

For a discovered crash, the **recommended** path (after hardening production with user confirmation) is to assert the project's `Error` result is emitted, not a thrown exception:

```kotlin
// assert: failure is propagated through the Result/Resource error channel
val result = {{RepositoryName}}(source).{{method}}({{input}}).toList().last()
assertIs<{{ErrorResultType}}>(result)
```

Only when the user declines the production fix, pin the current crash as a temporary, clearly-commented regression guard:

```kotlin
// LAST RESORT: pins a known production crash. Update to assert the emitted Error result once production is fixed.
assertFailsWith<{{ExpectedException}}> {
    {{RepositoryName}}(source).{{method}}({{input}}).toList()
}
```

## Mokkery imports guide (commonTests)

Use these imports in generated tests when using Mokkery:

```kotlin
import dev.mokkery.mock
import dev.mokkery.every
import dev.mokkery.everySuspend
import dev.mokkery.verify
import dev.mokkery.verifySuspend
import dev.mokkery.answering.returns
import dev.mokkery.answering.calls
import dev.mokkery.matcher.any
```

For coroutine-heavy repositories, keep:

```kotlin
import kotlinx.coroutines.test.runTest
```

For Flow assertions, use the terminal operators from `kotlinx.coroutines.flow`:

```kotlin
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.toList
```

For crash/edge-case regression tests:

```kotlin
import kotlin.test.assertFailsWith
```

## Quality checklist

- [ ] Tests are created only in `common_tests_dir`.
- [ ] No UI/instrumented tests were generated.
- [ ] No production code was changed (unless explicitly confirmed).
- [ ] Naming uses backtick descriptive English sentences (not `deveX_quandoY`).
- [ ] Arrange-Act-Assert is explicit and readable (`// arrange` / `// act` / `// assert`).
- [ ] Happy path is present for EVERY public method.
- [ ] Every conditional branch is exercised (filter pass + drop, null + non-null params).
- [ ] Failures, exceptions, empty/null, mapping, and Result/Resource are covered.
- [ ] Result/Resource assertions use concrete generic types (e.g. `Success<List<DomainModel>>`), never wildcards (`List<*>`).
- [ ] Captured request/query objects are unwrapped with `requireNotNull` before asserting fields; no `assertEquals(null, captured?.field)` false-positive assertions.
- [ ] Nested/secondary call error paths (inside `flatMapMerge`/`scan`) are covered.
- [ ] Crash-prone constructs (`first()`/index lookups/`!!`) have edge-case tests, and any real crash was flagged per the crash protocol. Discovered crashes are NOT codified as expected via `assertFailsWith` by default - the recommended path asserts the emitted `Error` result after hardening.
- [ ] Interaction validations are present when behavior requires them.
- [ ] No shallow no-arg delegation tests (pure `verify { x() }` with no args/branch/return/state); delegation tests assert argument forwarding or routing.
- [ ] State assertions use `assertEquals` (value), not referential identity, when the SUT rebuilds the `Result`/wrapper.
- [ ] No-buffer/replay-0 `MutableSharedFlow` emissions are collected by a subscriber registered BEFORE the emit.
- [ ] No Android/JVM-only API is used in shared tests.
- [ ] Test style matches existing project conventions.
- [ ] Generated tests were run and pass.
- [ ] Any ambiguity was escalated with a confirmation request.

## Ambiguity protocol

Stop and ask for confirmation when:

- `test_framework` differs from current repository pattern.
- `test_doubles_strategy` is incompatible with shared KMP tests.
- `common_tests_dir` or `repository_dir` cannot be resolved.
- Mokkery is not configured in the module and the user still requests Mokkery-based mocks.
- Existing project has conflicting naming or test setup conventions.

## Input repository -> output tests examples

### Example 1 - list mapping with a conditional filter

Input repository:

- `ItemRepository.getItems()`
- Depends on a single data source
- Returns a Result/Resource flow of domain items
- Maps `results.filter { it.<field> != null }.map { it.toDomain() }`

Output tests:

- success mapping valid entries to domain
- keep only entries that pass the filter (case that passes + case that is dropped)
- error when the source fails
- empty list when the source returns no results

### Example 2 - derived flow with crash-prone constructs

Input repository:

- `NodeRepository.getNode(id)`
- Resolves children via a secondary call inside `flatMapMerge` + `scan`
- Uses `children.first()` and `list[indexOf(...)]` (crash-prone)

Output tests:

- happy path resolving and attaching children (collect with `.toList().last()`)
- error when the source fails (assert the emitted `Error` result)
- `first()` on empty and `indexOf == -1` are crash-prone. Surface these to the user and recommend hardening (`firstOrNull()`, guard `index != -1`) so the repository emits the project's `Error` result; then assert that emitted `Error`. Do NOT default to `assertFailsWith<NoSuchElementException>` / `assertFailsWith<IndexOutOfBoundsException>` - a thrown exception codifies a crash as expected behavior and conflicts with the Result-propagation architecture. Pin with `assertFailsWith` only as a temporary last resort if the user declines the fix.

### Example 3 - optional parameters mapped into a request

Input repository:

- `SearchRepository.search(cursor, sorts)`
- Optional parameters mapped into a request object

Output tests:

- success asserting both the captured request and the mapping
- null cursor when not provided
- null sorts when not provided (null branch)
- provided sorts mapped into the request (non-null branch)
- error when the source fails
