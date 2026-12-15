# 0002: Firebase sync backend shared by iOS and Android, local emulators only

Status: accepted (owner decision, 2026-12-10)

## Context

The iOS app syncs through iCloud: `NSPersistentCloudKitContainer` for Core Data (`app/dime/Data/DataController.swift`)
and `NSUbiquitousKeyValueStore` for some settings (`ContentView.swift`, `Accounts.swift`,
`MainCurrencyChange.swift`). Neither is available on Android. The app has no backend and no user sign-in today.

## Options

1. **No sync on Android:** Android stores data locally only, and iOS keeps iCloud.
2. **A new backend shared by both platforms:** Firebase Auth and Cloud Firestore.

## Decision

Option 2. Sync uses Firebase Auth and Firestore, run only on the local Firebase Emulator Suite. No real Firebase
project is deployed, and nothing is published to any store. Adding sign-in is accepted.

## Consequences

- Sync is its own slice (S12). Design starts now (S12-T01). Implementation waits until the local data model is
  stable (after S8), because sync replaces CloudKit and iCloud key-value storage underneath every feature.
- Choices that shape the local schema (document IDs, delete handling, timestamps) should be made before
  S0-T08 and S0-T09. This is open question 3 in the plan.
- How KMP code reaches Firebase (a multiplatform SDK, or platform SDKs behind `expect`/`actual`) is not decided
  and not verified. S0-T02 decides it.
- iOS behavior that waits for iCloud, such as the recurring-transaction gate in `DataController.swift`, needs a
  Firebase equivalent (S1-T10, S12-T01).
- The iOS side of sync is tracked as ISSUE-10, since the iOS app is not changed by this plan.
- CloudKit error parsing in `DataIntegrityLog.swift` stays iOS-only.
