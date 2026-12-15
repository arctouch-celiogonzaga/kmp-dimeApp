# 0013: Navigation shell and deep links

Status: proposed (agent, 2026-12-11, S0-T13; owner delegated the Slice 0 decisions, review pending)

## Context

The iOS app has four tabs (Log, Insights, Budget, Settings), a centre add button, and `dimeapp://` URLs used
by widgets, shortcuts and Spotlight.

## Decision

- `DimeNavigator` (a ViewModel) owns the current tab and the transient routes; `DimeHome` renders them. No
  navigation library is added for Slice 0.
- `MainActivity` is `singleTop` and handles `dimeapp://` links in `onCreate` and `onNewIntent`.
- Routes: `newExpense` opens the new-transaction sheet; `search` opens Log with search; `insights` and
  `budget` open their tabs; `budget?budget=<name>` opens that budget's detail; `quickAdd` opens Settings.
- `+` in a query value stays a literal plus, as Swift's `URLComponents` does.

## Consequences

- Screens in later slices replace the placeholder tabs without changing the routes.
- ASSUMPTION (confidence M): `budget=<name>` matches the budget's category name exactly, and an unknown name
  shows the Budget tab (plan owner decision 6). Risk if wrong: a widget opens the tab instead of the detail.
- ASSUMPTION (confidence M): `quickAdd` opens Settings, where quick-add templates are managed. Risk if wrong:
  the route moves when the templates screen is ported.
- Covered by `DeepLinkTest`, `DimeNavigatorTest` and the instrumented `DeepLinkRoutesTest`.
