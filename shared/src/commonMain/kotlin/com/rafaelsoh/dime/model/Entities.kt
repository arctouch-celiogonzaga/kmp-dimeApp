package com.rafaelsoh.dime.model

import kotlin.time.Instant

data class Account(
    val id: String,
    val dateCreated: Instant? = null,
    val name: String? = null,
    val order: Long = 0,
    val symbol: String? = null,
)

data class Category(
    val id: String,
    val colour: String? = null,
    val dateCreated: Instant? = null,
    val emoji: String? = null,
    val income: Boolean = false,
    val name: String? = null,
    val order: Long = 0,
)

data class Budget(
    val id: String,
    val accountScope: String? = null,
    val amount: Double = 0.0,
    val dateCreated: Instant? = null,
    val green: Boolean = false,
    val rolloverAnchor: Instant? = null,
    val rolloverBalance: Double = 0.0,
    val rolloverEnabled: Boolean = false,
    val startDate: Instant? = null,
    val type: Int = 0,
    val categoryId: String? = null,
)

data class MainBudget(
    val accountScope: String? = null,
    val amount: Double = 0.0,
    val dateCreated: Instant? = null,
    val green: Boolean = false,
    val rolloverAnchor: Instant? = null,
    val rolloverBalance: Double = 0.0,
    val rolloverEnabled: Boolean = false,
    val startDate: Instant? = null,
    val type: Int = 0,
)

data class TemplateTransaction(
    val id: String,
    val amount: Double = 0.0,
    val currencyCode: String? = null,
    val income: Boolean = false,
    val note: String? = null,
    val order: Int = 0,
    val recurringCoefficient: Int = 0,
    val recurringType: Int = 0,
    val accountId: String? = null,
    val categoryId: String? = null,
)

data class Transaction(
    val id: String,
    val amount: Double = 0.0,
    val currencyCode: String? = null,
    val date: Instant? = null,
    val day: Instant? = null,
    val income: Boolean = false,
    val month: Instant? = null,
    val note: String? = null,
    val onceRecurring: Boolean = false,
    val recurringCoefficient: Int = 0,
    val recurringType: Int = 0,
    val transferId: String? = null,
    val accountId: String? = null,
    val categoryId: String? = null,
)
