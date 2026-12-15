package com.rafaelsoh.dime.ui.category

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.designsystem.DimeTextStyle
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.domain.category.EXPENSE_PALETTE

private const val TAKEN_COLOUR_ALPHA = 0.2f

/** `NewCategoryAlert` and `EditCategoryAlert`: emoji, colour (expense only) and name. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryEditorSheet(
    editor: CategoryEditor,
    incomeTracking: Boolean,
    onEdit: ((CategoryEditor) -> CategoryEditor) -> Unit,
    onSubmit: () -> Unit,
    onDismiss: () -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DimeTheme.colors.primaryBackground,
    ) {
        Column(
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 20.dp, bottom = 16.dp)
                    .navigationBarsPadding()
                    .imePadding()
                    .testTag("category_editor"),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            EditorTitle(editor, incomeTracking, onEdit)
            EmojiField(editor.emoji) { typed -> onEdit { it.copy(emoji = lastEmoji(typed)) } }
            if (!editor.income) {
                ColourPicker(editor) { colour -> onEdit { it.copy(colour = colour) } }
            }
            NameRow(editor.name, onName = { name -> onEdit { it.copy(name = name) } }, onSubmit = onSubmit)
        }
    }
}

@Composable
private fun EditorTitle(
    editor: CategoryEditor,
    incomeTracking: Boolean,
    onEdit: ((CategoryEditor) -> CategoryEditor) -> Unit,
) {
    if (editor.editing == null && incomeTracking) {
        KindPicker(editor.income) { income -> onEdit { it.copy(income = income) } }
    } else {
        Text(
            text = stringResource(if (editor.income) R.string.income_category else R.string.expense_category),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title3, FontWeight.SemiBold),
        )
    }
}

@Composable
private fun EmojiField(emoji: String, onChange: (String) -> Unit) {
    BasicTextField(
        value = emoji,
        onValueChange = onChange,
        singleLine = true,
        textStyle = TextStyle(fontSize = 56.sp, textAlign = TextAlign.Center),
        modifier =
            Modifier
                .size(96.dp)
                .background(DimeTheme.colors.secondaryBackground, RoundedCornerShape(28.dp))
                .padding(top = 12.dp)
                .testTag("category_emoji"),
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun ColourPicker(editor: CategoryEditor, onPick: (String) -> Unit) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(6.dp, Alignment.CenterHorizontally),
        verticalArrangement = Arrangement.spacedBy(6.dp),
        maxItemsInEachRow = 8,
    ) {
        EXPENSE_PALETTE.forEach { colour ->
            val available = editor.canReuseColours || colour !in editor.takenColours
            val selected = colour == editor.colour
            Box(
                modifier =
                    Modifier
                        .size(32.dp)
                        .alpha(if (available) 1f else TAKEN_COLOUR_ALPHA)
                        .background(hexColour(colour), CircleShape)
                        .clickable(enabled = available, role = Role.RadioButton) { onPick(colour) }
                        .semantics {
                            contentDescription = colour
                            this.selected = selected
                        }.testTag("colour_$colour"),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) {
                    Box(
                        modifier = Modifier.size(10.dp).background(DimeTheme.colors.primaryBackground, CircleShape),
                    )
                }
            }
        }
    }
}

@Composable
private fun NameRow(
    name: String,
    onName: (String) -> Unit,
    onSubmit: () -> Unit,
) {
    Row(horizontalArrangement = Arrangement.spacedBy(10.dp), verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier =
                Modifier
                    .weight(1f)
                    .height(50.dp)
                    .background(DimeTheme.colors.secondaryBackground, CircleShape)
                    .padding(horizontal = 18.dp),
            contentAlignment = Alignment.CenterStart,
        ) {
            val textStyle = DimeTheme.typography.style(DimeTextStyle.Body)
            if (name.isEmpty()) {
                Text(
                    stringResource(R.string.category_name),
                    color = DimeTheme.colors.subtitleText,
                    style = textStyle,
                )
            }
            BasicTextField(
                value = name,
                onValueChange = onName,
                singleLine = true,
                textStyle = textStyle.copy(color = DimeTheme.colors.primaryText),
                cursorBrush = SolidColor(DimeTheme.colors.primaryText),
                keyboardOptions =
                    KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Done,
                    ),
                keyboardActions = KeyboardActions(onDone = { onSubmit() }),
                modifier = Modifier.fillMaxWidth().testTag("category_name"),
            )
        }
        val saveLabel = stringResource(R.string.save)
        Box(
            modifier =
                Modifier
                    .size(50.dp)
                    .background(DimeTheme.colors.darkBackground, CircleShape)
                    .clickable(role = Role.Button, onClick = onSubmit)
                    .semantics { contentDescription = saveLabel }
                    .testTag("save_category"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_plus), contentDescription = null, tint = DimeTheme.colors.lightIcon)
        }
    }
}
