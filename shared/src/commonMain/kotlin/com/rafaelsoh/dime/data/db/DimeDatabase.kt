package com.rafaelsoh.dime.data.db

import androidx.room3.ConstructedBy
import androidx.room3.Database
import androidx.room3.RoomDatabase
import androidx.room3.RoomDatabaseConstructor
import androidx.sqlite.SQLiteDriver
import androidx.sqlite.driver.bundled.BundledSQLiteDriver
import kotlinx.coroutines.CoroutineDispatcher

@Database(
    entities = [
        AccountEntity::class,
        CategoryEntity::class,
        BudgetEntity::class,
        MainBudgetEntity::class,
        TemplateTransactionEntity::class,
        TransactionEntity::class,
    ],
    version = 1,
)
@ConstructedBy(DimeDatabaseConstructor::class)
abstract class DimeDatabase : RoomDatabase() {
    abstract fun accountDao(): AccountDao

    abstract fun categoryDao(): CategoryDao

    abstract fun budgetDao(): BudgetDao

    abstract fun mainBudgetDao(): MainBudgetDao

    abstract fun templateTransactionDao(): TemplateTransactionDao

    abstract fun transactionDao(): TransactionDao
}

// The Room compiler generates the actual implementations.
@Suppress("KotlinNoActualForExpect")
expect object DimeDatabaseConstructor : RoomDatabaseConstructor<DimeDatabase> {
    override fun initialize(): DimeDatabase
}

fun RoomDatabase.Builder<DimeDatabase>.buildDimeDatabase(
    queryDispatcher: CoroutineDispatcher,
    driver: SQLiteDriver = BundledSQLiteDriver(),
): DimeDatabase = setDriver(driver)
    .setQueryCoroutineContext(queryDispatcher)
    .build()
