package com.rafaelsoh.dime.designsystem

import androidx.compose.runtime.Immutable
import androidx.compose.ui.graphics.Color

@Immutable
data class ColorSet(
    val light: Color,
    val dark: Color,
) {
    fun resolve(darkTheme: Boolean): Color = if (darkTheme) dark else light
}

/** The semantic colours of `Color.swift`, resolved for the current appearance. */
@Immutable
class DimeColors(
    private val darkTheme: Boolean,
) {
    val primaryBackground = named("PrimaryBackground")
    val secondaryBackground = named("SecondaryBackground")
    val tertiaryBackground = named("TertiaryBackground")
    val darkBackground = named("DarkBackground")
    val settingsBackground = named("Settings")
    val budgetBackground = named("BudgetBackground")
    val primaryText = named("PrimaryText")
    val subtitleText = named("SubtitleText")
    val evenLighterText = named("EvenLighterText")
    val outline = named("Outline")
    val lightIcon = named("LightIcon")
    val darkIcon = named("DarkIcon")
    val greyIcon = named("GreyIcon")
    val alert = named("Alert")
    val alertRed = named("AlertRed")
    val budgetRed = named("BudgetRed")
    val incomeGreen = named("IncomeGreen")

    /** Any colour set by its asset name, like SwiftUI's `Color("<name>")`. */
    fun named(name: String): Color =
        requireNotNull(dimeColorSets[name]) { "No colour set named $name" }.resolve(darkTheme)
}
