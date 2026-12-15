package com.rafaelsoh.dime.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontSynthesis
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.settings.AppFont

/** The iOS text styles, with their point sizes at the default Dynamic Type size (`AppFont.baseSize`). */
enum class DimeTextStyle(
    val baseSize: Int,
) {
    LargeTitle(34),
    Title(28),
    Title2(22),
    Title3(20),
    Headline(17),
    Body(17),
    Callout(16),
    Subheadline(15),
    Footnote(13),
    Caption(12),
    Caption2(11),
}

/**
 * Mirrors `Font.app(_:weight:)`: the chosen [AppFont] at a text style's size, scaled by the system font size.
 * SF Pro and SF Pro Rounded are Apple-only, so both use the platform default font on Android.
 */
@Immutable
class DimeTypography(
    val appFont: AppFont,
) {
    private val family: FontFamily = appFont.fontFamily()

    fun style(style: DimeTextStyle, weight: FontWeight? = null): TextStyle = TextStyle(
        fontFamily = family,
        fontSize = style.baseSize.sp,
        fontWeight = weight ?: if (style == DimeTextStyle.Headline) FontWeight.SemiBold else FontWeight.Normal,
        fontSynthesis = if (appFont.isBundled) FontSynthesis.None else FontSynthesis.All,
    )

    fun fixed(size: Int, weight: FontWeight = FontWeight.Normal): TextStyle =
        style(DimeTextStyle.Body, weight).copy(fontSize = size.sp)
}

private val AppFont.isBundled: Boolean get() = this != AppFont.SfProRounded && this != AppFont.SfPro

/** Bundled faces closest to each weight, as `AppFont.faceName(for:)` picks them on iOS. */
internal fun AppFont.fontFamily(): FontFamily = when (this) {
    AppFont.SfProRounded, AppFont.SfPro -> {
        FontFamily.Default
    }

    AppFont.Allo -> {
        fourWeights(R.font.allo_regular, R.font.allo_medium, R.font.allo_semi_bold, R.font.allo_bold)
    }

    AppFont.Atkinson -> {
        fourWeights(
            R.font.atkinson_hyperlegible_next_regular,
            R.font.atkinson_hyperlegible_next_medium,
            R.font.atkinson_hyperlegible_next_semi_bold,
            R.font.atkinson_hyperlegible_next_bold,
        )
    }

    AppFont.Fraunces -> {
        fourWeights(R.font.fraunces_regular, R.font.fraunces_medium, R.font.fraunces_semi_bold, R.font.fraunces_bold)
    }

    AppFont.GeistPixel -> {
        FontFamily(Font(R.font.geist_pixel_square, FontWeight.Normal))
    }
}

private fun fourWeights(
    regular: Int,
    medium: Int,
    semiBold: Int,
    bold: Int,
) = FontFamily(
    Font(regular, FontWeight.Normal),
    Font(medium, FontWeight.Medium),
    Font(semiBold, FontWeight.SemiBold),
    Font(bold, FontWeight.Bold),
)
