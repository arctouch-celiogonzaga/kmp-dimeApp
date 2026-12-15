package com.rafaelsoh.dime

import kotlin.test.Test
import kotlin.test.assertEquals

class PlatformAndroidTest {
    @Test
    fun androidBuildReportsAndroid() {
        assertEquals(Platform.Android, currentPlatform)
    }
}
