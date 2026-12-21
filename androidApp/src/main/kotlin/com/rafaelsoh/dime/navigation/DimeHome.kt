package com.rafaelsoh.dime.navigation

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.RowScope
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.role
import androidx.compose.ui.semantics.selected
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.rafaelsoh.dime.R
import com.rafaelsoh.dime.designsystem.DimeTextStyle
import com.rafaelsoh.dime.designsystem.DimeTheme
import com.rafaelsoh.dime.ui.category.CategoriesScreen
import com.rafaelsoh.dime.ui.settings.SettingsScreen
import org.koin.compose.viewmodel.koinViewModel

/** `HomeView.swift`: the four tabs under `CustomTabBar.swift`. Tab contents are placeholders until their slices. */
@Composable
fun DimeHome(navigator: DimeNavigator, modifier: Modifier = Modifier) {
    Box(modifier = modifier.fillMaxSize().background(DimeTheme.colors.primaryBackground)) {
        Box(modifier = Modifier.fillMaxSize().statusBarsPadding().padding(bottom = 90.dp)) {
            when (navigator.currentTab) {
                DimeTab.Log -> LogPlaceholder(navigator)
                DimeTab.Budget -> BudgetPlaceholder(navigator)
                DimeTab.Settings -> SettingsScreen(onOpenCategories = navigator::openCategories)
                else -> TabPlaceholder(navigator.currentTab)
            }
        }
        DimeTabBar(
            currentTab = navigator.currentTab,
            onSelectTab = navigator::selectTab,
            onAdd = navigator::openNewTransaction,
            modifier = Modifier.align(Alignment.BottomCenter),
        )
        if (navigator.showsCategories) {
            CategoriesScreen(viewModel = koinViewModel(), onBack = navigator::closeCategories)
        }
    }
    if (navigator.showsNewTransaction) {
        NewTransactionPlaceholder(onDismiss = navigator::dismissNewTransaction)
    }
}

/** The tab bar fades in over the content, as in `CustomTabBar.swift`. */
private const val TAB_BAR_FADE_STOP = 0.45f
private const val TAB_BAR_FADE_ALPHA = 0.85f

@Composable
private fun DimeTabBar(
    currentTab: DimeTab,
    onSelectTab: (DimeTab) -> Unit,
    onAdd: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val background = DimeTheme.colors.primaryBackground
    Row(
        modifier =
            modifier
                .fillMaxWidth()
                .background(
                    Brush.verticalGradient(
                        0f to background.copy(alpha = 0f),
                        TAB_BAR_FADE_STOP to background.copy(alpha = TAB_BAR_FADE_ALPHA),
                        1f to background,
                    ),
                ).navigationBarsPadding()
                .padding(horizontal = 15.dp),
        horizontalArrangement = Arrangement.spacedBy(4.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        TabButton(DimeTab.Log, currentTab, onSelectTab)
        TabButton(DimeTab.Insights, currentTab, onSelectTab)
        val addLabel = stringResource(R.string.add_new_transaction)
        Box(
            modifier =
                Modifier
                    .padding(15.dp)
                    .size(width = 65.dp, height = 38.dp)
                    .background(DimeTheme.colors.darkBackground, CircleShape)
                    .clickable(onClick = onAdd)
                    .semantics { contentDescription = addLabel }
                    .testTag("add_transaction"),
            contentAlignment = Alignment.Center,
        ) {
            Icon(painterResource(R.drawable.ic_plus), contentDescription = null, tint = DimeTheme.colors.lightIcon)
        }
        TabButton(DimeTab.Budget, currentTab, onSelectTab)
        TabButton(DimeTab.Settings, currentTab, onSelectTab)
    }
}

@Composable
private fun RowScope.TabButton(
    tab: DimeTab,
    currentTab: DimeTab,
    onSelectTab: (DimeTab) -> Unit,
) {
    val selected = tab == currentTab
    val label = stringResource(R.string.tab_accessibility_label, stringResource(tab.title))
    Box(
        modifier =
            Modifier
                .weight(1f)
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) { onSelectTab(tab) }
                .semantics {
                    contentDescription = label
                    role = Role.Tab
                    this.selected = selected
                }.testTag("tab_${tab.name}"),
        contentAlignment = Alignment.Center,
    ) {
        Icon(
            painter = painterResource(tab.icon),
            contentDescription = null,
            tint = if (selected) DimeTheme.colors.darkIcon else DimeTheme.colors.greyIcon,
            modifier = Modifier.size(28.dp),
        )
    }
}

@Composable
private fun TabPlaceholder(tab: DimeTab, detail: String? = null) {
    Column(
        modifier = Modifier.fillMaxSize().testTag("screen_${tab.name}"),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Text(
            text = stringResource(tab.title),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title, FontWeight.SemiBold),
        )
        if (detail != null) {
            Text(
                text = detail,
                color = DimeTheme.colors.subtitleText,
                style = DimeTheme.typography.style(DimeTextStyle.Body),
            )
        }
    }
}

@Composable
private fun LogPlaceholder(navigator: DimeNavigator) {
    val searching = navigator.launchesSearch
    Box(modifier = if (searching) Modifier.testTag("search_launched") else Modifier) {
        TabPlaceholder(DimeTab.Log, detail = if (searching) stringResource(R.string.search) else null)
    }
}

@Composable
private fun BudgetPlaceholder(navigator: DimeNavigator) {
    val budget = navigator.openBudget
    if (budget == null) {
        TabPlaceholder(DimeTab.Budget)
    } else {
        Box(modifier = Modifier.testTag("budget_detail").clickable(onClick = navigator::closeBudget)) {
            TabPlaceholder(DimeTab.Budget, detail = budget.name)
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun NewTransactionPlaceholder(onDismiss: () -> Unit) {
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
        containerColor = DimeTheme.colors.primaryBackground,
    ) {
        Text(
            text = stringResource(R.string.add_new_transaction),
            color = DimeTheme.colors.primaryText,
            style = DimeTheme.typography.style(DimeTextStyle.Title3, FontWeight.SemiBold),
            modifier =
                Modifier
                    .fillMaxWidth()
                    .padding(24.dp)
                    .navigationBarsPadding()
                    .testTag("new_transaction"),
        )
    }
}
