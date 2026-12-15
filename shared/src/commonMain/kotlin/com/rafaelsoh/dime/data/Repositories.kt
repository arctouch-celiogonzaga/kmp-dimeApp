package com.rafaelsoh.dime.data

import com.rafaelsoh.dime.model.Account
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.MainBudget
import com.rafaelsoh.dime.model.TemplateTransaction
import com.rafaelsoh.dime.model.Transaction
import kotlinx.coroutines.flow.Flow

/** CRUD over one entity type. Signatures use domain types only, never database types. */
interface EntityRepository<T> {
    fun observeAll(): Flow<List<T>>

    suspend fun get(id: String): T?

    suspend fun save(item: T)

    suspend fun delete(id: String)
}

// One interface per entity, not type aliases: DI containers key bindings by erased class, so aliases of
// EntityRepository<T> would all resolve to the same binding.
interface AccountRepository : EntityRepository<Account>

/** [delete] also deletes the category's budget, transactions and templates. */
interface CategoryRepository : EntityRepository<Category> {
    /** Saves every item in one database transaction, as a reorder needs. */
    suspend fun saveAll(items: List<Category>)

    suspend fun transactionCount(id: String): Int

    /**
     * Moves the category's transactions and templates to [targetId], or to no category when it is null or no
     * longer exists, then deletes the category and its budget. All or nothing.
     */
    suspend fun moveEntriesAndDelete(id: String, targetId: String?)
}

interface BudgetRepository : EntityRepository<Budget>

interface TemplateTransactionRepository : EntityRepository<TemplateTransaction>

interface TransactionRepository : EntityRepository<Transaction>

interface MainBudgetRepository {
    fun observe(): Flow<MainBudget?>

    suspend fun save(budget: MainBudget)

    suspend fun delete()
}
