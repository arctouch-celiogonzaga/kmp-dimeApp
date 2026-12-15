package com.rafaelsoh.dime.ui.category

import android.app.Application
import androidx.compose.ui.semantics.SemanticsActions
import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.hasContentDescription
import androidx.compose.ui.test.hasTestTag
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.junit4.v2.createComposeRule
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performTextInput
import com.rafaelsoh.dime.data.db.RoomTransactionRepository
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.domain.category.EXPENSE_PALETTE
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.Transaction
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import kotlinx.coroutines.cancel
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.runBlocking
import org.junit.After
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config
import kotlin.time.Instant

/** The Categories screen end to end: Compose, ViewModel, use cases and an in-memory Room database. */
@OptIn(ExperimentalTestApi::class)
@RunWith(RobolectricTestRunner::class)
@Config(application = Application::class)
class CategoriesScreenTest {
    @get:Rule
    val compose = createComposeRule()

    private val io = CoroutineScope(SupervisorJob() + Dispatchers.IO)
    private val app = CategoriesTestApp(Dispatchers.IO, io)
    private val food = Category(id = "c-food", name = "Food", emoji = "🍔", colour = EXPENSE_PALETTE[0], order = 1)
    private val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠", colour = EXPENSE_PALETTE[1], order = 2)

    private fun show(vararg categories: Category) {
        runBlocking { categories.forEach { app.categories.save(it) } }
        val viewModel = app.viewModel()
        compose.setContent { DimeTheme(darkTheme = false) { CategoriesScreen(viewModel, onBack = {}) } }
        categories.forEach { compose.waitUntilExactlyOneExists(hasTestTag("category_${it.id}")) }
    }

    private fun storedNames() = runBlocking {
        app.categories
            .observeAll()
            .first()
            .map { it.name }
    }

    // The in-memory database is left open: the rule disposes the composition after @After, and closing first
    // fails the screen's last query.
    @After
    fun tearDown() {
        io.cancel()
    }

    @Test
    fun addingACategoryThroughTheSheetListsItAndSaysSo() {
        show(food)

        compose.onNodeWithTag("new_category").performClick()
        compose.onNodeWithTag("category_emoji").performTextInput("☕")
        compose.onNodeWithTag("category_name").performTextInput("iced coffee")
        compose.onNodeWithTag("save_category").performClick()

        compose.waitUntilExactlyOneExists(hasText("Added iced coffee"))
        compose.waitUntilExactlyOneExists(hasText("Iced Coffee"))
        assertEquals(listOf("Food", "Iced Coffee"), storedNames())
    }

    @Test
    fun aDuplicateNameIsRefusedWithItsToast() {
        show(food)

        compose.onNodeWithTag("new_category").performClick()
        compose.onNodeWithTag("category_emoji").performTextInput("🥗")
        compose.onNodeWithTag("category_name").performTextInput("food")
        compose.onNodeWithTag("save_category").performClick()

        compose.waitUntilExactlyOneExists(hasText("Duplicate Name"))
        assertEquals(listOf("Food"), storedNames())
    }

    @Test
    fun reorderModeMovesACategoryDown() {
        show(food, rent)

        compose.onNodeWithTag("reorder").performClick()
        compose.waitUntilExactlyOneExists(hasContentDescription("Move Food down"))
        compose.onNodeWithContentDescription("Move Food down").performClick()

        compose.waitUntil { storedNames() == listOf("Rent", "Food") }
    }

    @Test
    fun deletingWithTransactionsMovesThemToTheChosenCategory() {
        show(food, rent)
        val transactions = RoomTransactionRepository(app.database.transactionDao())
        runBlocking { transactions.save(Transaction(id = "t-lunch", categoryId = food.id, date = Instant.DISTANT_PAST)) }

        val actions = compose.onNodeWithTag("category_c-food").fetchSemanticsNode().config[SemanticsActions.CustomActions]
        compose.runOnIdle { actions.single { it.label == "Delete" }.action() }
        compose.waitUntilExactlyOneExists(hasText("Food has 1 transaction. What should happen to it?"))
        compose.onNodeWithTag("fate_move").performClick()
        compose.onNodeWithTag("move_to_c-rent").performClick()
        compose.onNode(hasText("Delete Category")).performClick()

        compose.waitUntil { storedNames() == listOf("Rent") }
        assertEquals(rent.id, runBlocking { transactions.get("t-lunch")?.categoryId })
    }

    @Test
    fun tappingASuggestionAddsIt() {
        show()

        compose.waitUntilExactlyOneExists(hasTestTag("suggestion_Transport"))
        compose.onNodeWithTag("suggestion_Transport").performClick()

        compose.waitUntilExactlyOneExists(hasTestTag("category_c-0"))
        assertEquals(listOf("Transport"), storedNames())
    }
}
