package com.rafaelsoh.dime.domain.category.usecase

import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.domain.category.CategoryError
import com.rafaelsoh.dime.domain.category.INCOME_COLOUR
import com.rafaelsoh.dime.domain.category.checkCategory
import com.rafaelsoh.dime.domain.category.nextOrder
import com.rafaelsoh.dime.domain.category.normaliseName
import com.rafaelsoh.dime.model.Category
import kotlinx.coroutines.flow.first
import kotlin.time.Clock

/** What the category editor submits. [colour] is the picked colour; income categories ignore it. */
data class CategoryDraft(
    val name: String,
    val emoji: String,
    val income: Boolean,
    val colour: String,
    val editing: Category? = null,
)

/** Adds a category, or edits [CategoryDraft.editing]. Returns why it was refused, or null once saved. */
class SaveCategoryUseCase(
    private val categories: CategoryRepository,
    private val clock: Clock,
    private val newId: () -> String,
) {
    suspend operator fun invoke(draft: CategoryDraft): CategoryError? {
        val editing = draft.editing
        val income = editing?.income ?: draft.income
        val sameKind =
            categories
                .observeAll()
                .first()
                .filter { it.income == income && it.id != editing?.id }
        checkCategory(draft.name, draft.emoji, sameKind)?.let { return it }

        val name = normaliseName(draft.name)
        val category =
            if (editing != null) {
                editing.copy(name = name, emoji = draft.emoji, colour = if (income) editing.colour else draft.colour)
            } else {
                Category(
                    id = newId(),
                    colour = if (income) INCOME_COLOUR else draft.colour,
                    dateCreated = clock.now(),
                    emoji = draft.emoji,
                    income = income,
                    name = name,
                    order = nextOrder(sameKind),
                )
            }
        categories.save(category)
        return null
    }
}
