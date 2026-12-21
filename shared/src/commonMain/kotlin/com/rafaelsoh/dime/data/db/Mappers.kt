package com.rafaelsoh.dime.data.db

import com.rafaelsoh.dime.model.Account
import com.rafaelsoh.dime.model.Budget
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.model.MainBudget
import com.rafaelsoh.dime.model.TemplateTransaction
import com.rafaelsoh.dime.model.Transaction
import kotlin.time.Instant

private fun Instant?.toMillis(): Long? = this?.toEpochMilliseconds()

private fun Long?.toInstant(): Instant? = this?.let(Instant::fromEpochMilliseconds)

internal fun AccountEntity.toModel() = Account(id, dateCreated.toInstant(), name, order, symbol)

internal fun Account.toEntity() = AccountEntity(id, dateCreated.toMillis(), name, order, symbol)

internal fun CategoryEntity.toModel() = Category(id, colour, dateCreated.toInstant(), emoji, income, name, order)

internal fun Category.toEntity() = CategoryEntity(id, colour, dateCreated.toMillis(), emoji, income, name, order)

internal fun BudgetEntity.toModel() = Budget(
    id = id,
    accountScope = accountScope,
    amount = amount,
    dateCreated = dateCreated.toInstant(),
    green = green,
    rolloverAnchor = rolloverAnchor.toInstant(),
    rolloverBalance = rolloverBalance,
    rolloverEnabled = rolloverEnabled,
    startDate = startDate.toInstant(),
    type = type,
    categoryId = categoryId,
)

internal fun Budget.toEntity() = BudgetEntity(
    id = id,
    accountScope = accountScope,
    amount = amount,
    dateCreated = dateCreated.toMillis(),
    green = green,
    rolloverAnchor = rolloverAnchor.toMillis(),
    rolloverBalance = rolloverBalance,
    rolloverEnabled = rolloverEnabled,
    startDate = startDate.toMillis(),
    type = type,
    categoryId = categoryId,
)

internal fun MainBudgetEntity.toModel() = MainBudget(
    accountScope = accountScope,
    amount = amount,
    dateCreated = dateCreated.toInstant(),
    green = green,
    rolloverAnchor = rolloverAnchor.toInstant(),
    rolloverBalance = rolloverBalance,
    rolloverEnabled = rolloverEnabled,
    startDate = startDate.toInstant(),
    type = type,
)

internal fun MainBudget.toEntity() = MainBudgetEntity(
    accountScope = accountScope,
    amount = amount,
    dateCreated = dateCreated.toMillis(),
    green = green,
    rolloverAnchor = rolloverAnchor.toMillis(),
    rolloverBalance = rolloverBalance,
    rolloverEnabled = rolloverEnabled,
    startDate = startDate.toMillis(),
    type = type,
)

internal fun TemplateTransactionEntity.toModel() = TemplateTransaction(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    income = income,
    note = note,
    order = order,
    recurringCoefficient = recurringCoefficient,
    recurringType = recurringType,
    accountId = accountId,
    categoryId = categoryId,
)

internal fun TemplateTransaction.toEntity() = TemplateTransactionEntity(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    income = income,
    note = note,
    order = order,
    recurringCoefficient = recurringCoefficient,
    recurringType = recurringType,
    accountId = accountId,
    categoryId = categoryId,
)

internal fun TransactionEntity.toModel() = Transaction(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    date = date.toInstant(),
    day = day.toInstant(),
    income = income,
    month = month.toInstant(),
    note = note,
    onceRecurring = onceRecurring,
    recurringCoefficient = recurringCoefficient,
    recurringType = recurringType,
    transferId = transferId,
    accountId = accountId,
    categoryId = categoryId,
)

internal fun Transaction.toEntity() = TransactionEntity(
    id = id,
    amount = amount,
    currencyCode = currencyCode,
    date = date.toMillis(),
    day = day.toMillis(),
    income = income,
    month = month.toMillis(),
    note = note,
    onceRecurring = onceRecurring,
    recurringCoefficient = recurringCoefficient,
    recurringType = recurringType,
    transferId = transferId,
    accountId = accountId,
    categoryId = categoryId,
)
