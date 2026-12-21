package com.rafaelsoh.dime.designsystem

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.settings.AppFont

/** Debug-only gallery of the design system, for PR screenshots: `adb shell am start -n com.rafaelsoh.dime/.designsystem.DesignSystemCatalogActivity`. */
class DesignSystemCatalogActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent { DimeTheme { DesignSystemCatalog() } }
    }
}

private val semanticColours =
    listOf(
        "PrimaryBackground",
        "SecondaryBackground",
        "TertiaryBackground",
        "DarkBackground",
        "Settings",
        "BudgetBackground",
        "PrimaryText",
        "SubtitleText",
        "EvenLighterText",
        "Outline",
        "LightIcon",
        "DarkIcon",
        "GreyIcon",
        "Alert",
        "AlertRed",
        "BudgetRed",
        "IncomeGreen",
    )

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignSystemCatalog() {
    val colors = DimeTheme.colors
    Column(
        modifier =
            Modifier
                .fillMaxSize()
                .background(colors.primaryBackground)
                .safeDrawingPadding()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
    ) {
        Heading("Semantic colours")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            semanticColours.forEach { Swatch(it) }
        }
        Heading("Category colours")
        FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
            (1..25).forEach { Swatch(it.toString()) }
        }
        Heading("Fonts")
        AppFont.entries.forEach { font ->
            val typography = DimeTypography(font)
            Text(
                text = "${font.rawValue} · ${font.displayName} — \$1,234.56",
                color = colors.primaryText,
                style = typography.style(DimeTextStyle.Title3, FontWeight.SemiBold),
            )
        }
        Heading("Toast")
        Toast(visible = true, title = "Successfully Edited", color = colors.incomeGreen)
        Heading("Confirmation sheet")
        Box(Modifier.border(1.dp, colors.outline, RoundedCornerShape(16.dp))) {
            ConfirmationContent(title = "Delete 'Coffee'?", message = "This action cannot be undone.") {
                ConfirmationDestructiveButton(onClick = {})
                ConfirmationCancelButton(onClick = {})
            }
        }
    }
}

@Composable
private fun Heading(text: String) {
    Text(text = text, color = DimeTheme.colors.subtitleText, style = DimeTheme.typography.style(DimeTextStyle.Headline))
}

@Composable
private fun Swatch(name: String) {
    Column {
        Box(
            Modifier
                .size(40.dp)
                .background(DimeTheme.colors.named(name), RoundedCornerShape(8.dp))
                .border(1.dp, DimeTheme.colors.outline, RoundedCornerShape(8.dp)),
        )
        Text(
            text = name.take(8),
            color = DimeTheme.colors.subtitleText,
            style = DimeTheme.typography.style(DimeTextStyle.Caption2),
        )
    }
}

@Preview(name = "Light")
@Composable
private fun CatalogLightPreview() {
    DimeTheme(darkTheme = false) { DesignSystemCatalog() }
}

@Preview(name = "Dark")
@Composable
private fun CatalogDarkPreview() {
    DimeTheme(darkTheme = true) { DesignSystemCatalog() }
}
