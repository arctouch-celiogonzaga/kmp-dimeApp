---
name: code-review-agent
description: Mandatory self-review checklist the AI runs before delivering any Kotlin/Compose/architecture change. Focuses on the semantic clean-code "20%" that ktlint/Detekt/Lint cannot catch. Use before presenting generated code, on request to review a diff, or as a final gate in any code-producing skill.
disable-model-invocation: false
---

# Code Review Agent

## Purpose

A mandatory mental checklist the AI runs **before delivering any code**. Automated linters
(`ktlint`, `detekt`, Android `lint`) cover ~80% - formatting, smells, platform issues. This skill owns
the remaining ~20%: semantic readability, naming, correct abstractions, and architecture intent that
tools cannot judge.

## When to run

- Before presenting any generated/edited Kotlin or Compose code.
- When the user asks to "review" a change or diff.
- As the final gate inside any other code-producing skill.

## Required reference rules

Read and apply (do not re-derive):
- `.cursor/rules/kotlin-clean-code.mdc`
- `.cursor/rules/architecture-konsist.mdc`
- `.cursor/rules/testing-coverage.mdc`
- `.cursor/rules/compose-performance.mdc` and `.cursor/rules/kmp-shared-code.mdc` (shared code)

## Review order (blocking first)

Report findings in this priority order; lead with blocking issues, never bury them after style nits:

1. **Correctness** - does it do the right thing for happy + edge + error paths?
2. **Safety/security/privacy** - no secrets/PII in logs, validation at boundaries, fail-closed.
3. **Scope creep** - only the requested files/behavior changed; no drive-by refactors.
4. **Business-rule assumptions** - any invented threshold/rule/transition? Flag it.
5. **Architecture/convention** - layer boundaries, package placement, naming (`architecture-konsist.mdc`).
6. **Hallucinated APIs/deps** - every symbol exists in the installed version.
7. **Test gaps** - behavior change without a test; regression test for fixed bugs; new logic left uncovered (Kover, `testing-coverage.mdc`). Coverage is a signal - verify assertions, not the percentage.
8. **Maintainability/readability** - the semantic 20% below.
9. **Performance** - Compose stability/recomposition (`compose-performance.mdc`), hot-path allocations.
10. **Readability/style** - defer to ktlint/detekt; flag only what tools miss.

## The semantic checklist (the 20% linters miss)

### Naming & intent
- [ ] Does each name reveal *intent*, not type/mechanism? (`remainingAttempts`, not `count2`.)
- [ ] Booleans read as predicates (`isEnabled`, `hasItems`)? Functions are verbs, classes are nouns?
- [ ] Would a new reader understand this without a comment explaining *what* it does?
- [ ] Are comments explaining *why* (intent/trade-off), not narrating *what*?

### Abstractions (KISS / YAGNI / SOLID)
- [ ] Is this the simplest solution that matches the existing pattern? (Minimal Match - no 5 lines where 1 works.)
- [ ] Any premature abstraction? (single-impl interface, unused generic, config flag with one value -> remove it.)
- [ ] Is each function single-purpose? (If its description needs "and", split it.)
- [ ] Is extraction earning its keep (readability/seam/boundary), not chasing a line count?

### Control flow & data
- [ ] `val` over `var`; read-only collections across boundaries?
- [ ] `when` exhaustive on sealed/enum (no `else` that hides new cases)?
- [ ] Guard clauses / early returns instead of deep nesting?
- [ ] No `!!`, no empty/silent `catch`, no swallowed exceptions?
- [ ] Right scope function, nested at most one level (`kotlin-clean-code.mdc`)?

### State & immutability
- [ ] UI state immutable; `MutableStateFlow`/`MutableList` not leaked across a boundary?
- [ ] Result/error modeled explicitly (sealed types / Result), not via nullable-as-error?

### Architecture intent (`architecture-konsist.mdc`)
- [ ] Each class in the package its responsibility dictates?
- [ ] Dependencies one-way toward the data layer (UI depends on domain/data; domain depends on data; data depends on neither)?
- [ ] Repositories (interface and impl) live in the data layer, and the UI reads data only through a repository?
- [ ] `ViewModel`s free of Android lifecycle types (`Context`/`Activity`/`Resources`/`Application`; not `AndroidViewModel`)?

### Compose (`compose-performance.mdc`) - if UI changed
- [ ] Composable params keep their instance between passes (no lists or models built inline in composition)? No `ImmutableList` or stability annotations added to collection-holding models (`compose-performance.mdc`, section 1)?
- [ ] `modifier: Modifier = Modifier` first optional param, applied once to the root?
- [ ] Lazy-list items have stable `key`s?
- [ ] Expensive work `remember`ed; derived state via `derivedStateOf`; reads deferred where high-frequency?

### Style and refactoring discipline
- [ ] Would the change pass `ktlintCheck` and `detekt` with the harness configs unchanged?
- [ ] Every `detekt` finding fixed at the root cause; no `@Suppress` without a stated reason, and no rule disabled globally to silence one violation?
- [ ] No wildcard or unused imports?
- [ ] No drive-by formatting, renames or restructuring outside the requested change?
- [ ] SOLID applied only where it removes real duplication or coupling, not speculatively?

### Verification honesty
- [ ] Did I state what was and was **not** verified (built? tests run? source checked)?
- [ ] No "should work" claims without evidence?
- [ ] For UI changes: is visual evidence provided or explicitly noted as pending?
- [ ] Is new/changed logic covered by behavior-asserting tests (not coverage-gaming)? Did `koverVerify` pass, or is the gap noted?

## Output format

Produce a compact report:

```
Decision: Approve | Approve with comments | Request changes | Block

Blocking (file:line):
- ...

Concerns:
- ...

Suggestions (non-blocking):
- ...

Verified: <commands/checks run + results>
Not verified: <explicit list>
```

If there are no blocking issues, say so explicitly with the evidence that supports approval - do not
emit a bare "LGTM".

## Stop conditions

- If a finding depends on an undocumented business rule, flag it as a Business Context Gap and ask the
  owner - do not invent the rule.
- If you cannot verify an API/symbol against the installed version, mark it unverified rather than asserting it.
