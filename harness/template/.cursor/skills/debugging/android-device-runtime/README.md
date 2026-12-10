# android-device-runtime

Cursor **agent skill** that centralizes interaction with a connected Android
device or emulator: find and gate on a device, install/launch the app, drive it
to reproduce a flow, collect logcat / the crash buffer, and capture evidence
(screenshots, recordings).

It is a **shared primitive**. The debugging skills delegate their device steps
here so the behavior is consistent, but it is equally useful on its own.

## Use it standalone

- **Run/verify a change on-device** after implementing it, instead of stopping at
  "it compiles".
- **Capture visual evidence** (screenshot or short recording) for a PR - this is
  what feeds [`android-change-report`](../android-change-report/SKILL.md).
- **Smoke-test** a build or reproduce a flow to gather logs.

## Use it as a step

[`android-debug`](../android-debug/SKILL.md),
[`android-log-debug`](../android-log-debug/SKILL.md), and
[`android-crash-analysis`](../android-crash-analysis/SKILL.md) call it for the
device gate, install/launch, drive/reproduce, log/crash collection, and evidence
capture. It diagnoses nothing itself - it returns artifacts for the caller.

## Capability levels

| Level | Requires | The agent can |
| ----- | -------- | ------------- |
| 0 | nothing (fallback) | ask you to reproduce and paste logs/screenshots |
| 1 | `adb` + device/emulator | install/launch and read logcat / crash buffer itself |
| 2 | `adb` + [Android CLI](https://developer.android.com/tools/agents/android-cli) 1.1+ | also read the screen, drive the UI and capture screenshots |

## Key behavior: the device gate

Before claiming no device is available, it runs `adb devices` and checks for
the `android` command. If you said a device is running but the check
cannot see it, it **stops and asks you** rather than silently falling back - the
failure mode that motivated extracting this skill.

## Guardrails

- Runtime interaction is read-only diagnosis; it does not alter production code
  or device state beyond the repro.
- Never captures/logs secrets, tokens, credentials, or PII; sensitive screens are
  avoided or masked.
- Never asserts "no device" from assumption.
- Never claims a runtime result it did not observe.

Aligned with `ArcTouch-Rule-05` (visual evidence), `ArcTouch-Rule-09`
(evidence-based debugging), and `ArcTouch-Rule-01` (safety/privacy).
