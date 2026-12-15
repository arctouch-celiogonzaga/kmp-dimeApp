package com.rafaelsoh.dime.domain.category.usecase

import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.domain.category.INCOME_COLOUR
import com.rafaelsoh.dime.domain.category.SuggestedCategory
import com.rafaelsoh.dime.domain.category.checkCategory
import com.rafaelsoh.dime.domain.category.displayColour
import com.rafaelsoh.dime.domain.category.nextExpenseColour
import com.rafaelsoh.dime.domain.category.nextOrder
import com.rafaelsoh.dime.model.Category
import kotlinx.coroutines.flow.first
import kotlin.time.Clock

/**
 * Adds [suggestion] under [localisedName], unchanged, at the end of its kind. Expense suggestions take the next
 * free colour. Returns false, saving nothing, when the suggestion is no longer free.
 */
class AddSuggestedCategoryUseCase(
    private val categories: CategoryRepository,
    private val clock: Clock,
    private val newId: () -> String,
) {
    suspend operator fun invoke(
        suggestion: SuggestedCategory,
        localisedName: String,
        income: Boolean,
    ): Boolean {
        val sameKind = categories.observeAll().first().filter { it.income == income }
        if (checkCategory(suggestion.name, suggestion.emoji, sameKind) != null) return false

        categories.save(
            Category(
                id = newId(),
                colour = if (income) INCOME_COLOUR else nextExpenseColour(sameKind.map { it.displayColour }),
                dateCreated = clock.now(),
                emoji = suggestion.emoji,
                income = income,
                name = localisedName,
                order = nextOrder(sameKind),
            ),
        )
        return true
    }
}
