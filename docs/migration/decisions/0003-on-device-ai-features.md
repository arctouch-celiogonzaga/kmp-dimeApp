# 0003: Port the AI features with an Android on-device equivalent

Status: accepted (owner decision, 2026-12-10)

## Context

Two iOS features use Apple's on-device model through `FoundationModels`: auto-categorisation
(`app/dime/Data/AutoCategorizer.swift`) and receipt scanning (`app/dime/Data/ReceiptScanner.swift`, which also
uses `Vision` for text recognition). Neither framework exists on Android.

## Options

1. **Drop the AI features on Android.**
2. **Port them with an Android on-device equivalent**, keeping data on the device as on iOS.

## Decision

Option 2. Both features are ported with an Android on-device model. Which model and API to use is not decided
yet. Candidates in the plan (Gemini Nano through ML Kit GenAI or AICore, ML Kit text recognition, CameraX) are
unverified until S10-T00 and S0-T02.

## Consequences

- Prompt building, response parsing and the date and amount rules move to `commonMain`, so the native test
  cases can run in `commonTest`. Model calls sit behind an interface in `androidMain`.
- Model availability on Android devices is unknown. The features must be hidden on devices without a supported
  model, as the S10 definition of done states.
- S10 waits for S10-T00 (model choice). Receipt amounts are limited to 2-decimal currencies for now (plan owner
  decision 4, ISSUE-11).
