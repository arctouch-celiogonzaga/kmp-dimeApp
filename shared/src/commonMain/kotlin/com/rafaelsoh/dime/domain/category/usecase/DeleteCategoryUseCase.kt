package com.rafaelsoh.dime.domain.category.usecase

import com.rafaelsoh.dime.data.CategoryRepository

/** What happens to a deleted category's transactions and templates. Its budget is always deleted. */
sealed interface DeleteCategoryFate {
    /** To the category [targetId], or to no category when it is null. */
    data class MoveTo(
        val targetId: String?,
    ) : DeleteCategoryFate

    data object DeleteEntries : DeleteCategoryFate
}

class DeleteCategoryUseCase(
    private val categories: CategoryRepository,
) {
    suspend operator fun invoke(categoryId: String, fate: DeleteCategoryFate) = when (fate) {
        is DeleteCategoryFate.MoveTo -> categories.moveEntriesAndDelete(categoryId, fate.targetId)
        DeleteCategoryFate.DeleteEntries -> categories.delete(categoryId)
    }
}
