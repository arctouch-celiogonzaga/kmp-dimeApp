package com.rafaelsoh.dime

import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformIosTest {
    @Test
    fun iosBuildReportsIos() {
        assertEquals(Platform.Ios, currentPlatform)
    }
}
