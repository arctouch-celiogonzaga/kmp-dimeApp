package com.rafaelsoh.dime.designsystem

import android.content.res.Resources
import androidx.annotation.PluralsRes
import androidx.annotation.StringRes
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalResources

/**
 * Reads a plural converted from an iOS stringsdict. iOS applies the `zero` form to a count of 0 in
 * every language, while Android only uses `zero` in a few, so the converter emits it as `<name>_zero`.
 */
fun Resources.quantityString(
    @PluralsRes pluralsId: Int,
    @StringRes zeroId: Int,
    count: Int,
    vararg formatArgs: Any,
): String = if (count == 0) {
    getString(zeroId, *formatArgs)
} else {
    getQuantityString(pluralsId, count, *formatArgs)
}

@Composable
fun quantityStringResource(
    @PluralsRes pluralsId: Int,
    @StringRes zeroId: Int,
    count: Int,
    vararg formatArgs: Any,
): String = LocalResources.current.quantityString(pluralsId, zeroId, count, *formatArgs)
