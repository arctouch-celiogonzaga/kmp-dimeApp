---
name: android-device-runtime
description: >-
  Shared primitive for interacting with a connected Android device/emulator:
  find and gate on a device, install and launch the app, drive it to reproduce a
  flow (Android CLI when installed), collect logcat / the crash buffer via adb,
  and capture evidence (screenshots, screen recordings). Use standalone to run a
  build, verify a change on-device, smoke-test a flow, or capture visual evidence
  for a PR; or as a step for android-debug, android-log-debug, and
  android-crash-analysis, which delegate all device interaction here.
metadata:
  tags: android, device, emulator, adb, android-cli, logcat, evidence, screenshot, mobile
---

# Android device runtime

Reusable device-interaction primitive. It centralizes the "talk to a real
device/emulator" mechanics that the debug skills used to each re-describe, so the
behavior (especially the **device gate** and **safe capture**) is consistent and
usable on its own.

## When to use

- Reproduce a flow on a device to gather runtime evidence (logcat, crash buffer).
- Verify a change on-device after implementing it (does the app still run, is the
  bug gone) instead of stopping at "it compiles".
- Capture **visual evidence** (screenshot / short recording) for a PR
  (`ArcTouch-Rule-05`).
- Smoke-test a build.
- Invoked by [`android-debug`](../android-debug/SKILL.md),
  [`android-log-debug`](../android-log-debug/SKILL.md), and
  [`android-crash-analysis`](../android-crash-analysis/SKILL.md) for the actual
  device steps.

This skill does not diagnose or fix; it runs the app and returns artifacts
(logs, crash traces, screenshots, recordings) for the calling skill or the user.

## Capability levels

- **Level 0 (no device):** nothing reachable, or the step needs human judgment
  (login, real gesture, external hardware) - the user runs it and pastes back.
- **Level 1 (adb + device/emulator):** the agent installs/launches and reads
  logcat itself via `adb`.
- **Level 2 (adb + Android CLI 1.1 or later):** the agent also reads the screen
  (`android layout`), drives the UI (`android input`) and takes screenshots
  (`android screen capture`).

Prefer the highest available level; fall back explicitly, never silently.

## 1) Device gate (always first)

Before doing anything on-device - and before ever claiming no device is
available - check for one:

```bash
adb devices
command -v android && android -V   # Level 2 needs 1.1 or later
```

- If a device/emulator is listed, pick it and continue. With more than one,
  pass `--device=<serial>` to every `android` command.
- If none is listed, ask before starting an emulator (`android emulator list`,
  then `android emulator start <avd>`); otherwise drop to Level 0 (ask the user
  to reproduce/paste).
- If `android` is missing or older than 1.1, say so and use Level 1.
- If the user said a device is running (e.g. an emulator) but the check does not
  list it, **STOP and ask** them to help (unlock, authorize USB debugging,
  reconnect) rather than proceeding on the assumption that there is no device.

## 2) Install and launch

- Build/install the debug build: `./gradlew installDebug` (or a variant-specific
  install task).
- Clear the log buffer and launch:

```bash
adb logcat -c
adb shell am start -n <applicationId>/<activity>
```

Confirm the app is in the foreground before driving it.

## 3) Drive and reproduce

- Agree on the exact steps that trigger the target flow, then drive them.
- Level 2: read the screen with `android layout --flat -o <file>.json`. Always
  pass `-o`: the first run installs a helper app and prints a notice to stdout
  ahead of the JSON. Then act with `android input`, using selectors on `text`,
  `desc`, `id` or `class` (case-insensitive substrings; `/regex/` for exact):

```bash
android input tap "text=Search settings" --match=first --wait=3000
android input text "wifi" "class=EditText" --wait=3000
android input key back   # also: scroll, swipe; see android input --help
```

  Each command prints a JSON `status` and exits 1 on `no_matches`. Re-read the
  layout after every action; if a tap succeeds but the screen does not change,
  tap the clickable parent's `center` with `adb shell input tap <x> <y>`.
- Level 1: `adb shell input tap <x> <y>` / `swipe` / `text`, with coordinates
  the user gives you.
- For accumulation/threshold behavior, repeat the mechanism the required number
  of times rather than assuming a single pass reproduces it.
- If a specific step needs human judgment (login, biometric, a real-world
  gesture, external state), ask the user to perform just that step, then resume.

## 4) Collect logs / crash

- Behavior/log evidence, filtered by the caller's session tag:

```bash
adb logcat -d -s <SESSION_TAG>:*
```

- Crash evidence:

```bash
adb logcat -d -b crash
```

- Return the captured output to the calling skill; do not fabricate or trim to
  fit a hypothesis.

## 5) Capture evidence

- Screenshot: `android screen capture -o <file>.png` (Level 1:
  `adb exec-out screencap -p > <file>.png`). Look at the PNG before citing it.
- Short recording for multi-step flows: `adb shell screenrecord` (the Android
  CLI has no recorder).
- Capture **before and after** the fix when the change is visual or behavioral,
  so [`android-change-report`](../android-change-report/SKILL.md) can embed the
  artifacts as reviewer evidence.
- Save artifacts to a path the report can reference; note the file paths in the
  handoff.

## Hard constraints

- Runtime interaction is **read-only diagnosis**: installing/launching the debug
  build and driving the agreed flow is fine, but do not change device or app
  state beyond what the repro needs, and do not modify production code here.
  The one expected side effect: the first `android layout` or `android input`
  installs `com.android.cli.interact.instrumentation` on the device. Mention it
  in the handoff.
- Never capture or log secrets, tokens, credentials, or PII. Redact before
  quoting logs; avoid screenshots of sensitive screens (or mask them).
- Never assert "no device" from assumption - run the device gate first.
- Do not claim a runtime result you did not observe; if you dropped to Level 0,
  say the run was performed by the user.
- Write all output in English (US).

## Handoff

Return to the caller (or the user): the device used, the exact steps run, the
captured logcat/crash trace, and the paths of any screenshots/recordings. For a
fix-verification run, state clearly whether the original failure was reproduced
and whether it is gone after the change.
