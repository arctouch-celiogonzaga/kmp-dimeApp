# android-debug

Cursor **agent skill** and entry point for an **evidence-based debugging workflow**
for native Android apps (Kotlin/Compose).

The agent cannot attach a debugger or read live state. This workflow works
around that: it triages the bug and gathers runtime evidence - collecting logcat
itself through `adb` when a device is reachable, or having you paste it as a
fallback - then iterates to the root cause with a minimal fix and a regression test.

## The workflow

`android-debug` is a **router**. It classifies the bug and delegates to a focused
skill; performance work reuses the existing `perfetto-trace-analysis` skill from
the `android-skills` MCP instead of reimplementing it.

Beyond reactive debugging, use it **proactively after implementing a change**:
the workflow ends by running the app and reading logcat / the crash buffer, so a
crash the change just introduced is caught before the work is called done -
instead of stopping at "it compiles". See
[`android-crash-analysis`](../android-crash-analysis/SKILL.md) (two modes).

The loop finishes with a **reviewer-facing outcome report**
([`android-change-report`](../android-change-report/SKILL.md)): a plain-language
summary of what was reproduced, the fix, the verification result (with numbers),
and visual evidence (screenshots/recording from
[`android-device-runtime`](../android-device-runtime/SKILL.md)) - copy-pasteable
into the PR description so a human reviewer can see how the conclusion was reached.

Diagram convention: `[[skill: name]]` = a skill (double brackets, keeps its real
`android-*` name), `[verb]` = a workflow step, `{...}` = a decision.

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

### Crash branch: adaptive order + reproduction gate

Inside [`android-crash-analysis`](../android-crash-analysis/SKILL.md), the order
adapts to whether the stack trace is readable, and a **blocking reproduction gate**
sits before any fix. An obfuscated (R8) trace is made readable first - either by
retracing the production trace with `mapping.txt` (cheapest, and required when the
crash is release-only) or by reproducing on a debug build; if neither is possible,
the agent asks you for the mapping file rather than guessing frames.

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

## Composed skills

| Category | Skill | What it does |
| -------- | ----- | ------------ |
| Router | [`android-debug`](SKILL.md) | Triage + shared loop (reproduce -> localize -> reduce -> fix -> guard) + guardrails |
| Crash / ANR | [`android-crash-analysis`](../android-crash-analysis/SKILL.md) | Two modes: proactively run the app after a change to catch new crashes, or analyze a crash report (via `firebase-crashlytics`, `android-device-runtime`, or a pasted trace) and map it to app code |
| Wrong behavior | [`android-log-debug`](../android-log-debug/SKILL.md) ([usage](../android-log-debug/README.md)) | Detect the project logger, add targeted logs, collect logcat via `adb` (or paste), iterate, then remove the temporary logs |
| Performance / jank | `perfetto-trace-analysis` (`android-skills` MCP) | Trace-based latency/jank/memory analysis (reused, not reimplemented) |
| Device interaction | [`android-device-runtime`](../android-device-runtime/SKILL.md) ([usage](../android-device-runtime/README.md)) | Shared primitive: device gate, install/launch, drive/reproduce, collect logcat/crash buffer, capture screenshots/recordings |
| Regression guard (on-device) | [`android-instrumented-test-generator`](../../testing/android-instrumented-test-generator/SKILL.md) ([usage](../../testing/android-instrumented-test-generator/README.md)) | Generate `androidTest` tests: Compose UI, Espresso, and measurement/accumulation guards |
| Reviewer report | [`android-change-report`](../android-change-report/SKILL.md) ([usage](../android-change-report/README.md)) | Emit a reviewer-facing outcome summary (reproduction, fix, verification, evidence), copy-pasteable into a PR |

## Prerequisites

- **Manual loop (always available):** you reproduce the bug and paste logcat /
  stack trace filtered by the agent's session tag. No MCP required.
- **`adb` + device/emulator (enables automation):** lets the agent collect
  logcat itself (`adb logcat -d -s <TAG>`), install/launch the debug build, and
  read crash buffers - no paste needed. There is no logcat MCP tool; automation
  comes from `adb` via the shell. See [`android-log-debug` usage](../android-log-debug/README.md).
- **`android-mcp` server (optional):** lets the agent drive the app to reproduce
  (`mobile_launch_app`, `mobile_take_screenshot`, `mobile_start_screen_recording`)
  and pull crash reports (`mobile_list_crashes`, `mobile_get_crash`). All of this
  device interaction is centralized in
  [`android-device-runtime`](../android-device-runtime/SKILL.md).
- **Firebase MCP + Crashlytics (optional, for production crashes):** the Firebase
  MCP (`firebase-tools`) exposes Crashlytics data tools when the `crashlytics`
  feature group is enabled (`"mcp", "--only", "crashlytics"` + `firebase login`).
  The [`firebase-crashlytics`](../firebase-crashlytics/SKILL.md) skill drives their
  use (finding the right build's App ID from `app/google-services.json`, pulling
  events/stack traces); the crash branch delegates production-crash retrieval to
  it. See [its setup guide](../firebase-crashlytics/references/setup.md) for
  the one-time setup.
- **`android-skills` MCP (only for the performance branch):** `perfetto-trace-analysis`
  is not a local file in this template - the router fetches it on demand from the
  `android-skills` MCP (`search_skills` / `get_skill`). If that server is not
  configured, capture a Perfetto/system trace and analyze it manually instead.

## Guardrails

- Diagnostic logs are temporary - the final diff contains only the fix and its test.
- Never log secrets, tokens, credentials, or PII.
- Smallest fix at the root cause; no drive-by refactors.
- Fixes ship with a regression test that fails before and passes after.
- Verify at runtime before calling it done; if no device is reachable, say runtime
  verification was not performed rather than claiming "should work".

Aligned with `ArcTouch-Rule-09` (evidence-based debugging), `ArcTouch-Rule-03`
(scope control), and `ArcTouch-Rule-06` (stop when not converging).
