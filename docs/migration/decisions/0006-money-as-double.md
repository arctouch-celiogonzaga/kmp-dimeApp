# 0006: Money stays a Double

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

Core Data model 7 stores every `amount` as `Double`. `app/dimeTests/MoneySummingEquivalenceTests.swift` compares
totals by `bitPattern` (for example `testLogTotalsAreUnchanged`, `testShortcutInsightsAreUnchanged`), so
Android totals must be identical to iOS, bit for bit, for the same inputs and summation order.

## Options

1. **`Double`**, summed in the same order as iOS. No library needed.
2. **A decimal type** from a library. More exact, but the iOS fixtures would no longer match bit for bit.

## Decision

`Double`. Kotlin `Double` and Swift `Double` are both IEEE 754 binary64, so the same inputs summed in the same
order give the same bits.

## Consequences

- Shared code sums in the same order as the iOS code it ports. Sorting or parallel summing that changes the
  order is not allowed for totals.
- Characterization fixtures (S0-T07) store amounts as exact values (for example hex or full-precision strings),
  so the comparison is bit-exact.
- Any decimal conversion (receipt amounts, currency rounding) follows the iOS code exactly and is tested
  against the ported native cases.
- No decimal library is added.
