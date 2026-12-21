package com.rafaelsoh.dime.navigation

import org.junit.Assert.assertEquals
import org.junit.Assert.assertNull
import org.junit.Test

class DeepLinkTest {
    @Test
    fun eachIosHostMapsToItsRoute() {
        assertEquals(DeepLink.NewExpense, DeepLink.parse("dimeapp://newExpense"))
        assertEquals(DeepLink.Search, DeepLink.parse("dimeapp://search"))
        assertEquals(DeepLink.Insights, DeepLink.parse("dimeapp://insights"))
        assertEquals(DeepLink.Budget(name = null), DeepLink.parse("dimeapp://budget"))
        assertEquals(DeepLink.QuickAdd, DeepLink.parse("dimeapp://quickAdd"))
    }

    @Test
    fun budgetReadsTheBudgetQuery() {
        assertEquals(DeepLink.Budget("Food"), DeepLink.parse("dimeapp://budget?budget=Food"))
    }

    @Test
    fun budgetNameIsPercentDecodedAndKeepsAPlus() {
        assertEquals(DeepLink.Budget("Food & Drink"), DeepLink.parse("dimeapp://budget?budget=Food%20%26%20Drink"))
        assertEquals(DeepLink.Budget("A+B"), DeepLink.parse("dimeapp://budget?budget=A+B"))
    }

    @Test
    fun budgetNameWithARawSpaceAsTheWidgetSendsIt() {
        assertEquals(DeepLink.Budget("Eating Out"), DeepLink.parse("dimeapp://budget?budget=Eating Out"))
    }

    @Test
    fun anEmptyBudgetNameOpensTheBudgetTab() {
        assertEquals(DeepLink.Budget(name = null), DeepLink.parse("dimeapp://budget?budget="))
    }

    @Test
    fun unknownHostsAndOtherSchemesAreIgnored() {
        assertNull(DeepLink.parse("dimeapp://somewhere"))
        assertNull(DeepLink.parse("https://insights"))
        assertNull(DeepLink.parse("not a url"))
    }
}
