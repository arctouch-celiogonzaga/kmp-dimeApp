# Material 3 component accessibility

Patterns for `androidx.compose.material3` and common Compose layouts. Apply in app code or thin wrappers around Material components.

---

## Buttons

Single semantics node when label is explicit; loading prefix; adequate touch target.

```kotlin
val label = when {
    isLoading -> "Loading / $baseText"
    else -> baseText
}

Button(
    onClick = onClick,
    enabled = enabled && !isLoading,
    modifier = modifier
        .defaultMinSize(minWidth = 48.dp, minHeight = 48.dp)
        .then(
            if (label != null) {
                Modifier.clearAndSetSemantics {
                    role = Role.Button
                    contentDescription = label
                    if (!enabled || isLoading) disabled()
                }
            } else {
                Modifier.semantics { role = Role.Button }
            }
        ),
) {
    Text(text)
}
```

| Pattern | Notes |
| ------- | ----- |
| `clearAndSetSemantics` | Use when icon + text would create duplicate focusable nodes |
| `"Loading / ..."` prefix | Any async `Button` |
| Icon-only | `IconButton` with required `contentDescription` |
| Decorative icon | `contentDescription = null` on `Icon` inside labeled button |

---

## Text fields

Associate errors with the field; avoid duplicate helper + error speech.

```kotlin
OutlinedTextField(
    value = value,
    onValueChange = onValueChange,
    isError = errorMessage != null,
    modifier = modifier.semantics {
        errorMessage?.let { error(it) }
    },
    supportingText = {
        if (errorMessage == null) {
            helperText?.let { Text(it) }
        }
    },
)
```

On submit failure (form layer): focus the field and `announceForAccessibilityDeferred(errorMessage)`.

| Pattern | Notes |
| ------- | ----- |
| `error(text)` on modifier | `Modifier.semantics { error(message) }` |
| Hide duplicate helper | Do not render supporting text that repeats the error |
| Decorative error icon | `contentDescription = null` on trailing error icon |
| Clear action | Labeled `IconButton` |

---

## Chips / filter toggles

```kotlin
FilterChip(
    selected = selected,
    onClick = onClick,
    label = { Text(label) },
    modifier = Modifier.semantics {
        stateDescription?.let { this.stateDescription = it }
    },
)
```

Deferred `announceForAccessibility` on toggle - **only** if device test shows TalkBack stays silent. Do **not** add on `Tab`, `Checkbox`, or `RadioButton`; `selectable` semantics are usually sufficient.

---

## Tabs

```kotlin
TabRow(
    selectedTabIndex = selected,
    modifier = Modifier.semantics { selectableGroup() },
) {
    tabs.forEachIndexed { index, title ->
        Tab(
            selected = selected == index,
            onClick = { onSelect(index) },
            modifier = Modifier.semantics {
                role = Role.Tab
                this.selected = selected == index
            },
            text = { Text(title) },
        )
    }
}
```

Scroll selected tab into view with `BringIntoViewRequester` when the strip is horizontally scrollable.

---

## Bottom navigation

```kotlin
NavigationBarItem(
    icon = { Icon(icon, contentDescription = null) },
    label = { Text(label) },
    selected = selected,
    onClick = onClick,
    modifier = Modifier.semantics(mergeDescendants = true) {
        contentDescription = "Navigate to $label"
    },
)
```

---

## Snackbar

```kotlin
val view = LocalView.current
val message = snackbarData?.visuals?.message

LaunchedEffect(message) {
    if (message != null) {
        delay(500)
        view.announceForAccessibility(message)
    }
}

if (message != null) {
    Snackbar(
        modifier = Modifier.semantics(mergeDescendants = true) {
            contentDescription = message
        },
        action = { TextButton(onClick = onAction) { Text(actionLabel) } },
    ) {
        Text(message, modifier = Modifier.clearAndSetSemantics { })
    }
}
```

Keep the action button as a separate focusable node.

---

## Carousel / pager

```kotlin
HorizontalPager(
    modifier = Modifier.semantics {
        role = Role.Carousel
        collectionInfo = CollectionInfo(rowCount = 1, columnCount = pageCount)
    },
    state = pagerState,
) { page ->
    Box(
        Modifier.semantics {
            collectionItemInfo = CollectionItemInfo(rowIndex = 0, columnIndex = page)
            contentDescription = "Page ${page + 1} of $pageCount, $title"
        },
    ) { /* page content */ }
}

// Page indicator dots
Row(Modifier.semantics { hideFromAccessibility() }) { /* dots */ }
```

---

## Accordion / expandable

```kotlin
Row(
    Modifier
        .clickable(onClick = onToggle)
        .semantics {
            role = Role.Button
            contentDescription = title
            stateDescription = if (expanded) "expanded" else "collapsed"
        },
) {
    Text(title)
    Icon(
        Icons.Default.ExpandMore,
        contentDescription = null,
        modifier = Modifier.semantics { hideFromAccessibility() },
    )
}
```

---

## Dialog / bottom sheet

| Pattern | Implementation |
| ------- | -------------- |
| Modal region | `Modifier.semantics { dialog() }` on dialog surface |
| Focus on open | `LaunchedEffect(Unit) { focusRequester.requestFocus() }` on title or first field |
| Bottom sheet pane | `Modifier.semantics { paneTitle = title }` on sheet content |
| Drag handle | `contentDescription` on handle `Icon` |

---

## Checkbox / radio

Avoid duplicate label speech from inner `Text` nodes:

```kotlin
Row(
    Modifier
        .selectable(selected, role = Role.RadioButton, onClick = onClick)
        .semantics { contentDescription = "$title. $description" },
) {
    RadioButton(selected = selected, onClick = null)
    Column(Modifier.semantics { hideFromAccessibility() }) {
        Text(title)
        Text(description)
    }
}
```

---

## Counter / live value

```kotlin
Text(
    text = count.toString(),
    modifier = Modifier.semantics {
        liveRegion = LiveRegionMode.Assertive
    },
)
```

Label increment/decrement `IconButton`s with contextual descriptions (including disabled state).

---

## Images / avatars

| Case | Pattern |
| ---- | ------- |
| Decorative | `Modifier.semantics { hideFromAccessibility() }` on container |
| Meaningful | `role = Role.Image` + `contentDescription` |

---

## Quick index

| UI need | Primary APIs |
| ------- | ------------ |
| Single button utterance | `clearAndSetSemantics` |
| Field validation | `error()`, hide duplicate helper |
| Tab list | `selectableGroup`, `Role.Tab` |
| Nav bar item | `mergeDescendants` |
| Snackbar speech | merge + host `announceForAccessibility` |
| Carousel position | `collectionInfo`, `collectionItemInfo` |
| Expandable section | `stateDescription` |
| Silent toggle chip | opt-in deferred announce (device test first) |
