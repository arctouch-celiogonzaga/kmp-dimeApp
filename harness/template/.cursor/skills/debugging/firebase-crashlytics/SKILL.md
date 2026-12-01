---
name: firebase-crashlytics
description: >-
  Retrieve and triage Android crash data from Firebase Crashlytics via the
  Firebase MCP (firebase-tools). Use standalone to triage or report on production
  crashes (top issues, affected versions/devices, stability summaries) without
  fixing anything, or as a step for another skill (e.g. android-crash-analysis)
  that needs a real stack trace. Handles the Android-specific gotcha of picking
  the correct build variant's App ID (debug vs release/store) from
  google-services.json, discovering issue ids, and pulling events/stack traces.
metadata:
  tags: android, crashlytics, firebase, mcp, crash, stacktrace, triage, mobile
---

# Firebase Crashlytics access

Pull crash data from Firebase Crashlytics through the Firebase MCP. This skill
owns *how to use* the Crashlytics tools; it does not fix crashes. When the goal
is a root-cause fix, hand the resulting stack trace to
[`android-crash-analysis`](../android-crash-analysis/SKILL.md).

## Prerequisite

The `crashlytics` feature group of the Firebase MCP must be enabled and you must
be authenticated. This is a one-time setup documented in
[references/setup.md](references/setup.md) (`--only crashlytics` in
`.cursor/mcp.json` + `firebase login` + reload). If no `crashlytics_*` tools are
available (only the Crashlytics *guides* load), the MCP is not set up - do that
first.

## Step 1 - Find the correct App ID

Every Crashlytics tool takes `appId` as a per-call argument (there is no App ID
in `mcp.json`, and no `firebase.json` is needed for Android - the App ID
identifies the project/app).

1. Read `app/google-services.json`: `project_info.project_id` and each
   `client[].client_info.mobilesdk_app_id`.
2. **Build-variant caveat.** The local `google-services.json` is usually the
   **debug** variant, which often has **no production crashes**. A crash from a
   Jira ticket / the field is almost always a **release/store** build with a
   *different* App ID. Enumerate every registered app to pick the right one:
   - `firebase_update_environment` with `active_project` = the `project_id` above.
   - `firebase_list_apps` (`platform: android`) -> every app with its
     `packageName` and `appId`. Choose the one matching the crashing build (the
     store package, not `.debug`).

## Step 2 - Get the issue id

- If you have a Crashlytics console URL (the `.../issues/<issueId>` segment) or a
  Jira ticket referencing one, use that `issueId`.
- Otherwise discover it: `crashlytics_get_report` with `appId`,
  `report: "topIssues"`, `filter.issueErrorTypes: ["FATAL"]` -> the top issues
  and their ids for the chosen App ID.

## Step 3 - Fetch the crash

1. `crashlytics_get_issue` (`appId`, `issueId`) -> issue metadata as the starting
   point.
2. `crashlytics_list_events` / `crashlytics_batch_get_events` (`appId` +
   `filter.issueId`) -> recent events, including **stack traces** and device/OS
   context.

## Standalone triage and reporting

For triage or stability summaries (no fix), use `crashlytics_get_report` with the
report dimension you need - `topIssues`, `topVariants`, `topVersions`,
`topOperatingSystems`, `topAndroidDevices` - scoped with `filter`
(`issueErrorTypes`, `intervalStartTime`/`intervalEndTime`, versions, devices).
Optional writeback: `crashlytics_create_note` and `crashlytics_update_issue` to
annotate or change an issue's state.

## Gotchas

- A `no results` report usually means the **wrong App ID** (e.g. the debug
  variant) - re-check Step 1 and try the release/store App ID.
- A **404** on a specific App ID means that app has no Crashlytics data onboarded;
  try the correct build's App ID.
- If **every** call 404s, ensure the `GOOGLE_CLOUD_QUOTA_PROJECT` env var is not
  set (it causes a header conflict).
- Time filters must be within the last 90 days; the default window is the last
  7 days.
- Pulled events carry a **release build's R8-obfuscated** frames. To read real
  symbol names, reproduce on a debug build or retrace with the build's
  `mapping.txt` - see [`android-crash-analysis`](../android-crash-analysis/SKILL.md).

## Hard constraints

- Work only from real data returned by the tools - never invent issue ids,
  frames, or counts.
- Never expose secrets or PII when quoting events, traces, or user data.
- Read-only by default; only call `crashlytics_create_note` /
  `crashlytics_update_issue` when the user explicitly asks to annotate or change
  an issue.
- Write all output in English (US).

## Handoff

Return the stack trace plus issue context (exception, affected versions/devices,
event counts). When the task is to fix the crash, continue in
[`android-crash-analysis`](../android-crash-analysis/SKILL.md).
