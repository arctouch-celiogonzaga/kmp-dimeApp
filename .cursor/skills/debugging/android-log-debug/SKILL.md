---
name: android-log-debug
description: >-
  Guided logcat debugging loop for native Android behavior bugs. The agent
  instruments the code with targeted logs, then collects logcat itself via adb
  when a device is available (driving the app with the Android CLI when installed),
  or has the user reproduce and paste as a fallback. It iterates to the root
  cause, adds a regression test, and removes the temporary logs. Use for wrong
  values, unexpected state, or misbehaving flows that do not crash.
metadata:
  tags: android, debug, logcat, logging, timber, kotlin, compose, viewmodel, mobile
---

# Android log-guided debugging

## When to use

- A flow produces wrong values or unexpected state but does **not** crash.
- Runtime evidence (log output) is needed to confirm the cause.
- Routed here by [`android-debug`](../android-debug/SKILL.md); can also be used directly.

For crashes use [`android-crash-analysis`](../android-crash-analysis/SKILL.md);
for jank/memory use Google's `android-profiler` skill
(`android skills add android-profiler --agent=cursor`).

## Automation-first

Prefer collecting evidence automatically over asking the user to paste it. The
on-device mechanics (device gate, install/launch, drive, collect) are provided by
[`android-device-runtime`](../android-device-runtime/SKILL.md), which picks the
highest available capability level:

- **Level 1 (adb + device/emulator):** runs `adb logcat` itself. No paste needed.
- **Level 2 (adb + Android CLI):** also drives the app to reproduce
  (read the screen, tap, type, screenshot).
- **Level 0 (fallback):** no reachable device, or the repro needs human
  judgment/login - the user reproduces and pastes logcat.

This skill owns the log-specific parts (what to log, the session tag, and
interpreting the output). See the user-facing walkthrough in [`README.md`](README.md).

## Step 0 - Detect the project logger (mandatory)

Before writing any log statement, inspect the project to match its convention:

1. Search for an existing logging library - **Timber** (`Timber.d(...)`,
   `Timber.tag(...)`), a project wrapper/`Logger` class, or plain
   `android.util.Log`.
2. Check `gradle/libs.versions.toml` and module `build.gradle.kts` to confirm
   what is actually available (do not add a logging dependency to debug).
3. **Fallback:** if nothing project-specific exists, use `android.util.Log`.

Match the detected logger, level helpers, and tag style. Do not introduce a new
logging mechanism just for diagnosis.

## Workflow

### 1) Form hypotheses

From the code and the bug description, list the 1-3 most likely causes and the
exact place each would show up (function, branch, state transition). State
confidence (H/M/L) when it affects where to look.

### 2) Instruct where and what to log

Give the user precise, copy-pasteable log statements. For each:

- **Location** - file and function (and the specific branch/line).
- **Tag** - one consistent, greppable tag for this session (e.g. `AT_DEBUG_<area>`).
- **Level** - `d` for tracing, `w`/`e` for suspected failures.
- **Payload** - the variables/state that discriminate between hypotheses:
  function inputs and outputs, state before/after a transition, branch taken,
  collection sizes, nullability, thread/dispatcher when concurrency is suspected.

Guidelines:

- Prefer few high-signal logs over blanketing the code.
- Log at boundaries (ViewModel <-> repository <-> data source) to localize the layer.
- For coroutines/flows, log emissions and the collecting scope.
- Never log secrets, tokens, credentials, or PII - redact or log a shape/hash instead.

### 3) Check for a device

Decide the collection path before anything else. Delegate the device gate to
[`android-device-runtime`](../android-device-runtime/SKILL.md), which checks with
`adb devices`, and - if you said a device is
running but it cannot be seen - STOPs and asks rather than falling back silently.
If a device is available, use the automated path (3a); otherwise use the manual
fallback (3b).

### 3a) Collect automatically (preferred)

Hand the on-device mechanics to
[`android-device-runtime`](../android-device-runtime/SKILL.md): install/launch the
debug build, drive the flow with the Android CLI (asking the user only for
human-only steps like login/gesture), and capture the buffer **filtered by this
session's tag**:

```bash
adb logcat -d -s AT_DEBUG_<area>:*
```

### 3b) Collect manually (fallback)

Ask the user to reproduce and paste logcat filtered by the session tag:

```bash
adb logcat -s AT_DEBUG_<area>:*
```

### 4) Interpret and iterate

Read the logcat (captured or pasted) against the hypotheses. Confirm or reject
each with the evidence, not by changing code. If inconclusive, add or move logs
and repeat. If the loop does not converge after a few iterations, stop and
summarize what is known/unknown (`ArcTouch-Rule-06`).

### 5) Fix and guard

Propose the smallest fix at the root cause and a regression test (guard) that
fails before and passes after (`ArcTouch-Rule-09`). Use the unit-test generators
for a JVM-testable cause; when the guard must run on-device (Compose UI, or a
measurement/accumulation guard), generate it with
[`android-instrumented-test-generator`](../../testing/android-instrumented-test-generator/SKILL.md).

### 5b) Verify at runtime

Do not stop at "it compiles". Rerun the flow via
[`android-device-runtime`](../android-device-runtime/SKILL.md) and confirm in
logcat that the behavior is now correct and nothing new broke on the exercised
path. If no device is reachable, state that runtime verification was NOT performed
- never claim "should work" (`ArcTouch-Rule-05`).

### 6) Clean up

Remove every temporary log statement added for diagnosis. The final diff must
contain only the fix and its test - no leftover instrumentation.

### 7) Report the outcome

Emit a reviewer-facing summary with
[`android-change-report`](../android-change-report/SKILL.md): what was reproduced,
the root cause, what changed, the verification result, and any visual evidence -
copy-pasteable into the PR description.

## Hard constraints

- Diagnostic logging is temporary and reversible; do not leave it in the codebase.
- Never log secrets or PII.
- No drive-by refactors while instrumenting (`ArcTouch-Rule-03`).
- Do not fabricate log output; work only from real logcat (captured via `adb`
  or pasted by the user).
- Automated collection is read-only diagnosis: installing/launching the debug
  build is fine, but do not change device/app state beyond what the repro needs.
- Write all output in English (US).

## Example loop

- Hypothesis: list renders empty because the repository maps an empty page.
- Instrument: `Log.d("AT_DEBUG_feed", "raw=${response.items.size} mapped=${mapped.size}")`
  at the repository mapping boundary.
- Collect: `./gradlew installDebug` + `adb shell am start`, then
  `adb logcat -d -s AT_DEBUG_feed:*` -> `raw=20 mapped=0`
  (fallback: user pastes the same line).
- Diagnosis: mapping is the culprit, not the network.
- Fix the mapper; add a repository test asserting non-empty mapping; remove the log.
