# Characterization fixtures

Shared test data for the migration. The iOS tests and the Kotlin `commonTest` read the same JSON files, so a
ported rule is checked against the behavior of the shipping iOS app. Rules: `.cursor/rules/kmp-migration.mdc`,
section 4.

## Layout

- One folder per ledger area: `fixtures/<area>/`.
- One case per JSON file with four fields: `description`, `context`, `input`, `expected`.
- `fixtures/harness/` holds only the loader self-check. It is not a characterization case.

## Context

Pin everything the code reads from the environment: `timeZone`, `locale`, `firstWeekday`, `now`, and any app
setting (for example the main currency). Tests never depend on the machine's defaults.

## Money and floating point

Record the raw IEEE 754 bits and the formatted string in separate fields, for example
`"raw": "0x3fd3333333333334"` and `"formatted": "0.30"`. A formatting difference then fails on its own and does not
hide a calculation difference (decision 0006).

## Generating expected values from iOS

Expected values are produced by the iOS app, never written by hand from a spec:

1. Add a generation mode to the iOS unit test for the area, active only when the environment variable
   `DIME_EXPORT_FIXTURES` points to this folder. Without it, the test runs as before.
2. Run the iOS tests with that variable set. The test writes one JSON file per case.
3. Review the files in the PR. Changing an expected value needs human approval.

Adding the generation mode changes iOS test code, so each area does it in its own PR, protected by the existing
tests (human gate in `kmp-migration.mdc`). No area has been exported yet.

## Running

`./gradlew :shared:allTests`. Gradle passes the folder to the Android host tests as `DIME_FIXTURES_DIR` and to the
iOS simulator tests as `SIMCTL_CHILD_DIME_FIXTURES_DIR`. Kotlin tests load a folder with
`FixtureLoader.load("<area>")`.
