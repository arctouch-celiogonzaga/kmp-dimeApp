# 0004: Build toolchain for the shared and Android modules

Status: accepted (owner, 2026-12-11, S0-T02)

## Context

The repository has no Gradle build yet. The `shared` module targets Android, `iosArm64` and
`iosSimulatorArm64`. The `androidApp` module is native Jetpack Compose (decision 0001). In AGP 9 and higher,
using `com.android.library` for a KMP module relies on deprecated APIs that are to be removed in AGP 10.

## Options

1. `com.android.library` with the Kotlin Multiplatform plugin (deprecated path).
2. `com.android.kotlin.multiplatform.library` with the Kotlin Multiplatform plugin (officially supported path).

## Decision

Option 2, with these versions (latest stable on 2026-12-11):

| Tool | Version | Source checked |
|---|---|---|
| Gradle | 9.9.4 | services.gradle.org/versions/current |
| Android Gradle plugin | 9.5.3 | Google Maven; needs Gradle 9.6+, JDK 17+, max API 37 |
| Kotlin | 2.5.0 | Maven Central |
| KSP | 2.3.15 | Maven Central; needs Kotlin Gradle plugin 2.2.10+ and Gradle 8.13+ |
| Compose BOM | 2026.12.00 | Google Maven |
| JDK | 17+ to run Gradle; bytecode targets JVM 17 | AGP 9.5 minimum. No toolchain auto-provisioning plugin is added |
| compileSdk / targetSdk | 37.1 / 37 | Highest level AGP 9.5 supports; installed locally |
| activity-compose | 1.13.0 | Google Maven; `androidApp` only |
| minSdk | 26 | Plan owner decision 8 |

No OSV advisories were found for AGP 9.5.3 or Kotlin 2.5.0. All are Apache 2.0.

## Consequences

- The shared module configures Android inside `kotlin { android { ... } }`, not a top-level `android {}` block.
- Local builds need a JDK 17+. Android Studio's bundled JBR works when `JAVA_HOME` points to it.
- The iOS `dime` scheme is not changed by this build. Linking the framework is S0-T16.

## References

- https://developer.android.com/build/releases/gradle-plugin
- https://developer.android.com/kotlin/multiplatform/plugin
- https://github.com/google/ksp/releases/tag/2.3.15
