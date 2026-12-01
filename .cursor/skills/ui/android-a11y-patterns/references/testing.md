# Compose UI accessibility testing

Generic patterns for asserting semantics in `androidx.compose.ui.test`.

## Assert by content description

```kotlin
composeTestRule.onNodeWithContentDescription("Add item").assertExists()
composeTestRule.onNodeWithContentDescription("Page 1 of 2", substring = true).assertExists()
```

## Assert role and state (when needed)

```kotlin
composeTestRule.onNode(hasContentDescription("Categories") and hasClickAction()).assertExists()
```

Use `printToLog()` or `onRoot().printSemanticsTree()` while debugging missing nodes.

## What to test

| Assert | Why |
| ------ | --- |
| Required `contentDescription` on icon-only controls | Prevents silent interactive nodes |
| Merged carousel/page labels | Ensures position + title spoken |
| Error field exposes message via semantics | Validation feedback |
| No duplicate nodes for button with text+icon | `clearAndSetSemantics` contract |

## What still needs device QA

- TalkBack swipe order and selection speech
- Voice Access number overlay and custom actions
- Large font / display size reflow
- Deferred `announceForAccessibility` timing

## Manual TalkBack checklist

1. Enable TalkBack on device or emulator.
2. Swipe through screen - every interactive control has a meaningful name.
3. Activate - action matches expectation.
4. Toggle chips/tabs - state change is spoken (native or deferred announce).
5. Submit invalid form - error is spoken once, not duplicated.
