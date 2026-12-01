# Firebase Crashlytics MCP setup

One-time setup so the agent can pull production crashes from Crashlytics (used by
[`firebase-crashlytics`](../SKILL.md) and
[`android-crash-analysis`](../../android-crash-analysis/SKILL.md)).

1. **Feature group.** The `firebase` entry in `.cursor/mcp.json` must enable the
   Crashlytics tools via `--only`:
   ```json
   "firebase": {
     "command": "npx",
     "args": ["-y", "firebase-tools@latest", "mcp", "--only", "crashlytics,remoteconfig"]
   }
   ```
   Without `--only crashlytics`, the Firebase MCP loads only its core/guide tools
   and the `crashlytics_*` data tools never appear. (The Firebase MCP has no App ID
   flag. The App ID is read per call from `app/google-services.json`; a
   `firebase.json` is not needed for Android.)
2. **Authenticate.** Run `npx -y firebase-tools@latest login` with an account that
   has access to the Firebase project.
3. **Reload MCP servers** in Cursor (or restart it) so the new args take effect.
4. **Existing entry.** `.cursor/mcp.json` belongs to the project, so the harness
   installer never changes it after the first install. If the project already had a
   `firebase` entry, add `--only crashlytics` to it by hand.

Verify: after reload, the `crashlytics_get_report` / `crashlytics_get_issue` tools
should be listed. See the skill's Step 0 for how to find the correct build's App ID.

Source: [Firebase MCP server](https://firebase.google.com/docs/cli/mcp-server).
