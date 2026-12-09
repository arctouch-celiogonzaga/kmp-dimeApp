---
name: android-crash-analysis
description: >-
  Native Android crash/ANR skill with two modes. Primary (proactive): after
  implementing or changing code, run the app on a device and hunt crashes the
  change introduced (adb logcat -b crash, mobile_list_crashes, mobile_get_crash)
  instead of stopping at "it compiles". Secondary (reactive): analyze an existing
  stack trace, map the failing frame to app code, and propose a minimal fix plus
  a regression test that covers the real trigger. Pulls production crashes from
  the Firebase Crashlytics MCP (crashlytics_get_issue, crashlytics_list_events)
  when connected, local device crashes via android-mcp, or a pasted trace. Use
  for fatal exceptions, force-closes, ANRs, and post-implementation verification.
metadata:
  tags: android, debug, crash, stacktrace, exception, anr, kotlin, mobile
---

# Android crash analysis

## When to use

- **After implementing or changing code** - run the app to catch crashes the
  change introduced, before declaring the work done (primary, highest-value use).
- The app force-closes, throws a `FATAL EXCEPTION`, or shows an ANR.
- You have (or can obtain) a stack trace to analyze.
- Routed here by [`android-debug`](../android-debug/SKILL.md); can also be used directly.

For non-crashing wrong behavior use
[`android-log-debug`](../android-log-debug/SKILL.md).

## Two modes

Pasting a stack trace into any capable model already yields a fix - the reactive
mode is largely commodity, and the skill's value there is workflow discipline
(minimal fix, no empty catch, a guard that covers the real trigger). The
non-commodity value is the **proactive** mode: only running the app surfaces a
crash a code change just introduced.

- **Proactive (post-implementation) - primary.** A device/emulator is reachable
  and you just changed code. Use
  [`android-device-runtime`](../android-device-runtime/SKILL.md) to install/run
  the app, exercise the changed flows, and check for new crashes in the crash
  buffer (`adb logcat -b crash` / `mobile_list_crashes`). If a crash appears,
  continue with the workflow below on that trace. If none appears on the exercised
  paths, report exactly which flows were verified (coverage is only what you
  actually ran).
- **Reactive (trace analysis) - secondary.** You already have a crash/trace (e.g.
  from Crashlytics). Do not stop at static inference: **if a device is reachable,
  reproduce first** - reinstall a **debug** build, run the failing flow, and read
  `adb logcat -b crash`. A debug repro gives a **non-obfuscated** trace with real
  symbol names plus a before/after for the guard, which is what turns "strongest
  candidate" into a confirmed root cause. Fall to static-only inference only when
  reproduction fails; then label the root cause explicitly as **unconfirmed**.
  Device interaction (including the **device gate**) is delegated to
  [`android-device-runtime`](../android-device-runtime/SKILL.md): it checks for a
  device before claiming none, and stops to ask if you said one is running but it
  cannot be seen. Pick the reproduction approach that fits the crash class (see
  below) - "reproduce" is not always "run the flow once".

## Reproduction strategy by crash class

"Reproduce first" does not always mean "run the failing flow once". Match the
strategy to the crash class, and never equate *cannot reproduce the exact
production event* (that user's device/session) with *cannot confirm the
mechanism* (usually cheap to confirm locally):

| Crash class | How to reproduce / confirm |
| --- | --- |
| **Deterministic** - NPE on a tap, `!!`, cast, illegal state on a known action | Run the failing flow once on a **debug** build; the crash fires directly. |
| **Accumulation / threshold** - OOM, memory leaks, an unbounded back stack or collection, oversized saved state | Do **not** click the UI N times. Generate a targeted **instrumented test** with [`android-instrumented-test-generator`](../../testing/android-instrumented-test-generator/SKILL.md) that drives the offending mechanism in a loop and asserts the growing quantity (e.g. a back-stack size, a saved-state `Bundle` byte size, an object/entry count), or add debug instrumentation that logs that quantity. The same test doubles as the **guard**. |
| **Device/OS-specific** - one vendor, API level, or hardware | May be genuinely infeasible locally - say so, rely on strong static evidence plus targeted logging, and do not claim runtime confirmation. |

For accumulation crashes especially, confirmation is a **measurement, not a manual
repro**: a debug-build log or an instrumented assertion on the growing quantity
confirms the mechanism without reproducing the user's exact session. Reach for
that instead of stopping at "could not reproduce".

## Step 0 - Obtain the crash report

Prefer automated retrieval, fall back to manual paste. Pick the source by origin:

**A) Firebase Crashlytics MCP - production/field crashes (e.g. from a Jira ticket
referencing a Crashlytics issue).** Use the
[`firebase-crashlytics`](../firebase-crashlytics/SKILL.md) skill to locate the
correct build's App ID and pull the issue's events/stack trace, then continue the
analysis here.

**B) Local device/emulator crash** - via
[`android-device-runtime`](../android-device-runtime/SKILL.md) (`android-mcp`):

1. `mobile_list_available_devices` -> pick the device id.
2. `mobile_list_crashes` (with `device`) -> list available crash report ids.
3. `mobile_get_crash` (with `device` + `id`) -> full crash report.

**C) manual fallback:** ask the user to paste the full stack trace, e.g.
from `adb logcat -b crash` or the Android Studio Logcat crash entry. Do not
proceed with a partial trace; ask for the complete `Caused by` chain.

Rule of thumb: **Crashlytics MCP** for production/field crashes, **android-mcp**
for a local repro, **paste** as the last resort.

## Obfuscation and release-only crashes

A production trace from Crashlytics is R8-obfuscated. Separate two different
problems and do not jump to the heavy path:

- Obfuscation can either (a) make the trace hard to **read**, or (b) be the
  **cause** of a release-only crash. Most crashes are neither: NPE,
  `IndexOutOfBounds`, and `IllegalState` in app logic are not minification bugs.
- **Default path - debug repro.** Reproducing on a debug build yields real symbol
  names, which solves reading problem (a) for anything reproducible - no mapping
  file needed. Prefer this.
- **Escalate to a release/minified build + `mapping.txt` retrace only** when
  signals point to minification as the *cause*:
  - the crash reproduces on a release/minified build but **not** in debug, or
  - exception patterns typical of missing R8 `keep` rules: `ClassNotFoundException`,
    `NoSuchMethodError` / `NoSuchFieldError`, reflection or JSON (Gson/Moshi) on
    model classes, `ClassCastException` only after minify, a missing `@Keep`.
- **Confirm gate.** If it is unclear whether obfuscation is the cause, ask the
  user before doing the slower release-build path. Do not make release-build the
  default.
- **Reading an un-reproduced production trace.** Retrace it with the build's
  `mapping.txt` (`app/build/outputs/mapping/<variant>/mapping.txt` for a local
  build, or the archived/CI mapping for a shipped version) via the R8 `retrace`
  tool. If the mapping is unavailable, flag it as a prerequisite - do not guess
  the deobfuscated frames.

## Workflow

The order is **adaptive**, keyed on whether the trace is readable - cheap,
high-signal steps first, and a **blocking reproduction gate** before any fix.

```mermaid
flowchart TD
  S["1. Read trace + classify (readable? crash class?)"] --> R{"Trace readable?"}
  R -->|Yes| C["2. Read referenced app-frame code (cheap) -> trigger + repro path"]
  R -->|"No (R8-obfuscated)"| DR{"Regain readability"}
  DR -->|"mapping.txt available"| MT["2a. Retrace prod trace with mapping.txt (cheapest; required if release-only)"]
  DR -->|"reproducible in debug (not release-only)"| RP["2a. Reproduce on debug build -> fresh readable trace"]
  DR -->|neither| ASKM["STOP: ask user for mapping.txt (build/outputs/mapping, CI, Play Console)"]
  MT --> C2["read referenced code with real symbols"]
  RP --> C2
  C2 --> G
  C --> G{"3. Reproduction gate (blocking)"}
  G -->|"reproduced / mechanism confirmed / user-approved unconfirmed"| NR["4. Read non-referenced code only if still needed"]
  G -->|cannot| STOP["STOP: state known/unknown, ask user"]
  NR --> F["5. Fix + guard"]
  F --> V["6. Verify at runtime"]
```

### 1) Read the trace top-down and assess readability

- Identify the exception type and message on the first line.
- Follow the **`Caused by:`** chain to the innermost/root exception.
- Find the **first frame in app code** (the project package), skipping framework
  and library frames - that frame is where to look first.
- Note the thread (main vs background) and, for ANRs, what blocked the main thread.
- **Assess readability.** If the app frames are obfuscated/meaningless, regain
  readability before investing in reading code. Two first-class paths (not
  interchangeable - see "Obfuscation and release-only crashes"):
  - **Retrace with `mapping.txt`** - cheapest (no device/build); deobfuscate the
    existing production trace. This is the **required** path when the crash is
    release-only / minification-caused, since a debug build would mask it. If the
    mapping is not at hand, **STOP and ask the user for it** (point to
    `app/build/outputs/mapping/<variant>/mapping.txt`, CI artifacts, or Play
    Console) - a missing mapping is a prerequisite, not a guess.
  - **Reproduce on a debug build** - richer (readable trace + before/after + local
    repro) when the crash is plausibly reproducible in debug and not release-only.
  - Preference: if a mapping is readily available, retrace first to regain
    readability cheaply, then decide whether a debug repro is still warranted;
    otherwise ask for the mapping or take the debug-repro route.

### 2) Localize - referenced code first

Open the app frame(s) the trace points at (cheapest, highest signal) and read the
surrounding logic. Map the exception to a concrete cause (null dereference,
index/bounds, cast, illegal state, uncaught coroutine exception, main-thread I/O
for ANR, etc.) and derive the concrete **reproduction path** from them. Do not
guess a cause the trace does not support. Defer reading non-referenced code until
after the gate (step 4).

### 3) Reproduction gate (blocking, before any fix)

Determine the input/state that reaches the failing frame, then attempt to
reproduce / confirm per the crash class (see "Reproduction strategy by crash
class"): deterministic -> run the flow on a debug build; accumulation/threshold
-> instrumented test or debug-log measurement of the growing quantity;
device/OS-specific -> may be infeasible. If the trigger is unclear from the trace
alone, hand off to [`android-log-debug`](../android-log-debug/SKILL.md) to
instrument the path.

The gate **passes** only if one holds:

1. the crash is **reproduced**, or
2. the **mechanism is confirmed** via a targeted test/log measurement, or
3. the user **explicitly approves** proceeding - the fix is then labeled
   **UNCONFIRMED**.

If none hold, **STOP**: summarize what is known and unknown and ask the user
(help reproduce, provide a device, or approve an unconfirmed fix). Do not propose
a fix as if confirmed (`ArcTouch-Rule-05`, `ArcTouch-Rule-06`). Reading code
before the gate is allowed; only proposing/applying a fix is blocked. Run the
repro through [`android-device-runtime`](../android-device-runtime/SKILL.md),
whose **device gate** checks for a device before claiming none and stops to ask if
you said one is running but it cannot be seen. For an accumulation/threshold
crash, generate the measuring instrumented test with
[`android-instrumented-test-generator`](../../testing/android-instrumented-test-generator/SKILL.md).

### 4) Read non-referenced code only if still needed

A successful repro usually pinpoints the site, pruning how much surrounding code
you must read. Expand to non-referenced code only when the gate left a real gap.

### 5) Fix and guard

- Propose the smallest fix at the root cause, not a blanket `try/catch` that
  swallows the exception (`ArcTouch-Rule-09`).
- Add a regression test that reproduces the crash's failure mode and passes after
  the fix (Beyonce Rule). The guard MUST cover the **actual trigger/site** of the
  crash. If the crash is at the UI layer (e.g. a `!!` in a Composable) but the
  test can only reach the ViewModel, say so explicitly: the guard is partial and
  would NOT catch the same crash if reintroduced - flag the coverage gap instead
  of implying it is guarded.
- For an accumulation/threshold crash, the instrumented test that measured the
  growing quantity (see "Reproduction strategy by crash class") is the guard:
  assert the quantity stays bounded after the fix.

### 6) Verify at runtime

Do not stop at "it compiles". Via
[`android-device-runtime`](../android-device-runtime/SKILL.md), rerun the exact
repro and confirm in `adb logcat -b crash` / the crash buffer that the crash is
gone and no new crash appeared on the exercised path. For a
**minification-caused** bug, verify on the **release/minified** build - a debug
run would not exercise the failure; otherwise a debug build is fine. If no device
is reachable, state that runtime verification was NOT performed - never claim
"should work" (`ArcTouch-Rule-05`).

### 7) Report the outcome

Emit a reviewer-facing summary with
[`android-change-report`](../android-change-report/SKILL.md): reproduction, root
cause, the fix, the verification result (with numbers), and visual evidence - see
Reporting below.

## Hard constraints

- Work only from real trace evidence - never invent frames, messages, or `Caused by` chains.
- Do not equate "cannot reproduce the exact production event" with "cannot confirm
  the mechanism" - confirm the mechanism with a targeted test or debug-log
  measurement before falling back to unconfirmed static inference.
- Do not silence crashes with empty catch blocks or by disabling the failing path.
- Keep the fix minimal; no drive-by refactors (`ArcTouch-Rule-03`).
- Never expose secrets or PII when quoting logs or traces.
- Write all output in English (US).

## Reporting

Summarize the technical findings: exception type, root `Caused by`, the app frame
`file:line`, the trigger, the proposed minimal fix, and the regression test that
guards it. Then produce the **reviewer-facing** outcome with
[`android-change-report`](../android-change-report/SKILL.md) (reproduction, root
cause, what changed, verification with numbers, before/after evidence) so it is
copy-pasteable into the PR description.
