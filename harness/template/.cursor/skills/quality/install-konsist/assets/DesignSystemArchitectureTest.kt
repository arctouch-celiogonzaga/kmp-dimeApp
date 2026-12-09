/*
 * =============================================================================
 * DesignSystemArchitectureTest - Konsist architecture harness for DESIGN SYSTEMS (TEMPLATE)
 * -----------------------------------------------------------------------------
 * A design system is NOT layerless - it has its OWN layering, just not Clean
 * Architecture's domain/data/presentation. Use this template (instead of
 * BaseArchitectureTest) for a design-system module.
 *
 * The layering encoded below mirrors the arcadia design system (com.arctouch.arcadia), described in
 * words (dependencies point one way, toward tokens):
 *
 *   - tokens     (colors, spacing, typography, border, shadow): depend on nothing DS-internal.
 *   - theme      (CompositionLocals, theme provider): may depend on tokens.
 *   - components (the reusable composables): may depend on theme and tokens.
 *
 * Copy into the design-system module's test source set and extend it with the
 * module's package roots. The inherited @Test methods then run automatically.
 *
 * Dependency (verify the latest version before use):
 *   testImplementation("com.lemonappdev:konsist:<version>")   // https://docs.konsist.lemonappdev.com
 *
 * Test framework: this template uses JUnit 5 (Jupiter). For JUnit 4, replace the
 * import with `org.junit.Test` and keep the methods as-is.
 *
 * Mirrors the design-system layering in .cursor/rules/architecture-konsist.mdc.
 * =============================================================================
 */
package com.example.harness.architecture

import com.lemonappdev.konsist.api.Konsist
import com.lemonappdev.konsist.api.architecture.KoArchitectureCreator.assertArchitecture
import com.lemonappdev.konsist.api.architecture.Layer
import org.junit.jupiter.api.Test

/**
 * Extend this class and override the package roots to match the design-system module's layout.
 *
 * Package patterns use Konsist wildcards: `..` matches any (sub)package segment.
 *
 * Example:
 * ```
 * class ArcadiaArchitectureTest : DesignSystemArchitectureTest() {
 *     override val tokensPackage = "com.arctouch.arcadia.tokens"
 *     override val themePackage = "com.arctouch.arcadia.theme"
 *     override val componentsPackage = "com.arctouch.arcadia.components"
 * }
 * ```
 */
abstract class DesignSystemArchitectureTest {

    /** Root package of the design tokens (colors, spacing, typography, border, shadow). */
    protected abstract val tokensPackage: String

    /** Root package of the theme layer (CompositionLocals, theme provider). */
    protected abstract val themePackage: String

    /** Root package of the components layer (the reusable composables). */
    protected abstract val componentsPackage: String

    @Test
    fun `design-system layers depend inward only (tokens then theme then components)`() {
        Konsist
            .scopeFromProject()
            .assertArchitecture {
                val tokens = Layer("Tokens", "..$tokensPackage..")
                val theme = Layer("Theme", "..$themePackage..")
                val components = Layer("Components", "..$componentsPackage..")

                tokens.dependsOnNothing()
                theme.dependsOn(tokens)
                components.dependsOn(theme, tokens)
            }
    }
}
