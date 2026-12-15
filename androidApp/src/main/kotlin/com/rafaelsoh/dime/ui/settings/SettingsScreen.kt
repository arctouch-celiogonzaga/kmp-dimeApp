package com.rafaelsoh.dime.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.designsystem.DimeTextStyle
import com.rafaelsoh.dime.designsystem.DimeTheme

/** The Settings tab, holding only what is ported so far: the Data section's Categories row (`SettingsView.swift:354-372`). */
@Composable
fun SettingsScreen(onOpenCategories: () -> Unit, modifier: Modifier = Modifier) {
    Column(modifier = modifier.fillMaxSize().padding(horizontal = 16.dp).testTag("screen_Settings")) {
        Text(
            text = stringResource(R.string.settings),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title, FontWeight.SemiBold),
            modifier = Modifier.padding(vertical = 16.dp).semantics { heading() },
        )
        Text(
            text = stringResource(R.string.data).uppercase(),
            color = DimeTheme.colors.subtitleText,
            style = DimeTheme.typography.style(DimeTextStyle.Subheadline, FontWeight.SemiBold),
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp).semantics { heading() },
        )
        Text(
            text = stringResource(R.string.categories),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Body),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .background(DimeTheme.colors.settingsBackground, RoundedCornerShape(22.dp))
                    .clickable(role = Role.Button, onClick = onOpenCategories)
                    .heightIn(min = 48.dp)
                    .padding(horizontal = 14.dp, vertical = 13.dp)
                    .testTag("settings_categories"),
        )
    }
}
