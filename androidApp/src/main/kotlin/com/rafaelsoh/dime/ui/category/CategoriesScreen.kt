package com.rafaelsoh.dime.ui.category

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyListScope
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Shape
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.CustomAccessibilityAction
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.customActions
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.designsystem.DimeTextStyle
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.designsystem.Toast
import com.rafaelsoh.dime.domain.category.CategoryError
import com.rafaelsoh.dime.domain.category.SuggestedCategory
import com.rafaelsoh.dime.domain.category.displayColour
import com.rafaelsoh.dime.domain.category.displayEmoji
import com.rafaelsoh.dime.domain.category.displayName
import com.rafaelsoh.dime.model.Category
import kotlinx.coroutines.delay

private val ROW_HEIGHT = 48.dp
private val ROW_INSET = 14.dp
private val PAGE_INSET = 16.dp
private val SECTION_RADIUS = 22.dp
private const val TOAST_MILLIS = 2_000L

/** `CategoryView(mode: .settings)`. */
@Composable
fun CategoriesScreen(
    viewModel: CategoriesViewModel,
    onBack: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    BackHandler(onBack = onBack)
    Box(modifier = modifier.fillMaxSize().background(DimeTheme.colors.primaryBackground).testTag("screen_categories")) {
        Column(modifier = Modifier.fillMaxSize().statusBarsPadding().navigationBarsPadding()) {
            Header(onBack)
            CategoryList(state, viewModel, modifier = Modifier.weight(1f))
            BottomBar(
                income = state.income,
                incomeTracking = state.incomeTracking,
                onSelectKind = viewModel::selectKind,
                onNew = { viewModel.openNewCategory() },
            )
        }
        MessageToast(
            state.message,
            onDismiss = viewModel::dismissMessage,
            modifier = Modifier.align(Alignment.TopCenter),
        )
    }
    state.editor?.let { editor ->
        CategoryEditorSheet(
            editor = editor,
            incomeTracking = state.incomeTracking,
            onEdit = viewModel::updateEditor,
            onSubmit = { viewModel.submitEditor() },
            onDismiss = viewModel::closeEditor,
        )
    }
    state.deleteRequest?.let { request ->
        DeleteCategorySheet(request, onConfirm = { viewModel.confirmDelete(it) }, onDismiss = viewModel::cancelDelete)
    }
}

@Composable
private fun Header(onBack: () -> Unit) {
    Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onBack) {
            Icon(
                painterResource(R.drawable.ic_chevron_left),
                stringResource(R.string.back),
                tint = DimeTheme.colors.primaryText,
            )
        }
        Text(
            text = stringResource(R.string.categories),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title3, FontWeight.SemiBold),
            modifier = Modifier.semantics { heading() },
        )
    }
}

@Composable
private fun CategoryList(
    state: CategoriesUiState,
    viewModel: CategoriesViewModel,
    modifier: Modifier = Modifier,
) {
    val suggestionNames = state.suggestions.associateWith { suggestionName(it) }
    LazyColumn(modifier = modifier.fillMaxWidth().padding(horizontal = PAGE_INSET)) {
        item(key = "categories_header") {
            SectionHeader(
                title = stringResource(if (state.income) R.string.income_categories else R.string.expense_categories),
                action =
                    stringResource(if (state.reordering) R.string.done else R.string.reorder).takeIf {
                        state.categories.size >
                            1
                    },
                onAction = viewModel::toggleReordering,
                actionTag = "reorder",
            )
        }
        if (state.categories.isEmpty()) {
            if (state.suggestionsShown) item(key = "empty") { EmptyState(state.income) }
        } else {
            categoryRows(state, viewModel)
        }
        if (state.suggestions.isNotEmpty()) {
            item(key = "suggestions_header") {
                SectionHeader(
                    title = stringResource(R.string.suggested),
                    action =
                        stringResource(
                            if (state.suggestionsShown) R.string.hide_suggestions else R.string.show_suggestions,
                        ),
                    onAction = { viewModel.toggleSuggestions() },
                    actionTag = "toggle_suggestions",
                )
            }
            if (state.suggestionsShown) {
                itemsIndexed(state.suggestions, key = {
                    _,
                    it,
                    ->
                    "suggestion_${it.name}_${it.emoji}"
                }) { index, suggestion ->
                    val name = suggestionNames.getValue(suggestion)
                    SuggestionRow(suggestion, name, rowShape(index, state.suggestions.size)) {
                        viewModel.addSuggestion(suggestion, name)
                    }
                }
            }
        }
    }
}

private fun LazyListScope.categoryRows(state: CategoriesUiState, viewModel: CategoriesViewModel) {
    itemsIndexed(state.categories, key = { _, it -> it.id }) { index, category ->
        CategoryRow(
            category = category,
            showsColour = !state.income,
            reordering = state.reordering,
            shape = rowShape(index, state.categories.size),
            canMoveUp = index > 0,
            canMoveDown = index < state.categories.lastIndex,
            onEdit = { viewModel.openEditor(category) },
            onDelete = { viewModel.requestDelete(category) },
            onMoveUp = { viewModel.moveUp(index) },
            onMoveDown = { viewModel.moveDown(index) },
        )
    }
}

private fun rowShape(index: Int, count: Int): Shape {
    val top = if (index == 0) SECTION_RADIUS else 0.dp
    val bottom = if (index == count - 1) SECTION_RADIUS else 0.dp
    return RoundedCornerShape(topStart = top, topEnd = top, bottomStart = bottom, bottomEnd = bottom)
}

@Composable
private fun SectionHeader(
    title: String,
    action: String?,
    onAction: () -> Unit,
    actionTag: String,
) {
    Row(
        modifier = Modifier.fillMaxWidth().heightIn(min = 32.dp).padding(horizontal = ROW_INSET, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = DimeTheme.typography.style(DimeTextStyle.Subheadline, FontWeight.SemiBold)
        Text(
            text = title.uppercase(),
            color = DimeTheme.colors.subtitleText,
            style = style,
            modifier = Modifier.weight(1f).semantics { heading() },
        )
        if (action != null) {
            Text(
                text = action.uppercase(),
                color = DimeTheme.colors.subtitleText,
                style = style,
                modifier = Modifier.clickable(role = Role.Button, onClick = onAction).padding(4.dp).testTag(actionTag),
            )
        }
    }
}

@Composable
private fun EmptyState(income: Boolean) {
    Text(
        text = stringResource(if (income) R.string.no_income_categories else R.string.no_expense_categories),
        color = DimeTheme.colors.subtitleText,
        style = DimeTheme.typography.style(DimeTextStyle.Body),
        modifier =
            Modifier
                .fillMaxWidth()
                .background(DimeTheme.colors.settingsBackground, RoundedCornerShape(SECTION_RADIUS))
                .padding(24.dp)
                .testTag("categories_empty"),
    )
}

@Composable
private fun CategoryRow(
    category: Category,
    showsColour: Boolean,
    reordering: Boolean,
    shape: Shape,
    canMoveUp: Boolean,
    canMoveDown: Boolean,
    onEdit: () -> Unit,
    onDelete: () -> Unit,
    onMoveUp: () -> Unit,
    onMoveDown: () -> Unit,
) {
    val deleteLabel = stringResource(R.string.delete)
    RowContainer(
        shape = shape,
        modifier =
            Modifier
                .clickable(enabled = !reordering, onClick = onEdit)
                .semantics {
                    customActions =
                        listOf(
                            CustomAccessibilityAction(deleteLabel) { onDelete().let { true } },
                        )
                }.testTag("category_${category.id}"),
    ) {
        Text(category.displayEmoji, style = DimeTheme.typography.style(DimeTextStyle.Subheadline))
        Text(
            text = category.displayName,
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Body),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.weight(1f),
        )
        if (reordering) {
            MoveButton(
                R.drawable.ic_chevron_up,
                stringResource(R.string.move_up, category.displayName),
                canMoveUp,
                onMoveUp,
            )
            MoveButton(
                R.drawable.ic_chevron_down,
                stringResource(R.string.move_down, category.displayName),
                canMoveDown,
                onMoveDown,
            )
        } else if (showsColour) {
            Box(modifier = Modifier.size(20.dp).background(hexColour(category.displayColour), RoundedCornerShape(5.dp)))
        }
    }
}

@Composable
private fun MoveButton(
    icon: Int,
    label: String,
    enabled: Boolean,
    onClick: () -> Unit,
) {
    IconButton(onClick = onClick, enabled = enabled) {
        Icon(
            painterResource(icon),
            contentDescription = label,
            tint = if (enabled) DimeTheme.colors.primaryText else DimeTheme.colors.evenLighterText,
        )
    }
}

@Composable
private fun SuggestionRow(
    suggestion: SuggestedCategory,
    name: String,
    shape: Shape,
    onAdd: () -> Unit,
) {
    RowContainer(
        shape = shape,
        modifier = Modifier.clickable(onClick = onAdd).testTag("suggestion_${suggestion.name}"),
    ) {
        Text(suggestion.emoji, style = DimeTheme.typography.style(DimeTextStyle.Subheadline))
        Text(
            text = name,
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Body),
            maxLines = 1,
            modifier = Modifier.weight(1f),
        )
        Icon(
            painterResource(R.drawable.ic_plus),
            contentDescription = stringResource(R.string.add_category_accessibility_label),
            tint = DimeTheme.colors.subtitleText,
            modifier = Modifier.size(20.dp),
        )
    }
}

@Composable
private fun RowContainer(
    shape: Shape,
    modifier: Modifier = Modifier,
    content: @Composable androidx.compose.foundation.layout.RowScope.() -> Unit,
) {
    Column(modifier = Modifier.background(DimeTheme.colors.settingsBackground, shape)) {
        Row(
            modifier = modifier.fillMaxWidth().heightIn(min = ROW_HEIGHT).padding(horizontal = ROW_INSET),
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically,
            content = content,
        )
        HorizontalDivider(color = DimeTheme.colors.outline, modifier = Modifier.padding(start = ROW_INSET))
    }
}

@Composable
private fun BottomBar(
    income: Boolean,
    incomeTracking: Boolean,
    onSelectKind: (Boolean) -> Unit,
    onNew: () -> Unit,
) {
    Row(
        modifier = Modifier.fillMaxWidth().padding(start = PAGE_INSET, end = PAGE_INSET, top = 8.dp, bottom = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (incomeTracking) KindPicker(income, onSelectKind)
        Box(modifier = Modifier.weight(1f))
        Row(
            modifier =
                Modifier
                    .background(DimeTheme.colors.secondaryBackground, CircleShape)
                    .clickable(role = Role.Button, onClick = onNew)
                    .heightIn(min = 44.dp)
                    .padding(horizontal = 18.dp)
                    .testTag("new_category"),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                painterResource(R.drawable.ic_plus),
                contentDescription = null,
                tint = DimeTheme.colors.primaryText,
                modifier = Modifier.size(18.dp),
            )
            Text(
                text = stringResource(R.string.s_new),
                color = DimeTheme.colors.primaryText,
                style = DimeTheme.typography.style(DimeTextStyle.Body, FontWeight.SemiBold),
            )
        }
    }
}

/** The Expense and Income segmented picker (`GlassSegmentedPicker`). */
@Composable
internal fun KindPicker(income: Boolean, onSelect: (Boolean) -> Unit) {
    Row(modifier = Modifier.background(DimeTheme.colors.secondaryBackground, CircleShape).padding(4.dp)) {
        listOf(false to R.string.expense, true to R.string.income).forEach { (value, title) ->
            val selected = value == income
            Text(
                text = stringResource(title),
                color = if (selected) DimeTheme.colors.primaryText else DimeTheme.colors.subtitleText,
                style = DimeTheme.typography.style(DimeTextStyle.Subheadline, FontWeight.SemiBold),
                modifier =
                    Modifier
                        .background(
                            if (selected) DimeTheme.colors.primaryBackground else Color.Transparent,
                            CircleShape,
                        ).clickable { onSelect(value) }
                        .semantics {
                            role = Role.Tab
                            this.selected = selected
                        }.padding(horizontal = 14.dp, vertical = 8.dp)
                        .testTag(if (value) "kind_income" else "kind_expense"),
            )
        }
    }
}

@Composable
private fun MessageToast(
    message: CategoriesMessage?,
    onDismiss: () -> Unit,
    modifier: Modifier = Modifier,
) {
    LaunchedEffect(message) {
        if (message != null) {
            delay(TOAST_MILLIS)
            onDismiss()
        }
    }
    val title =
        when (message) {
            is CategoriesMessage.Added -> stringResource(R.string.added_s, message.name)
            is CategoriesMessage.Edited -> stringResource(R.string.edited_s, message.name)
            is CategoriesMessage.Refused -> stringResource(message.error.title)
            CategoriesMessage.SuggestionsHidden -> stringResource(R.string.suggestions_hidden)
            null -> ""
        }
    val positive = message != null && message !is CategoriesMessage.Refused
    Toast(
        visible = message != null,
        title = title,
        color = if (positive) DimeTheme.colors.incomeGreen else DimeTheme.colors.alertRed,
        modifier = modifier.testTag("categories_toast"),
    )
}

private val CategoryError.title: Int
    get() =
        when (this) {
            CategoryError.Incomplete -> R.string.incomplete_entry
            CategoryError.MissingName -> R.string.missing_name
            CategoryError.MissingEmoji -> R.string.missing_emoji
            CategoryError.Duplicate -> R.string.duplicate_found
            CategoryError.DuplicateEmoji -> R.string.duplicate_emoji
            CategoryError.DuplicateName -> R.string.duplicate_name
        }

/** iOS looks a suggestion's English name up as a localisation key (`CategoryView.swift:1367,1401`). */
private val SUGGESTION_NAMES =
    mapOf(
        "Food" to R.string.food,
        "Transport" to R.string.transport,
        "Rent" to R.string.rent,
        "Subscriptions" to R.string.subscriptions,
        "Groceries" to R.string.groceries,
        "Family" to R.string.family,
        "Utilities" to R.string.utilities,
        "Fashion" to R.string.fashion,
        "Healthcare" to R.string.healthcare,
        "Pets" to R.string.pets,
        "Sneakers" to R.string.sneakers,
        "Gifts" to R.string.gifts,
        "Paycheck" to R.string.paycheck,
        "Allowance" to R.string.allowance,
        "Part-Time" to R.string.part_time,
        "Investments" to R.string.investments,
        "Tips" to R.string.tips,
    )

@Composable
private fun suggestionName(suggestion: SuggestedCategory): String =
    SUGGESTION_NAMES[suggestion.name]?.let { stringResource(it) } ?: suggestion.name

/** `Color(hex:)` for a stored `#RRGGBB`; anything else draws white, the iOS fallback colour. */
internal fun hexColour(hex: String): Color = hex
    .removePrefix("#")
    .takeIf { it.length == 6 }
    ?.toLongOrNull(radix = 16)
    ?.let { Color(0xFF000000 or it) } ?: Color.White
