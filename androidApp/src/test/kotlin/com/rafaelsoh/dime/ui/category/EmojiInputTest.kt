package com.rafaelsoh.dime.ui.category

import android.app.Application
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class EmojiInputTest {
    @Test
    fun keepsOnlyTheNewestEmoji() {
        assertEquals("🍔", lastEmoji("🍕🍔"))
    }

    @Test
    fun dropsTextAroundTheEmoji() {
        assertEquals("🍕", lastEmoji("pizza 🍕 abc"))
    }

    @Test
    fun textWithoutEmojiClearsTheField() {
        assertEquals("", lastEmoji("food 123 #*"))
    }

    @Test
    fun keepsMultiCodePointEmojiWhole() {
        assertEquals("👨‍👩‍👧", lastEmoji("🍕👨‍👩‍👧"))
        assertEquals("👍🏽", lastEmoji("👍🏽"))
        assertEquals("🇧🇷", lastEmoji("🇧🇷"))
    }

    @Test
    fun textStyleSymbolsBelowTheThresholdNeedAPresentationSelector() {
        assertEquals("", lastEmoji("©"))
        assertEquals("©️", lastEmoji("©️"))
    }
}
