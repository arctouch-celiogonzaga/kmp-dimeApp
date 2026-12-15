plugins {
    alias(libs.plugins.android.application) apply false
    alias(libs.plugins.kotlin.compose) apply false
    alias(libs.plugins.kotlin.serialization) apply false
    alias(libs.plugins.ksp) apply false
    alias(libs.plugins.room3) apply false
    alias(libs.plugins.kotlin.multiplatform) apply false
    alias(libs.plugins.android.kotlin.multiplatform.library) apply false
    alias(libs.plugins.ktlint) apply false
    alias(libs.plugins.detekt) apply false
    alias(libs.plugins.kover)
}

dependencies {
    kover(project(":shared"))
    kover(project(":androidApp"))
}

kover {
    reports {
        verify {
            rule {
                // First adoption: the measured line coverage, to ratchet up as slices land.
                minBound(64)
            }
        }
        filters {
            excludes {
                // Generated code, DI wiring and framework entry points (.cursor/rules/testing-coverage.mdc).
                classes(
                    "*.BuildConfig",
                    "*.ComposableSingletons*",
                    "*_Impl",
                    "*_Impl\$*",
                    "*.DimeDatabaseConstructor",
                    "com.rafaelsoh.dime.di.*",
                    "com.rafaelsoh.dime.DimeApplication",
                    "com.rafaelsoh.dime.MainActivity",
                    "com.rafaelsoh.dime.designsystem.DesignSystemCatalog*",
                )
                annotatedBy("androidx.compose.ui.tooling.preview.Preview")
            }
        }
    }
}

tasks.register("qualityCheck") {
    group = "verification"
    description = "Runs the quality gates: ktlint, detekt, Android Lint and Kover."
    dependsOn(
        ":shared:ktlintCheck",
        ":androidApp:ktlintCheck",
        ":shared:detektAll",
        ":androidApp:detektAll",
        ":androidApp:lintDebug",
        ":koverVerify",
    )
}
