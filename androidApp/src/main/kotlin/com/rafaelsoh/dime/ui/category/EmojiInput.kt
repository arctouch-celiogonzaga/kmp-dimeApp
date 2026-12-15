package com.rafaelsoh.dime.ui.category

import android.icu.lang.UCharacter
import android.icu.lang.UProperty
import android.icu.text.BreakIterator
import android.os.Build

/** Code points up to here count as emoji only with a modifier (`StringExtension.swift` `isEmoji`). */
private const val LAST_TEXT_LIKE_EMOJI = 0x238C

/** The emoji field keeps only the newest emoji (`CategoryView.swift:535-541`, `onlyEmoji().suffix(1)`). */
fun lastEmoji(text: String): String {
    val characters = BreakIterator.getCharacterInstance().apply { setText(text) }
    var start = characters.first()
    var last = ""
    var end = characters.next()
    while (end != BreakIterator.DONE) {
        val character = text.substring(start, end)
        if (character.isEmoji()) last = character
        start = end
        end = characters.next()
    }
    return last
}

private fun String.isEmoji(): Boolean {
    val first = codePointAt(0)
    val emojiProperty =
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.P) {
            UCharacter.hasBinaryProperty(first, UProperty.EMOJI)
        } else {
            Character.getType(first) == Character.OTHER_SYMBOL.toInt()
        }
    return emojiProperty && (first > LAST_TEXT_LIKE_EMOJI || codePointCount(0, length) > 1)
}
