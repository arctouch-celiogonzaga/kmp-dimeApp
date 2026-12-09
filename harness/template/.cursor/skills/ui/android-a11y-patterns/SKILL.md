---
name: android-a11y-patterns
description: >-
  Generic Jetpack Compose accessibility patterns for TalkBack, Voice Access,
  semantics, roles, state, and app-shell layout. Material 3 examples for
  buttons, fields, tabs, snackbars, and more. Use when building accessible
  Compose UI, reviewing PRs, or debugging TalkBack in any Android app.
metadata:
  tags: android, compose, accessibility, semantics, talkback, material, wcag, mobile
---

# Android accessibility patterns (Jetpack Compose)

## When to use

- Building or fixing accessible Compose UI with Material or custom components.
- Reviewing PRs for missing labels, duplicate speech, or decorative icons exposed to TalkBack.
- Debugging focus order, selection feedback, or dynamic announcements.
- Writing Compose UI tests that assert accessibility semantics.

## What this skill is

**Generic, project-agnostic** guidance for Android Compose accessibility - portable to any repo. Teaches semantics APIs and **Material 3** patterns (`Button`, `TextField`, `Snackbar`, `Tab`, etc.).

## How to test accessibility

Use real devices or emulators with assistive tech. Verify **name, role, state, focus order**, and **spoken feedback** - not only automated checks.

### TalkBack

- **Enable:** Settings -> Accessibility -> TalkBack.
- **Basics:** Swipe right/left for focus; double-tap to activate.
- **Check:** Meaningful labels, correct **roles**, **state** (`stateDescription`, selected), no duplicate nodes.

### Voice Access

- **Check:** `contentDescription` matches visible text; targets discoverable via **Show numbers**; `onClickLabel` on custom clickables when needed.

### Large text / magnification

- **Check:** UI reflows without clipping; touch targets >= 48dp (or project minimum).

See [testing.md](references/testing.md).

## Core concepts

| API | Use for |
| --- | ------- |
| `contentDescription` | Accessible name |
| `stateDescription` | Expand/collapse, selection context |
| `role` | `Button`, `Tab`, `Checkbox`, `RadioButton`, `Carousel`, etc. |
| `mergeDescendants` | Single utterance (cards, nav items, snackbar) |
| `hideFromAccessibility()` | Decorative icons, redundant children |
| `clearAndSetSemantics` | One node when wrapping Material with custom label |
| `selectable` / `selectableGroup()` | Tabs, radios, toggle groups |
| `collectionInfo` / `collectionItemInfo` | Carousels, pagers |
| `liveRegion` | Dynamic values (counter, critical errors) |
| `error()` on field semantics | Validation message on input |

Details: [compose-semantics.md](references/compose-semantics.md).

## Decision guide

| Scenario | Technique | Where |
| -------- | --------- | ----- |
| Icon-only control | Required accessible name | `IconButton` wrapper |
| Button icon + text duplicates speech | `clearAndSetSemantics { role; contentDescription }` | Wrap `Button` |
| Loading button | Prefix `"Loading / "` on label | Any `Button` |
| Decorative icon in labeled control | `contentDescription = null` + `hideFromAccessibility()` | `Icon` inside `Button` |
| Card / row one utterance | `semantics(mergeDescendants = true)` | Custom surface |
| Tab group | `selectableGroup()` + `Role.Tab` per tab | `TabRow` |
| Bottom nav item | Merge row; icon null when label speaks | `NavigationBarItem` |
| Field error without duplicate speech | `error(message)`; hide redundant helper | `OutlinedTextField` |
| Snackbar feedback | Merge message + deferred `announceForAccessibility` | `SnackbarHost` |
| Carousel position | `Role.Carousel` + `collectionInfo` + per-page CD | `HorizontalPager` |
| Expandable header | `Role.Button` + `stateDescription` | Custom accordion |
| Dialog open | `dialog()` + `focusRequester.requestFocus()` | `AlertDialog` |
| Bottom sheet | `paneTitle` + labeled drag handle | `ModalBottomSheet` |
| Toggle chip silent on TalkBack | Deferred announce **only after device test** | `FilterChip` |
| Inactive tab bodies in shell | `hideFromAccessibility()` on non-selected panels | App scaffold |

**Code examples:** [material-components.md](references/material-components.md).

## Common anti-patterns

1. **Meaningful icon without `contentDescription`** - label it or hide it.
2. **Duplicate speech** - parent and child both expose the same text; merge or hide children.
3. **Decorative chevrons/dots announced** - `hideFromAccessibility()`.
4. **Loading/async state missing from label** - prefix or update `contentDescription`.
5. **Deferred announce everywhere** - use only when native `selectable` / `stateDescription` fail on device test.
6. **Top bar rebuilt per loading branch** - duplicate Back announcements.

## Quick checklist (PR / QA)

- [ ] Interactive elements have **`contentDescription`** (or visible text merged correctly) and **`role`**.
- [ ] **`stateDescription`** where state matters (accordion, custom toggles).
- [ ] **Decorative** icons use **`hideFromAccessibility()`**.
- [ ] **Grouped** controls use **`mergeDescendants`** when one utterance is intended.
- [ ] **Buttons** with custom labels use **`clearAndSetSemantics`** when children would duplicate nodes.
- [ ] **Tabs / radios** use **`selectableGroup`** / **`selectable`** with correct role.
- [ ] **Errors** use field **`error()`** semantics without duplicate helper text.
- [ ] **Compose UI tests** assert key descriptions ([testing.md](references/testing.md)).
- [ ] **TalkBack device test** on changed flows.

## Reference files

| File | Contents |
| ---- | -------- |
| [compose-semantics.md](references/compose-semantics.md) | Semantics APIs and anti-patterns |
| [material-components.md](references/material-components.md) | Material 3 accessibility patterns with code |
| [app-shell-patterns.md](references/app-shell-patterns.md) | Inactive tabs, stable chrome |
| [testing.md](references/testing.md) | Compose UI tests + manual TalkBack QA |

## External references

- [Android Accessibility overview](https://developer.android.com/guide/topics/ui/accessibility)
- [Compose accessibility](https://developer.android.com/develop/ui/compose/accessibility)
- [WCAG 2.1 Quick Reference](https://www.w3.org/WAI/WCAG21/quickref/)
