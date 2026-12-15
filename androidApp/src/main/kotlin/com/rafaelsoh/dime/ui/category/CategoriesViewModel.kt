package com.rafaelsoh.dime.ui.category

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.rafaelsoh.dime.data.CategoryRepository
import com.rafaelsoh.dime.domain.category.CategoryError
import com.rafaelsoh.dime.domain.category.SuggestedCategory
import com.rafaelsoh.dime.domain.category.availableSuggestions
import com.rafaelsoh.dime.domain.category.canReuseColours
import com.rafaelsoh.dime.domain.category.displayColour
import com.rafaelsoh.dime.domain.category.nextExpenseColour
import com.rafaelsoh.dime.domain.category.takenColours
import com.rafaelsoh.dime.domain.category.usecase.AddSuggestedCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.CategoryDraft
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryFate
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.MoveCategoryUseCase
import com.rafaelsoh.dime.domain.category.usecase.SaveCategoryUseCase
import com.rafaelsoh.dime.model.Category
import com.rafaelsoh.dime.settings.DimeSettings
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

/** The new or edit category sheet. [editing] is null for a new category. */
data class CategoryEditor(
    val name: String,
    val emoji: String,
    val income: Boolean,
    val colour: String,
    val takenColours: List<String>,
    val editing: Category? = null,
) {
    val canReuseColours: Boolean get() = canReuseColours(takenColours)
}

/** Asks how to delete [category]; [destinations] are the other categories of its kind, by order. */
data class DeleteRequest(
    val category: Category,
    val transactionCount: Int,
    val destinations: List<Category>,
)

/** The toast `CategoryView` shows after an action. */
sealed interface CategoriesMessage {
    data class Added(
        val name: String,
    ) : CategoriesMessage

    data class Edited(
        val name: String,
    ) : CategoriesMessage

    data class Refused(
        val error: CategoryError,
    ) : CategoriesMessage

    data object SuggestionsHidden : CategoriesMessage
}

data class CategoriesUiState(
    val income: Boolean = false,
    val incomeTracking: Boolean = true,
    val categories: List<Category> = emptyList(),
    val suggestions: List<SuggestedCategory> = emptyList(),
    val suggestionsShown: Boolean = true,
    val reordering: Boolean = false,
    val editor: CategoryEditor? = null,
    val deleteRequest: DeleteRequest? = null,
    val message: CategoriesMessage? = null,
)

/** `CategoryView(mode: .settings)`: lists, adds, edits, reorders and deletes categories (`docs/specs/categories.md`). */
class CategoriesViewModel(
    private val repository: CategoryRepository,
    private val settings: DimeSettings,
    private val saveCategory: SaveCategoryUseCase,
    private val addSuggestedCategory: AddSuggestedCategoryUseCase,
    private val moveCategory: MoveCategoryUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {
    private val local = MutableStateFlow(CategoriesUiState())

    val uiState: StateFlow<CategoriesUiState> =
        combine(
            local,
            repository.observeAll(),
            settings.observeIncomeTracking(),
            settings.observeCategorySuggestions(),
        ) { state, all, incomeTracking, suggestionsShown ->
            val income = state.income && incomeTracking
            val sameKind = all.filter { it.income == income }
            state.copy(
                income = income,
                incomeTracking = incomeTracking,
                categories = sameKind,
                suggestions = availableSuggestions(income, sameKind),
                suggestionsShown = suggestionsShown,
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS), CategoriesUiState())

    fun selectKind(income: Boolean) = local.update { it.copy(income = income, reordering = false) }

    fun toggleReordering() = local.update { it.copy(reordering = !it.reordering) }

    fun moveUp(index: Int) = move(index, destination = index - 1)

    fun moveDown(index: Int) = move(index, destination = index + 2)

    private fun move(from: Int, destination: Int) {
        val categories = uiState.value.categories
        if (from !in categories.indices || destination !in 0..categories.size) return
        viewModelScope.launch { moveCategory(categories, from, destination) }
    }

    fun openNewCategory() = viewModelScope.launch {
        val income = uiState.value.income
        local.update { it.copy(editor = newEditor(income, expenses())) }
    }

    fun openEditor(category: Category) = viewModelScope.launch {
        val taken = takenColours(expenses(), editing = category)
        local.update {
            it.copy(
                editor =
                    CategoryEditor(
                        name = category.name.orEmpty(),
                        emoji = category.emoji.orEmpty(),
                        income = category.income,
                        colour = category.displayColour,
                        takenColours = taken,
                        editing = category,
                    ),
            )
        }
    }

    fun updateEditor(edit: (CategoryEditor) -> CategoryEditor) =
        local.update { state -> state.copy(editor = state.editor?.let(edit)) }

    fun closeEditor() = local.update { it.copy(editor = null) }

    fun submitEditor() = viewModelScope.launch {
        val editor = local.value.editor ?: return@launch
        val draft = CategoryDraft(editor.name, editor.emoji, editor.income, editor.colour, editor.editing)
        val error = saveCategory(draft)
        when {
            error != null -> {
                local.update { it.copy(message = CategoriesMessage.Refused(error)) }
            }

            editor.editing != null -> {
                local.update { it.copy(editor = null, message = CategoriesMessage.Edited(editor.name)) }
            }

            else -> {
                val next = newEditor(editor.income, expenses())
                local.update { it.copy(editor = next, message = CategoriesMessage.Added(editor.name)) }
            }
        }
    }

    fun addSuggestion(suggestion: SuggestedCategory, localisedName: String) =
        viewModelScope.launch { addSuggestedCategory(suggestion, localisedName, uiState.value.income) }

    fun toggleSuggestions() = viewModelScope.launch {
        val hide = uiState.value.suggestionsShown
        settings.setCategorySuggestions(!hide)
        if (hide) local.update { it.copy(message = CategoriesMessage.SuggestionsHidden) }
    }

    fun requestDelete(category: Category) = viewModelScope.launch {
        val count = repository.transactionCount(category.id)
        val destinations =
            repository.observeAll().first().filter {
                it.income == category.income &&
                    it.id != category.id
            }
        local.update { it.copy(deleteRequest = DeleteRequest(category, count, destinations)) }
    }

    fun cancelDelete() = local.update { it.copy(deleteRequest = null) }

    fun confirmDelete(fate: DeleteCategoryFate) = viewModelScope.launch {
        val request = local.value.deleteRequest ?: return@launch
        deleteCategory(request.category.id, fate)
        local.update { it.copy(deleteRequest = null) }
    }

    fun dismissMessage() = local.update { it.copy(message = null) }

    private suspend fun expenses(): List<Category> = repository.observeAll().first().filter { !it.income }

    private fun newEditor(income: Boolean, expenses: List<Category>): CategoryEditor {
        val taken = takenColours(expenses, editing = null)
        return CategoryEditor(
            name = "",
            emoji = "",
            income = income,
            colour = nextExpenseColour(taken),
            takenColours = taken,
        )
    }

    private companion object {
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
