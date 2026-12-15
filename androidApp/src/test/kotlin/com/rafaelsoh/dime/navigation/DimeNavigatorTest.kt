package com.rafaelsoh.dime.navigation

import com.rafaelsoh.dime.data.BudgetRepository
import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.data.EntityRepository
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class DimeNavigatorTest {
    private open class InMemoryRepository<T>(
        private val idOf: (T) -> String,
        vararg items: T,
    ) : EntityRepository<T> {
        private val items = MutableStateFlow(items.associateBy(idOf))

        override fun observeAll(): Flow<List<T>> = items.map { it.values.toList() }

        override suspend fun get(id: String): T? = items.value[id]

        override suspend fun save(item: T) {
            items.value += idOf(item) to item
        }

        override suspend fun delete(id: String) {
            items.value -= id
        }
    }

    private class InMemoryBudgets(
        vararg items: Budget,
    ) : InMemoryRepository<Budget>(Budget::id, *items),
        BudgetRepository

    private class InMemoryCategories(
        vararg items: Category,
    ) : InMemoryRepository<Category>(Category::id, *items),
        CategoryRepository {
        override suspend fun saveAll(items: List<Category>) = items.forEach { save(it) }

        override suspend fun transactionCount(id: String): Int = 0

        override suspend fun moveEntriesAndDelete(
            id: String,
            targetId: String?,
        ) = delete(id)
    }

    private val food = Category(id = "c-food", name = "Food")
    private val rent = Category(id = "c-rent", name = "Rent")
    private val navigator =
        DimeNavigator(
            BudgetFinder(
                budgets = InMemoryBudgets(Budget(id = "b-food", categoryId = food.id)),
                categories = InMemoryCategories(food, rent),
            ),
        )

    @Test
    fun startsOnTheLogTab() {
        assertEquals(DimeTab.Log, navigator.currentTab)
    }

    @Test
    fun categoriesOpenOverSettingsAndCloseBackToIt() {
        navigator.selectTab(DimeTab.Settings)

        navigator.openCategories()
        assertTrue(navigator.showsCategories)

        navigator.closeCategories()
        assertFalse(navigator.showsCategories)
        assertEquals(DimeTab.Settings, navigator.currentTab)
    }

    @Test
    fun budgetLinkWithAKnownNameOpensThatBudgetsDetail() = runTest {
        navigator.open(DeepLink.Budget("Food"))

        assertEquals(DimeTab.Budget, navigator.currentTab)
        assertEquals(OpenBudget(id = "b-food", name = "Food"), navigator.openBudget)
    }

    @Test
    fun budgetLinkWithACategoryThatHasNoBudgetShowsTheBudgetTab() = runTest {
        navigator.open(DeepLink.Budget("Rent"))

        assertEquals(DimeTab.Budget, navigator.currentTab)
        assertNull(navigator.openBudget)
    }

    @Test
    fun budgetLinkWithoutANameClosesAnOpenDetail() = runTest {
        navigator.open(DeepLink.Budget("Food"))

        navigator.open(DeepLink.Budget(name = null))

        assertNull(navigator.openBudget)
    }

    @Test
    fun searchOpensTheLogTabAndLaunchesSearchUntilTheTabChanges() = runTest {
        navigator.selectTab(DimeTab.Insights)

        navigator.open(DeepLink.Search)
        assertEquals(DimeTab.Log, navigator.currentTab)
        assertTrue(navigator.launchesSearch)

        navigator.selectTab(DimeTab.Budget)
        assertFalse(navigator.launchesSearch)
    }

    @Test
    fun insightsOpensTheInsightsTab() = runTest {
        navigator.open(DeepLink.Insights)

        assertEquals(DimeTab.Insights, navigator.currentTab)
    }

    @Test
    fun quickAddOpensTheSettingsTabAsOnIos() = runTest {
        navigator.open(DeepLink.QuickAdd)

        assertEquals(DimeTab.Settings, navigator.currentTab)
    }

    @Test
    fun newExpenseOpensTheNewTransactionSheetOverTheCurrentTab() = runTest {
        navigator.selectTab(DimeTab.Budget)

        navigator.open(DeepLink.NewExpense)

        assertTrue(navigator.showsNewTransaction)
        assertEquals(DimeTab.Budget, navigator.currentTab)
    }
}
