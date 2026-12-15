package com.rafaelsoh.dime.designsystem

import android.app.Application
import com.rafaelsoh.dime.R
import org.junit.Assert.assertEquals
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.RuntimeEnvironment
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class QuantityStringTest {
    private val resources get() = RuntimeEnvironment.getApplication().resources

    @Test
    @Config(qualifiers = "fr")
    fun frenchZeroReadsTheZeroStringInsteadOfQuantityOne() {
        assertEquals("Vide", resources.quantityString(R.plurals.d_days_left, R.string.d_days_left_zero, 0, 0))
    }

    @Test
    @Config(qualifiers = "fr")
    fun frenchOneAndManyReadThePlural() {
        assertEquals("1 jour restant", resources.quantityString(R.plurals.d_days_left, R.string.d_days_left_zero, 1, 1))
        assertEquals("3 jours restants", resources.quantityString(R.plurals.d_days_left, R.string.d_days_left_zero, 3, 3))
    }

    @Test
    fun englishZeroReadsTheZeroString() {
        assertEquals("Empty", resources.quantityString(R.plurals.d_days_left, R.string.d_days_left_zero, 0, 0))
    }
}
