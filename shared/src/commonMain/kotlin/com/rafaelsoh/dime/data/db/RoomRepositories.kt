package com.rafaelsoh.dime.data.db

import com.rafaelsoh.dime.data.AccountRepository
import com.rafaelsoh.dime.data.BudgetRepository
import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.data.MainBudgetRepository
import com.rafaelsoh.dime.data.TemplateTransactionRepository
import com.rafaelsoh.dime.data.TransactionRepository
import com.rafaelsoh.dime.model.Account
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.MainBudget
import com.rafaelsoh.dime.model.TemplateTransaction
import com.rafaelsoh.dime.model.Transaction
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class RoomAccountRepository(
    private val dao: AccountDao,
) : AccountRepository {
    override fun observeAll(): Flow<List<Account>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun get(id: String): Account? = dao.get(id)?.toModel()

    override suspend fun save(item: Account) = dao.upsert(item.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)
}

class RoomCategoryRepository(
    private val dao: CategoryDao,
) : CategoryRepository {
    override fun observeAll(): Flow<List<Category>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun get(id: String): Category? = dao.get(id)?.toModel()

    override suspend fun save(item: Category) = dao.upsert(item.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)

    override suspend fun saveAll(items: List<Category>) = dao.upsertAll(items.map { it.toEntity() })

    override suspend fun transactionCount(id: String): Int = dao.transactionCount(id)

    override suspend fun moveEntriesAndDelete(id: String, targetId: String?) = dao.moveEntriesAndDelete(id, targetId)
}

class RoomBudgetRepository(
    private val dao: BudgetDao,
) : BudgetRepository {
    override fun observeAll(): Flow<List<Budget>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun get(id: String): Budget? = dao.get(id)?.toModel()

    override suspend fun save(item: Budget) = dao.upsert(item.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)
}

class RoomMainBudgetRepository(
    private val dao: MainBudgetDao,
) : MainBudgetRepository {
    override fun observe(): Flow<MainBudget?> = dao.observe().map { it?.toModel() }

    override suspend fun save(budget: MainBudget) = dao.upsert(budget.toEntity())

    override suspend fun delete() = dao.delete()
}

class RoomTemplateTransactionRepository(
    private val dao: TemplateTransactionDao,
) : TemplateTransactionRepository {
    override fun observeAll(): Flow<List<TemplateTransaction>> = dao.observeAll().map { rows ->
        rows.map { it.toModel() }
    }

    override suspend fun get(id: String): TemplateTransaction? = dao.get(id)?.toModel()

    override suspend fun save(item: TemplateTransaction) = dao.upsert(item.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)
}

class RoomTransactionRepository(
    private val dao: TransactionDao,
) : TransactionRepository {
    override fun observeAll(): Flow<List<Transaction>> = dao.observeAll().map { rows -> rows.map { it.toModel() } }

    override suspend fun get(id: String): Transaction? = dao.get(id)?.toModel()

    override suspend fun save(item: Transaction) = dao.upsert(item.toEntity())

    override suspend fun delete(id: String) = dao.delete(id)
}
