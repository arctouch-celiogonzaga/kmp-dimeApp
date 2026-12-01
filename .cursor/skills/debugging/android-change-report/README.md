# android-change-report

Cursor **agent skill** that produces a concise, **reviewer-facing outcome report**
for a change and returns it as a Markdown snippet to paste into a PR description.

It does not open PRs and does not modify code - it only emits the summary. It
**composes** with a future PR-creation skill, which can consume the snippet as the
PR body.

## Why it exists

A diff shows *what* the code is; a reviewer also needs *how the change was
validated*, in plain language - for example: "I reproduced the crash by hopping
tabs ~40 times, fixed it, then ran the flow 100 times with no crash," ideally with
a screenshot. This skill standardizes that output so every debug/fix flow ends
with review-ready evidence.

## Output sections

`Summary`, `Reproduction / What was done`, `Root cause / Intent`,
`What changed`, `Verification` (concrete numbers), `Evidence` (before/after
images or a recording), `Not verified / Risks`.

## Where it fits

- Called at the end of [`android-debug`](../android-debug/SKILL.md),
  [`android-crash-analysis`](../android-crash-analysis/SKILL.md), and
  [`android-log-debug`](../android-log-debug/SKILL.md).
- Pulls visual evidence from
  [`android-device-runtime`](../android-device-runtime/SKILL.md).
- Usable standalone to write up any change for review.

## Guardrails

- Reviewer-facing narrative, not internal reasoning or tool logs.
- Verification is concrete (commands, results, numbers) - never "should work"; if
  a run was not performed, it is listed under "Not verified".
- Visual evidence for user-facing changes; if no device was reachable, it says so
  instead of inventing a screenshot.
- Never exposes secrets or PII.

Aligned with `ArcTouch-Rule-05` (verification and visual evidence) and
`ArcTouch-Rule-012` (collaboration / PR description quality).
