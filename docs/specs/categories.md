# Categories (feature slice F1, pilot)

Status: spec, awaiting owner approval (`kmp-migration.mdc` section 3).
Ledger area: `categories`. Fixtures: `fixtures/categories/`, exported by
`app/dimeTests/CategoryCharacterizationTests.swift` and `app/dimeTests/DeleteCategoryTests.swift`.
Architecture: ADR 0014.

Sources read: `app/dime/Views/CategoryView.swift`, `app/dime/Models/PowerCategory.swift`,
`app/dime/Models/CategoryCreationErrors.swift`, `app/dime/Utilities/Color.swift`,
`app/dime/Data/DataController.swift` (`categoryCheck`, `categoryCheckEdit`, `deleteCategory`),
`app/dime/Data/Helper.swift`.

## Entry point and scope

- Settings has a Categories row that opens `CategoryView(mode: .settings, income: false)`
  (`Views/Settings/SettingsView.swift:358,844-848`). This slice ports that mode.
- Out of scope here: the `.welcome` mode (onboarding, S11-T01), the `.transaction` mode and the budget editor's
  `budgetMode` (they open from screens that are not ported yet; F3 and F5 reuse this slice's rules).

## Rules

### List

1. Categories of one kind are listed by `order` ascending (`CategoryView.swift:441-443`). A segmented
   Expense/Income picker switches the kind; it is shown only when `incomeTracking` is on, default `true`
   (`CategoryView.swift:22,52-57`).
2. Each row shows the emoji and the name; expense rows also show a 20x20 colour swatch
   (`CategoryView.swift:217-235`).
3. Tapping a row or swiping from the leading edge edits it; swiping from the trailing edge deletes it
   (`CategoryView.swift:242-260`).
4. The section header reads "Expense Categories" or "Income Categories" and offers Reorder/Done only when the
   kind has more than one category (`CategoryView.swift:135,151`).
5. With no categories, an empty state reads `no_expense_categories` or `no_income_categories`
   (`CategoryView.swift:170-172,210-214`). It shows only while suggestions are shown; with suggestions
   hidden and no categories the section is blank (`CategoryView.swift:211`).
6. Display fallbacks: a missing emoji shows `😄️`, a missing name shows empty, a missing colour is `#FFFFFF`
   (`Helper.swift:143-153`).

### Adding

7. The check runs in this order (`DataController.swift:2082-2136`):
   - name blank after trimming whitespace and newlines and emoji empty: `incomplete`;
   - name blank: `missingName`;
   - emoji empty: `missingEmoji`;
   - against the categories of the same kind, name and emoji both taken: `duplicate`; emoji taken:
     `duplicateEmoji`; name taken: `duplicateName`.
   - Otherwise the new `order` is the last category's order plus one, or 1 when the kind is empty.
8. The emoji field keeps only the newest single emoji (`CategoryView.swift:535-541`).
9. The saved name is trimmed of spaces and tabs (not newlines) and capitalised with Foundation's `capitalized`
   (`CategoryView.swift:685,698`). Characterized in fixture `name-normalisation`: a letter is upper-cased
   unless it follows a letter, or an apostrophe (`'` or `’`) that follows a letter; every other letter is
   lower-cased. So "PART-TIME job" saves as "Part-Time Job", "o'neil's" as "O'neil's", "2nd hand" as
   "2Nd Hand" and "ßtraße" as "Sstraße".
10. A new expense category gets the selected colour; the selection starts at `nextExpenseColour` of the
    expense colours in use (rule 18). A new income category gets the income colour (rule 20)
    (`CategoryView.swift:683-724`).
11. After adding, the sheet stays open, clears name and emoji, and shows "Added <name>" with the name as typed
    (`CategoryView.swift:677-734`, toast at `:678`).
12. Errors show a toast with the matching title (Incomplete Entry, Missing Emoji, Missing Name, Duplicate
    Found, Duplicate Emoji, Duplicate Name) (`CategoryView.swift:643-669`).

### Editing

13. The same check runs against the same kind without the edited category (`DataController.swift:2138-2200`).
14. Saving writes the trimmed, capitalised name and the emoji; expense categories also save the colour; the
    sheet closes and the list shows "Edited <name>" (`CategoryView.swift:1023-1043`, toast at `:1036`).

### Reordering

15. In Reorder mode, rows are dragged; the moved category and the ones it passes are renumbered so the list
    keeps the new order (`CategoryView.swift:407-438`).

### Deleting

16. With no transactions, the sheet asks "Delete '<name>'?" / "This action cannot be undone." and the fate is
    move to no category, which only matters for templates (`CategoryView.swift:1075,1115`).
17. With transactions, it says how many and offers "Move to" (No Category, or another category of the same
    kind, by `order`) or "Delete it"/"Delete them". Move to No Category is selected first
    (`CategoryView.swift:1050-1183`). Moving reassigns the transactions and templates (to none when the
    destination no longer exists); deleting removes them; the category's budget is always deleted
    (`DataController.swift:1283-1303`, cascade in MainModel 7).

### Colours

18. `nextExpenseColour(used)`: the first palette colour not in `used`; when all are used,
    `palette[used.count % palette.size]` (`Color.swift:42-48`). The palette is 24 colours (`Color.swift:50-75`).
19. The colour picker dims colours used by other expense categories, unless every palette colour is used
    (`CategoryView.swift:1670-1672,1709-1711`). When editing, the edited category's own colour is not counted
    as used (`CategoryView.swift:1754-1758`).
20. Income categories are always drawn with the `IncomeGreen` colour set, whatever their stored colour
    (`Components/Transactions/TransactionCategoryPicker.swift:13`; the list draws no swatch for them,
    `CategoryView.swift:231`).

### Suggestions

21. Under the list, a Suggested section offers the 12 expense or 6 income suggestions, in order, that are not
    already present by name or by emoji (`CategoryView.swift:1290-1307`, `PowerCategory.swift:22-84`).
22. Tapping one adds it with its localised name, without capitalising, at the end of the list; expense
    suggestions get the next free colour (`CategoryView.swift:1387-1433`).
23. "Hide Suggestions"/"Show Suggestions" toggles `categorySuggestions`, default `true`
    (`CategoryView.swift:104,1265,1344`). Hiding shows a "Suggestions Hidden" toast (`CategoryView.swift:397-403`).

## Changes decided by the owner (Android differs from iOS on purpose)

- Owner decision 3 (ISSUE-04): duplicate names compare case-insensitively. "food" is a duplicate of "Food".
  The fixtures skip this case; a Kotlin test covers it.
- Owner decision 5 (ISSUE-05): when editing a category whose colour is not in the used list, iOS removes the
  first used colour instead (`CategoryView.swift:1756`). Android removes only a colour that is found.
- Owner decision 5 (ISSUE-06): one income colour. New income categories store `IncomeGreen`, as the editor
  does (`CategoryView.swift:689`). Suggestions (`#76FBB0`, `CategoryView.swift:1428`) and the first-launch
  migration and the CSV import (`#76FBB1`, `ContentView.swift:196`, `ImportDataView.swift:1162`) also store `IncomeGreen` on Android. Rule 20 already draws
  all of them the same.

## Parity checklist (tick against iOS on the same data)

| # | Check | Android |
|---|---|---|
| 1 | Expense list in `order`, emoji, name and swatch | [ ] |
| 2 | Income list without swatches; picker hidden when income tracking is off | [ ] |
| 3 | Empty state text for each kind | [ ] |
| 4 | Add: each of the six errors shows its toast title | [ ] |
| 5 | Add: name saved trimmed and capitalised; goes last | [ ] |
| 6 | Add: expense colour starts at the next free palette colour | [ ] |
| 7 | Edit: same checks without the edited category; "Edited <name>" | [ ] |
| 8 | Reorder: Reorder only with two or more; order survives reopening | [ ] |
| 9 | Delete without transactions: simple confirmation | [ ] |
| 10 | Delete with transactions: move to none, to another category, or delete | [ ] |
| 11 | Suggestions: filtered by name or emoji; hide and show | [ ] |
| 12 | Dark mode | [ ] |

## Business context gaps

- Names are compared before trimming (rule 7 compares the typed name; rule 9 trims when saving), so
  " Food" passes the check and is saved as a second "Food". Ported as is (port rules: no unapproved fixes).
  Owner: should the check trim too?
- Capitalising gives odd results for some names ("2Nd Hand", "Sstraße"). Ported as is, because names saved on
  either platform must match. Owner: keep, or stop capitalising on both platforms?
- Suggestions are filtered by their English name (`CategoryView.swift:1295`), but saved under the localised
  name (`:1401`). Outside English, an added suggestion stays hidden only because its emoji is taken. Ported
  as is.
- Reordering on Android uses up and down buttons in Reorder mode instead of drag-and-drop, so it also works
  with TalkBack and Voice Access. The resulting order is the same. Owner: is drag-and-drop required?
- The colour picker's custom-colour entry (`suggestedColor == "#"`, `CategoryView.swift:1677`) is never shown
  because the palette has no `"#"`. Not ported.

## Plan corrections found while writing this spec

- ISSUE-07 and the S1-T17 acceptance criterion describe a category default `activeIcon`. `activeIcon` is the
  alternate app icon setting (`Views/Settings/SettingsView.swift:34-35`), not a category field. ISSUE-07 belongs to
  alternate app icons (S11-T07), not to this slice.
- The colour lookups at `CategoryView.swift:618`, `:715`, `:1324` and `:1413` are guarded by `contains`, so
  they never remove index 0; only `:1756` does (ISSUE-05).
- The legacy colour migration map (`Color.swift:13-38`) is read only by the store migration, not by this
  feature. It moves to the data-migration work.
