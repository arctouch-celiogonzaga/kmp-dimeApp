# 0012: Design system and strings on Android

Status: proposed (agent, 2026-12-11, S0-T12/S0-T14; owner delegated the Slice 0 decisions, review pending)

## Context

There is no design file: the iOS app is the spec. Colours live in `app/dime/Assets.xcassets`, fonts in the
app bundle, and strings in 28 `app/Localizations` locales with stringsdict plurals.

## Decision

- **Colours:** `scripts/generate-colors.py` generates `DimeColorSets.kt` with all 91 colour sets (sRGB). An
  empty dark slot falls back to the light value, as on iOS. CI fails if the file is stale.
- **Fonts:** the `AppFont` raw values match iOS (SF Pro Rounded 0, Allo 1, SF Pro 2, Atkinson 3, Fraunces 4,
  Geist Pixel 5). SF Pro and SF Pro Rounded are Apple-only, so both use the Android system font. The OFL
  fonts ship in `res/font` with their licences in `assets/licenses`.
- **Liquid Glass:** Android has no equivalent; components use the iOS pre-26 fallback colours.
- **Strings:** `scripts/convert-strings.py` generates `values*/strings.xml`. Key names are derived from the
  English key, with `_2` for collisions, a hash suffix for long keys and `s_` for Java keywords. Locale
  folders: `values` (en), `values-in` (id), `values-pt-rBR`, `values-b+zh+Hans`.
- **Untranslated keys:** keys missing from a locale fall back to English, as on iOS. Keys missing from English
  use the key text, which is what iOS shows.
- **Zero plurals:** iOS applies the stringsdict `zero` form to 0 in every language. The converter also emits
  `<name>_zero`, and screens read plurals through `quantityString()` / `quantityStringResource()`.

## Consequences

- Screens never hard-code colours, fonts or strings; they use `DimeTheme` and the generated resources.
- Changing iOS assets or strings means rerunning the two scripts.
- ASSUMPTION (confidence M): the system font is an acceptable substitute for SF Pro. Risk if wrong: owner
  asks for a bundled alternative such as Inter, a resource-only change.
