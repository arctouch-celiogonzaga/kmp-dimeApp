package com.rafaelsoh.dime.data.db

import androidx.room3.Dao
import androidx.room3.Query
import androidx.room3.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface AccountDao {
    @Query("SELECT * FROM account ORDER BY `order`")
    fun observeAll(): Flow<List<AccountEntity>>

    @Query("SELECT * FROM account WHERE id = :id")
    suspend fun get(id: String): AccountEntity?

    @Upsert
    suspend fun upsert(entity: AccountEntity)

    @Query("DELETE FROM account WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface CategoryDao {
    @Query("SELECT * FROM category ORDER BY `order`")
    fun observeAll(): Flow<List<CategoryEntity>>

    @Query("SELECT * FROM category WHERE id = :id")
    suspend fun get(id: String): CategoryEntity?

    @Upsert
    suspend fun upsert(entity: CategoryEntity)

    @Query("DELETE FROM category WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM budget ORDER BY dateCreated")
    fun observeAll(): Flow<List<BudgetEntity>>

    @Query("SELECT * FROM budget WHERE id = :id")
    suspend fun get(id: String): BudgetEntity?

    @Upsert
    suspend fun upsert(entity: BudgetEntity)

    @Query("DELETE FROM budget WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface MainBudgetDao {
    @Query("SELECT * FROM main_budget WHERE `key` = 'main'")
    fun observe(): Flow<MainBudgetEntity?>

    @Upsert
    suspend fun upsert(entity: MainBudgetEntity)

    @Query("DELETE FROM main_budget")
    suspend fun delete()
}

@Dao
interface TemplateTransactionDao {
    @Query("SELECT * FROM template_transaction ORDER BY `order`")
    fun observeAll(): Flow<List<TemplateTransactionEntity>>

    @Query("SELECT * FROM template_transaction WHERE id = :id")
    suspend fun get(id: String): TemplateTransactionEntity?

    @Upsert
    suspend fun upsert(entity: TemplateTransactionEntity)

    @Query("DELETE FROM template_transaction WHERE id = :id")
    suspend fun delete(id: String)
}

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transaction_entry ORDER BY date DESC")
    fun observeAll(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transaction_entry WHERE id = :id")
    suspend fun get(id: String): TransactionEntity?

    @Upsert
    suspend fun upsert(entity: TransactionEntity)

    @Query("DELETE FROM transaction_entry WHERE id = :id")
    suspend fun delete(id: String)
}
