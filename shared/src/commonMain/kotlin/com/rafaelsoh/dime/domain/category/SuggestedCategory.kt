package com.rafaelsoh.dime.domain.category

import com.rafaelsoh.dime.model.Category

/** A ready-made category. [name] is the English name, which the UI localises before showing or saving it. */
data class SuggestedCategory(
    val name: String,
    val emoji: String,
)

val EXPENSE_SUGGESTIONS: List<SuggestedCategory> =
    listOf(
        SuggestedCategory("Food", "🍔"),
        SuggestedCategory("Transport", "🚆"),
        SuggestedCategory("Rent", "🏠"),
        SuggestedCategory("Subscriptions", "🔄"),
        SuggestedCategory("Groceries", "🛒"),
        SuggestedCategory("Family", "👨‍👩‍👦"),
        SuggestedCategory("Utilities", "💡"),
        SuggestedCategory("Fashion", "👔"),
        SuggestedCategory("Healthcare", "🚑"),
        SuggestedCategory("Pets", "🐕"),
        SuggestedCategory("Sneakers", "👟"),
        SuggestedCategory("Gifts", "🎁"),
    )

val INCOME_SUGGESTIONS: List<SuggestedCategory> =
    listOf(
        SuggestedCategory("Paycheck", "💰"),
        SuggestedCategory("Allowance", "🤑"),
        SuggestedCategory("Part-Time", "💼"),
        SuggestedCategory("Investments", "💹"),
        SuggestedCategory("Gifts", "🧧"),
        SuggestedCategory("Tips", "🪙"),
    )

/** Suggestions of one kind whose English name and emoji are both still free among [sameKind]. */
fun availableSuggestions(income: Boolean, sameKind: List<Category>): List<SuggestedCategory> {
    val names = sameKind.map { it.displayName }
    val emojis = sameKind.map { it.displayEmoji }
    return (if (income) INCOME_SUGGESTIONS else EXPENSE_SUGGESTIONS)
        .filter { it.name !in names && it.emoji !in emojis }
}
