---
name: android-change-report
description: >-
  Produce a concise, reviewer-facing outcome report for a change (bug fix or
  feature): what was reproduced/done, the root cause or intent, what changed, how
  it was verified (with concrete numbers), and visual evidence (screenshots or a
  short recording). Written for a human reviewer, not as internal reasoning, and
  copy-pasteable into a PR description. Use at the end of a debug/fix flow, after
  implementing a change, or standalone to summarize work for review. Composes with
  a PR-creation skill, which can paste the snippet into the PR body.
metadata:
  tags: android, report, pr, review, evidence, verification, handoff, mobile
---

# Android change report

Emits the "what a reviewer needs to know" summary at the end of a change. It does
**not** create a PR - it produces a Markdown snippet the user pastes into the PR
description (or that a future PR-creation skill consumes).

Motivation: instructions and diffs show *what* the code is, not *how the change
was validated*. A reviewer needs the outcome in plain language - "I reproduced X,
fixed it, then ran the flow 100x with no crash" - ideally with an image. This
skill standardizes that output.

## When to use

- At the end of a [`android-debug`](../android-debug/SKILL.md) /
  [`android-crash-analysis`](../android-crash-analysis/SKILL.md) /
  [`android-log-debug`](../android-log-debug/SKILL.md) flow.
- After implementing any change worth summarizing for review.
- Standalone, when asked to write up what was done for a PR or handoff.

## Inputs it pulls together

- The reproduction / what was done (from the debug flow or the implementation).
- Root cause (for a fix) or intent (for a feature).
- The diff: which files/behavior changed.
- Verification results: tests run and their outcome, with concrete numbers.
- Evidence artifacts (screenshots / recordings) captured via
  [`android-device-runtime`](../android-device-runtime/SKILL.md).

## Output format

Emit exactly these sections in Markdown, concise and reviewer-facing. Omit a
section only if truly not applicable, and never pad with internal reasoning.

```markdown
## Summary
<1-2 sentences: what this change does and why.>

## Reproduction / What was done
<Plain steps a human can picture. Fix: "Opened the manual, hopped tabs ~40x -> crash."
Feature: "Added the X screen reachable from Y.">

## Root cause / Intent
<One line. Fix: the mechanism. Feature: the goal.>

## What changed
<Bullet list of meaningful changes by file - not a diff dump.>

## Verification
<Concrete results with numbers. e.g. "Ran the flow 100x on emulator (API 35): no
crash." / "Instrumented guard red 42 -> green 3." / "./gradlew testDebugUnitTest: PASS.">

## Evidence
<Embedded screenshots/recording, before/after when visual or behavioral. Use a
Markdown image referencing the artifact path saved by android-device-runtime,
e.g. an exclamation mark + alt text + the screenshot path in parentheses.>

## Not verified / Risks
<What was NOT checked, unconfirmed assumptions, behavior changes to confirm.>
```

## Rules for a good report

- Write for a **human reviewer**: what was done and observed, not the agent's
  step-by-step reasoning or tool calls.
- Verification must be **concrete**: real commands/results and numbers, never
  "should work" (`ArcTouch-Rule-05`). If a run was not performed, say so in
  "Not verified".
- Include **visual evidence** for any user-facing change; capture before/after via
  `android-device-runtime` (`ArcTouch-Rule-05`). If no device was reachable, state
  that evidence was not captured rather than describing an imagined screenshot.
- Be honest about gaps in "Not verified / Risks" - partial guards, behavior
  changes needing product confirmation, platform/versions not exercised
  (`ArcTouch-Rule-012`).
- Never expose secrets, tokens, credentials, or PII in logs, paths, or images.
- This skill does not open PRs and does not modify code; it only emits the report.
- Write all output in English (US).

## Handoff

Return the Markdown snippet to the user to paste into the PR description. If a
PR-creation skill is available and the user wants it, hand the snippet over as the
PR body rather than pasting manually.
