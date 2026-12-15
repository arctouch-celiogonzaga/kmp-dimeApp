package com.rafaelsoh.dime.settings

/**
 * The typeface chosen in Settings > Font. Raw values are stored, so never change them;
 * entries are listed in the order Settings shows them.
 */
enum class AppFont(
    val rawValue: Int,
    val displayName: String,
) {
    SfProRounded(0, "SF Pro Rounded"),
    SfPro(2, "SF Pro"),
    Allo(1, "Allo"),
    Atkinson(3, "Atkinson Hyperlegible"),
    Fraunces(4, "Fraunces"),
    GeistPixel(5, "Geist Pixel"),
    ;

    companion object {
        fun fromRawValue(rawValue: Int?): AppFont = entries.firstOrNull { it.rawValue == rawValue } ?: SfProRounded
    }
}
