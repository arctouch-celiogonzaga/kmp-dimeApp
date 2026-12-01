/*
 * =============================================================================
 * BaseArchitectureTest - Konsist architecture harness (TEMPLATE)
 * -----------------------------------------------------------------------------
 * Central, reusable base class for the Android AI Quality Harness. Copy it into
 * a consuming project's test source set (e.g. `src/test/kotlin/.../architecture/`)
 * and extend it with project-specific package roots. The inherited @Test methods
 * then run against the consuming project automatically.
 *
 * Dependency (verify the latest version before use):
 *   testImplementation("com.lemonappdev:konsist:<version>")   // https://docs.konsist.lemonappdev.com
 *
 * Test framework: this template uses JUnit 5 (Jupiter). For JUnit 4, replace the
 * import with `org.junit.Test` and keep the methods as-is.
 *
 * Mirrors the rules in .cursor/rules/architecture-konsist.mdc.
 * =============================================================================
 */
package com.example.harness.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.ext.list.withNameEndingWith
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.jupiter.api.Test

/**
 * Extend this class and override the package roots (and the base ViewModel name)
 * to match the consuming project's layout. All assertions below are inherited.
 *
 * Package patterns use Konsist wildcards: `..` matches any (sub)package segment.
 *
 * Example:
 * ```
 * class AppArchitectureTest : BaseArchitectureTest() {
 *     override val domainPackage = "com.acme.app.domain"
 *     override val dataPackage = "com.acme.app.data"
 *     override val presentationPackage = "com.acme.app.presentation"
 *     override val baseViewModelName = "BaseViewModel"
 * }
 * ```
 */
abstract class BaseArchitectureTest {

    /** Root package of the domain layer, e.g. `com.acme.app.domain`. */
    protected abstract val domainPackage: String

    /** Root package of the data layer, e.g. `com.acme.app.data`. */
    protected abstract val dataPackage: String

    /** Root package of the presentation/UI layer, e.g. `com.acme.app.presentation`. */
    protected abstract val presentationPackage: String

    /**
     * Simple name of the base ViewModel every project ViewModel must extend
     * (e.g. `ViewModel`, `BaseViewModel`, `MviViewModel`).
     */
    protected abstract val baseViewModelName: String

    /**
     * Import prefixes a `ViewModel` must never reference - Android lifecycle / UI framework types.
     * Per the official guidance, ViewModels stay independent of the Android lifecycle (no Context,
     * Activity, Application, Resources, View, or Fragment). Override to add or replace project-specific types.
     */
    protected open val forbiddenViewModelImportPrefixes: List<String> = listOf(
        "android.app.Activity",
        "android.app.Application",
        "android.content.Context",
        "android.content.res.Resources",
        "android.view.",
        "androidx.fragment.",
    )

    @Test
    fun `every ViewModel resides in the presentation layer and extends the base ViewModel`() {
        Konsist
            .scopeFromProject()
            .classes()
            .withNameEndingWith(VIEW_MODEL_SUFFIX)
            .assertTrue {
                it.resideInPackage("..$presentationPackage..") &&
                    it.hasParentWithName(baseViewModelName)
            }
    }

    @Test
    fun `every UseCase resides in the domain use-case package`() {
        Konsist
            .scopeFromProject()
            .classes()
            .withNameEndingWith(USE_CASE_SUFFIX)
            .assertTrue { it.resideInPackage("..$domainPackage..usecase..") }
    }

    @Test
    fun `every Repository implementation resides in the data layer`() {
        Konsist
            .scopeFromProject()
            .classes()
            .withNameEndingWith(REPOSITORY_IMPL_SUFFIX)
            .assertTrue { it.resideInPackage("..$dataPackage..") }
    }

    @Test
    fun `layers depend one way only, toward the data layer`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                val data = Layer("Data", "..$dataPackage..")
                val domain = Layer("Domain", "..$domainPackage..")
                val ui = Layer("UI", "..$presentationPackage..")

                data.dependsOnNothing() // data is the base
                domain.dependsOn(data) // the optional domain layer depends on data
                ui.dependsOn(domain, data) // the UI depends on domain and/or data
            }
    }

    @Test
    fun `ViewModels do not reference Android lifecycle or UI framework types`() {
        Konsist
            .scopeFromProject()
            .classes()
            .withNameEndingWith(VIEW_MODEL_SUFFIX)
            .assertTrue { viewModel ->
                viewModel.containingFile.imports.none { import ->
                    forbiddenViewModelImportPrefixes.any { prefix -> import.name.startsWith(prefix) }
                }
            }
    }

    @Test
    fun `every Screen or Route composable resides in the presentation layer`() {
        Konsist
            .scopeFromProject()
            .functions()
            .filter { function ->
                (function.name.endsWith(SCREEN_SUFFIX) || function.name.endsWith(ROUTE_SUFFIX)) &&
                    function.annotations.any { it.name == COMPOSABLE_ANNOTATION }
            }
            .assertTrue { it.resideInPackage("..$presentationPackage..") }
    }

    private companion object {
        const val VIEW_MODEL_SUFFIX = "ViewModel"
        const val USE_CASE_SUFFIX = "UseCase"
        const val REPOSITORY_IMPL_SUFFIX = "RepositoryImpl"
        const val SCREEN_SUFFIX = "Screen"
        const val ROUTE_SUFFIX = "Route"
        const val COMPOSABLE_ANNOTATION = "Composable"
    }
}
