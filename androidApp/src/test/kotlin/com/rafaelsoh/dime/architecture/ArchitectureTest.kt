package com.rafaelsoh.dime.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import com.lemonappdev.konsist.api.verify.assertFalse
import com.lemonappdev.konsist.api.verify.assertTrue
import org.junit.Test

/**
 * Architecture rules from .cursor/rules/architecture-konsist.mdc and kmp-shared-code.mdc, adapted from the
 * harness BaseArchitectureTest to this project's packages. Runs on the JVM and scans every module.
 */
class ArchitectureTest {
    private val project get() = Konsist.scopeFromProject()

    @Test
    fun `commonMain imports no Android or Apple framework`() {
        project
            .files
            .filter { it.path.contains("/src/commonMain/") }
            .assertFalse { file ->
                file.imports.any { it.name.startsWith("android.") || it.name.startsWith("platform.") }
            }
    }

    @Test
    fun `layers depend one way only, toward the model`() {
        project.assertArchitecture {
            val model = Layer("Model", "com.rafaelsoh.dime.model..")
            val data = Layer("Data", "com.rafaelsoh.dime.data..")
            val designSystem = Layer("DesignSystem", "com.rafaelsoh.dime.designsystem..")
            val navigation = Layer("Navigation", "com.rafaelsoh.dime.navigation..")

            model.dependsOnNothing()
            data.dependsOn(model)
            designSystem.dependsOnNothing()
            navigation.dependsOn(data, model, designSystem)
        }
    }

    @Test
    fun `repository contracts use domain types only, never the database package`() {
        project
            .files
            .filter { it.packagee?.name == "com.rafaelsoh.dime.data" }
            .assertFalse { file -> file.imports.any { it.name.startsWith("com.rafaelsoh.dime.data.db") } }
    }

    @Test
    fun `ViewModels do not reference Android lifecycle or UI framework types`() {
        project
            .classes()
            .filter { it.hasParentWithName("ViewModel") }
            .assertTrue { viewModel ->
                viewModel.containingFile.imports.none { import ->
                    forbiddenViewModelImports.any { import.name.startsWith(it) }
                }
            }
    }

    private companion object {
        val forbiddenViewModelImports =
            listOf(
                "android.app.Activity",
                "android.app.Application",
                "android.content.Context",
                "android.content.res.Resources",
                "android.view.",
                "androidx.fragment.",
            )
    }
}
