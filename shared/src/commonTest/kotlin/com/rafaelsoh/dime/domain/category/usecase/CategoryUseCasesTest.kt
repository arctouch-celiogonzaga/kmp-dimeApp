package com.rafaelsoh.dime.domain.category.usecase

import com.rafaelsoh.dime.data.db.DimeDatabase
import com.rafaelsoh.dime.data.db.PlatformRunnerTest
import com.rafaelsoh.dime.data.db.RoomCategoryRepository
import com.rafaelsoh.dime.data.db.RoomTemplateTransactionRepository
import com.rafaelsoh.dime.data.db.RoomTransactionRepository
import com.rafaelsoh.dime.data.db.buildDimeDatabase
import com.rafaelsoh.dime.data.db.inMemoryDimeDatabaseBuilder
import com.rafaelsoh.dime.data.db.testSqliteDriver
import com.rafaelsoh.dime.domain.category.CategoryError
import com.rafaelsoh.dime.domain.category.EXPENSE_PALETTE
import com.rafaelsoh.dime.domain.category.EXPENSE_SUGGESTIONS
import com.rafaelsoh.dime.domain.category.INCOME_COLOUR
import com.rafaelsoh.dime.domain.category.INCOME_SUGGESTIONS
import com.rafaelsoh.dime.fixtures.FixtureLoader
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.TemplateTransaction
import com.rafaelsoh.dime.model.Transaction
import com.rafaelsoh.dime.time.FakeClock
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlinx.serialization.json.JsonElement
import kotlinx.serialization.json.JsonNull
import kotlinx.serialization.json.contentOrNull
import kotlinx.serialization.json.jsonArray
import kotlinx.serialization.json.jsonObject
import kotlinx.serialization.json.jsonPrimitive
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNull
import kotlin.test.assertTrue
import kotlin.time.Instant

/** The category use cases against a real in-memory Room database. */
class CategoryUseCasesTest : PlatformRunnerTest() {
    private val opened = mutableListOf<DimeDatabase>()
    private val now = Instant.fromEpochMilliseconds(1_765_900_000_000)
    private var nextId = 0

    private fun TestScope.newDatabase(): DimeDatabase = inMemoryDimeDatabaseBuilder()
        .buildDimeDatabase(StandardTestDispatcher(testScheduler), testSqliteDriver())
        .also { opened += it }

    private fun saveCategory(repository: RoomCategoryRepository) = SaveCategoryUseCase(repository, FakeClock(now)) { "c-new-${nextId++}" }

    @AfterTest
    fun closeDatabases() {
        opened.forEach { it.close() }
    }

    private val food = Category(id = "c-food", name = "Food", emoji = "🍔", colour = EXPENSE_PALETTE[0], order = 1)
    private val salary = Category(id = "c-salary", name = "Salary", emoji = "💰", colour = INCOME_COLOUR, income = true, order = 1)

    @Test
    fun aNewExpenseIsNormalisedTimestampedAndGoesLastInItsKind() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        repository.save(food)
        repository.save(salary.copy(order = 7))

        val error = saveCategory(repository)(CategoryDraft(name = "  iced COFFEE ", emoji = "☕️", income = false, colour = EXPENSE_PALETTE[4]))

        assertNull(error)
        assertEquals(
            Category(id = "c-new-0", name = "Iced Coffee", emoji = "☕️", colour = EXPENSE_PALETTE[4], dateCreated = now, order = 2),
            repository.get("c-new-0"),
        )
    }

    @Test
    fun aNewIncomeStoresTheIncomeColourWhateverWasPicked() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())

        saveCategory(repository)(CategoryDraft(name = "Tips", emoji = "🪙", income = true, colour = EXPENSE_PALETTE[4]))

        assertEquals(INCOME_COLOUR, repository.get("c-new-0")?.colour)
        assertEquals(1, repository.get("c-new-0")?.order)
    }

    @Test
    fun aRefusedCategoryIsNotSaved() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        repository.save(food)

        val error = saveCategory(repository)(CategoryDraft(name = "food", emoji = "🥗", income = false, colour = EXPENSE_PALETTE[1]))

        assertEquals(CategoryError.DuplicateName, error)
        assertEquals(listOf(food), repository.observeAll().first())
    }

    @Test
    fun editingKeepsItsOwnNameAndEmojiFreeAndKeepsKindAndOrder() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        repository.save(food)

        val error = saveCategory(repository)(CategoryDraft(name = "food", emoji = "🍔", income = true, colour = EXPENSE_PALETTE[5], editing = food))

        assertNull(error)
        assertEquals(food.copy(name = "Food", colour = EXPENSE_PALETTE[5]), repository.get(food.id))
    }

    @Test
    fun editingAnIncomeCategoryKeepsItsColour() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        val legacy = salary.copy(colour = "#76FBB1")
        repository.save(legacy)

        saveCategory(repository)(CategoryDraft(name = "Wages", emoji = "💰", income = true, colour = EXPENSE_PALETTE[5], editing = legacy))

        assertEquals(legacy.copy(name = "Wages"), repository.get(legacy.id))
    }

    @Test
    fun aSuggestionIsAddedUnderItsLocalisedNameWithTheNextFreeColour() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        repository.save(food)
        val addSuggestion = AddSuggestedCategoryUseCase(repository, FakeClock(now)) { "c-suggested" }

        val added = addSuggestion(EXPENSE_SUGGESTIONS[1], localisedName = "Transporte", income = false)

        assertTrue(added)
        assertEquals(
            Category(id = "c-suggested", name = "Transporte", emoji = "🚆", colour = EXPENSE_PALETTE[1], dateCreated = now, order = 2),
            repository.get("c-suggested"),
        )
    }

    @Test
    fun aSuggestionThatIsNoLongerFreeIsNotAdded() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        repository.save(salary.copy(name = "Paycheck"))
        val addSuggestion = AddSuggestedCategoryUseCase(repository, FakeClock(now)) { "c-suggested" }

        assertFalse(addSuggestion(INCOME_SUGGESTIONS[0], localisedName = "Paycheck", income = true))
        assertNull(repository.get("c-suggested"))
    }

    @Test
    fun movingACategorySavesTheNewOrder() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠", order = 2)
        repository.save(food)
        repository.save(rent)

        MoveCategoryUseCase(repository)(listOf(food, rent), from = 1, destination = 0)

        assertEquals(listOf("c-rent", "c-food"), repository.observeAll().first().map { it.id })
    }

    @Test
    fun deletingMatchesIos() = runTest {
        val cases = FixtureLoader.load("categories").filter { it.first.startsWith("delete-") }
        assertEquals(3, cases.size)
        cases.forEach { (file, fixture) ->
            val database = newDatabase()
            val categories = RoomCategoryRepository(database.categoryDao())
            val transactions = RoomTransactionRepository(database.transactionDao())
            val templates = RoomTemplateTransactionRepository(database.templateTransactionDao())
            val input = fixture.input
            input.names("categories").forEach { categories.save(Category(id = it, name = it, emoji = it)) }
            input.entries("transactions").forEach { (label, category) ->
                transactions.save(Transaction(id = label, note = label, categoryId = category, date = now, day = now, month = now))
            }
            input.entries("templates").forEach { (label, category) -> templates.save(TemplateTransaction(id = label, categoryId = category)) }

            val fate = input.jsonObject.getValue("fate").jsonObject
            DeleteCategoryUseCase(categories)(
                categoryId =
                    input.jsonObject
                        .getValue("delete")
                        .jsonPrimitive.content,
                fate =
                    if ("delete" in fate) {
                        DeleteCategoryFate.DeleteEntries
                    } else {
                        DeleteCategoryFate.MoveTo(fate.getValue("move").jsonPrimitive.contentOrNull)
                    },
            )

            val expected = fixture.expected
            assertEquals(expected.names("categories"), categories.observeAll().first().map { it.id }, file)
            assertEquals(
                expected.entries("transactions").toSet(),
                transactions
                    .observeAll()
                    .first()
                    .map { it.id to it.categoryId }
                    .toSet(),
                file,
            )
            assertEquals(
                expected.entries("templates").toSet(),
                templates
                    .observeAll()
                    .first()
                    .map { it.id to it.categoryId }
                    .toSet(),
                file,
            )
        }
    }

    private fun JsonElement.names(field: String) = jsonObject.getValue(field).jsonArray.map { it.jsonPrimitive.content }

    private fun JsonElement.entries(field: String): List<Pair<String, String?>> = jsonObject.getValue(field).jsonArray.map { entry ->
        val category = entry.jsonObject.getValue("category")
        entry.jsonObject
            .getValue("label")
            .jsonPrimitive.content to (if (category is JsonNull) null else category.jsonPrimitive.content)
    }
}
