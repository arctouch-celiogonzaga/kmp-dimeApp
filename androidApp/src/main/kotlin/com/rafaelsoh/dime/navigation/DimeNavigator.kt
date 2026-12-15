package com.rafaelsoh.dime.navigation

import androidx.compose.runtime.Stable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelsoh.dime.data.BudgetRepository
import com.rafaelsoh.dime.data.CategoryRepository
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch

/** Finds the budget whose category has the given name, as the budget widget names it (`BudgetWidget.swift:76`). */
class BudgetFinder(
    private val budgets: BudgetRepository,
    private val categories: CategoryRepository,
) {
    suspend fun budgetNamed(name: String): OpenBudget? {
        val categoryIds =
            categories
                .observeAll()
                .first()
                .filter { it.name == name }
                .map { it.id }
                .toSet()
        val budget = budgets.observeAll().first().firstOrNull { it.categoryId in categoryIds } ?: return null
        return OpenBudget(id = budget.id, name = name)
    }
}

data class OpenBudget(
    val id: String,
    val name: String,
)

/** The home screen's navigation state and the deep-link router of `HomeView.open(_:)`. */
@Stable
class DimeNavigator(
    private val budgetFinder: BudgetFinder,
    initialTab: DimeTab = DimeTab.Log,
) : ViewModel() {
    var currentTab by mutableStateOf(initialTab)
        private set
    var showsNewTransaction by mutableStateOf(false)
        private set
    var launchesSearch by mutableStateOf(false)
        private set

    /** The budget whose detail is open on the Budget tab, or null for the budget list. */
    var openBudget by mutableStateOf<OpenBudget?>(null)
        private set

    fun selectTab(tab: DimeTab) {
        currentTab = tab
        launchesSearch = false
    }

    fun openNewTransaction() {
        showsNewTransaction = true
    }

    fun dismissNewTransaction() {
        showsNewTransaction = false
    }

    /** Settings' Categories screen (`SettingsView.swift:358`), shown over the tabs. */
    var showsCategories by mutableStateOf(false)
        private set

    fun closeBudget() {
        openBudget = null
    }

    fun openCategories() {
        showsCategories = true
    }

    fun closeCategories() {
        showsCategories = false
    }

    /** Opens a `dimeapp://` URL; anything else is ignored, as on iOS. */
    fun handle(url: String) {
        val link = DeepLink.parse(url) ?: return
        viewModelScope.launch { open(link) }
    }

    suspend fun open(link: DeepLink) {
        when (link) {
            DeepLink.NewExpense -> {
                showsNewTransaction = true
            }

            DeepLink.Search -> {
                currentTab = DimeTab.Log
                launchesSearch = true
            }

            DeepLink.Insights -> {
                currentTab = DimeTab.Insights
            }

            is DeepLink.Budget -> {
                currentTab = DimeTab.Budget
                openBudget = link.name?.let { budgetFinder.budgetNamed(it) }
            }

            DeepLink.QuickAdd -> {
                currentTab = DimeTab.Settings
            }
        }
    }
}
