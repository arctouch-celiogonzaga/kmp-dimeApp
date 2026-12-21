package com.rafaelsoh.dime.designsystem

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.R

/** `Components/Buttons/AlertButtons.swift`: the bottom sheet used to confirm a destructive action. */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmationSheet(
    title: String,
    message: String,
    onDismissRequest: () -> Unit,
    actions: @Composable ColumnScope.() -> Unit,
) {
    ModalBottomSheet(
        onDismissRequest = onDismissRequest,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DimeTheme.colors.primaryBackground,
        dragHandle = null,
    ) {
        ConfirmationContent(title = title, message = message, actions = actions)
    }
}

@Composable
internal fun ConfirmationContent(
    title: String,
    message: String,
    actions: @Composable ColumnScope.() -> Unit,
) {
    Column(
        modifier =
            Modifier
                .fillMaxWidth()
                .padding(start = 20.dp, end = 20.dp, top = 24.dp, bottom = 16.dp)
                .navigationBarsPadding(),
    ) {
        Text(
            text = title,
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title3, FontWeight.SemiBold),
            modifier = Modifier.semantics { heading() },
        )
        Text(
            text = message,
            color = DimeTheme.colors.subtitleText,
            style = DimeTheme.typography.style(DimeTextStyle.Body),
            modifier = Modifier.padding(top = 6.dp),
        )
        Column(
            modifier = Modifier.padding(top = 24.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            content = actions,
        )
    }
}

@Composable
fun ConfirmationDestructiveButton(onClick: () -> Unit, title: String = stringResource(R.string.delete)) {
    CapsuleButton(title, DimeTheme.colors.alertRed, Color.White, onClick)
}

@Composable
fun ConfirmationCancelButton(onClick: () -> Unit, title: String = stringResource(R.string.cancel)) {
    CapsuleButton(title, DimeTheme.colors.secondaryBackground, DimeTheme.colors.primaryText, onClick)
}

@Composable
private fun CapsuleButton(
    title: String,
    container: Color,
    content: Color,
    onClick: () -> Unit,
) {
    Button(
        onClick = onClick,
        modifier = Modifier.fillMaxWidth().height(50.dp),
        shape = CircleShape,
        colors = ButtonDefaults.buttonColors(containerColor = container, contentColor = content),
    ) {
        Text(text = title, style = DimeTheme.typography.style(DimeTextStyle.Body, FontWeight.SemiBold))
    }
}
