package com.rafaelsoh.dime.domain.category.usecase

import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.domain.category.moveCategory
import com.rafaelsoh.dime.model.Category

/** Moves a category within its kind; see [moveCategory] for how [destination] counts. */
class MoveCategoryUseCase(
    private val categories: CategoryRepository,
) {
    suspend operator fun invoke(
        sameKind: List<Category>,
        from: Int,
        destination: Int,
    ) {
        val changed = moveCategory(sameKind, from, destination)
        if (changed.isNotEmpty()) categories.saveAll(changed)
    }
}
