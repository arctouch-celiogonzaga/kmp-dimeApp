# KMP test-generator setup

Shared by `kmp-api-test-generator`, `kmp-repository-test-generator` and `kmp-viewmodel-test-generator`.
Each skill runs these sections at the steps that point here. Test conventions, source-set placement and
constraints are in the "KMP test-generator conventions" section of `.cursor/rules/testing-coverage.mdc`.

## 1. Dependency audit

Before reading code or generating tests, pin the versions the module uses:

1. Read `gradle/libs.versions.toml` if it exists; it is the source of truth.
2. Scan the root and module `build.gradle.kts` files.
3. Record the major/minor versions of the test framework (`kotlin.test`, JUnit 5 or Kotest), the mocking
   library (Mokkery or MockK), `kotlinx-coroutines-test`, Turbine (`app.cash.turbine`) if present, and the
   coverage tool (Kover or JaCoCo).
4. Write imports, annotations and test builders for those versions. Do not use APIs that are deprecated in
   them or newer than them.

## 2. Missing library

When a library the tests need is not in the module:

1. Do not edit build files without asking.
2. Ask whether to add it. Only after a yes, add the declarations to `libs.versions.toml` and the module
   `build.gradle.kts`.
3. If the answer is no, fall back:
   - Mokkery or MockK: hand-written fakes, which need no dependency.
   - Turbine: collect the flow into a list in a background coroutine and cancel that job before asserting.

## 3. Configuration

1. Read `.cursor/rules/project-config.mdc` and use only the keys the skill lists.
2. Resolve paths from `project_root`, which should be repo-relative (for example `.`). Treat a committed
   absolute path (for example `/Users/<name>/...`) as a config smell and use the repo-relative root.
3. Resolve the Gradle module: `gradle_module_path` when set, otherwise derive it from `kmp_module_dir`.
4. Check that `common_main_dir` and the skill's target directory exist. If `common_tests_dir` is missing,
   derive it by replacing `Main` with `Test` in `common_main_dir` and offer to create it.
5. If a required path is missing or ambiguous and cannot be derived, stop and ask.

## 4. Crashes found in production code

When edge-case analysis finds code that throws at runtime:

1. Do not change production code without explicit confirmation.
2. Report the file, line, exception and the scenario that triggers it.
3. Offer two paths and recommend the first:
   - Fix and verify: harden the code so the failure goes through the project's error channel instead of
     throwing (for example `firstOrNull()`, an `index != -1` guard, null-safe mapping or deserialization),
     then assert the error the skill names. Recoverable data and network failures should not throw.
   - Pin current behavior (last resort, only when the user declines the fix): add an
     `assertFailsWith<...>` regression test with a comment saying it guards a known bug and must change to
     assert the error once the code is fixed.
4. Never record a crash as expected behavior by default. If the user does not answer, leave the crash in
   the summary with the recommended fix, and never present a pinned crash as normal coverage.
