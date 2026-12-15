package com.rafaelsoh.dime.ui.category

import android.app.Application
import com.rafaelsoh.dime.data.db.RoomTransactionRepository
import com.rafaelsoh.dime.domain.category.CategoryError
import com.rafaelsoh.dime.domain.category.EXPENSE_PALETTE
import com.rafaelsoh.dime.domain.category.EXPENSE_SUGGESTIONS
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryFate
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.Transaction
import com.rafaelsoh.dime.settings.SettingKeys
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.advanceUntilIdle
import kotlinx.coroutines.test.resetMain
import kotlinx.coroutines.test.runTest
import kotlinx.coroutines.test.setMain
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.time.Instant

/** The ViewModel over the real use cases and an in-memory Room database. */
@OptIn(ExperimentalCoroutinesApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class CategoriesViewModelTest {
    private val food = Category(id = "c-food", name = "Food", emoji = "🍔", colour = EXPENSE_PALETTE[0], order = 1)
    private val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠", colour = EXPENSE_PALETTE[1], order = 2)
    private val salary = Category(id = "c-salary", name = "Salary", emoji = "💼", colour = "IncomeGreen", income = true, order = 1)

    private lateinit var app: CategoriesTestApp

    private fun TestScope.start(vararg categories: Category): CategoriesViewModel {
        Dispatchers.setMain(StandardTestDispatcher(testScheduler))
        app = CategoriesTestApp(StandardTestDispatcher(testScheduler), backgroundScope)
        val viewModel = app.viewModel()
        backgroundScope.launch { viewModel.uiState.collect {} }
        launch { categories.forEach { app.categories.save(it) } }
        advanceUntilIdle()
        return viewModel
    }

    @After
    fun tearDown() {
        app.database.close()
        Dispatchers.resetMain()
    }

    @Test
    fun listsTheChosenKindInOrderWithItsFreeSuggestions() = runTest {
        val viewModel = start(rent, salary, food)

        assertEquals(listOf(food, rent), viewModel.uiState.value.categories)
        assertEquals(EXPENSE_SUGGESTIONS.filter { it.name != "Food" && it.name != "Rent" }, viewModel.uiState.value.suggestions)

        viewModel.selectKind(income = true)
        advanceUntilIdle()

        assertEquals(listOf(salary), viewModel.uiState.value.categories)
    }

    @Test
    fun withIncomeTrackingOffOnlyExpensesShow() = runTest {
        val viewModel = start(food, salary)
        app.settings.set(SettingKeys.incomeTracking, false)

        viewModel.selectKind(income = true)
        advanceUntilIdle()

        assertFalse(viewModel.uiState.value.incomeTracking)
        assertEquals(listOf(food), viewModel.uiState.value.categories)
    }

    @Test
    fun aRefusedCategoryKeepsTheEditorOpenAndSaysWhy() = runTest {
        val viewModel = start(food)
        viewModel.openNewCategory()
        advanceUntilIdle()

        viewModel.updateEditor { it.copy(name = "FOOD", emoji = "🥗") }
        viewModel.submitEditor()
        advanceUntilIdle()

        assertEquals(CategoriesMessage.Refused(CategoryError.DuplicateName), viewModel.uiState.value.message)
        assertEquals(
            "FOOD",
            viewModel.uiState.value.editor
                ?.name,
        )
        assertEquals(listOf(food), viewModel.uiState.value.categories)
    }

    @Test
    fun addingSavesTheCategoryAndReadiesTheEditorForTheNextOne() = runTest {
        val viewModel = start(food)
        viewModel.openNewCategory()
        advanceUntilIdle()
        assertEquals(
            EXPENSE_PALETTE[1],
            viewModel.uiState.value.editor
                ?.colour,
        )

        viewModel.updateEditor { it.copy(name = "iced coffee", emoji = "☕️") }
        viewModel.submitEditor()
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(CategoriesMessage.Added("iced coffee"), state.message)
        assertEquals(listOf("Food", "Iced Coffee"), state.categories.map { it.name })
        assertEquals(EXPENSE_PALETTE[1], state.categories.last().colour)
        assertEquals("", state.editor?.name)
        assertEquals(EXPENSE_PALETTE[2], state.editor?.colour)
        assertEquals(listOf(EXPENSE_PALETTE[0], EXPENSE_PALETTE[1]), state.editor?.takenColours)
    }

    @Test
    fun editingClosesTheEditorAndFreesTheCategorysOwnColour() = runTest {
        val viewModel = start(food, rent)
        viewModel.openEditor(rent)
        advanceUntilIdle()
        assertEquals(
            listOf(EXPENSE_PALETTE[0]),
            viewModel.uiState.value.editor
                ?.takenColours,
        )

        viewModel.updateEditor { it.copy(name = "housing") }
        viewModel.submitEditor()
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.editor)
        assertEquals(CategoriesMessage.Edited("housing"), viewModel.uiState.value.message)
        assertEquals("Housing", app.categories.get(rent.id)?.name)
    }

    @Test
    fun movingDownSavesTheNewOrder() = runTest {
        val viewModel = start(food, rent)

        viewModel.moveDown(0)
        advanceUntilIdle()

        assertEquals(
            listOf("c-rent", "c-food"),
            viewModel.uiState.value.categories
                .map { it.id },
        )
    }

    @Test
    fun deletingMovesTheTransactionsToTheChosenCategory() = runTest {
        val viewModel = start(food, rent, salary)
        val transactions = RoomTransactionRepository(app.database.transactionDao())
        val lunch = Transaction(id = "t-lunch", categoryId = food.id, date = Instant.DISTANT_PAST)
        launch { transactions.save(lunch) }
        advanceUntilIdle()

        viewModel.requestDelete(food)
        advanceUntilIdle()
        val request = viewModel.uiState.value.deleteRequest
        assertEquals(1, request?.transactionCount)
        assertEquals(listOf(rent), request?.destinations)

        viewModel.confirmDelete(DeleteCategoryFate.MoveTo(rent.id))
        advanceUntilIdle()

        assertNull(viewModel.uiState.value.deleteRequest)
        assertEquals(listOf(rent), viewModel.uiState.value.categories)
        assertEquals(rent.id, transactions.get(lunch.id)?.categoryId)
    }

    @Test
    fun aSuggestionIsAddedAndLeavesTheSuggestions() = runTest {
        val viewModel = start()

        viewModel.addSuggestion(EXPENSE_SUGGESTIONS[0], localisedName = "Comida")
        advanceUntilIdle()

        val state = viewModel.uiState.value
        assertEquals(listOf("Comida"), state.categories.map { it.name })
        assertEquals(EXPENSE_SUGGESTIONS.drop(1), state.suggestions)
    }

    @Test
    fun hidingSuggestionsIsRememberedAndAnnounced() = runTest {
        val viewModel = start()

        viewModel.toggleSuggestions()

        // DataStore writes on its own IO thread, which advanceUntilIdle does not wait for.
        val state = viewModel.uiState.first { !it.suggestionsShown && it.message != null }
        assertEquals(CategoriesMessage.SuggestionsHidden, state.message)
        assertFalse(app.settings.observeCategorySuggestions().first())
    }
}
