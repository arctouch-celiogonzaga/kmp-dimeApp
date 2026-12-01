# App shell accessibility patterns

Generic patterns for **consuming apps** - navigation shells, tab bodies, and scaffold layout. Not tied to a specific design system.

## Inactive tab content

When multiple tab bodies stay in composition (e.g. bottom navigation), hide inactive tabs from the accessibility tree so TalkBack only traverses the selected tab.

```kotlin
tabs.forEachIndexed { index, screen ->
    Box(
        Modifier
            .semantics {
                if (selectedIndex != index) hideFromAccessibility()
            }
            .then(if (selectedIndex == index) Modifier else Modifier.size(0.dp))
    ) {
        screen()
    }
}
```

Pair with `NavigationBar` / custom bottom bar. Label each nav item (see [material-components.md](material-components.md#bottom-navigation)).

**Checklist:**

- [ ] Only the active tab's content is focusable in TalkBack swipe order.
- [ ] Tab switch updates `selectedIndex`; inactive panels stay composed but hidden from a11y.
- [ ] Optional `Modifier.size(0.dp)` on inactive tabs avoids layout overlap when panels are stacked.

## Stable chrome above loading branches

Avoid rebuilding the top app bar inside each `when (uiState)` branch - duplicate Back nodes cause repeated announcements. Keep one persistent bar above conditional content.

## Related

- [compose-semantics.md](compose-semantics.md) - `hideFromAccessibility`, `mergeDescendants`
- [material-components.md](material-components.md) - bottom nav and tabs
