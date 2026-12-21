package com.rafaelsoh.dime.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.designsystem.ConfirmationCancelButton
import com.rafaelsoh.dime.designsystem.ConfirmationDestructiveButton
import com.rafaelsoh.dime.designsystem.ConfirmationSheet
import com.rafaelsoh.dime.designsystem.DimeTextStyle
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.domain.category.displayEmoji
import com.rafaelsoh.dime.domain.category.displayName
import com.rafaelsoh.dime.domain.category.usecase.DeleteCategoryFate
import com.rafaelsoh.dime.model.Category

/** `DeleteCategoryAlert` (`CategoryView.swift:1050-1183`). Moving to no category is chosen first. */
@Composable
fun DeleteCategorySheet(
    request: DeleteRequest,
    onConfirm: (DeleteCategoryFate) -> Unit,
    onDismiss: () -> Unit,
) {
    val name = request.category.displayName
    val title = stringResource(R.string.delete_s, name)
    val count = request.transactionCount
    if (count == 0) {
        ConfirmationSheet(
            title = title,
            message = stringResource(R.string.this_action_cannot_be_undone),
            onDismissRequest = onDismiss,
        ) {
            ConfirmationDestructiveButton(onClick = { onConfirm(DeleteCategoryFate.MoveTo(null)) })
            ConfirmationCancelButton(onClick = onDismiss)
        }
        return
    }
    var deleting by remember { mutableStateOf(false) }
    var target by remember { mutableStateOf<Category?>(null) }
    val message =
        if (count == 1) {
            stringResource(R.string.s_has_1_transaction_what_should_happen_to_it, name)
        } else {
            stringResource(R.string.s_has_d_transactions_what_should_happen_to_them, name, count)
        }
    ConfirmationSheet(title = title, message = message, onDismissRequest = onDismiss) {
        MoveRow(
            selected = !deleting,
            target = target,
            destinations = request.destinations,
            onSelect = {
                deleting = false
                target = it
            },
        )
        FateRow(
            title = stringResource(if (count == 1) R.string.delete_it else R.string.delete_them),
            selected = deleting,
            destructive = true,
            tag = "fate_delete",
            onClick = { deleting = true },
        )
        ConfirmationDestructiveButton(
            title = stringResource(R.string.delete_category),
            onClick = {
                onConfirm(
                    if (deleting) DeleteCategoryFate.DeleteEntries else DeleteCategoryFate.MoveTo(target?.id),
                )
            },
        )
        ConfirmationCancelButton(onClick = onDismiss)
    }
}

@Composable
private fun MoveRow(
    selected: Boolean,
    target: Category?,
    destinations: List<Category>,
    onSelect: (Category?) -> Unit,
) {
    var expanded by remember { mutableStateOf(false) }
    val noCategory = stringResource(R.string.no_category)
    Box {
        FateRow(
            title = stringResource(R.string.move_to),
            value = target?.let { "${it.displayEmoji}  ${it.displayName}" } ?: noCategory,
            selected = selected,
            destructive = false,
            tag = "fate_move",
            onClick = { expanded = true },
        )
        DropdownMenu(expanded = expanded, onDismissRequest = { expanded = false }) {
            DropdownMenuItem(
                text = { Text(noCategory) },
                onClick = {
                    onSelect(null)
                    expanded = false
                },
                modifier = Modifier.testTag("move_to_none"),
            )
            destinations.forEach { category ->
                DropdownMenuItem(
                    text = { Text("${category.displayEmoji}  ${category.displayName}") },
                    onClick = {
                        onSelect(category)
                        expanded = false
                    },
                    modifier = Modifier.testTag("move_to_${category.id}"),
                )
            }
        }
    }
}

@Composable
private fun FateRow(
    title: String,
    selected: Boolean,
    destructive: Boolean,
    tag: String,
    onClick: () -> Unit,
    value: String? = null,
) {
    val tint = if (destructive) DimeTheme.colors.alertRed else DimeTheme.colors.primaryText
    Row(
        modifier =
            Modifier
                .fillMaxWidth()
                .heightIn(min = 50.dp)
                .background(
                    if (selected) DimeTheme.colors.secondaryBackground else DimeTheme.colors.primaryBackground,
                    RoundedCornerShape(16.dp),
                ).selectable(selected = selected, role = Role.RadioButton, onClick = onClick)
                .padding(horizontal = 16.dp)
                .testTag(tag),
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val style = DimeTheme.typography.style(DimeTextStyle.Body, FontWeight.SemiBold)
        Text(text = title, color = tint, style = style, modifier = Modifier.weight(1f))
        if (value != null) Text(text = value, color = DimeTheme.colors.subtitleText, style = style)
    }
}
