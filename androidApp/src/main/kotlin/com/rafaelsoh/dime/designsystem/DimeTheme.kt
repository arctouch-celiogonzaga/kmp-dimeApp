package com.rafaelsoh.dime.designsystem

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.remember
import androidx.compose.runtime.staticCompositionLocalOf
import com.rafaelsoh.dime.settings.AppFont

private val LocalDimeColors = staticCompositionLocalOf { DimeColors(darkTheme = false) }
private val LocalDimeTypography = staticCompositionLocalOf { DimeTypography(AppFont.SfProRounded) }

object DimeTheme {
    val colors: DimeColors
        @Composable @ReadOnlyComposable
        get() = LocalDimeColors.current

    val typography: DimeTypography
        @Composable @ReadOnlyComposable
        get() = LocalDimeTypography.current
}

@Composable
fun DimeTheme(
    appFont: AppFont = AppFont.SfProRounded,
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit,
) {
    val colors = remember(darkTheme) { DimeColors(darkTheme) }
    val typography = remember(appFont) { DimeTypography(appFont) }
    val base = if (darkTheme) darkColorScheme() else lightColorScheme()
    val colorScheme =
        remember(colors, base) {
            base.copy(
                primary = colors.primaryText,
                onPrimary = colors.primaryBackground,
                background = colors.primaryBackground,
                onBackground = colors.primaryText,
                surface = colors.primaryBackground,
                onSurface = colors.primaryText,
                surfaceContainer = colors.secondaryBackground,
                onSurfaceVariant = colors.subtitleText,
                outline = colors.outline,
                error = colors.alertRed,
            )
        }
    CompositionLocalProvider(LocalDimeColors provides colors, LocalDimeTypography provides typography) {
        MaterialTheme(colorScheme = colorScheme, content = content)
    }
}
