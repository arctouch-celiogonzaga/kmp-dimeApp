package com.rafaelsoh.dime.data.db

import androidx.room3.Entity
import androidx.room3.ForeignKey
import androidx.room3.Index
import androidx.room3.PrimaryKey

// Delete rules follow MainModel 7: deleting a category cascades to its budget, transactions and templates;
// deleting an account nullifies the reference, which means the Main account (decision 0010).
// Dates are epoch milliseconds.

@Entity(tableName = "account")
data class AccountEntity(
    @PrimaryKey val id: String,
    val dateCreated: Long?,
    val name: String?,
    val order: Long,
    val symbol: String?,
)

@Entity(tableName = "category")
data class CategoryEntity(
    @PrimaryKey val id: String,
    val colour: String?,
    val dateCreated: Long?,
    val emoji: String?,
    val income: Boolean,
    val name: String?,
    val order: Long,
)

@Entity(
    tableName = "budget",
    foreignKeys = [
        ForeignKey(CategoryEntity::class, ["id"], ["categoryId"], onDelete = ForeignKey.CASCADE),
    ],
    indices = [Index("categoryId")],
)
data class BudgetEntity(
    @PrimaryKey val id: String,
    val accountScope: String?,
    val amount: Double,
    val dateCreated: Long?,
    val green: Boolean,
    val rolloverAnchor: Long?,
    val rolloverBalance: Double,
    val rolloverEnabled: Boolean,
    val startDate: Long?,
    val type: Int,
    val categoryId: String?,
)

@Entity(tableName = "main_budget")
data class MainBudgetEntity(
    @PrimaryKey val key: String = KEY,
    val accountScope: String?,
    val amount: Double,
    val dateCreated: Long?,
    val green: Boolean,
    val rolloverAnchor: Long?,
    val rolloverBalance: Double,
    val rolloverEnabled: Boolean,
    val startDate: Long?,
    val type: Int,
) {
    companion object {
        const val KEY = "main"
    }
}

@Entity(
    tableName = "template_transaction",
    foreignKeys = [
        ForeignKey(CategoryEntity::class, ["id"], ["categoryId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(AccountEntity::class, ["id"], ["accountId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("categoryId"), Index("accountId")],
)
data class TemplateTransactionEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val currencyCode: String?,
    val income: Boolean,
    val note: String?,
    val order: Int,
    val recurringCoefficient: Int,
    val recurringType: Int,
    val accountId: String?,
    val categoryId: String?,
)

@Entity(
    tableName = "transaction_entry",
    foreignKeys = [
        ForeignKey(CategoryEntity::class, ["id"], ["categoryId"], onDelete = ForeignKey.CASCADE),
        ForeignKey(AccountEntity::class, ["id"], ["accountId"], onDelete = ForeignKey.SET_NULL),
    ],
    indices = [Index("categoryId"), Index("accountId"), Index("day"), Index("transferId")],
)
data class TransactionEntity(
    @PrimaryKey val id: String,
    val amount: Double,
    val currencyCode: String?,
    val date: Long?,
    val day: Long?,
    val income: Boolean,
    val month: Long?,
    val note: String?,
    val onceRecurring: Boolean,
    val recurringCoefficient: Int,
    val recurringType: Int,
    val transferId: String?,
    val accountId: String?,
    val categoryId: String?,
)
