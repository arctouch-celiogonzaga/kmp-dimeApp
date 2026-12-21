package com.rafaelsoh.dime.settings

import kotlin.test.Test
import kotlin.test.assertEquals

class AppFontTest {
    @Test
    fun rawValuesMatchTheIosEnum() {
        val iosRawValues =
            mapOf(
                "SF Pro Rounded" to 0,
                "Allo" to 1,
                "SF Pro" to 2,
                "Atkinson Hyperlegible" to 3,
                "Fraunces" to 4,
                "Geist Pixel" to 5,
            )

        assertEquals(iosRawValues, AppFont.entries.associate { it.displayName to it.rawValue })
    }

    @Test
    fun entriesFollowTheSettingsOrder() {
        assertEquals(
            listOf(AppFont.SfProRounded, AppFont.SfPro, AppFont.Allo, AppFont.Atkinson, AppFont.Fraunces, AppFont.GeistPixel),
            AppFont.entries,
        )
    }
}
