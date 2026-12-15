package com.rafaelsoh.dime.navigation

import android.content.Intent
import android.net.Uri
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.assertIsSelected
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.compose.ui.test.onNodeWithTag
import androidx.test.core.app.ActivityScenario
import androidx.test.core.app.ApplicationProvider
import androidx.test.ext.junit.runners.AndroidJUnit4
import com.rafaelsoh.dime.MainActivity
import com.rafaelsoh.dime.data.BudgetRepository
import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Before
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.koin.core.context.GlobalContext

@RunWith(AndroidJUnit4::class)
class DeepLinkRoutesTest {
    @get:Rule
    val compose = createEmptyComposeRule()

    private val categories: CategoryRepository get() = GlobalContext.get().get()
    private val budgets: BudgetRepository get() = GlobalContext.get().get()

    private val food = Category(id = "test-category-food", name = "Food")
    private val foodBudget = Budget(id = "test-budget-food", categoryId = food.id)

    @Before
    fun seedAFoodBudget() = runBlocking {
        categories.save(food)
        budgets.save(foodBudget)
    }

    @After
    fun removeTheFoodBudget() = runBlocking {
        categories.delete(food.id)
    }

    private fun launch(url: String): ActivityScenario<MainActivity> = ActivityScenario.launch(
        Intent(Intent.ACTION_VIEW, Uri.parse(url), ApplicationProvider.getApplicationContext(), MainActivity::class.java),
    )

    @Test
    fun newExpenseOpensTheNewTransactionSheet() {
        launch("dimeapp://newExpense").use {
            compose.onNodeWithTag("new_transaction").assertExists()
        }
    }

    @Test
    fun searchOpensTheLogTabWithSearch() {
        launch("dimeapp://search").use {
            compose.onNodeWithTag("tab_Log").assertIsSelected()
            compose.onNodeWithTag("search_launched").assertExists()
        }
    }

    @Test
    fun insightsOpensTheInsightsTab() {
        launch("dimeapp://insights").use {
            compose.onNodeWithTag("tab_Insights").assertIsSelected()
            compose.onNodeWithTag("screen_Insights").assertExists()
        }
    }

    @OptIn(ExperimentalTestApi::class)
    @Test
    fun budgetWithAKnownNameOpensThatBudgetsDetail() {
        launch("dimeapp://budget?budget=Food").use {
            compose.onNodeWithTag("tab_Budget").assertIsSelected()
            compose.waitUntilExactlyOneExists(hasTestTag("budget_detail"), timeoutMillis = 5_000)
        }
    }

    @Test
    fun budgetWithAnUnknownNameShowsTheBudgetTab() {
        launch("dimeapp://budget?budget=Rent").use {
            compose.onNodeWithTag("tab_Budget").assertIsSelected()
            compose.onNodeWithTag("screen_Budget").assertExists()
            compose.onNodeWithTag("budget_detail").assertDoesNotExist()
        }
    }

    @Test
    fun quickAddOpensTheSettingsTab() {
        launch("dimeapp://quickAdd").use {
            compose.onNodeWithTag("tab_Settings").assertIsSelected()
            compose.onNodeWithTag("screen_Settings").assertExists()
        }
    }
}
