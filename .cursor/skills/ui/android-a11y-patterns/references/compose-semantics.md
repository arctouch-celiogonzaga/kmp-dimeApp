# Compose semantics building blocks

Generic Jetpack Compose accessibility APIs. Use on custom composables and when wrapping Material components.

## Name, role, state

| API | When to use |
| --- | ----------- |
| `contentDescription` | Accessible name for interactive controls, images, and grouped regions |
| `stateDescription` | Non-obvious state: expanded/collapsed, selected context, breadcrumb position |
| `role = Role.*` | Correct control type: `Button`, `Tab`, `Checkbox`, `RadioButton`, `Carousel`, `DropdownList`, `Image` |
| `onClickLabel` on `clickable` | Custom action verb when visible label is insufficient (Voice Access / TalkBack custom actions) |

## Tree shaping

| API | When to use |
| --- | ----------- |
| `semantics(mergeDescendants = true)` | One spoken unit for cards, list rows, nav items, snackbar message |
| `hideFromAccessibility()` | Decorative icons, duplicate child labels, nested redundant nodes |
| `clearAndSetSemantics { }` | Replace Material/default child semantics with a single node (see [material-components.md](material-components.md)) |
| `selectable` / `selectableGroup()` | Tabs, radio groups, toggle chips |
| `collectionInfo` / `collectionItemInfo` | Pagers, carousels - expose position in set |
| `paneTitle` | Bottom sheets - screen-reader pane title |
| `dialog()` | Modal surfaces |
| `liveRegion = LiveRegionMode.Assertive` | Dynamic values that must interrupt (counters, critical errors) |
| `error(text)` on field modifier | Associate validation message with input (Material `OutlinedTextField` + semantics) |

## Deferred announcements (View layer)

TalkBack may swallow speech during recomposition. Post with delay:

```kotlin
fun View.announceForAccessibilityDeferred(message: String, delayMs: Long = 500L) {
    post {
        postDelayed({ announceForAccessibility(message) }, delayMs)
    }
}
```

Use sparingly - only when `selectable` / `stateDescription` / `liveRegion` are insufficient (e.g. custom toggle chips where TalkBack stays silent).

## Anti-patterns

| Avoid | Prefer |
| ----- | ------ |
| Meaningful `Icon` without `contentDescription` | Explicit description or `hideFromAccessibility()` if decorative |
| Parent + child both expose the same label | `mergeDescendants` or hide redundant child |
| `announceForAccessibility` synchronously on state change | `postDelayed` (~500ms) after semantics settle |
| `requestFocus()` alone to move TalkBack to a heading | `heading()` + device test; optional announce |
| Permanent "Unselected" on every explore swipe | Announce only on **change** when using deferred announce |

## External references

- [Compose semantics modifiers](https://developer.android.com/develop/ui/compose/accessibility/key-steps#semantics)
- [AccessibilityNodeInfo live regions](https://developer.android.com/reference/android/view/accessibility/AccessibilityNodeInfo#setLiveRegion(int))
