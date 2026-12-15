package com.rafaelsoh.dime.designsystem

import androidx.compose.ui.graphics.Color
import org.junit.Assert.assertEquals
import org.junit.Test
import java.io.File

class DimeColorSetsTest {
    private val assetCatalog = File("../app/dime/Assets.xcassets")

    @Test
    fun everyIosColourSetHasAToken() {
        val iosNames =
            assetCatalog
                .walkTopDown()
                .filter { it.isDirectory && it.name.endsWith(".colorset") }
                .map { it.name.removeSuffix(".colorset") }
                .toSortedSet()

        assertEquals(91, iosNames.size)
        assertEquals(iosNames, dimeColorSets.keys.toSortedSet())
    }

    @Test
    fun aColourSetResolvesItsLightAndDarkAppearance() {
        val primaryText = DimeColors(darkTheme = false).primaryText to DimeColors(darkTheme = true).primaryText

        assertEquals(Color(0xFF010101) to Color(0xFFFFFFFF), primaryText)
    }

    @Test
    fun aColourSetWithAnEmptyDarkSlotUsesItsAnyColourInDarkMode() {
        assertEquals(Color(0xFF279AF4), DimeColors(darkTheme = true).named("1"))
    }
}
