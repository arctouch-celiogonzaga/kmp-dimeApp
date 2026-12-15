package com.rafaelsoh.dime.data.db

import com.rafaelsoh.dime.model.Account
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.MainBudget
import com.rafaelsoh.dime.model.TemplateTransaction
import com.rafaelsoh.dime.model.Transaction
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.StandardTestDispatcher
import kotlinx.coroutines.test.TestScope
import kotlinx.coroutines.test.runTest
import kotlin.random.Random
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertNull
import kotlin.time.Instant

class RoomRepositoriesTest : PlatformRunnerTest() {
    private val opened = mutableListOf<DimeDatabase>()

    private fun TestScope.newDatabase(): DimeDatabase = inMemoryDimeDatabaseBuilder().buildDimeDatabase(StandardTestDispatcher(testScheduler), testSqliteDriver()).also { opened += it }

    @AfterTest
    fun closeDatabases() {
        opened.forEach { it.close() }
    }

    private val created = Instant.fromEpochMilliseconds(1_765_900_000_000)
    private val food = Category(id = "c-food", name = "Food", emoji = "🍔", colour = "#FF0000", dateCreated = created, order = 2)
    private val wallet = Account(id = "a-wallet", name = "Wallet", symbol = "wallet.pass", dateCreated = created, order = 1)

    private fun lunch(id: String = "t-lunch") = Transaction(
        id = id,
        amount = 12.5,
        currencyCode = "BRL",
        date = created,
        day = created,
        month = created,
        note = "Lunch",
        categoryId = food.id,
        accountId = wallet.id,
    )

    @Test
    fun accountSavesReadsUpdatesAndDeletes() = runTest {
        val repository = RoomAccountRepository(newDatabase().accountDao())

        repository.save(wallet)
        assertEquals(wallet, repository.get(wallet.id))

        repository.save(wallet.copy(name = "Cash"))
        assertEquals(listOf(wallet.copy(name = "Cash")), repository.observeAll().first())

        repository.delete(wallet.id)
        assertNull(repository.get(wallet.id))
    }

    @Test
    fun categorySavesReadsUpdatesAndDeletes() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())

        repository.save(food)
        assertEquals(food, repository.get(food.id))

        repository.save(food.copy(income = true))
        assertEquals(true, repository.get(food.id)?.income)

        repository.delete(food.id)
        assertNull(repository.get(food.id))
    }

    @Test
    fun budgetSavesReadsUpdatesAndDeletes() = runTest {
        val database = newDatabase()
        RoomCategoryRepository(database.categoryDao()).save(food)
        val repository = RoomBudgetRepository(database.budgetDao())
        val budget = Budget(id = "b-food", amount = 300.0, categoryId = food.id, rolloverEnabled = true, startDate = created)

        repository.save(budget)
        assertEquals(budget, repository.get(budget.id))

        repository.save(budget.copy(amount = 350.0))
        assertEquals(350.0, repository.get(budget.id)?.amount)

        repository.delete(budget.id)
        assertNull(repository.get(budget.id))
    }

    @Test
    fun mainBudgetKeepsASingleRow() = runTest {
        val repository = RoomMainBudgetRepository(newDatabase().mainBudgetDao())

        repository.save(MainBudget(amount = 1000.0, type = 2))
        repository.save(MainBudget(amount = 1200.0, type = 2))
        assertEquals(MainBudget(amount = 1200.0, type = 2), repository.observe().first())

        repository.delete()
        assertNull(repository.observe().first())
    }

    @Test
    fun templateSavesReadsUpdatesAndDeletes() = runTest {
        val database = newDatabase()
        RoomCategoryRepository(database.categoryDao()).save(food)
        val repository = RoomTemplateTransactionRepository(database.templateTransactionDao())
        val template = TemplateTransaction(id = "q-coffee", amount = 5.0, note = "Coffee", categoryId = food.id, order = 3)

        repository.save(template)
        assertEquals(template, repository.get(template.id))

        repository.save(template.copy(amount = 6.0))
        assertEquals(6.0, repository.get(template.id)?.amount)

        repository.delete(template.id)
        assertNull(repository.get(template.id))
    }

    @Test
    fun transactionSavesReadsUpdatesAndDeletes() = runTest {
        val database = newDatabase()
        RoomCategoryRepository(database.categoryDao()).save(food)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val repository = RoomTransactionRepository(database.transactionDao())

        repository.save(lunch())
        assertEquals(lunch(), repository.get("t-lunch"))

        repository.save(lunch().copy(amount = 13.0))
        assertEquals(13.0, repository.get("t-lunch")?.amount)

        repository.delete("t-lunch")
        assertNull(repository.get("t-lunch"))
    }

    @Test
    fun deletingACategoryDeletesItsBudgetTransactionsAndTemplates() = runTest {
        val database = newDatabase()
        RoomCategoryRepository(database.categoryDao()).save(food)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val budgets = RoomBudgetRepository(database.budgetDao())
        val templates = RoomTemplateTransactionRepository(database.templateTransactionDao())
        val transactions = RoomTransactionRepository(database.transactionDao())
        budgets.save(Budget(id = "b-food", categoryId = food.id))
        templates.save(TemplateTransaction(id = "q-food", categoryId = food.id))
        transactions.save(lunch())

        RoomCategoryRepository(database.categoryDao()).delete(food.id)

        assertNull(budgets.get("b-food"))
        assertNull(templates.get("q-food"))
        assertNull(transactions.get("t-lunch"))
    }

    @Test
    fun deletingAnAccountMovesItsTransactionsAndTemplatesToMain() = runTest {
        val database = newDatabase()
        RoomCategoryRepository(database.categoryDao()).save(food)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val templates = RoomTemplateTransactionRepository(database.templateTransactionDao())
        val transactions = RoomTransactionRepository(database.transactionDao())
        templates.save(TemplateTransaction(id = "q-food", categoryId = food.id, accountId = wallet.id))
        transactions.save(lunch())

        RoomAccountRepository(database.accountDao()).delete(wallet.id)

        assertNull(transactions.get("t-lunch")?.accountId)
        assertEquals(12.5, transactions.get("t-lunch")?.amount)
        assertNull(templates.get("q-food")?.accountId)
    }

    @Test
    fun categoriesSavedTogetherAreListedInTheirNewOrder() = runTest {
        val repository = RoomCategoryRepository(newDatabase().categoryDao())
        val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠", order = 1)
        repository.save(food)
        repository.save(rent)

        repository.saveAll(listOf(food.copy(order = 1), rent.copy(order = 2)))

        assertEquals(listOf("c-food", "c-rent"), repository.observeAll().first().map { it.id })
    }

    @Test
    fun transactionCountCountsOnlyTheCategorysTransactions() = runTest {
        val database = newDatabase()
        val categories = RoomCategoryRepository(database.categoryDao())
        val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠")
        categories.save(food)
        categories.save(rent)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val transactions = RoomTransactionRepository(database.transactionDao())
        transactions.save(lunch("t-1"))
        transactions.save(lunch("t-2"))
        transactions.save(lunch("t-3").copy(categoryId = rent.id))

        assertEquals(2, categories.transactionCount(food.id))
        assertEquals(0, categories.transactionCount("c-missing"))
    }

    @Test
    fun movingEntriesBeforeDeletingKeepsThemInTheTarget() = runTest {
        val database = newDatabase()
        val categories = RoomCategoryRepository(database.categoryDao())
        val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠")
        categories.save(food)
        categories.save(rent)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val budgets = RoomBudgetRepository(database.budgetDao())
        val templates = RoomTemplateTransactionRepository(database.templateTransactionDao())
        val transactions = RoomTransactionRepository(database.transactionDao())
        budgets.save(Budget(id = "b-food", categoryId = food.id))
        templates.save(TemplateTransaction(id = "q-food", categoryId = food.id))
        transactions.save(lunch())

        categories.moveEntriesAndDelete(food.id, rent.id)

        assertNull(categories.get(food.id))
        assertNull(budgets.get("b-food"))
        assertEquals(rent.id, transactions.get("t-lunch")?.categoryId)
        assertEquals(rent.id, templates.get("q-food")?.categoryId)
    }

    @Test
    fun movingEntriesToNoneOrToAMissingCategoryLeavesThemUncategorised() = runTest {
        val database = newDatabase()
        val categories = RoomCategoryRepository(database.categoryDao())
        val rent = Category(id = "c-rent", name = "Rent", emoji = "🏠")
        categories.save(food)
        categories.save(rent)
        RoomAccountRepository(database.accountDao()).save(wallet)
        val templates = RoomTemplateTransactionRepository(database.templateTransactionDao())
        val transactions = RoomTransactionRepository(database.transactionDao())
        transactions.save(lunch())
        templates.save(TemplateTransaction(id = "q-rent", categoryId = rent.id))

        categories.moveEntriesAndDelete(food.id, targetId = null)
        categories.moveEntriesAndDelete(rent.id, targetId = "c-deleted-elsewhere")

        assertEquals(12.5, transactions.get("t-lunch")?.amount)
        assertNull(transactions.get("t-lunch")?.categoryId)
        assertNull(templates.get("q-rent")?.categoryId)
        assertEquals(emptyList(), categories.observeAll().first())
    }

    @Test
    fun recordsSurviveClosingAndReopeningTheDatabase() = runTest {
        val fileName = "dime-test-${Random.nextLong()}.db"
        val first = fileDimeDatabaseBuilder(fileName).buildDimeDatabase(StandardTestDispatcher(testScheduler), testSqliteDriver())
        RoomCategoryRepository(first.categoryDao()).save(food)
        first.close()

        val reopened =
            fileDimeDatabaseBuilder(fileName)
                .buildDimeDatabase(StandardTestDispatcher(testScheduler), testSqliteDriver())
                .also { opened += it }

        assertEquals(food, RoomCategoryRepository(reopened.categoryDao()).get(food.id))
    }
}
