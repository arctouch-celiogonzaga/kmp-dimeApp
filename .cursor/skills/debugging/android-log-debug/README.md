# android-log-debug

Cursor **agent skill** for debugging **non-crashing** Android behavior bugs
(wrong values, unexpected state, misbehaving flows) with a guided logcat loop.

It is the collaborative branch of the [`android-debug`](../android-debug/SKILL.md)
workflow: the agent instruments the code with targeted logs and, whenever a
device is reachable, collects logcat itself via `adb` - falling back to you
pasting it only when needed.

## How it works

```mermaid
flowchart TD
    hyp["Agent forms hypotheses from code + bug"] --> logs["Agent adds targeted logs (detected logger + session tag)"]
    logs --> dev{"adb devices?"}
    dev -->|yes| auto["Agent: installDebug, launch, reproduce (Android CLI), adb logcat -d -s TAG"]
    dev -->|no| manual["You: reproduce and paste logcat by tag"]
    auto --> read["Agent interprets logcat vs hypotheses"]
    manual --> read
    read -->|inconclusive| logs
    read -->|root cause found| fix["Minimal fix + regression test"]
    fix --> cleanup["Agent removes temporary logs"]
```

## Who does what

| Step | Automated path (device reachable) | Manual fallback |
| ---- | --------------------------------- | --------------- |
| Add logs | Agent | Agent |
| Build & install | Agent (`./gradlew installDebug`) | You |
| Reproduce | Agent via the Android CLI (you do login/gestures it cannot script) | You |
| Collect logcat | Agent (`adb logcat -d -s TAG`) | You (paste) |
| Diagnose & fix | Agent | Agent |
| Remove logs | Agent | Agent |

## Prerequisites

- **Manual fallback:** nothing special - you reproduce and paste logcat.
- **Automated path:** `adb` on `PATH` and a device/emulator connected
  (`adb devices` lists it). Optional: the
  [Android CLI](https://developer.android.com/tools/agents/android-cli) 1.1+ to
  let the agent drive the app (read the screen, tap, type, screenshot).

## How to use

1. Describe the bug and how to reproduce it. Point the agent at the screen/feature.
2. The agent proposes 1-3 hypotheses and adds targeted logs under a session tag
   (e.g. `AT_DEBUG_<area>`), using your project's logger (Timber / `android.util.Log`).
3. Let it collect evidence:
   - **Automated:** the agent installs, launches, reproduces (or asks you to do
     the one manual step it cannot script), and reads logcat itself.
   - **Manual:** run the command it gives you and paste the output.
4. The agent interprets the logs, confirms or rejects each hypothesis, and
   iterates until the root cause is clear.
5. It proposes the minimal fix plus a regression test, then removes every
   temporary log so the final diff is just the fix and its test.

## Example session

```text
You:   The feed screen shows empty even though the API returns items.
Agent: Hypothesis: the repository mapper drops items. Adding one log at the
       mapping boundary in FeedRepository.kt:
         Log.d("AT_DEBUG_feed", "raw=${response.items.size} mapped=${mapped.size}")
Agent: adb devices -> emulator-5554 found. Collecting automatically.
       ./gradlew installDebug && adb logcat -c
       (launch + reproduce via android input)
       adb logcat -d -s AT_DEBUG_feed:*
       -> AT_DEBUG_feed: raw=20 mapped=0
Agent: The network is fine; the mapper returns 0. Root cause is FeedMapper
       filtering on a field that is now null. Proposed fix + a FeedMapper test
       asserting 20 mapped items. Removing the temporary log.
```

If no device is reachable, the agent instead asks you to run
`adb logcat -s AT_DEBUG_feed:*`, reproduce, and paste the output - the rest is identical.

## Guardrails

- Diagnostic logs are temporary - the final diff contains only the fix and its test.
- Never log secrets, tokens, credentials, or PII.
- Smallest fix at the root cause; no drive-by refactors.
- Works only from real logcat (captured or pasted) - no fabricated output.

Aligned with `ArcTouch-Rule-09` (evidence-based debugging), `ArcTouch-Rule-03`
(scope control), and `ArcTouch-Rule-06` (stop when not converging).
