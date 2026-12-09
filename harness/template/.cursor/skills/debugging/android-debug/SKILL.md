---
name: android-debug
description: >-
  Evidence-based debugging router for native Android apps (Kotlin/Compose). The
  agent has no runtime/debugger/logcat access, so it triages a bug into crash,
  behavior, or performance and drives the right loop: instructing where to add
  logs, reading pasted logcat, or reading crash reports. Use when a user asks to
  debug, diagnose, or find the root cause of an Android bug, crash, ANR, wrong
  behavior, or jank.
metadata:
  tags: android, debug, logcat, crash, anr, performance, kotlin, compose, mobile
---

# Android debug router

## When to use

- A user reports an Android bug and wants help finding the root cause.
- You (the agent) cannot attach a debugger, read live state, or stream logcat.
- The fix requires runtime evidence the user must collect and paste back.

## Core principle

You debug from **evidence, not guesses**. Follow the five-step triage from
`ArcTouch-Rule-09`: **reproduce -> localize -> reduce -> fix -> guard**. Never
propose a fix before evidence confirms the hypothesis. If hypotheses stop
converging, stop and surface what is known and unknown (`ArcTouch-Rule-06`).

## Triage: pick the branch

Classify the bug first, then hand off to the specialized skill.

| Signal | Category | Route to |
| ------ | -------- | -------- |
| App terminates, `FATAL EXCEPTION`, stack trace, ANR dialog | **Crash** | [`android-crash-analysis`](../android-crash-analysis/SKILL.md) |
| Wrong values, unexpected state, flow that misbehaves without crashing | **Behavior** | [`android-log-debug`](../android-log-debug/SKILL.md) |
| Jank, dropped frames, slow startup, memory growth | **Performance** | `perfetto-trace-analysis` (via `android-skills` MCP; do not reimplement) |

When a bug spans categories (for example a crash triggered by bad state),
start with the crash to get the failing frame, then use the log loop to explain
how the state got there.

Diagram convention: `[[skill: name]]` = a skill (double brackets), `[verb]` = a
workflow step, `{...}` = a decision.

```mermaid
flowchart TD
    subgraph legend [Legend]
      LK[["skill: name"]]
      LW["workflow step"]
    end
    start["bug reported"] --> router[["skill: android-debug (router)"]]
    router --> triage["triage + reproduction gate"]
    triage -->|crash| crash[["skill: android-crash-analysis"]]
    triage -->|behavior| logskill[["skill: android-log-debug"]]
    triage -->|performance| perf[["skill: perfetto-trace-analysis"]]
    crash -->|production trace| crashlytics[["skill: firebase-crashlytics"]]
    crash --> repro{"reproduce / confirm?"}
    logskill --> repro
    repro -->|"run on device"| device[["skill: android-device-runtime"]]
    repro -->|"measure / guard"| itg[["skill: android-instrumented-test-generator"]]
    device --> fix["minimal fix"]
    itg --> fix
    fix --> guard["guard: regression test"]
    guard --> verify["verify at runtime"]
    verify -->|"not fixed"| repro
    verify -->|clean| report[["skill: android-change-report"]]
```

## Shared loop (all branches)

1. **Reproduce & collect** - agree on exact steps that trigger the failure every
   time, then gather evidence. The evidence artifact depends on the route: a
   **crash** -> stack trace from the crash buffer; a **behavior** bug ->
   logs/observed state; **performance** -> a Perfetto/system trace. Delegate the
   on-device mechanics (device gate, install/launch, drive, collect logcat/crash
   buffer, capture screenshots/recordings) to
   [`android-device-runtime`](../android-device-runtime/SKILL.md); if no device is
   reachable it falls back to the user reproducing and pasting.
   - **Device gate.** Never assert device absence from assumption - the device
     gate in [`android-device-runtime`](../android-device-runtime/SKILL.md) checks
     first (`mobile_list_available_devices` / `adb devices`) and, if you said a
     device is running but it cannot be seen, STOPs and asks rather than inferring.
   - **Attempt reproduction first.** If the failure cannot be reproduced, or no
     device is reachable, say so explicitly and ask - never slide into a fix
     labeled "should work" (`ArcTouch-Rule-05`, `ArcTouch-Rule-06`).
   - **Reproduction is a gate before proposing a fix.** The gate passes only when
     the failure is reproduced, the mechanism is confirmed via a targeted
     test/log, or the user approves proceeding (fix then labeled UNCONFIRMED);
     otherwise stop and ask. For crashes, the crash skill details this gate and
     the adaptive order around obfuscated traces
     ([`android-crash-analysis`](../android-crash-analysis/SKILL.md)).
2. **Localize** - narrow to the smallest layer (UI, ViewModel, repository,
   network, parsing, persistence) using the code plus the evidence.
3. **Reduce** - minimize the input/state that still reproduces the failure.
4. **Fix** - propose the smallest change targeted at the root cause
   (`ArcTouch-Rule-03`: no drive-by refactors).
5. **Guard** - add a regression test that fails before the fix and passes after.
   For a JVM-testable cause use the unit-test generators; when the guard must run
   on-device (Compose UI, or a measurement/accumulation guard), generate it with
   [`android-instrumented-test-generator`](../../testing/android-instrumented-test-generator/SKILL.md).
6. **Verify at runtime** - do not stop at "it compiles". Rerun the fixed flow via
   [`android-device-runtime`](../android-device-runtime/SKILL.md) and confirm
   (a) the original failure is gone and (b) no new crash appeared on the exercised
   path. If no device is reachable, state explicitly that runtime verification was
   NOT performed - never claim "should work" (`ArcTouch-Rule-05`).
7. **Report the outcome** - emit a reviewer-facing summary with
   [`android-change-report`](../android-change-report/SKILL.md): what was
   reproduced, the root cause, what changed, the verification result (with
   numbers), and visual evidence captured during reproduction/verification. It is
   copy-pasteable into the PR description.

## Hard constraints

- Do not alter production code beyond the minimal fix; instrumentation added for
  diagnosis is temporary and MUST be removed before the change is considered done.
- Never log secrets, tokens, credentials, or PII.
- Do not weaken or skip tests to force a pass.
- Do not invent APIs, log output, or crash frames - work only from real evidence
  (captured via `adb`, returned by MCP tools, or pasted by the user).
- Write all output in English (US).

## Handoff

After triage, read and follow the routed skill. If none fits (for example a
build/config failure), say so and debug directly using the shared loop rather
than forcing a branch.
